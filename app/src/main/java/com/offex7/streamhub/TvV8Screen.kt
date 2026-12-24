@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.offex7.streamhub

import android.Manifest
import android.content.Context

import android.content.res.Configuration
import android.view.KeyEvent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.Locale
import kotlin.math.abs
import java.util.concurrent.ConcurrentHashMap


private object TvLogoImageLoaderProvider {
    @Volatile private var instance: ImageLoader? = null

    fun get(context: Context): ImageLoader = instance ?: synchronized(this) {
        instance ?: ImageLoader.Builder(context.applicationContext)
            .dispatcher(Dispatchers.IO.limitedParallelism(4))
            .crossfade(false)
            .build()
            .also { instance = it }
    }
}

private val TvV9Red = Color(0xFFE53935)
private val TvV9Panel = Color(0xFF1A1A1A)
private val TvV9PanelAlt = Color(0xFF232323)
private val TvV9Gray = Color(0xFF808080)
private val TvV9Bg = Color(0xFF121212)

private enum class TvNavigationMode { FAVORITES_THEN_GENERAL, GENERAL }

private val TvV9SleepOptions = listOf(
    5L to "5 мин", 10L to "10 мин", 15L to "15 мин", 30L to "30 мин",
    60L to "1 ч", 120L to "2 ч", 240L to "4 ч", 480L to "8 ч",
    600L to "10 ч", 900L to "15 ч", 1440L to "24 ч", 2160L to "36 ч"
)

@Composable
fun TvV8Screen(
    player: PlayerController,
    store: SettingsStore,
    restore: StreamItem?,
    dismissRestore: () -> Unit,
    saveLast: (StreamItem) -> Unit,
    back: () -> Unit,
    settings: () -> Unit,
    sleepRemaining: Long,
    sleepUntil: Long,
    sleepMinutes: Long,
    onSleep: (Long) -> Unit,
    onCancelSleep: () -> Unit,
    notify: (String, Long) -> Unit,
    onViewingChanged: (Boolean) -> Unit,
    pipMode: Boolean,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    radioPlaying: Boolean,
    requestVoiceSearch: (onPartial: (String) -> Unit, onResult: (String) -> Unit) -> Unit,
    onStopVoiceSearch: () -> Unit = {}
) {
    val context = LocalContext.current
    val isTelevisionDevice = (context.resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION
    val showEpgInfoButton = isTelevisionDevice || LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val repo = androidx.compose.runtime.remember(context, store) { TvPlaylistRepositoryV8(context, store) }
    val sourceKey by store.activeSourceFlow().collectAsStateWithLifecycle(initialValue = builtinSourceKey(0))
    val isDefaultSource = sourceKey == builtinSourceKey(0)
    val epgRepository = remember(context.applicationContext) { TvEpgRepository(context.applicationContext) }
    val pingRepository = remember(context.applicationContext) { TvChannelPingRepository() }
    val pingResults = remember(sourceKey) { mutableStateMapOf<String, TvChannelPingResult>() }
    val pingInFlight = remember(sourceKey) { mutableStateMapOf<String, Boolean>() }
    val list = rememberLazyListState()
    // rememberLazyListState uses LazyListState.Saver, preserving scroll across recreation.
    val groupCarouselListState = rememberLazyListState()
    val network by rememberTvV9Network()
    var hiddenChannels by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptySet<String>()) }
    var hiddenGroups by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptySet<String>()) }
    var selectedGroupsBySource by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(emptyMap<String, String>()) }
    var groupVisibilityDialogVisible by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var groupDialogActivityToken by androidx.compose.runtime.remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    val error by player.error.collectAsStateWithLifecycle()
    val waiting by player.waitingForNetwork.collectAsStateWithLifecycle()
    val isPlaying by player.isPlaying.collectAsStateWithLifecycle()
    val buffering by player.buffering.collectAsStateWithLifecycle()
    val playerLoading by player.isLoading.collectAsStateWithLifecycle()
    val hasPlayedOnce by player.hasPlayedOnce.collectAsStateWithLifecycle()
    val playerInstance by player.playerInstance.collectAsStateWithLifecycle()
    val focusRequester = FocusRequester()
    val keyboardController = LocalSoftwareKeyboardController.current
    val logoCache = androidx.compose.runtime.remember(context) { TvLogoCache(context) }
    val logoImageLoader = androidx.compose.runtime.remember(context.applicationContext) {
        TvLogoImageLoaderProvider.get(context)
    }
    var savedZooms by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptyMap<String, Float>()) }
    var sourceReady by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var sourcePickerVisible by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var userSources by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptyList<UserPlaylist>()) }
    val sourceOptions = remember(userSources) {
        buildList {
            userSources.forEach { source -> add(Triple(source.key, source.name, source.url)) }
            TV_SOURCES.forEachIndexed { index, source -> add(Triple(builtinSourceKey(index), source.name, source.url)) }
        }
    }
    var sourceAccess by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var hadPlaybackInCurrentSession by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var signalTrackedChannelIndex by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(-1) }
    var signalLossNotified by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var signalLossStartedAt by androidx.compose.runtime.remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    val configuration = LocalConfiguration.current
    val showHideIcon =
        (configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_TELEVISION ||
            configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    var isSwitching by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var silentSwitching by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var playbackRequestToken by androidx.compose.runtime.remember { androidx.compose.runtime.mutableLongStateOf(0L) }
    var autoRecoveryTargets by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptySet<String>()) }

    var channels by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptyList<StreamItem>()) }
    var favorites by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptySet<String>()) }
    var favoriteTimes by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptyMap<String, Long>()) }
    var health by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptyMap<String, AvailabilityStatus>()) }
    var loading by androidx.compose.runtime.remember(sourceKey) { androidx.compose.runtime.mutableStateOf(true) }
    var loadError by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var refreshing by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var selectedIndex by androidx.compose.runtime.rememberSaveable { androidx.compose.runtime.mutableIntStateOf(-1) }
    var fullscreen by androidx.compose.runtime.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    var searchOpen by androidx.compose.runtime.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    var query by androidx.compose.runtime.rememberSaveable { androidx.compose.runtime.mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var voiceSearchActive by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var voiceSearchPopupExit by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var voiceTypingJob by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Job?>(null) }
    var epgDialogChannel by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<StreamItem?>(null) }
    var epgUrl by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var epgAvailableChannelIds by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptySet<String>()) }
    var epgAvailabilityKnown by remember { mutableStateOf(false) }
    var epgPermissionRetryToken by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var epgPermissionDenied by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val phoneStatePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        epgPermissionDenied = !granted
        epgPermissionRetryToken++
    }
    var searchStamp by androidx.compose.runtime.remember { androidx.compose.runtime.mutableLongStateOf(System.currentTimeMillis()) }
    var searchHistory by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptyList<String>()) }
    var notice by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var playbackJob by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Job?>(null) }
    var navigationSession by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptyList<Int>()) }
    var navigationMode by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(TvNavigationMode.GENERAL) }
    var zoomSaveJob by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Job?>(null) }

    suspend fun updateChannelPing(channel: StreamItem) {
        val now = System.currentTimeMillis()
        if (pingResults[channel.key]?.expiresAtMillis?.let { it > now } == true) return
        if (pingInFlight[channel.key] == true) return
        pingInFlight[channel.key] = true
        try {
            pingResults[channel.key] = pingRepository.ping(channel.url)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            CrashLogger.logHandled("TV channel ping failed for " + channel.name, error)
        } finally {
            pingInFlight.remove(channel.key)
        }
    }

    suspend fun reload() {
        // Existing content stays on screen while a playlist refresh is running.
        if (channels.isEmpty()) loading = true
        loadError = null
        runCatching { repo.cached(sourceKey) }.getOrNull()?.let { cached ->
            channels = cached.items
            epgUrl = cached.epgUrl
            loading = false
        }
        repo.load(sourceKey)
            .onSuccess {
                channels = it.items
                epgUrl = it.epgUrl
                loading = false
                loadError = null
                health = emptyMap()
                sourcePickerVisible = false
            }
            .onFailure { error ->
                loading = false
                if (channels.isEmpty()) {
                    loadError = "Источник по умолчанию недоступен. Выберите другой источник"
                    sourcePickerVisible = true
                } else {
                    // Keep the last successful cached list visible when the source is offline.
                    loadError = null
                    sourcePickerVisible = false
                    LogExporter.log("TV playlist refresh failed; showing cached channels: " + (error.message ?: "unknown error"))
                }
            }
    }

    LaunchedEffect(Unit) {
        try {
            store.ensureInitialTvSource()
            userSources = store.userPlaylists()
            sourceReady = true
        } catch (error: Throwable) {
            CrashLogger.logHandled("TV source/playlist state restoration failed", error)
            userSources = emptyList()
            sourceReady = true
            loading = false
            loadError = "Не удалось восстановить список источников. Выберите источник заново."
            sourcePickerVisible = true
        }
    }

    LaunchedEffect(sourceKey, sourceReady) {
        if (!sourceReady) return@LaunchedEffect
        try {
            hiddenGroups = emptySet()
            favorites = store.favorites(Section.TV, sourceKey)
            favoriteTimes = store.favoriteAddedAt(Section.TV, sourceKey)
            hiddenChannels = store.hiddenChannels(sourceKey)
            hiddenGroups = store.hiddenTvGroups(sourceKey)
            savedZooms = store.channelZooms()
            reload()
        } catch (error: Throwable) {
            CrashLogger.logHandled("TV selectedGroup/hiddenGroups/favorites restoration failed", error)
            runCatching { store.clearColdStartRestoreState() }
            hiddenGroups = emptySet()
            hiddenChannels = emptySet()
            favorites = emptySet()
            favoriteTimes = emptyMap()
            selectedGroupsBySource = emptyMap()
            savedZooms = emptyMap()
            loading = false
            loadError = "Не удалось восстановить состояние ТВ. Вернитесь и откройте Телевизор заново."
            notify(loadError ?: "Не удалось восстановить состояние ТВ", 5000L)
        }
    }

    LaunchedEffect(epgUrl, sourceKey, loading, channels.isNotEmpty()) {
        if (loading || channels.isEmpty()) return@LaunchedEffect
        epgAvailabilityKnown = false
        if (isDefaultSource) {
            epgAvailableChannelIds = epgRepository.cachedChannelIdsWithCurrentProgrammes(epgUrl)
            val loadedIds = epgRepository.preloadDefault(epgUrl)
            epgAvailableChannelIds = loadedIds
            epgAvailabilityKnown = true
        } else {
            val cachedIds = epgRepository.cachedChannelIdsWithCurrentProgrammes(epgUrl)
            epgAvailableChannelIds = cachedIds
            if (cachedIds.isNotEmpty()) epgAvailabilityKnown = true
            epgRepository.preload(epgUrl)
            epgAvailableChannelIds = epgRepository.channelIdsWithCurrentProgrammes(epgUrl)
            epgAvailabilityKnown = true
        }
    }

    // Measure the first ten playlist entries and all favorites on the initial screen load.
    LaunchedEffect(sourceKey, channels, favorites) {
        if (channels.isEmpty()) return@LaunchedEffect
        val initialTargets = (channels.take(10) + channels.filter { favorites.contains(it.key) })
            .distinctBy { it.key }
        coroutineScope {
            initialTargets.map { channel -> async { updateChannelPing(channel) } }.awaitAll()
        }
    }

    // Other channels are measured only when they enter the visible LazyColumn viewport.
    LaunchedEffect(sourceKey, channels) {
        snapshotFlow {
            list.layoutInfo.visibleItemsInfo.mapNotNull { visible ->
                val key = visible.key as? String ?: return@mapNotNull null
                channels.firstOrNull { it.key == key }
            }.distinctBy { it.key }
        }.collect { visibleChannels ->
            visibleChannels.forEach { channel -> launch { updateChannelPing(channel) } }
        }
    }

    LaunchedEffect(sourcePickerVisible, sourceOptions) {
        if (!sourcePickerVisible) return@LaunchedEffect
        sourceAccess = emptyMap()
        val checked = coroutineScope {
            sourceOptions.map { (key, _, url) ->
                async(Dispatchers.IO) {
                    val accessible = runCatching {
                        val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                        try {
                            connection.connectTimeout = 2500
                            connection.readTimeout = 2500
                            connection.requestMethod = "GET"
                            connection.setRequestProperty("Range", "bytes=0-0")
                            connection.instanceFollowRedirects = true
                            val code = connection.responseCode
                            code in 200..399 || code == 416
                        } finally { connection.disconnect() }
                    }.getOrDefault(false)
                    key to accessible
                }
            }.awaitAll()
        }
        if (sourcePickerVisible) sourceAccess = checked.toMap()
    }

    LaunchedEffect(selectedIndex) {
        if (signalTrackedChannelIndex != selectedIndex) {
            signalTrackedChannelIndex = selectedIndex
            hadPlaybackInCurrentSession = false
            signalLossNotified = false
            signalLossStartedAt = 0L
        }
    }

    LaunchedEffect(fullscreen, isSwitching, isPlaying, waiting, network, error, buffering) {
        if (!fullscreen) {
            hadPlaybackInCurrentSession = false
            signalLossNotified = false
            signalLossStartedAt = 0L
            return@LaunchedEffect
        }
        if (isPlaying) {
            hadPlaybackInCurrentSession = true
            signalLossNotified = false
            signalLossStartedAt = 0L
        } else if (hadPlaybackInCurrentSession && !isSwitching && !signalLossNotified && (waiting || !network || error != null || buffering)) {
            notify("Сигнал утерян, перепроверьте подключение к сети", 3000L)
            signalLossNotified = true
            if (signalLossStartedAt == 0L) signalLossStartedAt = android.os.SystemClock.elapsedRealtime()
        }
    }

    LaunchedEffect(Unit) {
        val saved = runCatching { store.scrollPosition(Section.TV) }
            .onFailure { CrashLogger.logHandled("TV scroll position restoration failed", it) }
            .getOrDefault(0 to 0)
        runCatching { list.scrollToItem(saved.first.coerceAtLeast(0), saved.second) }
        androidx.compose.runtime.snapshotFlow {
            list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset
        }.collect { current ->
            runCatching { store.saveScrollPosition(Section.TV, current.first, current.second) }
                .onFailure { CrashLogger.logHandled("TV scroll position persistence failed", it) }
        }
    }

    LaunchedEffect(searchOpen) {
        if (searchOpen) {
            searchHistory = store.searchHistory(Section.TV)
            delay(80L)
            runCatching { focusRequester.requestFocus() }
            delay(40L)
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    LaunchedEffect(searchOpen, query, searchStamp) {
        if (!searchOpen) return@LaunchedEffect
        val stamp = searchStamp
        delay(60_000L)
        if (stamp == searchStamp) {
            searchOpen = false
            query = ""
            keyboardController?.hide()
        }
    }

    LaunchedEffect(fullscreen) {
        onViewingChanged(fullscreen)
    }

    LaunchedEffect(fullscreen) {
        val activity = context as? androidx.activity.ComponentActivity
        if (fullscreen) {
            activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val activity = context as? androidx.activity.ComponentActivity
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    DisposableEffect(Unit) {
        onDispose { onViewingChanged(false) }
    }

    LaunchedEffect(channels) {
        if (channels.isNotEmpty()) {
            health = scanTvV9(channels.take(18), repo)
        }
    }

    LaunchedEffect(channels) {
        if (channels.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(30 * 60 * 1000L)
            val offlineItems = channels.filter { health[it.url] == AvailabilityStatus.OFFLINE }
            if (offlineItems.isNotEmpty()) {
                health = health + scanTvV9(offlineItems, repo)
            }
        }
    }

    LaunchedEffect(list.firstVisibleItemIndex, channels, health) {
        if (channels.isEmpty()) return@LaunchedEffect
        val first = list.firstVisibleItemIndex.coerceIn(0, channels.lastIndex)
        val end = minOf(channels.size, first + 20)
        val pending = channels.subList(first, end).filter { health[it.url] == null }
        if (pending.isNotEmpty()) health = health + scanTvV9(pending, repo)
    }

    fun normalizedChannelTitle(name: String): String = name.lowercase(Locale.ROOT)
        .replace(Regex("\\b(hd|uhd|fhd|4k|sd)\\b"), " ")
        .replace(Regex("[+_\\-()]\\s*\\d+$"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    fun similarChannelNames(a: String, b: String): Boolean {
        val na = normalizedChannelTitle(a)
        val nb = normalizedChannelTitle(b)
        if (na.isBlank() || nb.isBlank()) return false
        return na == nb || na.startsWith(nb + " ") || nb.startsWith(na + " ")
    }

    fun isNavigable(index: Int): Boolean {
        if (index !in channels.indices) return false
        val item = channels[index]
        return !hiddenChannels.contains(item.key) &&
            health[item.url] != AvailabilityStatus.OFFLINE
    }

    fun buildNavigationSession(start: Int, fromFavorites: Boolean): List<Int> {
        val general = channels.indices.filter(::isNavigable)
        if (!fromFavorites) return general
        val favoritesOnly = general
            .filter { favorites.contains(channels[it].key) }
            .sortedWith(
                compareByDescending<Int> { favoriteTimes[channels[it].key] ?: 0L }
                    .thenBy { channels[it].name.lowercase(Locale.ROOT) }
            )
        if (favoritesOnly.isEmpty()) return general
        val pivot = favoritesOnly.indexOf(start).let { if (it >= 0) it else 0 }
        val rotatedFavorites = favoritesOnly.drop(pivot) + favoritesOnly.take(pivot)
        val remainder = general.filterNot { favoritesOnly.contains(it) }
        return rotatedFavorites + remainder
    }

    fun adjacentIndex(start: Int, delta: Int): Int {
        val order = navigationSession
        if (order.isEmpty() || start !in channels.indices) return -1
        val pos = order.indexOf(start)
        if (pos < 0) {
            // A channel marked offline may be absent from the navigation session.
            // Walk raw playlist indices until the next currently navigable candidate is found.
            var candidate = start
            repeat(channels.size) {
                candidate = (candidate + delta + channels.size) % channels.size
                if (candidate in order) return candidate
            }
            return -1
        }
        if (order.size <= 1) return -1
        return order[(pos + delta + order.size) % order.size]
    }

    fun startPlayback(start: Int, fromFavorites: Boolean? = null, fastSwitch: Boolean = false, direction: Int = 1, automaticRecovery: Boolean = false) {
        if (start !in channels.indices || hiddenChannels.contains(channels[start].key)) return
        if (fromFavorites != null || navigationSession.isEmpty() || start !in navigationSession) {
            navigationMode =
                if (fromFavorites == true) {
                    TvNavigationMode.FAVORITES_THEN_GENERAL
                } else {
                    TvNavigationMode.GENERAL
                }
            navigationSession = buildNavigationSession(
                start,
                navigationMode == TvNavigationMode.FAVORITES_THEN_GENERAL
            )
            if (!fastSwitch && !automaticRecovery && start !in navigationSession) {
                navigationSession = listOf(start) + navigationSession
            }
        }
        if (!automaticRecovery) autoRecoveryTargets = emptySet()
        playbackJob?.cancel()
        val requestToken = playbackRequestToken + 1L
        playbackRequestToken = requestToken
        selectedIndex = start
        fullscreen = true
        notice = null
        isSwitching = true
        silentSwitching = fastSwitch
        playbackJob = scope.launch {
            var cursor = start
            var attempts = 0
            val step = if (fastSwitch) if (direction < 0) -1 else 1 else 1
            try {
                while (attempts < channels.size.coerceAtLeast(1)) {
                    attempts++
                    val forcedInitialSelection = cursor == start && !fastSwitch && !automaticRecovery &&
                        cursor in channels.indices && !hiddenChannels.contains(channels[cursor].key)
                    if (!isNavigable(cursor) && !forcedInitialSelection) {
                        cursor = adjacentIndex(cursor, step)
                        if (cursor < 0) break
                        continue
                    }

                    val candidate = channels[cursor]
                    selectedIndex = cursor
                    player.setActiveChannelId(candidate.name)
                    val liveUrl = candidate.url.trim()
                    val hasCatchupMetadata = !candidate.catchupSource.isNullOrBlank() ||
                        !candidate.catchupMode.isNullOrBlank() ||
                        (candidate.catchupDays ?: 0) > 0
                    val archiveUrl = if (hasCatchupMetadata) {
                        runCatching { CatchupUrlBuilder.build(candidate) }
                            .onFailure { error ->
                                LogExporter.log(
                                    "Ignoring invalid catch-up URL for " + candidate.name + ": " +
                                        (error.message ?: error.javaClass.simpleName)
                                )
                            }
                            .getOrNull()
                    } else {
                        null
                    }
                    val playbackUrls = buildList {
                        archiveUrl?.takeIf { it.isNotBlank() }?.let { add(it) }
                        if (liveUrl.startsWith("http://", true) || liveUrl.startsWith("https://", true)) {
                            add(liveUrl)
                        }
                    }
                    val result = player.playWithFallback(
                        playbackUrls,
                        suppressRecovery = fastSwitch,
                        catchupUrl = archiveUrl
                    )
                    if (result >= 0) {
                        selectedIndex = cursor
                        health = health + (candidate.url to AvailabilityStatus.ONLINE)
                        saveLast(candidate)
                        val neighbors = (1..3)
                            .mapNotNull { offset -> channels.getOrNull(adjacentIndex(cursor, step * offset)) }
                            .filterNot { it.url == candidate.url }
                            .distinctBy { it.url }
                        if (neighbors.isNotEmpty()) {
                            scope.launch {
                                val pending = neighbors.filter { health[it.url] == null }
                                if (pending.isNotEmpty()) {
                                    health = health + scanTvV9(pending, repo)
                                }
                            }
                        }
                        return@launch
                    }

                    health = health + (candidate.url to AvailabilityStatus.OFFLINE)
                    val nextCursor = adjacentIndex(cursor, step)
                    if (!fastSwitch) {
                        val nextChannel = channels.getOrNull(nextCursor)
                        if (nextChannel != null) {
                            notify("Канал ${candidate.name} недоступен, переключаю на ${nextChannel.name}", 3000L)
                        } else {
                            notify("Канал ${candidate.name} недоступен", 3000L)
                        }
                    }
                    cursor = nextCursor
                    if (cursor < 0) break
                }

                if (requestToken == playbackRequestToken) {
                    isSwitching = false
                    silentSwitching = false
                    fullscreen = false
                    player.setActiveChannelId(null)
                    if (!fastSwitch) notify("Не удалось найти рабочий канал", 2500L)
                }
            } finally {
                if (requestToken == playbackRequestToken) {
                    isSwitching = false
                    silentSwitching = false
                }
            }
        }
    }

    LaunchedEffect(error, fullscreen, isSwitching, selectedIndex) {
        if (error == null || !fullscreen || isSwitching || selectedIndex !in channels.indices) return@LaunchedEffect
        val failed = channels[selectedIndex]
        if (failed.url in autoRecoveryTargets) {
            fullscreen = false
            player.stop()
            notify("Не удалось найти рабочий канал", 3000L)
            return@LaunchedEffect
        }
        autoRecoveryTargets = autoRecoveryTargets + failed.url
        health = health + (failed.url to AvailabilityStatus.OFFLINE)
        val next = adjacentIndex(selectedIndex, 1)
        if (next >= 0 && next !in channels.indices.filter { channels[it].url in autoRecoveryTargets }) {
            notify("Канал ${failed.name} недоступен, переключаю на ${channels[next].name}", 3000L)
            startPlayback(next, automaticRecovery = true)
        } else {
            fullscreen = false
            player.stop()
            notify("Канал ${failed.name} недоступен. Рабочие каналы не найдены.", 3000L)
        }
    }

    LaunchedEffect(buffering, hasPlayedOnce, selectedIndex, playbackRequestToken) {
        if (!buffering || !hasPlayedOnce || selectedIndex !in channels.indices || isSwitching) {
            return@LaunchedEffect
        }
        val stalledChannel = channels[selectedIndex]
        delay(5_000L)
        if (
            !buffering ||
            !hasPlayedOnce ||
            isSwitching ||
            selectedIndex !in channels.indices ||
            channels[selectedIndex].key != stalledChannel.key ||
            player.bufferingDurationMs() < 5_000L
        ) return@LaunchedEffect

        // Fresh TCP measurement for the active channel; list ping results remain cached independently.
        val ping = runCatching {
            withTimeoutOrNull(2_500L) { pingRepository.ping(stalledChannel.url, forceRefresh = true) }
        }.getOrNull()?.latencyMillis

        if (
            ping != null && ping > 250L &&
            buffering && hasPlayedOnce && !isSwitching &&
            selectedIndex in channels.indices &&
            channels[selectedIndex].key == stalledChannel.key
        ) {
            val next = adjacentIndex(selectedIndex, 1)
            if (next >= 0 && next !in channels.indices.filter { channels[it].url in autoRecoveryTargets }) {
                autoRecoveryTargets = autoRecoveryTargets + stalledChannel.url
                health = health + (stalledChannel.url to AvailabilityStatus.OFFLINE)
                LogExporter.log("TV post-start stall: TCP ping=${ping}ms; switching channel")
                notify("Пинг канала ${ping} мс. Переключаю на ${channels[next].name}", 3000L)
                startPlayback(next, automaticRecovery = true)
            }
        } else if (ping != null) {
            LogExporter.log("TV post-start stall: TCP ping=${ping}ms; keeping current channel until 60s timeout")
        }
    }

    LaunchedEffect(signalLossStartedAt, isPlaying, waiting, network, error, buffering, isSwitching, selectedIndex, hasPlayedOnce) {
        val lostAt = signalLossStartedAt
        if (lostAt <= 0L || isPlaying || isSwitching || !hadPlaybackInCurrentSession) return@LaunchedEffect
        val recoveryTimeoutMs = if (hasPlayedOnce) 60_000L else 25_000L
        val remaining = (recoveryTimeoutMs - (android.os.SystemClock.elapsedRealtime() - lostAt)).coerceAtLeast(0L)
        if (remaining > 0L) delay(remaining)
        if (signalLossStartedAt == lostAt && !isPlaying && !isSwitching &&
            (waiting || !network || error != null || buffering) && selectedIndex in channels.indices
        ) {
            val next = adjacentIndex(selectedIndex, 1)
            signalLossStartedAt = 0L
            signalLossNotified = false
            if (next >= 0) {
                val failedChannel = channels[selectedIndex]
                val nextChannel = channels[next]
                notify("Канал ${failedChannel.name} недоступен, переключаю на ${nextChannel.name}", 3000L)
                startPlayback(next, automaticRecovery = true)
            } else {
                playbackJob?.cancel()
                playbackRequestToken += 1L
                isSwitching = false
                silentSwitching = false
                player.stop()
                notice = null
                fullscreen = false
                notify("Сигнал утерян. Рабочие каналы не найдены.", 3000L)
            }
        }
    }

    fun closePlayer() {
        playbackJob?.cancel()
        playbackRequestToken += 1L
        isSwitching = false
        silentSwitching = false
        player.stop()
        notice = null
        fullscreen = false
    }

    BackHandler(enabled = fullscreen) { closePlayer() }
    BackHandler(enabled = sourcePickerVisible) { sourcePickerVisible = false }

    if (fullscreen && selectedIndex in channels.indices) {
        val favoriteChannels = channels.mapIndexedNotNull { index, channel ->
            if (favorites.contains(channel.key) && !hiddenChannels.contains(channel.key)) {
                Triple(index, channel, health[channel.url] ?: AvailabilityStatus.UNKNOWN)
            } else null
        }.sortedWith(
            compareByDescending<Triple<Int, StreamItem, AvailabilityStatus>> { favoriteTimes[it.second.key] ?: 0L }
                .thenBy { it.second.name.lowercase(Locale.ROOT) }
        )
        TvV9Player(
            player = player,
            playerInstance = playerInstance,
            channel = channels[selectedIndex],
            favoriteChannels = favoriteChannels,
            error = if (notice == null && !isSwitching) error else null,
            waiting = isSwitching || waiting || !network,
            loading = playerLoading,
            isPlaying = if (isSwitching) true else isPlaying,
            noticeMessage = notice,
            sleepRemaining = sleepRemaining,
            sleepUntil = sleepUntil,
            sleepMinutes = sleepMinutes,
            onBack = ::closePlayer,
            onPrev = {
                val i = adjacentIndex(selectedIndex, -1)
                if (i >= 0) startPlayback(i, fastSwitch = fullscreen && (player.isPlaying.value || player.player.playWhenReady), direction = -1)
            },
            onNext = {
                val i = adjacentIndex(selectedIndex, 1)
                if (i >= 0) startPlayback(i, fastSwitch = fullscreen && (player.isPlaying.value || player.player.playWhenReady), direction = 1)
            },
            onPause = { player.toggle() },
            onFavoriteSelected = { index ->
                if (index in channels.indices) startPlayback(index, true)
            },
            onAddCurrentToFavorites = {
                val currentChannel = channels.getOrNull(selectedIndex)
                if (currentChannel != null && !favorites.contains(currentChannel.key)) {
                    scope.launch {
                        store.setFavorite(Section.TV, currentChannel.key, true, sourceKey)
                        favorites = store.favorites(Section.TV, sourceKey)
                        favoriteTimes = store.favoriteAddedAt(Section.TV, sourceKey)
                        notify("Текущий канал добавлен в избранное", 3000L)
                    }
                }
            },
            onEnterPip = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    (context as? androidx.activity.ComponentActivity)?.enterPictureInPictureMode(
                        android.app.PictureInPictureParams.Builder()
                            .setAspectRatio(android.util.Rational(16, 9))
                            .build()
                    )
                }
            },
            onSleep = onSleep,
            onCancelSleep = onCancelSleep,
            initialZoom = savedZooms[channels[selectedIndex].key],
            onZoomChanged = { value ->
                val key = channels[selectedIndex].key
                savedZooms = savedZooms + (key to value)
                zoomSaveJob?.cancel()
                zoomSaveJob = scope.launch {
                    delay(250L)
                    store.setChannelZoom(key, value)
                }
            },
            onZoomReset = {
                val key = channels[selectedIndex].key
                scope.launch {
                    store.removeChannelZoom(key)
                    savedZooms = savedZooms - key
                }
            },
            pipMode = pipMode,
            onWeakNetworkNotice = { message -> notify(message, 5000L) },
            switching = isSwitching,
            silentSwitching = silentSwitching,
            hapticsEnabled = hapticsEnabled,
            soundEnabled = soundEnabled,
            radioPlaying = radioPlaying
        )
        return
    }

    BackHandler(enabled = searchOpen) {
        searchOpen = false
        query = ""
        isSearching = false
        searchStamp = System.currentTimeMillis()
        keyboardController?.hide()
    }

    val allGroupNames = remember(channels) {
        channels.mapNotNull { it.groupTitle?.trim()?.takeIf { group -> group.isNotBlank() && group != "Все" } }.distinct()
    }
    val visibleGroupNames = remember(allGroupNames, hiddenGroups) {
        allGroupNames.filterNot { it in hiddenGroups }
    }
    val isAllHidden = !isDefaultSource && "Все" in hiddenGroups
    val requestedGroup = selectedGroupsBySource[sourceKey]
    val activeGroup: String? = when {
        isDefaultSource -> "Все"
        requestedGroup == "Все" && !isAllHidden -> "Все"
        !requestedGroup.isNullOrBlank() && requestedGroup in visibleGroupNames -> requestedGroup
        !isAllHidden -> "Все"
        else -> null
    }

    val ordered = remember(channels, hiddenChannels, hiddenGroups, favorites, favoriteTimes, activeGroup, isDefaultSource) {
        if (activeGroup == null) emptyList()
        else channels
            .filter { channel ->
                val group = channel.groupTitle?.trim()?.takeIf { it.isNotBlank() }
                !hiddenChannels.contains(channel.key) &&
                    (isDefaultSource || group == null || group !in hiddenGroups) &&
                    (isDefaultSource || activeGroup == "Все" || group == activeGroup)
            }
            .sortedWith(
                compareByDescending<StreamItem> { favorites.contains(it.key) }
                    .thenByDescending { favoriteTimes[it.key] ?: 0L }
                    .thenBy { it.name.lowercase(Locale.ROOT) }
            )
    }
    var filtered by remember(ordered) { mutableStateOf(ordered) }
    var primaryResults by remember(ordered) { mutableStateOf(ordered) }
    var secondaryResults by remember(ordered) { mutableStateOf(emptyList<StreamItem>()) }
    var searchSubmissionToken by remember { mutableIntStateOf(0) }
    var consumedSearchSubmissionToken by remember { mutableIntStateOf(0) }
    LaunchedEffect(ordered, query, searchSubmissionToken) {
        val searchQuery = query
        if (searchQuery.isBlank()) {
            filtered = ordered
            primaryResults = ordered
            secondaryResults = emptyList()
            isSearching = false
        } else {
            isSearching = true
            val submitted = searchSubmissionToken != consumedSearchSubmissionToken
            if (submitted) consumedSearchSubmissionToken = searchSubmissionToken else delay(300L)
            val (result, primary, secondary) = withContext(Dispatchers.Default) {
                val matches = tvSearchFilter(ordered, searchQuery)
                val searchQueryIsRussian = searchQuery.any { it in '\u0400'..'\u04FF' }
                val primaryMatches = matches.filter { item ->
                    val hasRussian = tvHasCyrillic(item.name)
                    val hasEnglish = tvHasLatin(item.name)
                    if (searchQueryIsRussian) hasRussian || !hasEnglish else hasEnglish || !hasRussian
                }
                val primaryKeys = primaryMatches.mapTo(HashSet()) { it.key }
                val secondaryMatches = matches.filterNot { it.key in primaryKeys }
                Triple(matches, primaryMatches, secondaryMatches)
            }
            if (searchQuery == query) {
                filtered = result
                primaryResults = primary
                secondaryResults = secondary
                isSearching = false
            }
        }
    }
    val queryIsRussian = query.any { it in '\u0400'..'\u04FF' }
    val isListScrolling by remember(list) { derivedStateOf { list.isScrollInProgress } }

    fun finishVoiceSearchPopup() {
        voiceSearchActive = false
        voiceSearchPopupExit = true
        scope.launch {
            delay(350L)
            voiceSearchPopupExit = false
        }
    }

    fun updateVoiceQuery(recognized: String, isFinalResult: Boolean) {
        val target = recognized.trim()
        if (target.isBlank()) {
            if (isFinalResult) finishVoiceSearchPopup()
            return
        }
        // Keep the microphone popup visible until the final transcript is shown and faded.
        voiceSearchActive = true
        voiceTypingJob?.cancel()
        voiceTypingJob = scope.launch {
            val current = query
            val commonLimit = minOf(current.length, target.length)
            var commonPrefix = 0
            while (commonPrefix < commonLimit && current[commonPrefix] == target[commonPrefix]) {
                commonPrefix++
            }
            if (commonPrefix < current.length) {
                query = current.substring(0, commonPrefix)
                searchStamp = System.currentTimeMillis()
            }
            for (character in target.drop(commonPrefix)) {
                query += character
                searchStamp = System.currentTimeMillis()
                delay(24L)
            }
            if (isFinalResult && query.isNotBlank()) {
                store.rememberSearch(Section.TV, query)
                searchHistory = store.searchHistory(Section.TV)
            }
        }
    }

    LaunchedEffect(voiceSearchActive, query) {
        if (voiceSearchActive) {
            delay(15_000L)
            if (voiceSearchActive) {
                voiceTypingJob?.cancel()
                finishVoiceSearchPopup()
                onStopVoiceSearch()
            }
        }
    }

    val renderChannel: @Composable (StreamItem) -> Unit = { channel ->
        val favorite = favorites.contains(channel.key)
        val offline = health[channel.url] == AvailabilityStatus.OFFLINE
        TvV9ChannelRow(
            item = channel,
            active = selectedIndex in channels.indices && channels[selectedIndex].key == channel.key,
            favorite = favorite,
            logoCache = logoCache,
            logoImageLoader = logoImageLoader,
            offline = offline,
            showHideIcon = showHideIcon,
            showGroupTitle = !isDefaultSource,
            hapticsEnabled = hapticsEnabled,
            soundEnabled = soundEnabled,
            allowSound = !player.isPlaying.value && !radioPlaying,
            isListScrolling = isListScrolling,
            showEpgInfoButton = showEpgInfoButton,
            hasEpgProgrammes = epgAvailabilityKnown &&
                channel.tvgId.orEmpty().let { id ->
                    id.isNotBlank() && id in epgAvailableChannelIds
                },
            pingResult = pingResults[channel.key],
            onProgram = { epgDialogChannel = channel },
            onPlay = {
                channels.indexOfFirst { it.key == channel.key }
                    .takeIf { it >= 0 }
                    ?.let { index -> startPlayback(index, favorite) }
            },
            onFavorite = {
                scope.launch {
                    val newFavorite = !favorite
                    store.setFavorite(Section.TV, channel.key, newFavorite, sourceKey)
                    favorites = store.favorites(Section.TV, sourceKey)
                    favoriteTimes = store.favoriteAddedAt(Section.TV, sourceKey)
                    notify(if (newFavorite) "Канал добавлен в избранное" else "Канал удалён из избранного", 3000L)
                }
            },
            onHide = {
                scope.launch {
                    store.addHiddenChannel(channel.key, sourceKey)
                    hiddenChannels = store.hiddenChannels(sourceKey)
                    notify("Канал скрыт", 3000L)
                }
            }
        )
    }

    Column(Modifier.fillMaxSize().background(TvV9Bg)) {
        TvV9Header(
            searchOpen = searchOpen,
            query = query,
            focusRequester = focusRequester,
            isSearching = isSearching,
            onBack = back,
            onSearchOpen = {
                searchOpen = true
                searchStamp = System.currentTimeMillis()
            },
            onQuery = {
                query = it
                isSearching = it.isNotBlank()
                searchStamp = System.currentTimeMillis()
            },
            onSearchSubmit = {
                if (query.isNotBlank()) {
                    isSearching = true
                    searchSubmissionToken++
                }
            },
            onSearchClose = {
                if (query.isNotBlank()) scope.launch { store.rememberSearch(Section.TV, query) }
                searchOpen = false
                query = ""
                isSearching = false
                searchStamp = System.currentTimeMillis()
                keyboardController?.hide()
            },
            onVoiceSearch = {
                voiceTypingJob?.cancel()
                query = ""
                isSearching = false
                searchOpen = true
                searchStamp = System.currentTimeMillis()
                voiceSearchActive = true
                requestVoiceSearch(
                    { recognized -> updateVoiceQuery(recognized, isFinalResult = false) },
                    { recognized -> updateVoiceQuery(recognized, isFinalResult = true) }
                )
            },
            onRefresh = {
                scope.launch {
                    refreshing = true
                    reload()
                    refreshing = false
                }
            },
            onSettings = settings
        )

        if (!isDefaultSource) {
            TvV9GroupCarousel(
                groups = visibleGroupNames,
                selectedGroup = activeGroup,
                showAll = !isAllHidden,
                listState = groupCarouselListState,
                onSelectGroup = { group ->
                    selectedGroupsBySource = selectedGroupsBySource + (sourceKey to group)
                    scope.launch { runCatching { list.animateScrollToItem(0) } }
                },
                onManageGroups = {
                    groupVisibilityDialogVisible = true
                    groupDialogActivityToken++
                }
            )
        }

        if (searchOpen && query.isBlank()) {
            SearchHistoryPanel(
                history = searchHistory,
                onPick = {
                    query = it
                    isSearching = it.isNotBlank()
                    searchStamp = System.currentTimeMillis()
                },
                onClear = {
                    scope.launch {
                        store.clearSearchHistory(Section.TV)
                        searchHistory = emptyList()
                    }
                }
            )
        }

        restore?.let { item ->
            TvV9RestoreBanner(
                item = item,
                onContinue = {
                    val i = channels.indexOfFirst {
                        it.url == item.url || it.name.equals(item.name, true)
                    }
                    if (i >= 0) startPlayback(i, false) else notify("Сохранённый канал больше не найден", 5000L)
                },
                onClose = dismissRestore
            )
        }

        Box(Modifier.fillMaxSize().weight(1f)) {
            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = {
                    scope.launch {
                        refreshing = true
                        val result = try {
                            repo.load(sourceKey)
                        } catch (t: Throwable) {
                            Result.failure(t)
                        }
                        result.fold(
                            onSuccess = { loaded ->
                                channels = loaded.items
                                health = emptyMap()
                                loading = false
                                notify("Список обновлён", 5000L)
                            },
                            onFailure = {
                                loadError = "Не удалось обновить список"
                            }
                        )
                        refreshing = false
                    }
                },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    loading -> TvV9Skeleton()
                    channels.isEmpty() -> TvV9ErrorState(loadError ?: "Плейлист пуст") {
                        scope.launch { reload() }
                    }
                    filtered.isEmpty() -> Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (activeGroup == null) "Выберите группу" else "Ничего не найдено", color = TvV9Gray)
                    }
                    else -> LazyColumn(
                        state = list,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(10.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        items(primaryResults, key = { it.key }, contentType = { "tv-channel" }) { channel ->
                            renderChannel(channel)
                        }
                        if (secondaryResults.isNotEmpty()) {
                            item(key = "tv-search-secondary-language-heading") {
                                Text(
                                    if (queryIsRussian) "ВОЗМОЖНЫЕ СОВПАДЕНИЯ НА АНГЛИЙСКОМ"
                                    else "ВОЗМОЖНЫЕ СОВПАДЕНИЯ НА РУССКОМ",
                                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 3.dp),
                                    color = TvV9Gray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            items(secondaryResults, key = { it.key }, contentType = { "tv-channel" }) { channel ->
                                renderChannel(channel)
                            }
                        }
                    }
                }
            }

            ScrollTopButtonV37(
                listState = list,
                hapticsEnabled = hapticsEnabled,
                soundEnabled = soundEnabled,
                ignoreProgrammaticScroll = searchOpen || sourcePickerVisible || refreshing || fullscreen || isSwitching,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.displayCutout))
                    .padding(12.dp)
            )

            if (refreshing) {
                Text(
                    "Обновление…",
                    color = TvV9Red,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .background(Color.Black.copy(alpha = .45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }

    BackHandler(enabled = groupVisibilityDialogVisible) {
        groupVisibilityDialogVisible = false
    }

    if (groupVisibilityDialogVisible) {
        TvV9GroupVisibilityDialog(
            groups = listOf("Все") + allGroupNames,
            hiddenGroups = hiddenGroups,
            activityToken = groupDialogActivityToken,
            onUserActivity = { groupDialogActivityToken++ },
            onToggleVisibility = { group, makeVisible ->
                scope.launch {
                    store.setTvGroupHidden(group, hidden = !makeVisible, playlistId = sourceKey)
                    hiddenGroups = store.hiddenTvGroups(sourceKey)
                    val allHiddenAfterChange = if (group == "Все") !makeVisible else ("Все" in hiddenGroups)
                    if (!makeVisible && selectedGroupsBySource[sourceKey] == group) {
                        selectedGroupsBySource = if (group != "Все" && !allHiddenAfterChange) {
                            selectedGroupsBySource + (sourceKey to "Все")
                        } else {
                            selectedGroupsBySource - sourceKey
                        }
                    }
                }
            },
            onDismiss = { groupVisibilityDialogVisible = false }
        )
    }

    if (voiceSearchActive || voiceSearchPopupExit) {
        val microphoneTransition = rememberInfiniteTransition(label = "tv-voice-search-mic")
        val microphonePulse by microphoneTransition.animateFloat(
            initialValue = 0.90f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "tv-voice-search-mic-pulse"
        )
        Popup(
            alignment = Alignment.Center,
            onDismissRequest = {
                finishVoiceSearchPopup()
                voiceTypingJob?.cancel()
                onStopVoiceSearch()
            },
            properties = PopupProperties(focusable = true, dismissOnBackPress = true, dismissOnClickOutside = false)
        ) {
            AnimatedVisibility(
                visible = voiceSearchActive,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(300))
            ) {
            Column(
                modifier = Modifier.widthIn(min = 220.dp, max = 300.dp)
                    .background(Color(0xEE171717), RoundedCornerShape(24.dp))
                    .border(2.dp, TvV9Red, RoundedCornerShape(24.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier.size(104.dp)
                        .background(Color(0xFF242424), CircleShape)
                        .border(2.dp, TvV9Red.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Mic,
                        contentDescription = "Голосовой поиск",
                        tint = TvV9Red,
                        modifier = Modifier.size(58.dp).graphicsLayer(
                            scaleX = microphonePulse,
                            scaleY = microphonePulse
                        )
                    )
                }
                if (query.isNotBlank()) {
                    Text(
                        query,
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xFF242424), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        color = Color.White,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 3
                    )
                }
                Button(
                    onClick = {
                        voiceTypingJob?.cancel()
                        val confirmedQuery = query.trim()
                        if (confirmedQuery.isNotBlank()) {
                            query = confirmedQuery
                            scope.launch {
                                store.rememberSearch(Section.TV, confirmedQuery)
                                searchHistory = store.searchHistory(Section.TV)
                            }
                            searchOpen = true
                            searchStamp = System.currentTimeMillis()
                        }
                        finishVoiceSearchPopup()
                        onStopVoiceSearch()
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TvV9Red, contentColor = Color.White)
                ) {
                    Text("ОК", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            }
        }
    }

    if (sourcePickerVisible) {
        val options = sourceOptions
        AlertDialog(
            onDismissRequest = { sourcePickerVisible = false },
            title = { Text("Выбор источника") },
            text = {
                val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
                val scrollState = rememberScrollState()
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = if (landscape) 260.dp else 420.dp)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                            .padding(end = 12.dp)
                            .onPreviewKeyEvent { event ->
                                if (event.type == androidx.compose.ui.input.key.KeyEventType.KeyDown) {
                                    when (event.nativeKeyEvent.keyCode) {
                                        KeyEvent.KEYCODE_PAGE_DOWN -> {
                                            scope.launch { scrollState.scrollTo((scrollState.value + 220).coerceAtMost(scrollState.maxValue)) }
                                            true
                                        }
                                        KeyEvent.KEYCODE_PAGE_UP -> {
                                            scope.launch { scrollState.scrollTo((scrollState.value - 220).coerceAtLeast(0)) }
                                            true
                                        }
                                        else -> false
                                    }
                                } else false
                            },
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Источник по умолчанию недоступен. Выберите другой источник",
                            color = TvV9Gray,
                            fontSize = 12.sp
                        )
                        options.forEach { (key, name, _) ->
                            val active = key == sourceKey
                            val available = sourceAccess[key] == true
                            TextButton(
                                enabled = available,
                                onClick = {
                                    sourcePickerVisible = false
                                    scope.launch {
                                        store.setActiveSourceKey(key)
                                        sourceReady = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    name,
                                    color = if (!available) Color(0xFF78909C) else if (active) TvV9Red else Color.White,
                                    maxLines = 2,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    if (scrollState.maxValue > 0) {
                        Canvas(
                            Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(4.dp)
                                .pointerInput(scrollState) {
                                    detectTapGestures { tap ->
                                        val fraction = (tap.y / size.height).coerceIn(0f, 1f)
                                        scope.launch { scrollState.scrollTo((fraction * scrollState.maxValue).toInt()) }
                                    }
                                }
                        ) {
                            val viewport = size.height
                            val thumbHeight = (viewport * viewport / (viewport + scrollState.maxValue)).coerceAtLeast(24f)
                            val thumbTop = (scrollState.value / scrollState.maxValue.toFloat()).coerceIn(0f, 1f) *
                                (viewport - thumbHeight)
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.12f),
                                topLeft = androidx.compose.ui.geometry.Offset(size.width / 2f - 0.5f, 0f),
                                size = androidx.compose.ui.geometry.Size(1.dp.toPx(), viewport),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.dp.toPx())
                            )
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.42f),
                                topLeft = androidx.compose.ui.geometry.Offset(0f, thumbTop),
                                size = androidx.compose.ui.geometry.Size(size.width, thumbHeight),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width, size.width)
                            )
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
    epgDialogChannel?.let { programChannel ->
        TvProgramDialog(
            channel = programChannel,
            epgUrl = epgUrl,
            epgRepository = epgRepository,
            notify = notify,
            permissionRetryToken = epgPermissionRetryToken,
            phonePermissionDenied = epgPermissionDenied,
            onRequestPhoneStatePermission = {
                if (Build.VERSION.SDK_INT < 33 && !epgPermissionDenied) {
                    phoneStatePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                }
            },
            onDismiss = { epgDialogChannel = null }
        )
    }

}

@Composable
private fun TvProgramDialog(
    channel: StreamItem,
    epgUrl: String?,
    epgRepository: TvEpgRepository,
    notify: (String, Long) -> Unit,
    permissionRetryToken: Int,
    phonePermissionDenied: Boolean,
    onRequestPhoneStatePermission: () -> Unit,
    onDismiss: () -> Unit
) {
    var visible by remember(channel.key) { mutableStateOf(false) }
    var currentTimeMillis by remember(channel.key) { mutableLongStateOf(System.currentTimeMillis()) }
    var epgResult by remember(channel.key) {
        mutableStateOf(TvEpgResult(isLoading = true))
    }
    val configuration = LocalConfiguration.current
    val maxDialogHeight = (configuration.screenHeightDp - 48).coerceAtLeast(220).dp
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val timeFormatter = remember { java.text.SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val epgProgressPercent by epgRepository.downloadProgressPercent.collectAsStateWithLifecycle(initialValue = null)

    LaunchedEffect(channel.key) {
        visible = true
        delay(120_000L)
        visible = false
    }
    LaunchedEffect(channel.key) {
        while (true) {
            delay(30_000L)
            currentTimeMillis = System.currentTimeMillis()
        }
    }
    LaunchedEffect(channel.key, epgUrl, permissionRetryToken) {
        epgResult = TvEpgResult(isLoading = true)
        val result = epgRepository.programmes(epgUrl, channel.tvgId) {
            notify("Телепрограмма плейлиста не найдена. Пробую загрузить альтернативную", 5000L)
        }
        epgResult = result
        if (result.programmes.isEmpty()) {
            withContext(Dispatchers.Main) { notify("Возможно, данный IPTV канал или плейлист не поддерживает телепрограмму", 5000L) }
        }
        if (result.requiresPhoneStatePermission && !phonePermissionDenied) {
            onRequestPhoneStatePermission()
        }
    }
    LaunchedEffect(visible) {
        if (!visible) {
            delay(180L)
            onDismiss()
        }
    }

    val visibleProgrammes = epgResult.programmes
        .filter { it.stopMillis > currentTimeMillis && it.startMillis < currentTimeMillis + 24L * 60L * 60L * 1000L }
        .sortedBy { it.startMillis }

    Dialog(
        onDismissRequest = { visible = false },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)) + androidx.compose.animation.scaleIn(tween(180), initialScale = 0.96f),
            exit = fadeOut(tween(150)) + androidx.compose.animation.scaleOut(tween(150), targetScale = 0.96f)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .widthIn(max = 560.dp)
                    .heightIn(max = maxDialogHeight)
                    .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
                    .padding(8.dp),
                shape = RoundedCornerShape(20.dp),
                color = TvV9Panel,
                border = BorderStroke(1.dp, TvV9Red.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .then(if (isLandscape) Modifier.fillMaxHeight() else Modifier)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        channel.name.uppercase(Locale.ROOT),
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("ТЕЛЕПРОГРАММА · БЛИЖАЙШИЕ 24 ЧАСА", color = TvV9Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isLandscape) Modifier.weight(1f) else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                    when {
                        epgResult.isLoading -> {
                            Box(
                                Modifier.fillMaxWidth().heightIn(min = if (isLandscape) 0.dp else 110.dp, max = if (isLandscape) 120.dp else 180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = TvV9Red,
                                            strokeWidth = 2.dp
                                        )
                                        Text(
                                            epgProgressPercent?.let { "Загрузка телепрограммы... $it%" }
                                                ?: "Загрузка плейлиста и телепрограммы...",
                                            color = TvV9Gray,
                                            fontSize = 13.sp
                                        )
                                    }
                                    epgProgressPercent?.let { percent ->
                                        LinearProgressIndicator(
                                            progress = percent / 100f,
                                            modifier = Modifier.fillMaxWidth(),
                                            color = TvV9Red
                                        )
                                    }
                                }
                            }
                        }
                        visibleProgrammes.isEmpty() -> {
                            val message = when (epgResult.unavailableReason) {
                                TvEpgUnavailableReason.MOBILE_RESTRICTED,
                                TvEpgUnavailableReason.PHONE_STATE_PERMISSION_REQUIRED ->
                                    "Для загрузки телепрограммы подключитесь к Wi-Fi"
                                else -> "Возможно, данный IPTV канал или плейлист не поддерживает телепрограмму"
                            }
                            Text(
                                message,
                                modifier = Modifier.fillMaxWidth()
                                    .heightIn(min = if (isLandscape) 0.dp else 80.dp)
                                    .padding(vertical = if (isLandscape) 4.dp else 14.dp),
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            )
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().then(
                                    if (isLandscape) {
                                        Modifier.fillMaxHeight()
                                    } else {
                                        Modifier.heightIn(
                                            min = 100.dp,
                                            max = (configuration.screenHeightDp * 0.55f).coerceAtLeast(120f).dp
                                        )
                                    }
                                ),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(
                                    items = visibleProgrammes,
                                    key = { it.startMillis.toString() + "_" + it.stopMillis + "_" + it.title }
                                ) { programme ->
                                    val isCurrent =
                                        programme.startMillis <= currentTimeMillis &&
                                            programme.stopMillis > currentTimeMillis
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (isCurrent) Color(0xFF3D2A18) else TvV9PanelAlt,
                                                RoundedCornerShape(10.dp)
                                            )
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            timeFormatter.format(java.util.Date(programme.startMillis)) +
                                                " – " + timeFormatter.format(java.util.Date(programme.stopMillis)),
                                            color = if (isCurrent) Color(0xFFFFA726) else TvV9Gray,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            programme.title,
                                            color = if (isCurrent) Color(0xFFFFC477) else Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (programme.description.isNotBlank()) {
                                            Text(
                                                programme.description,
                                                color = Color.White.copy(alpha = 0.78f),
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp
                                            )
                                        }
                                        if (isCurrent) {
                                            Text("СЕЙЧАС В ЭФИРЕ", color = Color(0xFFFFA726), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    }

                    TextButton(
                        onClick = { visible = false },
                        modifier = Modifier.align(Alignment.End).height(48.dp)
                    ) {
                        Text("ЗАКРЫТЬ", color = TvV9Red, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


@Composable
private fun TvV9GroupCarousel(
    groups: List<String>,
    selectedGroup: String?,
    showAll: Boolean,
    listState: LazyListState,
    onSelectGroup: (String) -> Unit,
    onManageGroups: () -> Unit
) {
    LaunchedEffect(groups, selectedGroup, showAll) {
        val selectedIndex = when {
            selectedGroup == "Все" && showAll -> 0
            selectedGroup != null -> groups.indexOf(selectedGroup).takeIf { it >= 0 }?.plus(if (showAll) 1 else 0)
            else -> null
        }
        if (selectedIndex != null && selectedIndex >= 0) {
            runCatching { listState.animateScrollToItem(selectedIndex) }
        }
    }
    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth().background(TvV9Bg).padding(vertical = 5.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showAll) {
            item(key = "tv-group-all") {
                TvV9GroupChip("Все", selectedGroup == "Все") { onSelectGroup("Все") }
            }
        }
        items(groups, key = { "tv-group-$it" }) { group ->
            TvV9GroupChip(group, selectedGroup == group) { onSelectGroup(group) }
        }
        item(key = "tv-group-manage") {
            var focused by remember { mutableStateOf(false) }
            IconButton(
                onClick = onManageGroups,
                modifier = Modifier.size(42.dp)
                    .onFocusChanged { focused = it.isFocused }
                    .border(if (focused) 2.dp else 1.dp, if (focused) TvV9Red else TvV9PanelAlt, CircleShape)
                    .background(TvV9Panel, CircleShape)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Управление группами", tint = TvV9Red)
            }
        }
    }
}

@Composable
private fun TvV9GroupChip(title: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val containerColor by animateColorAsState(
        if (selected) TvV9Red else TvV9Panel,
        animationSpec = tween(180),
        label = "tv-group-chip-color"
    )
    val contentColor by animateColorAsState(
        if (selected) Color.White else Color(0xFFE0E0E0),
        animationSpec = tween(180),
        label = "tv-group-chip-content"
    )
    Card(
        onClick = onClick,
        modifier = Modifier.animateContentSize().onFocusChanged { focused = it.isFocused },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = when {
            focused -> BorderStroke(2.dp, TvV9Red)
            selected -> BorderStroke(1.dp, TvV9Red)
            else -> null
        },
        shape = RoundedCornerShape(22.dp)
    ) {
        Text(
            title,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            color = contentColor,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun TvV9GroupVisibilityDialog(
    groups: List<String>,
    hiddenGroups: Set<String>,
    activityToken: Long,
    onUserActivity: () -> Unit,
    onToggleVisibility: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val maxListHeight = (configuration.screenHeightDp * if (isLandscape) 0.32f else 0.52f)
        .coerceAtLeast(96f).dp
    val firstRowFocusRequester = remember(groups) { FocusRequester() }
    LaunchedEffect(activityToken) {
        val token = activityToken
        delay(60_000L)
        if (token == activityToken) onDismiss()
    }
    LaunchedEffect(groups) {
        if (groups.isNotEmpty()) {
            delay(120L)
            runCatching { firstRowFocusRequester.requestFocus() }
        }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp)
                .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        onUserActivity()
                    }
                }
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
                            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
                            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER,
                            KeyEvent.KEYCODE_SPACE -> onUserActivity()
                        }
                    }
                    false
                },
            shape = RoundedCornerShape(22.dp),
            color = TvV9Panel,
            border = BorderStroke(1.dp, TvV9Red),
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("ВИДИМОСТЬ ГРУПП", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Скрытые группы и их каналы не отображаются в списке.", color = TvV9Gray, fontSize = 12.sp)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = maxListHeight).weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(groups, key = { "manage-group-$it" }) { group ->
                        val visible = group !in hiddenGroups
                        var focused by remember(group) { mutableStateOf(false) }
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .then(if (group == groups.firstOrNull()) Modifier.focusRequester(firstRowFocusRequester) else Modifier)
                                .onFocusChanged { focused = it.isFocused }
                                .background(if (focused) TvV9PanelAlt else Color.Transparent, RoundedCornerShape(12.dp))
                                .border(if (focused) 1.dp else 0.dp, if (focused) TvV9Red else Color.Transparent, RoundedCornerShape(12.dp))
                                .clickable {
                                    onUserActivity()
                                    onToggleVisibility(group, !visible)
                                }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                group,
                                modifier = Modifier.weight(1f).alpha(if (visible) 1f else 0.4f),
                                color = Color.White,
                                fontSize = 14.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = {
                                    onUserActivity()
                                    onToggleVisibility(group, !visible)
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    if (visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (visible) "Скрыть группу" else "Показать группу",
                                    tint = if (visible) TvV9Red else TvV9Gray,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("ЗАКРЫТЬ", color = TvV9Red, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TvV9Header(
    searchOpen: Boolean,
    query: String,
    focusRequester: FocusRequester,
    isSearching: Boolean,
    onBack: () -> Unit,
    onSearchOpen: () -> Unit,
    onQuery: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onSearchClose: () -> Unit,
    onRefresh: () -> Unit,
    onSettings: () -> Unit,
    onVoiceSearch: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, "Назад", tint = TvV9Red)
        }
        if (searchOpen) {
            OutlinedTextField(
                value = query,
                onValueChange = onQuery,
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                placeholder = { Text("Поиск…") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = TvV9Red) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isSearching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = TvV9Red,
                                strokeWidth = 2.dp
                            )
                        }
                        IconButton(onClick = onVoiceSearch) {
                            Icon(Icons.Default.Mic, "Голосовой поиск", tint = TvV9Red)
                        }
                        IconButton(onClick = onSearchClose) {
                            Icon(Icons.Default.Close, null, tint = TvV9Red)
                        }
                    }
                }
            )
        } else {
            Text(
                "ТЕЛЕВИЗОР",
                Modifier.weight(1f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, "Обновить", tint = TvV9Red) }
            IconButton(onClick = onSearchOpen) { Icon(Icons.Default.Search, "Поиск", tint = TvV9Red) }
            IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, "Настройки", tint = TvV9Red) }
        }
    }
}

@Composable
private fun TvV9ChannelRow(
    item: StreamItem,
    active: Boolean,
    favorite: Boolean,
    logoCache: TvLogoCache,
    logoImageLoader: ImageLoader,
    offline: Boolean,
    showHideIcon: Boolean,
    showGroupTitle: Boolean,
    showEpgInfoButton: Boolean,
    hasEpgProgrammes: Boolean,
    pingResult: TvChannelPingResult?,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    allowSound: Boolean,
    isListScrolling: Boolean,
    onPlay: () -> Unit,
    onFavorite: () -> Unit,
    onHide: () -> Unit,
    onProgram: () -> Unit
) {
    var rowWidth by androidx.compose.runtime.remember(item.key) { androidx.compose.runtime.mutableFloatStateOf(1f) }
    var dragOffset by androidx.compose.runtime.remember(item.key) { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var settleTarget by androidx.compose.runtime.remember(item.key) { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var settling by androidx.compose.runtime.remember(item.key) { androidx.compose.runtime.mutableStateOf(false) }
    var hiding by androidx.compose.runtime.remember(item.key) { androidx.compose.runtime.mutableStateOf(false) }
    var thresholdReached by androidx.compose.runtime.remember(item.key) { androidx.compose.runtime.mutableStateOf(false) }
    var longPressHandled by androidx.compose.runtime.remember(item.key) { androidx.compose.runtime.mutableStateOf(false) }
    val feedbackContext = LocalContext.current
    val settledOffset by animateFloatAsState(
        targetValue = settleTarget,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "tv-v9-swipe-settle-offset"
    )
    val displayOffset = if (settling) settledOffset else dragOffset
    val threshold = rowWidth * 0.70f
    val progress = (abs(displayOffset) / threshold.coerceAtLeast(1f)).coerceIn(0f, 1f)

    LaunchedEffect(settling, settleTarget) {
        if (!settling) return@LaunchedEffect
        delay(220L)
        if (settleTarget < 0f) onHide()
        dragOffset = 0f
        settleTarget = 0f
        settling = false
    }

    AnimatedVisibility(
        visible = !hiding,
        enter = fadeIn(),
        exit = fadeOut(tween(180)) + shrinkVertically(tween(180))
    ) {
        Box(Modifier.fillMaxWidth()) {
            if (dragOffset < 0f) {
                Box(
                    Modifier
                        .matchParentSize()
                        .background(
                            TvV9Red.copy(alpha = 0.10f + 0.50f * progress),
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        Icons.Default.VisibilityOff,
                        "Скрыть канал",
                        tint = TvV9Red.copy(alpha = 0.65f + 0.35f * progress),
                        modifier = Modifier.padding(end = 14.dp).size(30.dp)
                    )
                }
            }
            Card(
                onClick = if (hiding) ({}) else ({ if (longPressHandled) longPressHandled = false else onPlay() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { rowWidth = it.width.toFloat().coerceAtLeast(1f) }
                    .graphicsLayer {
                        translationX = displayOffset
                        alpha = 1f - (abs(displayOffset) / rowWidth).coerceIn(0f, 0.45f)
                    }
                    .pointerInput(item.key, rowWidth) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                if (!settling && !hiding) {
                                    dragOffset = (dragOffset + dragAmount).coerceIn(-rowWidth, 0f)
                                    val threshold = rowWidth * 0.70f
                                    val reached = dragOffset <= -threshold
                                    if (reached && !thresholdReached) {
                                        thresholdReached = true
                                        InteractionFeedback.threshold(feedbackContext, hapticsEnabled)
                                    } else if (!reached) {
                                        thresholdReached = false
                                    }
                                }
                            },
                            onDragEnd = {
                                if (hiding) return@detectHorizontalDragGestures
                                val threshold = rowWidth * 0.70f
                                settling = true
                                if (dragOffset <= -threshold) {
                                    settleTarget = -rowWidth
                                    hiding = true
                                    InteractionFeedback.success(feedbackContext, hapticsEnabled)
                                } else {
                                    settleTarget = 0f
                                    thresholdReached = false
                                }
                            },
                            onDragCancel = {
                                if (!hiding) {
                                    settling = true
                                    settleTarget = 0f
                                    thresholdReached = false
                                }
                            }
                        )
                    }
                    .pointerInput(item.key) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val pointerId = down.id
                            val startPosition = down.position
                            val releasedOrMoved = withTimeoutOrNull(3_000L) {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val pointer = event.changes.firstOrNull { it.id == pointerId }
                                        ?: return@withTimeoutOrNull true
                                    if (!pointer.pressed ||
                                        (pointer.position - startPosition).getDistance() > viewConfiguration.touchSlop
                                    ) {
                                        return@withTimeoutOrNull true
                                    }
                                }
                                false
                            }
                            if (releasedOrMoved == null) {
                                longPressHandled = true
                                onProgram()
                                while (true) {
                                    val event = awaitPointerEvent()
                                    if (event.changes.none { it.id == pointerId && it.pressed }) break
                                }
                                // The Card click guard prevents a long press from starting playback on release.
                            }
                        }
                    },
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        active -> TvV9Red.copy(alpha = .14f)
                        favorite -> TvV9Red.copy(alpha = .08f)
                        else -> TvV9Panel
                    }
                ),
                border = if (active) BorderStroke(2.dp, TvV9Red) else null,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    TvV9Logo(logoCache, item.logoUrl, 60.dp, offline, logoImageLoader, isListScrolling, item.name, pingResult)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.name.uppercase(Locale.ROOT),
                            color = if (offline) TvV9Gray else Color.White,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (showGroupTitle) {
                            item.groupTitle?.takeIf { it.isNotBlank() }?.let {
                                Text(it, color = TvV9Gray, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (offline) Text("• временно недоступен", color = TvV9Gray, fontSize = 10.sp)
                    }
                    IconButton(onClick = {
                        InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,allowSound)
                        onFavorite()
                    }) {
                        Icon(
                            if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            "Избранное",
                            tint = if (favorite) TvV9Red else Color.White
                        )
                    }
                    if (showHideIcon) {
                        IconButton(
                            onClick = {
                                InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,allowSound)
                                if (!hiding) {
                                    settleTarget = -rowWidth
                                    settling = true
                                    hiding = true
                                }
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.VisibilityOff, "Скрыть канал", tint = TvV9Gray)
                        }
                    }
                    if (showEpgInfoButton && hasEpgProgrammes) {
                        IconButton(
                            onClick = {
                                InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,allowSound)
                                onProgram()
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.Info, "Телепрограмма", tint = TvV9Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvV9Logo(
    cache: TvLogoCache,
    url: String?,
    size: Dp,
    dimmed: Boolean,
    logoImageLoader: ImageLoader,
    isListScrolling: Boolean = false,
    channelName: String = "?",
    pingResult: TvChannelPingResult? = null
) {
    val context = LocalContext.current
    val request = remember(url, context) {
        ImageRequest.Builder(context)
            .data(url)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .crossfade(false)
            .build()
    }
    var logoLoaded by remember(url) { mutableStateOf(false) }
    Column(
        modifier = Modifier.width(size),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // The fixed image window and Ping are separate layout children.
        Box(
            Modifier.size(size).background(TvV9PanelAlt, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (!logoLoaded) {
                Box(
                    Modifier.fillMaxSize().background(TvV9Red.copy(alpha = if (dimmed) 0.30f else 0.72f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        channelName.trim().firstOrNull()?.uppercase(Locale.ROOT) ?: "?",
                        color = Color.White.copy(alpha = if (dimmed) 0.55f else 1f),
                        fontSize = (size.value * 0.56f).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            if (!url.isNullOrBlank()) {
                AsyncImage(
                    imageLoader = logoImageLoader,
                    model = request,
                    contentDescription = null,
                    modifier = Modifier.size(size.coerceAtMost(96.dp)).alpha(if (dimmed) .4f else 1f),
                    contentScale = ContentScale.Fit,
                    filterQuality = if (isListScrolling) androidx.compose.ui.graphics.FilterQuality.Low else androidx.compose.ui.graphics.FilterQuality.Medium,
                    onState = { state -> logoLoaded = state is AsyncImagePainter.State.Success }
                )
            }
        }
        pingResult?.let { ping ->
            val pingColor = when {
                ping.latencyMillis == null -> TvV9Gray
                ping.latencyMillis <= 90L -> Color(0xFF4CAF50)
                ping.latencyMillis <= 190L -> Color(0xFFFFEB3B)
                ping.latencyMillis <= 400L -> Color(0xFFFF9800)
                else -> TvV9Red
            }
            Text(
                "Ping: " + (ping.latencyMillis?.toString() ?: "—"),
                modifier = Modifier.fillMaxWidth(),
                color = pingColor,
                fontSize = (size.value * 0.13f).coerceIn(7f, 10f).sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = TextStyle(shadow = Shadow(color = Color.Black, blurRadius = 4f)),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TvV9ScrollActionButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(220)) + androidx.compose.animation.scaleIn(
            initialScale = .82f,
            animationSpec = tween(220)
        ),
        exit = fadeOut(tween(220)) + androidx.compose.animation.scaleOut(
            targetScale = .82f,
            animationSpec = tween(220)
        )
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(52.dp)
                .background(TvV9Red, CircleShape)
                .focusable()
        ) {
            Icon(
                Icons.Default.KeyboardArrowUp,
                "Вверх",
                tint = Color.White,
                modifier = Modifier.size(31.dp)
            )
        }
    }
}

@Composable
private fun TvV9Skeleton() {
    val transition = rememberInfiniteTransition(label = "tv-skeleton-shimmer")
    val shimmerOffset by transition.animateFloat(
        initialValue = -320f,
        targetValue = 760f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tv-skeleton-shimmer-offset"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(TvV9PanelAlt, Color(0xFF383838), TvV9PanelAlt),
        start = Offset(shimmerOffset, 0f),
        end = Offset(shimmerOffset + 240f, 82f)
    )
    LazyColumn(
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        items(10) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .background(shimmerBrush, RoundedCornerShape(12.dp))
            )
        }
    }
}

@Composable
private fun TvV9ErrorState(message: String, retry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(message, color = TvV9Gray, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = retry,
            colors = ButtonDefaults.buttonColors(containerColor = TvV9Red)
        ) { Text("Повторить") }
    }
}

@Composable
private fun TvV9RestoreBanner(
    item: StreamItem,
    onContinue: () -> Unit,
    onClose: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = TvV9PanelAlt),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(
                "Продолжить [" + item.name + "]?",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onContinue,
                    Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = TvV9Red)
                ) { Text("Продолжить", fontSize = 12.sp) }
                OutlinedButton(
                    onClick = onClose,
                    Modifier.weight(1f)
                ) { Text("Закрыть", fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun TvV9Player(
    player: PlayerController,
    playerInstance: androidx.media3.exoplayer.ExoPlayer,
    channel: StreamItem,
    favoriteChannels: List<Triple<Int, StreamItem, AvailabilityStatus>>,
    error: String?,
    waiting: Boolean,
    loading: Boolean,
    isPlaying: Boolean,
    noticeMessage: String?,
    sleepRemaining: Long,
    sleepUntil: Long,
    sleepMinutes: Long,
    onBack: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onPause: () -> Unit,
    onFavoriteSelected: (Int) -> Unit,
    onAddCurrentToFavorites: () -> Unit,
    onEnterPip: () -> Unit,
    onSleep: (Long) -> Unit,
    onCancelSleep: () -> Unit,
    initialZoom: Float?,
    onZoomChanged: (Float) -> Unit,
    onZoomReset: () -> Unit,
    pipMode: Boolean,
    onWeakNetworkNotice: (String) -> Unit,
    switching: Boolean,
    silentSwitching: Boolean,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    radioPlaying: Boolean
) {
    val context = LocalContext.current
    val logoImageLoader = androidx.compose.runtime.remember(context.applicationContext) {
        TvLogoImageLoaderProvider.get(context)
    }
    val activity = context as? androidx.activity.ComponentActivity
    val insets = androidx.compose.runtime.remember(activity) {
        activity?.let { WindowInsetsControllerCompat(it.window, it.window.decorView) }
    }
    val rootFocus = FocusRequester()

    fun hideSystemBars() {
        insets?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insets?.hide(WindowInsetsCompat.Type.systemBars())
    }


    var controls by androidx.compose.runtime.remember(channel.key) { androidx.compose.runtime.mutableStateOf(true) }
    var locked by androidx.compose.runtime.rememberSaveable(channel.key) { androidx.compose.runtime.mutableStateOf(false) }
    val originalRequestedOrientation = androidx.compose.runtime.rememberSaveable(channel.key) {
        androidx.compose.runtime.mutableIntStateOf(
            activity?.requestedOrientation ?: android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        )
    }
    androidx.compose.runtime.DisposableEffect(activity) {
        onDispose { activity?.requestedOrientation = originalRequestedOrientation.intValue }
    }
    androidx.compose.runtime.LaunchedEffect(locked, activity) {
        activity?.requestedOrientation = if (locked) {
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LOCKED
        } else {
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
        }
    }
    var favoriteMenu by androidx.compose.runtime.remember(channel.key) { androidx.compose.runtime.mutableStateOf(false) }
    var sleepMenu by androidx.compose.runtime.remember(channel.key) { androidx.compose.runtime.mutableStateOf(false) }
    var sleepToken by androidx.compose.runtime.remember(channel.key) { androidx.compose.runtime.mutableIntStateOf(0) }
    var menuInteractionToken by androidx.compose.runtime.remember(channel.key) { androidx.compose.runtime.mutableLongStateOf(0L) }
    var formatMode by androidx.compose.runtime.remember(channel.key, initialZoom) { androidx.compose.runtime.mutableIntStateOf(if (initialZoom != null) 5 else 0) }
    val orientation = LocalConfiguration.current.orientation
    LaunchedEffect(locked, orientation) {
        if (locked) hideSystemBars()
    }
    var lastOrientation by androidx.compose.runtime.remember(channel.key) { androidx.compose.runtime.mutableIntStateOf(orientation) }
    var channelNotice by androidx.compose.runtime.remember(channel.key) { androidx.compose.runtime.mutableStateOf(true) }
    val channelLogoCache = androidx.compose.runtime.remember(context) { TvLogoCache(context) }
    var zoom by androidx.compose.runtime.remember(channel.key, initialZoom) {
        androidx.compose.runtime.mutableFloatStateOf(initialZoom?.coerceIn(1f, 3f) ?: 1f)
    }
    var playerToast by androidx.compose.runtime.remember(channel.key) { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var playerToastToken by androidx.compose.runtime.remember(channel.key) { androidx.compose.runtime.mutableLongStateOf(0L) }
    var playerToastDuration by androidx.compose.runtime.remember(channel.key) { androidx.compose.runtime.mutableLongStateOf(5000L) }
    val playerScope = androidx.compose.runtime.rememberCoroutineScope()
    val playerWindow = activity?.window
    val feedbackContext = LocalContext.current
    val buffering by player.buffering.collectAsStateWithLifecycle()
    val isUserPaused by player.isUserPaused.collectAsStateWithLifecycle()
    val isCatchupPlayback by player.isCatchupPlayback.collectAsStateWithLifecycle()
    var pauseElapsedMs by remember(channel.key) { mutableLongStateOf(0L) }
    var pauseOverlayDismissed by remember(channel.key) { mutableStateOf(false) }
    LaunchedEffect(channel.key, isUserPaused) {
        if (!isUserPaused) {
            pauseElapsedMs = 0L
            pauseOverlayDismissed = false
            return@LaunchedEffect
        }
        val pauseStartedAt = android.os.SystemClock.elapsedRealtime()
        while (isUserPaused) {
            pauseElapsedMs = android.os.SystemClock.elapsedRealtime() - pauseStartedAt
            delay(1_000L)
        }
    }
    val showPauseTimer = isUserPaused && pauseElapsedMs >= 5_000L && !pauseOverlayDismissed
    var timelinePositionMs by remember(channel.key) { mutableLongStateOf(0L) }
    var timelineDurationMs by remember(channel.key) { mutableLongStateOf(0L) }
    var timelineDragging by remember(channel.key) { mutableStateOf(false) }
    var timelineFocused by remember(channel.key) { mutableStateOf(false) }
    val weakNetworkEvent by player.weakNetworkEvent.collectAsStateWithLifecycle()
    val adaptiveBufferLevel by player.adaptiveBufferLevel.collectAsStateWithLifecycle()
    val bufferPercent by player.bufferPercent.collectAsStateWithLifecycle()
    LaunchedEffect(playerInstance, channel.key, isCatchupPlayback) {
        timelineDurationMs = 0L
        timelinePositionMs = 0L
        timelineDragging = false
        if (!isCatchupPlayback) return@LaunchedEffect
        while (isCatchupPlayback) {
            val duration = playerInstance.duration
            if (
                playerInstance.isCurrentMediaItemSeekable &&
                duration > 0L &&
                duration != androidx.media3.common.C.TIME_UNSET
            ) {
                timelineDurationMs = duration
                if (!timelineDragging) {
                    timelinePositionMs = playerInstance.currentPosition.coerceIn(0L, duration)
                }
            } else {
                timelineDurationMs = 0L
            }
            delay(3_000L)
        }
    }

    val favoriteListState = rememberLazyListState()
    val favoriteFocusers = remember(favoriteChannels.map { it.first }) {
        favoriteChannels.map { FocusRequester() }
    }
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val favoritePopupMaxHeight = (screenHeightDp * 0.70f).coerceAtLeast(220f).dp
    val showAddCurrentChannel = favoriteChannels.none { it.second.key == channel.key }
    val addCurrentChannelFocusRequester = remember(channel.key) { FocusRequester() }
    val favoriteVisibleItems = (favoriteChannels.size + if (showAddCurrentChannel) 1 else 0).coerceAtMost(8)
    val favoritePopupHeight = minOf(favoritePopupMaxHeight, (58 + favoriteVisibleItems * 48).dp)

    LaunchedEffect(favoriteMenu, favoriteChannels.size, showAddCurrentChannel) {
        if (favoriteMenu) {
            delay(80L)
            if (favoriteFocusers.isNotEmpty()) favoriteFocusers.first().requestFocus()
            else if (showAddCurrentChannel) addCurrentChannelFocusRequester.requestFocus()
        }
    }

    fun showPlayerToast(message: String, durationMs: Long) {
        playerToast = message
        playerToastDuration = durationMs
        playerToastToken += 1L
    }

    val formatLabel = when (formatMode) {
        1 -> "РАСТЯНУТЬ 125%"
        2 -> "РАСТЯНУТЬ 150%"
        3 -> "РАСТЯНУТЬ 200%"
        4 -> "ЗАПОЛНИТЬ"
        5 -> "ПОЛЬЗОВАТЕЛЬСКИЙ"
        else -> "ОРИГИНАЛ"
    }
    val formatScale = when (formatMode) {
        1 -> 1.25f
        2 -> 1.5f
        3 -> 2f
        else -> 1f
    }
    val channelNoticeName = channel.name
        .filter { it.isLetterOrDigit() || it.isWhitespace() }
        .trim()
        .take(25)

    val playerView = androidx.compose.runtime.remember {
        PlayerView(context).apply {
            useController = false
            setShutterBackgroundColor(android.graphics.Color.BLACK)
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
        }
    }

    androidx.compose.runtime.DisposableEffect(playerView, playerInstance) {
        playerView.player = playerInstance
        onDispose {
            if (playerView.player === playerInstance) playerView.player = null
        }
    }

    androidx.compose.runtime.LaunchedEffect(formatMode) {
        playerView.resizeMode = if (formatMode == 4) {
            AspectRatioFrameLayout.RESIZE_MODE_FILL
        } else {
            AspectRatioFrameLayout.RESIZE_MODE_FIT
        }
    }

    androidx.compose.runtime.DisposableEffect(Unit) {
        insets?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose { insets?.show(WindowInsetsCompat.Type.systemBars()) }
    }

    androidx.compose.runtime.DisposableEffect(playerWindow, formatMode) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val window = playerWindow
            val originalMode = window?.attributes?.layoutInDisplayCutoutMode
                ?: android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
            if (formatMode != 0) {
                window?.let { w ->
                    val params = w.attributes
                    params.layoutInDisplayCutoutMode =
                        android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    w.attributes = params
                }
            }
            onDispose {
                if (formatMode != 0) {
                    window?.let { w ->
                        val params = w.attributes
                        params.layoutInDisplayCutoutMode = originalMode
                        w.attributes = params
                    }
                }
            }
        } else {
            onDispose { }
        }
    }

    androidx.compose.runtime.LaunchedEffect(channel.key, switching, silentSwitching) {
        if (switching) {
            // Keep the current candidate title visible throughout a silent quick-zap.
            channelNotice = silentSwitching
            return@LaunchedEffect
        }
        player.resetWeakNetworkSession()
        // Restart a 3-second hold for the channel that actually won the switch.
        channelNotice = true
        delay(3000L)
        channelNotice = false
    }

    androidx.compose.runtime.LaunchedEffect(weakNetworkEvent) {
        if (weakNetworkEvent <= 0L) return@LaunchedEffect
        onWeakNetworkNotice(
            "Нестабильное интернет-соединение. Попробую снизить качество видеопотока или переключу на другой канал."
        )
    }

    androidx.compose.runtime.LaunchedEffect(orientation) {
        if (lastOrientation != orientation) {
            controls = false
            favoriteMenu = false
            sleepMenu = false
            hideSystemBars()
            lastOrientation = orientation
        }
    }

    androidx.compose.runtime.LaunchedEffect(controls, locked, menuInteractionToken, channel.key) {
        insets?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (locked || !controls) insets?.hide(WindowInsetsCompat.Type.systemBars())
        else insets?.show(WindowInsetsCompat.Type.systemBars())
        if (controls && !locked) {
            val token = menuInteractionToken
            delay(10_000L)
            if (token == menuInteractionToken) {
                controls = false
                favoriteMenu = false
                sleepMenu = false
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(pipMode) {
        if (pipMode) {
            controls = false
            favoriteMenu = false
            sleepMenu = false
            playerToast = null
            hideSystemBars()
        } else {
            controls = true
        }
    }

    androidx.compose.runtime.LaunchedEffect(playerToastToken) {
        if (playerToast == null || playerToastToken == 0L) return@LaunchedEffect
        val token = playerToastToken
        delay(playerToastDuration)
        if (token == playerToastToken) playerToast = null
    }

    androidx.compose.runtime.LaunchedEffect(favoriteMenu) {
        if (favoriteMenu && favoriteFocusers.isNotEmpty()) {
            runCatching { favoriteFocusers.first().requestFocus() }
            runCatching { favoriteListState.scrollToItem(0) }
        }
    }

    androidx.compose.runtime.LaunchedEffect(favoriteMenu, sleepMenu, menuInteractionToken) {
        if (!favoriteMenu && !sleepMenu) return@LaunchedEffect
        val token = menuInteractionToken
        delay(10_000L)
        if (token == menuInteractionToken) {
            favoriteMenu = false
            sleepMenu = false
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        runCatching { rootFocus.requestFocus() }
    }

    BackHandler(enabled = locked) { /* unlock only through the on-screen lock icon */ }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocus)
            .focusable()
            .onPreviewKeyEvent { event ->
                val keyCode = event.nativeKeyEvent.keyCode
                if (
                    timelineFocused &&
                    (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT)
                ) return@onPreviewKeyEvent false
                if (event.type != KeyEventType.KeyUp) return@onPreviewKeyEvent false
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (!locked) {
                            if (!controls) controls = true else onPrev()
                            menuInteractionToken++
                        }
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (!locked) {
                            if (!controls) controls = true else onNext()
                            menuInteractionToken++
                        }
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_SPACE -> {
                        if (!locked) {
                            if (!controls) controls = true else onPause()
                            menuInteractionToken++
                        }
                        true
                    }
                    KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN -> {
                        if (!locked && !controls) {
                            controls = true
                            menuInteractionToken++
                        }
                        true
                    }
                    KeyEvent.KEYCODE_BACK -> {
                        if (!locked) {
                            onBack()
                            true
                        } else false
                    }
                    else -> false
                }
            }
    ) {
        AndroidView(
            factory = { playerView },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val baseScale = zoom * formatScale
                    transformOrigin = TransformOrigin.Center
                    scaleX = baseScale
                    scaleY = baseScale
                }
                .pointerInput(locked, controls, channel.key) {
                    if (!locked) {
                        detectTapGestures(
                            onTap = { controls = !controls; menuInteractionToken++ },
                            onDoubleTap = {
                            zoom = 1f
                            formatMode = 5
                            onZoomReset()
                            showPlayerToast("Пользовательский: 100%", 3000L)
                        }
                        )
                    } else {
                        detectTapGestures(onTap = {})
                    }
                }
                .pointerInput(locked, channel.key) {
                    if (!locked) {
                        detectTransformGestures { _, _, gestureZoom, _ ->
                            if (formatMode != 5) {
                                formatMode = 5
                                zoom = 1f
                            }
                            val nextZoom = (zoom * gestureZoom).coerceIn(1f, 3f)
                            zoom = nextZoom
                            onZoomChanged(nextZoom)
                            showPlayerToast("Пользовательский масштаб: " + (nextZoom * 100f).toInt() + "%", 3000L)
                        }
                    } else {
                        detectTransformGestures { _, _, _, _ -> }
                    }
                }
        )

        val showLoading = loading || error != null

        AnimatedVisibility(
            visible = !pipMode && showPauseTimer,
            modifier = Modifier.align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
                .zIndex(2f),
            enter = fadeIn(animationSpec = tween(220)) + scaleIn(animationSpec = tween(220), initialScale = 0.88f),
            exit = fadeOut(animationSpec = tween(180)) + scaleOut(animationSpec = tween(180), targetScale = 0.92f)
        ) {
            Box(
                modifier = Modifier.widthIn(min = 156.dp, max = 184.dp)
                    .background(Color.Black.copy(alpha = 0.88f), RoundedCornerShape(16.dp))
                    .border(1.dp, TvV9Red.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        formatTvTimeline(pauseElapsedMs),
                        color = TvV9Red,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = TvV9Red,
                        trackColor = TvV9PanelAlt,
                        strokeWidth = 2.dp
                    )
                }
                IconButton(
                    onClick = { pauseOverlayDismissed = true },
                    modifier = Modifier.align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(TvV9Red)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Закрыть таймер паузы",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        if (locked && !pipMode) {
            IconButton(
                onClick = {
                    locked = false
                    activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
                    controls = false
                    favoriteMenu = false
                    sleepMenu = false
                    runCatching { rootFocus.requestFocus() }
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                    .padding(8.dp)
                    .size(54.dp)
                    .background(Color.Black.copy(alpha = .35f), CircleShape)
                    .border(2.dp, TvV9Red, CircleShape)
                    .focusable()
            ) {
                Icon(Icons.Default.LockOpen, "Разблокировать", tint = Color.White)
            }
        } else {
            AnimatedVisibility(
                visible = controls && !pipMode,
                modifier = Modifier.fillMaxSize().zIndex(1f),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(Modifier.fillMaxSize()) {
                    Row(
                        Modifier
                            .align(Alignment.TopStart)
                            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TvV9PlayerButton(Icons.Default.ArrowBack, "Назад", hapticsEnabled, soundEnabled, allowSound = !player.isPlaying.value && !radioPlaying, onClick = { menuInteractionToken++; onBack() })
                        TvV9PlayerButton(Icons.Default.AccessTime, "Таймер сна", hapticsEnabled, soundEnabled, allowSound = !player.isPlaying.value && !radioPlaying) {
                            InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,allowSound=!player.isPlaying.value&&!radioPlaying)
                            val open = !sleepMenu
                            sleepMenu = open
                            if (open) favoriteMenu = false
                            menuInteractionToken++
                            sleepToken++
                        }
                        TvV9PlayerButton(Icons.Default.AspectRatio, formatLabel, hapticsEnabled, soundEnabled, allowSound = !player.isPlaying.value && !radioPlaying) {
                            favoriteMenu = false
                            sleepMenu = false
                            val nextMode = (formatMode + 1) % 6
                            formatMode = nextMode
                            zoom = if (nextMode == 5) {
                                initialZoom?.coerceIn(1f, 3f) ?: 1f
                            } else {
                                1f
                            }
                            menuInteractionToken++
                            val nextLabel = when (formatMode) {
                                1 -> "РАСТЯНУТЬ 125%"
                                2 -> "РАСТЯНУТЬ 150%"
                                3 -> "РАСТЯНУТЬ 200%"
                                4 -> "ЗАПОЛНИТЬ"
                                5 -> "ПОЛЬЗОВАТЕЛЬСКИЙ"
                                else -> "ОРИГИНАЛ"
                            }
                            showPlayerToast("Формат: " + nextLabel, 5000L)
                        }
                        TvV9PlayerButton(Icons.Default.Lock, "Заблокировать", hapticsEnabled, soundEnabled, allowSound = !player.isPlaying.value && !radioPlaying) {
                            menuInteractionToken++
                            favoriteMenu = false
                            sleepMenu = false
                            activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LOCKED
                            locked = true
                            hideSystemBars()
                        }
                        TvV9PlayerButton(
                            if (favoriteMenu) Icons.Default.Star else Icons.Default.StarBorder,
                            "Избранное",
                            hapticsEnabled,
                            soundEnabled,
                            allowSound = !player.isPlaying.value && !radioPlaying,
                            onClick = {
                                InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,allowSound=!player.isPlaying.value&&!radioPlaying)
                                val open = !favoriteMenu
                                favoriteMenu = open
                                if (open) sleepMenu = false
                                menuInteractionToken++
                            }
                        )
                        TvV9PlayerButton(
    Icons.Default.PictureInPictureAlt,
    "PiP",
    hapticsEnabled,
    soundEnabled,
    allowSound = !player.isPlaying.value && !radioPlaying,
    onClick = { menuInteractionToken++; onEnterPip() }
)
                    }

                    AnimatedVisibility(
                        visible = playerToast != null,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 64.dp, end = 12.dp),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Text(
                            playerToast.orEmpty(),
                            Modifier
                                .background(TvV9Panel.copy(alpha = .88f), RoundedCornerShape(8.dp))
                                .border(1.dp, TvV9Red, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    AnimatedVisibility(
                        visible = channelNotice,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.displayCutout))
                            .padding(bottom = 92.dp),
                        enter = fadeIn(animationSpec = tween(180)),
                        exit = fadeOut(animationSpec = tween(260))
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = .72f)),
                            border = BorderStroke(1.dp, TvV9Red),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!channel.logoUrl.isNullOrBlank()) {
                                    TvV9Logo(channelLogoCache, channel.logoUrl, 34.dp, false, logoImageLoader, channelName = channel.name)
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    channelNoticeName,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (
                        isCatchupPlayback &&
                        timelineDurationMs > 0L &&
                        playerInstance.isCurrentMediaItemSeekable
                    ) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.displayCutout))
                                .fillMaxWidth()
                                .widthIn(max = 760.dp)
                                .padding(horizontal = 24.dp)
                                .padding(bottom = 92.dp)
                                .background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    formatTvTimeline(timelinePositionMs),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.weight(1f))
                                Text("АРХИВ", color = TvV9Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                Text(
                                    formatTvTimeline(timelineDurationMs),
                                    color = TvV9Gray,
                                    fontSize = 10.sp
                                )
                            }
                            Slider(
                                value = timelinePositionMs.toFloat().coerceIn(0f, timelineDurationMs.toFloat()),
                                onValueChange = { value ->
                                    timelineDragging = true
                                    timelinePositionMs = value.toLong().coerceIn(0L, timelineDurationMs)
                                },
                                onValueChangeFinished = {
                                    playerInstance.seekTo(timelinePositionMs.coerceIn(0L, timelineDurationMs))
                                    timelineDragging = false
                                },
                                valueRange = 0f..timelineDurationMs.toFloat(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(30.dp)
                                    .onFocusChanged { timelineFocused = it.isFocused }
                                    .onPreviewKeyEvent { event ->
                                        if (!timelineFocused || event.type != KeyEventType.KeyDown) {
                                            return@onPreviewKeyEvent false
                                        }
                                        val stepMs = 30_000L
                                        val nextPosition = when (event.nativeKeyEvent.keyCode) {
                                            KeyEvent.KEYCODE_DPAD_LEFT ->
                                                (timelinePositionMs - stepMs).coerceAtLeast(0L)
                                            KeyEvent.KEYCODE_DPAD_RIGHT ->
                                                (timelinePositionMs + stepMs).coerceAtMost(timelineDurationMs)
                                            else -> return@onPreviewKeyEvent false
                                        }
                                        timelineDragging = false
                                        timelinePositionMs = nextPosition
                                        playerInstance.seekTo(nextPosition)
                                        true
                                    }
                                    .focusable()
                            )
                        }
                    }

                    Row(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.displayCutout))
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TvV9PlayerButtonLarge(Icons.Default.SkipPrevious, "Предыдущий", hapticsEnabled, soundEnabled, allowSound = !player.isPlaying.value && !radioPlaying, { menuInteractionToken++; onPrev() })
                        TvV9PlayerButtonLarge(
                            if (isPlaying) androidx.compose.material.icons.Icons.Default.Pause else androidx.compose.material.icons.Icons.Default.PlayArrow,
                            "Пауза / Старт",
                            hapticsEnabled,
                            soundEnabled,
                            allowSound = !player.isPlaying.value && !radioPlaying,
                            onClick = { menuInteractionToken++; onPause() }
                        )
                        TvV9PlayerButtonLarge(Icons.Default.SkipNext, "Следующий", hapticsEnabled, soundEnabled, allowSound = !player.isPlaying.value && !radioPlaying, { menuInteractionToken++; onNext() })
                    }

                    if (!pipMode) noticeMessage?.let {
                        Text(
                            it,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .background(TvV9Red.copy(alpha = .92f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            textAlign = TextAlign.Center
                        )
                    }

                    if (favoriteMenu) {
                        Popup(
                            alignment = Alignment.TopStart,
                            onDismissRequest = { favoriteMenu = false },
                            properties = PopupProperties(focusable = true, dismissOnClickOutside = true)
                        ) {
                            Box(
                                Modifier
                                    .padding(start = 68.dp, top = 64.dp)
                                    .width(300.dp)
                                    .heightIn(min = 58.dp, max = favoritePopupHeight)
                                    .background(TvV9Panel.copy(alpha = .88f), RoundedCornerShape(14.dp))
                                    .border(1.dp, TvV9Red, RoundedCornerShape(14.dp))
                                    .padding(8.dp)
                            ) {
                                Column(Modifier.fillMaxSize()) {
                                    Text("ИЗБРАННЫЕ КАНАЛЫ", color = TvV9Red, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(5.dp))
                                    if (favoriteChannels.isEmpty()) {
                                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                            Text("Пока нет избранных каналов", color = TvV9Gray, fontSize = 12.sp)
                                        }
                                    } else {
                                        Box(Modifier.weight(1f)) {
                                            LazyColumn(
                                                state = favoriteListState,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(max = favoritePopupHeight - 58.dp)
                                                    .padding(end = 5.dp),
                                                contentPadding = PaddingValues(vertical = 2.dp)
                                            ) {
                                                items(
                                                    items = favoriteChannels,
                                                    key = { it.second.key }
                                                ) { (index, item, availability) ->
                                                    val focusIndex = favoriteChannels.indexOfFirst { it.first == index }
                                                    TextButton(
                                                        onClick = {
                                                            favoriteMenu = false
                                                            onFavoriteSelected(index)
                                                        },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .focusRequester(favoriteFocusers[focusIndex])
                                                            .focusable()
                                                            .onPreviewKeyEvent { event ->
                                                                if (event.type != KeyEventType.KeyUp) return@onPreviewKeyEvent false
                                                                when (event.nativeKeyEvent.keyCode) {
                                                                    KeyEvent.KEYCODE_DPAD_UP -> {
                                                                        if (focusIndex > 0) {
                                                                            menuInteractionToken++
                                                                            favoriteFocusers[focusIndex - 1].requestFocus()
                                                                            playerScope.launch { favoriteListState.animateScrollToItem(focusIndex - 1) }
                                                                        }
                                                                        true
                                                                    }
                                                                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                                                                        if (focusIndex + 1 < favoriteFocusers.size) {
                                                                            menuInteractionToken++
                                                                            favoriteFocusers[focusIndex + 1].requestFocus()
                                                                            playerScope.launch { favoriteListState.animateScrollToItem(focusIndex + 1) }
                                                                        } else if (showAddCurrentChannel) {
                                                                            menuInteractionToken++
                                                                            addCurrentChannelFocusRequester.requestFocus()
                                                                            playerScope.launch { favoriteListState.animateScrollToItem(favoriteChannels.size) }
                                                                        }
                                                                        true
                                                                    }
                                                                    KeyEvent.KEYCODE_DPAD_CENTER,
                                                                    KeyEvent.KEYCODE_ENTER -> {
                                                                        favoriteMenu = false
                                                                        onFavoriteSelected(index)
                                                                        true
                                                                    }
                                                                    KeyEvent.KEYCODE_BACK -> {
                                                                        favoriteMenu = false
                                                                        true
                                                                    }
                                                                    else -> false
                                                                }
                                                            }
                                                    ) {
                                                        Row(
                                                         Modifier.fillMaxWidth(),
                                                         verticalAlignment = Alignment.CenterVertically
                                                     ) {
                                                         Text(
                                                             (focusIndex + 1).toString(),
                                                             modifier = Modifier.width(24.dp),
                                                             color = TvV9Red,
                                                             fontWeight = FontWeight.Bold,
                                                             textAlign = TextAlign.Start,
                                                             maxLines = 1
                                                         )
                                                         Text(
                                                             item.name,
                                                             Modifier.weight(1f),
                                                             color = if (availability == AvailabilityStatus.OFFLINE) TvV9Gray else Color.White,
                                                             maxLines = 2,
                                                             overflow = TextOverflow.Ellipsis,
                                                             textAlign = TextAlign.Start
                                                         )
                                                     }
                                                    }
                                                }
                                            }

                                        }
                                    }
                                    if (showAddCurrentChannel) {
                                        TextButton(
                                            onClick = {
                                                favoriteMenu = false
                                                onAddCurrentToFavorites()
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .focusRequester(addCurrentChannelFocusRequester)
                                                .focusable()
                                                .onPreviewKeyEvent { event ->
                                                    if (event.type != KeyEventType.KeyUp) return@onPreviewKeyEvent false
                                                    when (event.nativeKeyEvent.keyCode) {
                                                        KeyEvent.KEYCODE_DPAD_UP -> {
                                                            if (favoriteFocusers.isNotEmpty()) {
                                                                menuInteractionToken++
                                                                favoriteFocusers.last().requestFocus()
                                                                playerScope.launch { favoriteListState.animateScrollToItem(favoriteChannels.lastIndex) }
                                                            }
                                                            true
                                                        }
                                                        KeyEvent.KEYCODE_DPAD_CENTER,
                                                        KeyEvent.KEYCODE_ENTER -> {
                                                            favoriteMenu = false
                                                            onAddCurrentToFavorites()
                                                            true
                                                        }
                                                        KeyEvent.KEYCODE_BACK -> {
                                                            favoriteMenu = false
                                                            true
                                                        }
                                                        else -> false
                                                    }
                                                }
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.FavoriteBorder, null, tint = TvV9Red, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(7.dp))
                                                Text(
                                                    "Добавить текущий канал в избранное",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Start
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (sleepMenu) {
                        Popup(
                            alignment = Alignment.TopStart,
                            onDismissRequest = { sleepMenu = false },
                            properties = PopupProperties(focusable = false, dismissOnClickOutside = true)
                        ) {
                            Column(
                                Modifier
                                    .padding(start = 68.dp, top = 64.dp)
                                    .background(TvV9Panel.copy(alpha = .88f), RoundedCornerShape(14.dp))
                                    .border(1.dp, TvV9Red, RoundedCornerShape(14.dp))
                                    .padding(8.dp)
                            ) {
                                Text("ТАЙМЕР СНА", color = TvV9Red, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    maxItemsInEachRow = 4
                                ) {
                                    TvV9SleepOptions.forEach { (minutes, label) ->
                                        val active = sleepMinutes == minutes && sleepUntil > System.currentTimeMillis()
                                        val bg by animateColorAsState(
                                            if (active) TvV9Red else Color.Transparent,
                                            label = "tv-v9-sleep-" + minutes
                                        )
                                        Card(
                                            onClick = {
                                                if (active) onCancelSleep() else onSleep(minutes)
                                                sleepMenu = false
                                            },
                                            modifier = Modifier.size(62.dp),
                                            colors = CardDefaults.cardColors(containerColor = bg),
                                            shape = CircleShape,
                                            border = BorderStroke(1.dp, TvV9Red)
                                        ) {
                                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                Text(
                                                    if (active) formatTvV9Sleep(sleepRemaining) else label,
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = !pipMode && showLoading,
            modifier = Modifier.align(Alignment.Center).zIndex(2f),
            enter = fadeIn(animationSpec = tween(260)),
            exit = fadeOut(animationSpec = tween(300))
        ) {
            TvLoadingSplash(
                buffering = buffering,
                bufferPercent = bufferPercent,
                waitingForNetwork = waiting
            )
        }

    }
}

@Composable
private fun TvV9PlayerButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    allowSound: Boolean,
    onClick: () -> Unit
) {
    val feedbackContext = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressedScale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = tween(150),
        label = "tv-player-button-scale"
    )
    val pressedAlpha by animateFloatAsState(
        targetValue = if (pressed) 0.7f else 1f,
        animationSpec = tween(150),
        label = "tv-player-button-alpha"
    )
    IconButton(
        onClick = {
            InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,allowSound)
            onClick()
        },
        interactionSource = interactionSource,
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer { scaleX = pressedScale; scaleY = pressedScale; alpha = pressedAlpha }
            .background(Color.Black.copy(alpha = .48f), CircleShape)
            .border(1.5.dp, TvV9Red, CircleShape)
            .focusable()
    ) {
        Icon(icon, contentDescription, tint = Color.White, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun TvV9PlayerButtonLarge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    allowSound: Boolean,
    onClick: () -> Unit
) {
    val feedbackContext = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressedScale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = tween(150),
        label = "tv-player-large-button-scale"
    )
    val pressedAlpha by animateFloatAsState(
        targetValue = if (pressed) 0.7f else 1f,
        animationSpec = tween(150),
        label = "tv-player-large-button-alpha"
    )
    IconButton(
        onClick = {
            InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,allowSound)
            onClick()
        },
        interactionSource = interactionSource,
        modifier = Modifier
            .size(60.dp)
            .graphicsLayer { scaleX = pressedScale; scaleY = pressedScale; alpha = pressedAlpha }
            .background(Color.Black.copy(alpha = .48f), CircleShape)
            .border(1.5.dp, TvV9Red, CircleShape)
            .focusable()
    ) {
        Icon(icon, contentDescription, tint = Color.White, modifier = Modifier.size(34.dp))
    }
}

private fun formatTvV9Sleep(milliseconds: Long): String {
    val totalSeconds = (milliseconds / 1000L).coerceAtLeast(0L)
    return if (totalSeconds >= 3600L) {
        "%02d:%02d".format(totalSeconds / 3600L, (totalSeconds / 60L) % 60L)
    } else {
        "%02d:%02d".format(totalSeconds / 60L, totalSeconds % 60L)
    }
}

private fun formatTvTimeline(milliseconds: Long): String {
    val totalSeconds = (milliseconds / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds / 60L) % 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

private val TV_SEARCH_LANGUAGE_ALIASES = listOf(
    "news" to listOf("новост", "новости"),
    "sport" to listOf("спорт"),
    "sports" to listOf("спорт"),
    "movie" to listOf("фильм", "кино"),
    "movies" to listOf("фильм", "кино"),
    "film" to listOf("фильм", "кино"),
    "music" to listOf("музык", "музыка"),
    "radio" to listOf("радио"),
    "kids" to listOf("детск", "детское"),
    "children" to listOf("детск", "детское"),
    "documentary" to listOf("документ", "познавател"),
    "science" to listOf("наук", "познавател"),
    "entertainment" to listOf("развлекател")
)

private val TV_SEARCH_CYRILLIC_TO_LATIN = mapOf(
    'а' to "a", 'б' to "b", 'в' to "v", 'г' to "g", 'д' to "d",
    'е' to "e", 'ё' to "yo", 'ж' to "zh", 'з' to "z", 'и' to "i",
    'й' to "y", 'к' to "k", 'л' to "l", 'м' to "m", 'н' to "n",
    'о' to "o", 'п' to "p", 'р' to "r", 'с' to "s", 'т' to "t",
    'у' to "u", 'ф' to "f", 'х' to "kh", 'ц' to "ts", 'ч' to "ch",
    'ш' to "sh", 'щ' to "shch", 'ъ' to "", 'ы' to "y", 'ь' to "",
    'э' to "e", 'ю' to "yu", 'я' to "ya"
)

private fun tvSearchFold(value: String): String = buildString {
    value.lowercase(Locale.ROOT).forEach { character ->
        append(TV_SEARCH_CYRILLIC_TO_LATIN[character] ?: character.toString())
    }
}

private fun tvHasCyrillic(value: String): Boolean =
    value.any { it.code in 0x0400..0x04FF }

private fun tvHasLatin(value: String): Boolean =
    value.any { it in 'a'..'z' || it in 'A'..'Z' }

private fun tvSearchFilter(items: List<StreamItem>, query: String): List<StreamItem> {
    val normalizedQuery = query.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
    if (normalizedQuery.isBlank()) return items

    val variants = linkedSetOf(normalizedQuery, tvSearchFold(normalizedQuery))
    TV_SEARCH_LANGUAGE_ALIASES.forEach { (english, russian) ->
        if (normalizedQuery.contains(english)) variants.addAll(russian)
        if (russian.any { normalizedQuery.contains(it) }) variants.add(english)
    }

    return items.filter { item ->
        listOf(item.name, item.groupTitle.orEmpty()).any { candidate ->
            variants.any { variant ->
                fuzzyMatch(variant, candidate) ||
                    fuzzyMatch(tvSearchFold(variant), tvSearchFold(candidate))
            }
        }
    }
}

private suspend fun scanTvV9(
    items: List<StreamItem>,
    repo: TvPlaylistRepositoryV8
): Map<String, AvailabilityStatus> = coroutineScope {
    val result = ConcurrentHashMap<String, AvailabilityStatus>()
    val semaphore = Semaphore(4)
    items.map { item ->
        launch(Dispatchers.IO) {
            semaphore.withPermit {
                result[item.url] = repo.checkAvailability(item.url)
            }
        }
    }.forEach { it.join() }
    result
}

@Composable
private fun rememberTvV9Network(): androidx.compose.runtime.State<Boolean> {
    val context = LocalContext.current
    val state = remember { androidx.compose.runtime.mutableStateOf(false) }

    DisposableEffect(Unit) {
        val cm = context.getSystemService(android.net.ConnectivityManager::class.java)
        fun online(): Boolean =
            cm.allNetworks.any { n ->
                cm.getNetworkCapabilities(n)?.hasCapability(
                    android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED
                ) == true
            }

        state.value = online()
        val callback = object : android.net.ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) { state.value = online() }
            override fun onLost(network: android.net.Network) { state.value = online() }
        }

        runCatching { cm.registerDefaultNetworkCallback(callback) }
        onDispose { runCatching { cm.unregisterNetworkCallback(callback) } }
    }

    return state
}


@Composable
private fun TvLoadingSplash(
    buffering: Boolean,
    bufferPercent: Int,
    waitingForNetwork: Boolean
) {
    var dots by remember { mutableIntStateOf(1) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(360L)
            dots = if (dots >= 3) 1 else dots + 1
        }
    }
    val transition = rememberInfiniteTransition(label = "tv-loading-squares-v46")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1800, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "tv-loading-assembly-v46"
    )
    Column(
        modifier = Modifier.widthIn(min = 104.dp, max = 148.dp).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Canvas(Modifier.size(48.dp)) {
            val count = 12
            val angleStep = Math.PI * 2.0 / count
            val swell = ((1.0 - kotlin.math.cos(phase * Math.PI * 2.0)) / 2.0).toFloat()
            val radius = size.minDimension * (0.12f + 0.30f * swell)
            val side = size.minDimension * (0.10f + 0.035f * (1f - swell))
            for (i in 0 until count) {
                val angle = angleStep * i
                val cx = size.width / 2f + kotlin.math.cos(angle).toFloat() * radius
                val cy = size.height / 2f + kotlin.math.sin(angle).toFloat() * radius
                val alpha = (0.45f + 0.55f * (i + 1).toFloat() / count).coerceIn(0.35f, 1f)
                drawRoundRect(
                    color = TvV9Red.copy(alpha = alpha),
                    topLeft = androidx.compose.ui.geometry.Offset(cx - side / 2f, cy - side / 2f),
                    size = androidx.compose.ui.geometry.Size(side, side),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(side * (0.12f + 0.38f * swell))
                )
            }
        }
        Text("Загрузка" + ".".repeat(dots), color = Color.White, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)
        if (buffering || bufferPercent >= 100) {
            LinearProgressIndicator(
                progress = { bufferPercent.coerceIn(0, 100) / 100f },
                modifier = Modifier.fillMaxWidth()
            )
            Text(text = "${bufferPercent.coerceIn(0, 100)}%", color = Color.LightGray, fontSize = 10.sp, maxLines = 1)
        }
    }
}
