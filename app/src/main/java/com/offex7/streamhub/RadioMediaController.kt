package com.offex7.streamhub

import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.animation.LinearInterpolator
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors

class RadioMediaController(context: Context) {
    private val appContext = context.applicationContext
    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())
    @Volatile private var released = false
    private var controller: MediaController? = null
    private var future: com.google.common.util.concurrent.ListenableFuture<MediaController>? = null
    @Volatile private var pendingPlayIndex: Int? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()
    private val _currentIndex = MutableStateFlow(-1)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()
    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    private val _weakNetwork = MutableStateFlow(false)
    val weakNetwork: StateFlow<Boolean> = _weakNetwork.asStateFlow()
    private val _buffering = MutableStateFlow(false)
    val buffering: StateFlow<Boolean> = _buffering.asStateFlow()
    private val _bufferPercent = MutableStateFlow(0)
    val bufferPercent: StateFlow<Int> = _bufferPercent.asStateFlow()
    val listeningTimeMs: StateFlow<Long> = RadioPlaybackTimerState.elapsedMs

    private var bufferingGeneration = 0L
    private var fadeAnimator: ValueAnimator? = null
    private var fadeRestoreVolume = 1f

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _isPlaying.value = isPlaying
            if (isPlaying) controller?.let(::syncPlaybackState)
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            controller?.let(::syncPlaybackState)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState != Player.STATE_IDLE) controller?.let(::syncPlaybackState)
            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    bufferingGeneration++
                    _buffering.value = true
                    _bufferPercent.value = 0
                }
                Player.STATE_READY -> {
                    bufferingGeneration++
                    _buffering.value = false
                    _bufferPercent.value = 100
                    _weakNetwork.value = false
                    _error.value = null
                }
                Player.STATE_IDLE, Player.STATE_ENDED -> {
                    bufferingGeneration++
                    _buffering.value = false
                    _bufferPercent.value = 0
                    _weakNetwork.value = false
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            bufferingGeneration++
            _buffering.value = false
            _bufferPercent.value = 0
            _weakNetwork.value = false
            _error.value = "Поток недоступен"
        }
    }

    init {
        val token = SessionToken(appContext, ComponentName(appContext, RadioPlaybackService::class.java))
        val controllerFuture = MediaController.Builder(appContext, token).buildAsync()
        future = controllerFuture
        controllerFuture.addListener({
            handler.post {
                if (released) return@post
                runCatching {
                    val connectedController = controllerFuture.get()
                    if (released) {
                        connectedController.release()
                        return@runCatching
                    }
                    controller = connectedController
                    connectedController.addListener(listener)
                    _connected.value = true
                    syncPlaybackState(connectedController)
                    pendingPlayIndex?.let { index ->
                        pendingPlayIndex = null
                        executePlay(index)
                    }
                }.onFailure {
                    if (!released) {
                        _connected.value = false
                        _error.value = "Не удалось подключиться к плееру"
                    }
                }
            }
        }, executor)
    }

    private fun syncPlaybackState(target: MediaController) {
        _isPlaying.value = target.isPlaying
        val mediaIdIndex = target.currentMediaItem?.mediaId?.let { mediaId ->
            RADIO_STATIONS.indexOfFirst { it.url == mediaId }
        } ?: -1
        val selectedIndex = target.currentMediaItemIndex.takeIf { it in RADIO_STATIONS.indices }
            ?: mediaIdIndex
        if (
            selectedIndex in RADIO_STATIONS.indices &&
            (target.isPlaying || target.playWhenReady || target.playbackState != Player.STATE_IDLE)
        ) {
            _currentIndex.value = selectedIndex
        }
    }

    fun refreshPlaybackState() {
        handler.post {
            if (released) return@post
            controller?.let(::syncPlaybackState)
        }
    }

    fun resetListeningTimer() {
        RadioPlaybackTimerState.reset()
    }

    /** Restores the list selection from DataStore when the MediaSession is idle after a cold start. */
    fun restoreSelectedIndex(index: Int) {
        if (index !in RADIO_STATIONS.indices || released) return
        handler.post {
            if (released || _currentIndex.value in RADIO_STATIONS.indices) return@post
            val target = controller
            val sessionHasActiveSelection = target?.let {
                it.currentMediaItem != null &&
                    (it.isPlaying || it.playWhenReady || it.playbackState != Player.STATE_IDLE)
            } == true
            if (!sessionHasActiveSelection) _currentIndex.value = index
        }
    }

    private fun executePlay(index: Int) {
        if (released) return
        val target = controller ?: return
        val safeIndex = index.coerceIn(0, RADIO_STATIONS.lastIndex)
        _error.value = null
        cancelFadeOut(restore = false)
        _currentIndex.value = safeIndex
        target.seekToDefaultPosition(safeIndex)
        target.prepare()
        target.play()
    }

    fun play(index: Int) {
        if (released) return
        val safeIndex = index.coerceIn(0, RADIO_STATIONS.lastIndex)
        if (controller == null) {
            pendingPlayIndex = safeIndex
            return
        }
        executePlay(safeIndex)
    }

    fun pause() {
        pendingPlayIndex = null
        controller?.pause()
    }

    fun toggle() {
        controller?.let {
            if (it.isPlaying || it.playWhenReady) {
                it.pause()
            } else {
                _error.value = null
                if (it.playbackState == Player.STATE_IDLE) it.prepare()
                it.play()
            }
        }
    }

    fun stop() {
        pendingPlayIndex = null
        cancelFadeOut(restore = false)
        controller?.stop()
        _error.value = null
        _currentIndex.value = -1
        _isPlaying.value = false
        _buffering.value = false
        _bufferPercent.value = 0
    }

    fun next() {
        controller?.let {
            val current = it.currentMediaItemIndex.coerceAtLeast(0)
            play((current + 1) % RADIO_STATIONS.size)
        }
    }

    fun previous() {
        controller?.let {
            val current = it.currentMediaItemIndex.coerceAtLeast(0)
            play((current - 1 + RADIO_STATIONS.size) % RADIO_STATIONS.size)
        }
    }

    fun setVolume(value: Float) {
        controller?.volume = value.coerceIn(0f, 1f)
    }

    fun fadeOut(durationMs: Long, onEnd: (() -> Unit)? = null) {
        val target = controller ?: return
        fadeAnimator?.cancel()
        fadeRestoreVolume = target.volume.coerceIn(0f, 1f)
        fadeAnimator = ValueAnimator.ofFloat(fadeRestoreVolume, 0f).apply {
            duration = durationMs.coerceAtLeast(1L)
            interpolator = LinearInterpolator()
            addUpdateListener { target.volume = it.animatedValue as Float }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    onEnd?.invoke()
                }
            })
            start()
        }
    }

    fun cancelFadeOut(restore: Boolean = true) {
        fadeAnimator?.cancel()
        fadeAnimator = null
        if (restore) controller?.volume = fadeRestoreVolume.coerceIn(0f, 1f)
    }

    fun release() {
        if (released) return
        released = true
        pendingPlayIndex = null
        val pendingFuture = future
        future = null
        pendingFuture?.cancel(false)
        controller?.removeListener(listener)
        controller?.release()
        controller = null
        _connected.value = false
        bufferingGeneration++
        _buffering.value = false
        _bufferPercent.value = 0
        _weakNetwork.value = false
        handler.removeCallbacksAndMessages(null)
        fadeAnimator?.cancel()
        executor.shutdownNow()
    }
}
