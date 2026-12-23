package com.offex7.streamhub

import android.animation.ValueAnimator
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.view.animation.LinearInterpolator
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PlayerController(context: Context) {
    private companion object {
        const val BUFFER_TARGET_MS = 6_000L
        const val WEAK_NETWORK_BUFFER_TARGET_MS = 59_000L
        const val BUFFER_MAX_MS = 25_000
        const val WEAK_NETWORK_BUFFER_MAX_MS = 59_000
        const val BUFFER_TIMEOUT_MS = 25_000L
        const val BUFFER_STALL_TIMEOUT_MS = 25_000L
        const val WEAK_NETWORK_BUFFER_TIMEOUT_MS = 59_000L
        const val POST_PLAY_BUFFER_TIMEOUT_MS = 60_000L
        const val WEAK_NETWORK_NOTICE_MS = 2_000L
    }

    private val appContext = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val playerReleaseHandler = Handler(Looper.getMainLooper())
    private val connectivityManager =
        appContext.getSystemService(ConnectivityManager::class.java)
    private var weakNetworkBufferProfile = hasLowBandwidthNetwork()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _activeChannelId = MutableStateFlow<String?>(null)
    val activeChannelId: StateFlow<String?> = _activeChannelId.asStateFlow()

    fun setActiveChannelId(channelId: String?) {
        _activeChannelId.value = channelId?.trim()?.takeIf { it.isNotBlank() }
    }

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _waitingForNetwork = MutableStateFlow(false)
    val waitingForNetwork: StateFlow<Boolean> = _waitingForNetwork.asStateFlow()

    private val _weakNetwork = MutableStateFlow(weakNetworkBufferProfile)
    val weakNetwork: StateFlow<Boolean> = _weakNetwork.asStateFlow()

    private val _isUserPaused = MutableStateFlow(false)
    val isUserPaused: StateFlow<Boolean> = _isUserPaused.asStateFlow()

    private val _buffering = MutableStateFlow(false)
    val buffering: StateFlow<Boolean> = _buffering.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isCatchupPlayback = MutableStateFlow(false)
    val isCatchupPlayback: StateFlow<Boolean> = _isCatchupPlayback.asStateFlow()

    private val _bufferPercent = MutableStateFlow(0)
    val bufferPercent: StateFlow<Int> = _bufferPercent.asStateFlow()

    private val _weakNetworkEvent = MutableStateFlow(0L)
    val weakNetworkEvent: StateFlow<Long> = _weakNetworkEvent.asStateFlow()

    private val _weakNetworkNoticeCount = MutableStateFlow(0)
    val weakNetworkNoticeCount: StateFlow<Int> = _weakNetworkNoticeCount.asStateFlow()

    private val _adaptiveBufferLevel = MutableStateFlow(0)
    val adaptiveBufferLevel: StateFlow<Int> = _adaptiveBufferLevel.asStateFlow()

    private val initialPlayer = createPlayer(weakNetworkBufferProfile)
    private var currentPlayer: ExoPlayer = initialPlayer
    private val _playerInstance = MutableStateFlow(initialPlayer)
    val playerInstance: StateFlow<ExoPlayer> = _playerInstance.asStateFlow()

    val player: ExoPlayer
        get() = currentPlayer

    private var lastUrl: String? = null
    private var reconnectAttempts = 0
    private var playbackGeneration = 0L
    private var bufferingGeneration = 0L
    private var bufferingStartedAt = 0L
    private var lastBufferProgressAt = 0L
    private var lastBufferedPosition = 0L
    private var released = false
    private var fadeAnimator: ValueAnimator? = null
    private var fadeRestoreVolume = 1f
    private var internalRetryEnabled = true
    private var suppressBufferRecovery = false
    private var resumeAfterInterruption = false
    private var userPaused = false
    private var userStopped = false
    private var hasStartedPlayback = false
    private val _hasPlayedOnce = MutableStateFlow(false)
    val hasPlayedOnce: StateFlow<Boolean> = _hasPlayedOnce.asStateFlow()
    private var lastWeakSignalNoticeAt = 0L
    private var internalPlayWhenReadyChange = false

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onLost(network: Network) {
            if (!hasValidatedInternet()) {
                val active = currentPlayer.isPlaying || currentPlayer.playWhenReady
                if (active) {
                    resumeAfterInterruption = true
                    _isLoading.value = true
                }
                _waitingForNetwork.value = true
                LogExporter.log("TV network lost; resumeAfterInterruption=" + resumeAfterInterruption)
            }
        }

        override fun onAvailable(network: Network) {
            if (hasValidatedInternet()) {
                _waitingForNetwork.value = false
                _weakNetwork.value = hasLowBandwidthNetwork()
                if (resumeAfterInterruption && lastUrl != null && !userPaused && !userStopped) {
                    resumeAfterInterruption = false
                    runCatching {
                        if (currentPlayer.playbackState == Player.STATE_IDLE) {
                            currentPlayer.prepare()
                        }
                        setPlayWhenReadySystem(currentPlayer, true)
                    }.onFailure {
                        _error.value = "Поток недоступен"
                    }
                }
            }
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            if (network == connectivityManager.activeNetwork) {
                _weakNetwork.value = isWeakNetwork(networkCapabilities)
            }
        }
    }

    init {
        runCatching { connectivityManager.registerDefaultNetworkCallback(networkCallback) }
    }

    private fun createPlayer(weakNetwork: Boolean): ExoPlayer {
        val minBufferMs = if (weakNetwork) 15_000 else 6_000
        val maxBufferMs = if (weakNetwork) WEAK_NETWORK_BUFFER_MAX_MS else BUFFER_MAX_MS
        val bufferForPlaybackMs = if (weakNetwork) 2_500 else 2_000
        val bufferAfterRebufferMs = if (weakNetwork) WEAK_NETWORK_BUFFER_MAX_MS else 5_000
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(minBufferMs, maxBufferMs, bufferForPlaybackMs, bufferAfterRebufferMs)
            .setBackBuffer(0, false)
            .build()

        val trackSelector = DefaultTrackSelector(appContext).apply {
            parameters = buildUponParameters()
                .setAllowVideoMixedMimeTypeAdaptiveness(true)
                .build()
        }

        return ExoPlayer.Builder(appContext)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true
            )
            .build()
            .also { newPlayer ->
                newPlayer.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(value: Boolean) {
                        if (newPlayer === currentPlayer) {
                            _isPlaying.value = value
                            if (value) hasStartedPlayback = true
                        }
                    }

                    override fun onPlaybackStateChanged(state: Int) {
                        if (newPlayer !== currentPlayer) return
                        when (state) {
                            Player.STATE_BUFFERING -> {
                                _isLoading.value = true
                                beginBuffering(newPlayer)
                            }
                            Player.STATE_READY -> {
                                _isLoading.value = false
                                _waitingForNetwork.value = false
                                _hasPlayedOnce.value = true
                                completeBuffering(newPlayer)
                            }
                            Player.STATE_ENDED -> {
                                _isLoading.value = false
                                stopBuffering()
                                _isPlaying.value = false
                            }
                            Player.STATE_IDLE -> {
                                _isLoading.value = false
                                stopBuffering()
                            }
                        }
                    }

                    override fun onPlayWhenReadyChanged(isReady: Boolean, reason: Int) {
                        if (newPlayer !== currentPlayer) return
                        if (internalPlayWhenReadyChange) {
                            internalPlayWhenReadyChange = false
                            return
                        }
                        when (reason) {
                            Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST -> {
                                userPaused = !isReady
                                if (isReady) userStopped = false
                                resumeAfterInterruption = false
                            }
                            Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS,
                            Player.PLAY_WHEN_READY_CHANGE_REASON_SUPPRESSED_TOO_LONG -> {
                                if (!isReady && lastUrl != null && !userStopped) {
                                    resumeAfterInterruption = true
                                    userPaused = false
                                    LogExporter.log("TV playWhenReady lost due system interruption; auto-resume armed: reason=$reason")
                                }
                            }
                        }
                    }

                    override fun onPlaybackSuppressionReasonChanged(playbackSuppressionReason: Int) {
                        if (newPlayer !== currentPlayer) return
                        if (
                            playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_NONE &&
                            resumeAfterInterruption &&
                            !userPaused &&
                            !userStopped &&
                            lastUrl != null
                        ) {
                            LogExporter.log("TV playback suppression cleared; auto-resume")
                            runCatching { newPlayer.play() }
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        if (newPlayer !== currentPlayer) return
                        _isLoading.value = false
                        stopBuffering()
                        if (
                            internalRetryEnabled &&
                            reconnectAttempts < 1 &&
                            lastUrl != null &&
                            !released &&
                            !userStopped
                        ) {
                            reconnectAttempts++
                            val url = lastUrl
                            LogExporter.log("TV player error; retry #" + reconnectAttempts + ": " + error.errorCodeName)
                            if (url != null) {
                                handler.postDelayed({
                                    if (!released && url == lastUrl && !userStopped) {
                                        runCatching {
                                            currentPlayer.setMediaItem(MediaItem.fromUri(url))
                                            currentPlayer.prepare()
                                            currentPlayer.playWhenReady = !userPaused
                                        }.onFailure {
                                            _error.value = "Поток недоступен"
                                        }
                                    }
                                }, 500L)
                            }
                        } else {
                            resumeAfterInterruption = false
                            _error.value = "Поток недоступен"
                            _isPlaying.value = false
                            runCatching { currentPlayer.playWhenReady = false }
                        }
                    }
                })
            }
    }

    private fun setPlayWhenReadySystem(player: ExoPlayer, ready: Boolean) {
        internalPlayWhenReadyChange = true
        player.playWhenReady = ready
    }

    private fun beginBuffering(player: ExoPlayer) {
        bufferingGeneration++
        val generation = bufferingGeneration
        bufferingStartedAt = android.os.SystemClock.elapsedRealtime()
        lastBufferProgressAt = bufferingStartedAt
        lastBufferedPosition = player.bufferedPosition
        val wasActive = hasStartedPlayback && !userPaused && !userStopped
        if (wasActive && !userPaused && !userStopped) {
            resumeAfterInterruption = true
            LogExporter.log("TV buffering started; playback kept ready for automatic recovery")
        }
        _isLoading.value = true
        _buffering.value = true
        _bufferPercent.value = 0
        _adaptiveBufferLevel.value = 3
        handler.postDelayed({
            if (
                !released &&
                generation == bufferingGeneration &&
                player === currentPlayer &&
                player.playbackState == Player.STATE_BUFFERING &&
                android.os.SystemClock.elapsedRealtime() - bufferingStartedAt >= WEAK_NETWORK_NOTICE_MS &&
                wasActive &&
                !suppressBufferRecovery
            ) {
                val now = android.os.SystemClock.elapsedRealtime()
                if (lastWeakSignalNoticeAt == 0L || now - lastWeakSignalNoticeAt >= 120_000L) {
                    lastWeakSignalNoticeAt = now
                    _weakNetworkNoticeCount.value += 1
                    _weakNetworkEvent.value += 1L
                }
                _weakNetwork.value = true
                lowerVideoQuality()
            }
        }, WEAK_NETWORK_NOTICE_MS)
        handler.postDelayed({
            if (
                !released &&
                generation == bufferingGeneration &&
                player === currentPlayer &&
                player.playbackState == Player.STATE_BUFFERING &&
                android.os.SystemClock.elapsedRealtime() - bufferingStartedAt >=
                    (if (_hasPlayedOnce.value) POST_PLAY_BUFFER_TIMEOUT_MS
                    else if (weakNetworkBufferProfile) WEAK_NETWORK_BUFFER_TIMEOUT_MS else BUFFER_TIMEOUT_MS)
            ) {
                resumeAfterInterruption = false
                _error.value = if (_hasPlayedOnce.value) {
                    "После запуска трансляция не восстановилась за 60 секунд."
                } else {
                    "Буферизация не завершилась за ${if (weakNetworkBufferProfile) 59 else 25} секунд. Переключите канал."
                }
                stopBuffering()
                runCatching {
                    setPlayWhenReadySystem(player, false)
                    player.stop()
                    player.clearMediaItems()
                }
                LogExporter.log("TV buffering timeout after " + (if (weakNetworkBufferProfile) 59 else 25) + "s")
            }
        }, if (_hasPlayedOnce.value) POST_PLAY_BUFFER_TIMEOUT_MS
            else if (weakNetworkBufferProfile) WEAK_NETWORK_BUFFER_TIMEOUT_MS else BUFFER_TIMEOUT_MS)
        updateBufferProgress(player, generation)
    }

    private fun updateBufferProgress(player: ExoPlayer, generation: Long) {
        handler.post(object : Runnable {
            override fun run() {
                if (
                    released ||
                    generation != bufferingGeneration ||
                    player !== currentPlayer ||
                    !_buffering.value ||
                    player.playbackState != Player.STATE_BUFFERING
                ) return
                val now = android.os.SystemClock.elapsedRealtime()
                val bufferedPosition = player.bufferedPosition
                if (bufferedPosition > lastBufferedPosition) {
                    lastBufferedPosition = bufferedPosition
                    lastBufferProgressAt = now
                }
                val bufferedMs = (bufferedPosition - player.currentPosition).coerceAtLeast(0L)
                val targetBufferMs = if (weakNetworkBufferProfile) WEAK_NETWORK_BUFFER_TARGET_MS else BUFFER_TARGET_MS
                val percent = ((bufferedMs.toDouble() / targetBufferMs) * 100.0)
                    .toInt()
                    .coerceIn(0, 99)
                _bufferPercent.value = percent
                val stallTimeoutMs = if (_hasPlayedOnce.value) POST_PLAY_BUFFER_TIMEOUT_MS
                    else if (weakNetworkBufferProfile) WEAK_NETWORK_BUFFER_TIMEOUT_MS else BUFFER_STALL_TIMEOUT_MS
                if (now - lastBufferProgressAt >= stallTimeoutMs) {
                    resumeAfterInterruption = false
                    _error.value = if (_hasPlayedOnce.value) {
                        "После запуска буферизация не восстановилась за 60 секунд."
                    } else {
                        "Буферизация остановилась без прогресса. Переключаю канал."
                    }
                    stopBuffering()
                    runCatching {
                        setPlayWhenReadySystem(player, false)
                        player.stop()
                        player.clearMediaItems()
                    }
                    LogExporter.log("TV buffering stalled for " + stallTimeoutMs + "ms at " + percent + "%")
                    return
                }
                handler.postDelayed(this, 200L)
            }
        })
    }

    private fun completeBuffering(player: ExoPlayer) {
        val shouldResume =
            resumeAfterInterruption && !userPaused && !userStopped && lastUrl != null
        stopBuffering(completed = true)
        _error.value = null
        if (shouldResume) {
            resumeAfterInterruption = false
            runCatching { player.play() }
            LogExporter.log("TV buffering completed; playback resumed")
        }
    }

    private fun stopBuffering(completed: Boolean = false) {
        bufferingGeneration++
        bufferingStartedAt = 0L
        lastBufferProgressAt = 0L
        lastBufferedPosition = 0L
        _buffering.value = false
        _bufferPercent.value = if (completed) 100 else 0
        _adaptiveBufferLevel.value = 0
    }

    private fun lowerVideoQuality() {
        runCatching {
            currentPlayer.trackSelectionParameters =
                currentPlayer.trackSelectionParameters.buildUpon()
                    .setMaxVideoSize(854, 480)
                    .build()
        }
    }

    private fun hasValidatedInternet(): Boolean =
        connectivityManager.allNetworks.any { network ->
            connectivityManager.getNetworkCapabilities(network)?.run {
                hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            } == true
        }

    private fun hasLowBandwidthNetwork(): Boolean {
        val active = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(active) ?: return false
        return isWeakNetwork(capabilities)
    }

    private fun isWeakNetwork(capabilities: NetworkCapabilities): Boolean {
        if (!capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return false
        val downstreamKbps = capabilities.linkDownstreamBandwidthKbps
        val slowCellular = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) && downstreamKbps in 1..10_000
        val lowMeasuredSpeed = downstreamKbps in 1..1_200
        return slowCellular || lowMeasuredSpeed
    }

    /** Change LoadControl only between channels, not during active playback. */
    private fun refreshBufferProfileForNextPlayback() {
        if (released) return
        val weak = hasLowBandwidthNetwork()
        _weakNetwork.value = weak
        if (weak == weakNetworkBufferProfile) return
        val previousPlayer = currentPlayer
        val replacement = runCatching { createPlayer(weak) }
            .onFailure { LogExporter.log("TV player profile replacement failed; keeping current player: " + (it.message ?: "unknown error")) }
            .getOrNull()
            ?: return
        replacement.volume = previousPlayer.volume
        weakNetworkBufferProfile = weak
        runCatching { previousPlayer.pause() }
        currentPlayer = replacement
        _playerInstance.value = replacement
        playerReleaseHandler.postDelayed({ runCatching { previousPlayer.release() } }, 250L)
        LogExporter.log("TV LoadControl profile updated for next channel: weakNetwork=$weak")
    }

    fun resetWeakNetworkSession() {
        bufferingGeneration++
        bufferingStartedAt = 0L
        _weakNetwork.value = false
        _weakNetworkEvent.value = 0L
        _weakNetworkNoticeCount.value = 0
        _adaptiveBufferLevel.value = 0
        if (!_buffering.value) {
            _bufferPercent.value = 0
        }
    }

    fun bufferingDurationMs(): Long =
        if (!_buffering.value || bufferingStartedAt == 0L) 0L
        else (android.os.SystemClock.elapsedRealtime() - bufferingStartedAt).coerceAtLeast(0L)

    fun play(url: String) {
        if (released || url.isBlank()) return
        refreshBufferProfileForNextPlayback()
        _isUserPaused.value = false
        _isLoading.value = true
        _hasPlayedOnce.value = false
        playbackGeneration++
        internalRetryEnabled = true
        reconnectAttempts = 0
        lastUrl = url
        userPaused = false
        userStopped = false
        hasStartedPlayback = false
        resumeAfterInterruption = false
        cancelFadeOut(restore = false)
        _error.value = null
        _weakNetwork.value = weakNetworkBufferProfile
        _waitingForNetwork.value = false
        stopBuffering()
        runCatching {
            currentPlayer.setMediaItem(MediaItem.fromUri(url))
            currentPlayer.prepare()
            currentPlayer.playWhenReady = true
        }.onFailure {
            _isLoading.value = false
            _error.value = "Поток недоступен"
        }
    }

    suspend fun playWithFallback(
        urls: List<String>,
        attemptTimeoutMs: Long = 0L,
        suppressRecovery: Boolean = false,
        catchupUrl: String? = null
    ): Int {
        if (released) return -1
        refreshBufferProfileForNextPlayback()
        _isUserPaused.value = false
        val effectiveAttemptTimeoutMs = attemptTimeoutMs.takeIf { it > 0L }
            ?: if (weakNetworkBufferProfile) WEAK_NETWORK_BUFFER_TIMEOUT_MS else BUFFER_TIMEOUT_MS
        val candidates = urls.filter { it.isNotBlank() }.distinct()
        if (candidates.isEmpty()) {
            suppressBufferRecovery = false
            _error.value = "Поток недоступен"
            return -1
        }

        val generation = ++playbackGeneration
        _isLoading.value = true
        _isCatchupPlayback.value = false
        _hasPlayedOnce.value = false
        internalRetryEnabled = false
        suppressBufferRecovery = suppressRecovery
        userPaused = false
        userStopped = false
        hasStartedPlayback = false
        resumeAfterInterruption = false
        reconnectAttempts = 0
        cancelFadeOut(restore = false)

        try {
            for ((index, url) in candidates.withIndex()) {
                if (generation != playbackGeneration || released) return -1
                _isLoading.value = true
                lastUrl = url
                _error.value = null
                _waitingForNetwork.value = false
                stopBuffering()
                val started = runCatching {
                    currentPlayer.setMediaItem(MediaItem.fromUri(url))
                    currentPlayer.prepare()
                    currentPlayer.playWhenReady = true
                }.isSuccess
                if (!started) continue

                val timeoutMs = if (url == catchupUrl) {
                    minOf(effectiveAttemptTimeoutMs, 12_000L).coerceAtLeast(300L)
                } else {
                    effectiveAttemptTimeoutMs.coerceAtLeast(300L)
                }
                val attemptStartedAt = android.os.SystemClock.elapsedRealtime()
                var readyWithoutPlaybackAt = 0L
                while (
                    android.os.SystemClock.elapsedRealtime() - attemptStartedAt < timeoutMs &&
                    generation == playbackGeneration &&
                    !released
                ) {
                    if (currentPlayer.playbackState == Player.STATE_READY) {
                        if (currentPlayer.isPlaying) {
                            _error.value = null
                            internalRetryEnabled = true
                            _isCatchupPlayback.value = url == catchupUrl
                            if (_isCatchupPlayback.value) {
                                val archiveDuration = currentPlayer.duration
                                if (archiveDuration != androidx.media3.common.C.TIME_UNSET && archiveDuration > 1_000L) {
                                    currentPlayer.seekTo((archiveDuration - 3_000L).coerceAtLeast(0L))
                                }
                            }
                            LogExporter.log("TV channel became ready after " + (android.os.SystemClock.elapsedRealtime() - attemptStartedAt) + "ms")
                            return index
                        }
                        if (readyWithoutPlaybackAt == 0L) readyWithoutPlaybackAt = android.os.SystemClock.elapsedRealtime()
                        else if (android.os.SystemClock.elapsedRealtime() - readyWithoutPlaybackAt >= 2_000L) {
                            _error.value = "Буфер заполнен на 100%, но воспроизведение не началось."
                            break
                        }
                    } else {
                        readyWithoutPlaybackAt = 0L
                    }
                    if (_error.value != null) break
                    delay(100L)
                }
                if (generation != playbackGeneration || released) return -1
                if (android.os.SystemClock.elapsedRealtime() - attemptStartedAt >= timeoutMs) {
                    LogExporter.log("TV channel load timeout after " + timeoutMs + "ms; moving to next candidate")
                } else {
                    LogExporter.log("TV channel candidate failed before timeout: " + ( _error.value ?: "playback did not start"))
                }
                runCatching {
                    currentPlayer.playWhenReady = false
                    currentPlayer.stop()
                    currentPlayer.clearMediaItems()
                }
                _error.value = null
            }
        } finally {
            if (generation == playbackGeneration) {
                internalRetryEnabled = true
                suppressBufferRecovery = false
                if (currentPlayer.playbackState != Player.STATE_BUFFERING) _isLoading.value = false
            }
        }

        if (generation == playbackGeneration) {
            _isLoading.value = false
            _error.value = "Поток недоступен"
            runCatching { currentPlayer.playWhenReady = false }
        }
        return -1
    }

    fun toggle() {
        if (released) return
        if (currentPlayer.isPlaying || currentPlayer.playWhenReady) {
            _isLoading.value = false
            userPaused = true
            _isUserPaused.value = true
            resumeAfterInterruption = false
            currentPlayer.pause()
        } else {
            userPaused = false
            _isUserPaused.value = false
            userStopped = false
            resumeAfterInterruption = false
            _error.value = null
            if (currentPlayer.playbackState == Player.STATE_IDLE) currentPlayer.prepare()
            currentPlayer.play()
        }
    }

    fun stop() {
        if (released) return
        _isLoading.value = false
        _isCatchupPlayback.value = false
        playbackGeneration++
        _hasPlayedOnce.value = false
        lastUrl = null
        _activeChannelId.value = null
        suppressBufferRecovery = false
        reconnectAttempts = 0
        internalRetryEnabled = true
        userPaused = false
        _isUserPaused.value = false
        userStopped = true
        resumeAfterInterruption = false
        cancelFadeOut(restore = false)
        handler.removeCallbacksAndMessages(null)
        runCatching {
            currentPlayer.playWhenReady = false
            currentPlayer.stop()
            currentPlayer.clearMediaItems()
        }
        _error.value = null
        _weakNetwork.value = false
        _buffering.value = false
        _bufferPercent.value = 0
        _adaptiveBufferLevel.value = 0
        _waitingForNetwork.value = false
        _isPlaying.value = false
    }

    fun pause() {
        if (!released) {
            _isLoading.value = false
            userPaused = true
            _isUserPaused.value = true
            resumeAfterInterruption = false
            currentPlayer.pause()
        }
    }

    fun fadeOut(durationMs: Long = 10_000L) {
        if (released) return
        fadeAnimator?.cancel()
        fadeRestoreVolume = currentPlayer.volume.coerceIn(0f, 1f)
        fadeAnimator = ValueAnimator.ofFloat(fadeRestoreVolume, 0f).apply {
            duration = durationMs.coerceAtLeast(1L)
            interpolator = LinearInterpolator()
            addUpdateListener { currentPlayer.volume = it.animatedValue as Float }
            start()
        }
    }

    fun cancelFadeOut(restore: Boolean = true) {
        fadeAnimator?.cancel()
        fadeAnimator = null
        if (restore && !released) currentPlayer.volume = fadeRestoreVolume.coerceIn(0f, 1f)
    }

    fun release() {
        if (released) return
        released = true
        playbackGeneration++
        fadeAnimator?.cancel()
        handler.removeCallbacksAndMessages(null)
        runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
        runCatching {
            currentPlayer.stop()
            currentPlayer.clearMediaItems()
            currentPlayer.release()
        }
    }
}
