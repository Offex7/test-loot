@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
    androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi::class
)
package com.offex7.streamhub

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.app.PictureInPictureParams
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.content.Intent
import android.widget.Toast
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AColor
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.hapticfeedback.LocalHapticFeedback
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Semaphore
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.random.Random
import com.radiotv.control.companion.CompanionConnectionStatus
import com.radiotv.control.companion.RadioTvCompanionClient
import com.radiotv.control.core.toAndroidKeyCode
import com.radiotv.control.ui.RemoteFeatureAction
import com.radiotv.control.ui.TvRemotePadScreen
import com.radiotv.control.ui.TvRemoteSettingsScreen
import com.radiotv.control.ui.TouchpadSurface
import com.radiotv.control.ui.RemoteSavedDeviceUi
import com.radiotv.control.ui.RemoteBluetoothDeviceUi
import com.radiotv.control.core.RemoteKey
import com.radiotv.control.core.RemoteStatus
import com.radiotv.control.core.AdbRemoteStatus
import com.radiotv.control.core.BluetoothHidStatus
import com.radiotv.control.core.VoiceInputStatus
import com.radiotv.control.core.AirMouseStatus
import com.radiotv.control.cast.CastMedia
import com.radiotv.control.cast.DlnaDevice

private val Red = Color(0xFFE53935)
private val Orange = Color(0xFFFF9800)
private val Pink = Color(0xFFFF4081)
private val Bg = Color(0xFF121212)
private val Panel = Color(0xFF1A1A1A)
private val PanelAlt = Color(0xFF232323)
private val Gray = Color(0xFF808080)

private const val TELEGRAM = "https://t.me/TvRadioOnline/170311"
private const val TELEGRAM_DONATION = "https://t.me/TvRadioOnline/170289"
private const val RECOMMEND_MESSAGE = """🎬 Прямой телеэфир и радиовещание без рекламы и подписок? 
Да, такое существует!

Делюсь с тобой приложением RadioTV 🔴

• Визуально — лаконичный минимализм, тёмная тема с яркими 
красными акцентами в интерфейсе. Всё сделано предельно просто: 
открываешь, выбираешь нужную телетрансляцию или радиостанцию 
и сразу смотришь или слушаешь. Никаких всплывающих рекламных 
баннеров и навязчивых подписок...

• Это настоящий «народный проект», который создаётся энтузиастами 
и навсегда останется бесплатным!

📱 Работает на Android 12 и новее.
👉 Переходи в официальную группу и скачивай: 
https://t.me/TvRadioOnline/1

P.S. Сообщение пересылаю лично — это не взлом и не автоматическая 
рассылка. Делюсь от себя, потому что проект реально крутой! 😉"""
private const val WALLET = "TCo8GJ3F5WAAQLq1GTvi5BY3r5acBw6pbX"
private const val RESTORE_WINDOW = 10 * 60 * 1000L
private const val PIN_REAUTH_WINDOW = 5 * 60 * 1000L
private const val ERROR_COOLDOWN = 5 * 60 * 1000L
private val APP_VERSION = BuildConfig.VERSION_NAME
val LocalEnergySaving = androidx.compose.runtime.staticCompositionLocalOf { false }

@Composable
private fun rememberSystemPowerSave(): Boolean {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(false) }
    DisposableEffect(context) {
        val pm = context.getSystemService(android.os.PowerManager::class.java)
        fun read() { enabled = pm?.isPowerSaveMode == true }
        read()
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED) read()
            }
        }
        androidx.core.content.ContextCompat.registerReceiver(
            context,
            receiver,
            android.content.IntentFilter(android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    return enabled
}
private val zoomByChannel = mutableMapOf<String, Float>()
private val logoHttpClient = OkHttpClient.Builder().connectTimeout(5, TimeUnit.SECONDS).readTimeout(5, TimeUnit.SECONDS).callTimeout(7, TimeUnit.SECONDS).build()
private fun shareText(
    context: Context,
    text: String,
    chooserTitle: String,
    showFailureToast: Boolean = true
): Boolean {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching {
        context.startActivity(chooser)
        true
    }.getOrElse {
        if (showFailureToast) {
            Toast.makeText(context, "Не удалось открыть меню «Поделиться»", Toast.LENGTH_LONG).show()
        }
        false
    }
}

private fun readNfcPayload(intent: Intent?): String? {
    if (intent?.action != NfcAdapter.ACTION_NDEF_DISCOVERED) return null
    val messages = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)
        ?.mapNotNull { it as? NdefMessage }
        .orEmpty()
    return messages.asSequence().flatMap { it.records.asSequence() }.mapNotNull { record ->
        when {
            record.tnf == NdefRecord.TNF_WELL_KNOWN && record.type.contentEquals(NdefRecord.RTD_URI) -> record.toUri()?.toString()
            record.tnf == NdefRecord.TNF_WELL_KNOWN && record.type.contentEquals(NdefRecord.RTD_TEXT) -> {
                val payload = record.payload
                if (payload.isEmpty()) null else {
                    val status = payload[0].toInt()
                    val languageLength = status and 0x3F
                    val offset = 1 + languageLength
                    if (offset > payload.size) null else {
                        val charset = if ((status and 0x80) == 0) Charsets.UTF_8 else Charsets.UTF_16
                        String(payload, offset, payload.size - offset, charset).trim().takeIf { it.isNotBlank() }
                    }
                }
            }
            else -> record.payload.toString(Charsets.UTF_8).trim().takeIf { it.isNotBlank() }
        }
    }.firstOrNull() ?: intent.data?.toString()
}

private val SleepOptions = listOf(
    5L to "5 м", 10L to "10 м", 15L to "15 м", 30L to "30 м", 60L to "1 ч", 120L to "2 ч",
    240L to "4 ч", 480L to "8 ч", 600L to "10 ч", 900L to "15 ч", 1440L to "24 ч", 2160L to "36 ч"
)

class MainActivity : FragmentActivity() {
    internal lateinit var companionClient: RadioTvCompanionClient
        private set
    internal lateinit var remoteRuntime: RemoteControlRuntime
        private set
    private var televisionDevice = false
    internal var safeModeStartup = false
    private var hasAutoRotateSensor = false
    internal var requestedSection by mutableStateOf<Section?>(null)
    internal var requestedRemotePad by mutableStateOf(false)
    internal var requestedNfcPayload by mutableStateOf<String?>(null)
    internal var requestedHolidayDate by mutableStateOf<String?>(null)
    internal var requestedHolidayName by mutableStateOf<String?>(null)

    companion object {
        const val EXTRA_WIDGET_SECTION = "widget_section"
        const val EXTRA_ACTION = "action"
        const val ACTION_OPEN_REMOTE = "OPEN_REMOTE"
        const val WIDGET_REMOTE_SECTION = "REMOTE"
    }

    private lateinit var store: SettingsStore
    private lateinit var tv: PlayerController
    private lateinit var radio: RadioMediaController
    internal var pipEnabled = true
    internal var tvViewing by mutableStateOf(false)
    internal var pipMode by mutableStateOf(false)
    internal var remotePadVisible by mutableStateOf(false)
    internal val isTelevisionDevice: Boolean get() = televisionDevice

    internal fun updateOrientationPolicy(
        pinLocked: Boolean,
        remoteTab: Boolean,
        remoteSettingsVisible: Boolean
    ) {
        val targetOrientation = when {
            pinLocked -> if (hasAutoRotateSensor) {
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            remoteTab && !remoteSettingsVisible ->
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            else -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        if (requestedOrientation != targetOrientation) requestedOrientation = targetOrientation
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val forceCleanLaunch = (application as? RadioTvApplication)?.consumeSafeModeRequest() == true
        safeModeStartup = forceCleanLaunch
        // Do not allow Compose to restore a stale selectedGroup or screen state in Safe Mode.
        super.onCreate(if (forceCleanLaunch) null else savedInstanceState)
        try {
            hasAutoRotateSensor = packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_SENSOR_ACCELEROMETER) ||
                packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_SENSOR_GYROSCOPE)
            televisionDevice = (getSystemService(Context.UI_MODE_SERVICE) as? android.app.UiModeManager)
                ?.currentModeType == android.content.res.Configuration.UI_MODE_TYPE_TELEVISION
            companionClient = RadioTvCompanionClient(applicationContext)
            remoteRuntime = RemoteControlRuntime(applicationContext)
            if (televisionDevice) {
                runCatching {
                    ContextCompat.startForegroundService(this, Intent(this, RadioTvCompanionService::class.java))
                }.onFailure { CrashLogger.logHandled("Companion foreground-service cold start failed", it) }
            }
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.statusBarColor = AColor.TRANSPARENT
            window.navigationBarColor = AColor.TRANSPARENT
            window.setNavigationBarDividerColor(AColor.TRANSPARENT)
            store = SettingsStore(applicationContext)
            val widgetSection = intent.getStringExtra(EXTRA_WIDGET_SECTION)
            requestedSection = if (forceCleanLaunch) null else when (widgetSection) {
                Section.RADIO.name -> Section.RADIO
                Section.TV.name -> Section.TV
                else -> null
            }
            requestedRemotePad = !forceCleanLaunch && isRemoteOpenIntent(intent)
            requestedNfcPayload = if (forceCleanLaunch) null else readNfcPayload(intent)
            requestedHolidayDate = if (forceCleanLaunch) null else intent.getStringExtra(HolidayManager.EXTRA_HOLIDAY_DATE)
            requestedHolidayName = if (forceCleanLaunch) null else intent.getStringExtra(HolidayManager.EXTRA_HOLIDAY_NAME)
            tv = PlayerController(applicationContext)
            radio = RadioMediaController(applicationContext)
            setContent { AppTheme(store) { App(store, tv, radio, this) } }
        } catch (error: Throwable) {
            showStartupRecovery(error)
        }
    }

    private fun showStartupRecovery(error: Throwable) {
        CrashLogger.logHandled("MainActivity cold-start initialization failed", error)
        runCatching {
            kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                SettingsStore(applicationContext).clearColdStartRestoreState()
            }
        }.onFailure { CrashLogger.logHandled("Could not clear failed cold-start state", it) }

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.Black) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Radio.TV запущено в режиме восстановления", color = Color.White, fontSize = 20.sp)
                        Text(
                            "Не удалось восстановить предыдущий сеанс. Выберите раздел для чистого запуска.",
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 12.dp, bottom = 20.dp)
                        )
                        Button(onClick = { openRecoverySection(Section.RADIO) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Радио")
                        }
                        Button(onClick = { openRecoverySection(Section.TV) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Телевизор")
                        }
                    }
                }
            }
        }
    }

    private fun openRecoverySection(section: Section) {
        startActivity(Intent(this, MainActivity::class.java).putExtra(EXTRA_WIDGET_SECTION, section.name))
        finish()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
    }

    override fun onResume() {
        super.onResume()
        if (::remoteRuntime.isInitialized && remotePadVisible) {
            val hasLocalNetworkAccess = Build.VERSION.SDK_INT < 37 ||
                checkSelfPermission("android.permission.ACCESS_LOCAL_NETWORK") == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (hasLocalNetworkAccess) {
                lifecycleScope.launch { runCatching { remoteRuntime.reconnectAfterResume() } }
            } else {
                LogExporter.log("Skipped Activity reconnect until ACCESS_LOCAL_NETWORK is granted")
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val widgetSection = intent.getStringExtra(EXTRA_WIDGET_SECTION)
        requestedSection = when (widgetSection) {
            Section.RADIO.name -> Section.RADIO
            Section.TV.name -> Section.TV
            else -> null
        }
        requestedRemotePad = isRemoteOpenIntent(intent)
        requestedNfcPayload = readNfcPayload(intent)
        requestedHolidayDate = intent.getStringExtra(HolidayManager.EXTRA_HOLIDAY_DATE)
        requestedHolidayName = intent.getStringExtra(HolidayManager.EXTRA_HOLIDAY_NAME)
    }

    private fun isRemoteOpenIntent(intent: Intent): Boolean =
        intent.getStringExtra(EXTRA_ACTION) == ACTION_OPEN_REMOTE ||
            intent.action == ACTION_OPEN_REMOTE ||
            intent.getStringExtra(EXTRA_WIDGET_SECTION) == WIDGET_REMOTE_SECTION

    override fun onStart() {
        super.onStart()
        if (::companionClient.isInitialized && !televisionDevice) {
            val hasLocalNetworkAccess = Build.VERSION.SDK_INT < 37 ||
                checkSelfPermission("android.permission.ACCESS_LOCAL_NETWORK") == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (hasLocalNetworkAccess) companionClient.resume()
            else LogExporter.log("Skipped Companion LAN resume until ACCESS_LOCAL_NETWORK is granted")
        }
    }

    override fun onStop() {
        if (::companionClient.isInitialized && !televisionDevice) companionClient.pause()
        lifecycleScope.launch { store.setLastExitTime(System.currentTimeMillis()) }
        super.onStop()
    }

    override fun onUserLeaveHint() {
        if (tvViewing && pipEnabled && Build.VERSION.SDK_INT >= 26 && !isInPictureInPictureMode) {
            enterPictureInPictureMode(
                PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9)).build()
            )
        }
        super.onUserLeaveHint()
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: android.content.res.Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        pipMode = isInPictureInPictureMode
    }

    override fun onDestroy() {
        if (::companionClient.isInitialized) companionClient.close()
        if (::remoteRuntime.isInitialized) remoteRuntime.close()
        tv.release()
        radio.release()
        super.onDestroy()
    }
}

@Composable
private fun AppTheme(store: SettingsStore, content: @Composable () -> Unit) {
    val systemPowerSave = rememberSystemPowerSave()
    val energyMode by store.energySavingModeFlow().collectAsState(initial = "OFF")
    val energySaving = energyMode == "ON" || (energyMode == "AUTO" && systemPowerSave)
    val bg = if (energySaving) Color.Black else Bg
    MaterialTheme(
        colorScheme = androidx.compose.material3.darkColorScheme(
            primary = Red,
            secondary = Red,
            background = bg,
            surface = if (energySaving) Color.Black else Panel,
            surfaceVariant = if (energySaving) Color(0xFF101010) else PanelAlt
        )
    ) {
        androidx.compose.runtime.CompositionLocalProvider(LocalEnergySaving provides energySaving) {
            content()
        }
    }
}

@Composable
private fun App(
    store: SettingsStore,
    tv: PlayerController,
    radio: RadioMediaController,
    activity: MainActivity
) {
    val scope = rememberCoroutineScope()
    val companionStatus by activity.companionClient.status.collectAsState()
    val appContext = LocalContext.current.applicationContext
    val energySaving = LocalEnergySaving.current
    val hapticsEnabled by store.hapticsFlow().collectAsState(true)
    val soundEnabled by store.soundFeedbackFlow().collectAsState(true)
    val notificationsEnabled by store.notificationsEnabledFlow().collectAsState(true)
    val holidayNotificationsEnabled by store.holidayNotificationsEnabledFlow().collectAsState(true)
    val remoteConnectionMethod by store.remoteConnectionMethodFlow().collectAsState("auto")
    val autoStartEnabled by store.autoStartFlow().collectAsState(true)
    val pinStore = remember(appContext) { PinSecurityStore(appContext) }
    var pinUnlocked by rememberSaveable { mutableStateOf(!pinStore.isEnabled()) }
    val appConfiguration = LocalConfiguration.current
    val appOrientation = appConfiguration.orientation
    var lastAppOrientation by rememberSaveable { mutableIntStateOf(appOrientation) }

    suspend fun refreshPinReauth() {
        if (!pinStore.isEnabled()) return
        val lastExit = store.lastExitTime()
        if (lastExit > 0L && System.currentTimeMillis() - lastExit >= PIN_REAUTH_WINDOW) {
            pinUnlocked = false
        }
    }

    LaunchedEffect(Unit) { refreshPinReauth() }

    DisposableEffect(activity, pinStore) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START) {
                scope.launch { refreshPinReauth() }
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(appOrientation) {
        if (lastAppOrientation != appOrientation) {
            InteractionFeedback.vibrate(appContext, hapticsEnabled, 45L, 135)
            lastAppOrientation = appOrientation
        }
    }
    DisposableEffect(autoStartEnabled, activity.tvViewing) {
        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                val active = activity.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED)
                if (active && (autoStartEnabled || activity.tvViewing)) {
                    activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    handler.postDelayed(this, 8_000L)
                } else {
                    activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
        }
        runnable.run()
        onDispose {
            handler.removeCallbacks(runnable)
            if (!activity.tvViewing) {
                activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }
    SideEffect {
        if (!pinUnlocked) {
            activity.updateOrientationPolicy(
                pinLocked = true,
                remoteTab = false,
                remoteSettingsVisible = false
            )
            activity.remotePadVisible = false
        }
    }
    if (!pinUnlocked) {
        PinGate(activity = activity, store = pinStore, onUnlocked = { pinUnlocked = true })
        return
    }
    val radioTimerStore = remember(appContext) { RadioTimerStore(appContext) }
    var notification by rememberSaveable { mutableStateOf<String?>(null) }
    var notificationDuration by remember { mutableLongStateOf(5000L) }
    var notificationToken by remember { mutableLongStateOf(0L) }
    // Explicit initial route for a widget/deep-link launch; this app uses Compose screen state, not NavHost.
    val launchRemoteImmediately = activity.requestedRemotePad
    var section by rememberSaveable { mutableStateOf<Section?>(null) }
    var remoteTab by rememberSaveable { mutableStateOf(activity.requestedRemotePad) }
    var remoteSettingsVisible by rememberSaveable { mutableStateOf(false) }
    var remoteAutoSearching by remember { mutableStateOf(false) }
    var wifiRequiredDialog by rememberSaveable { mutableStateOf(false) }
    SideEffect {
        val activeRemoteTab = remoteTab && section == null
        activity.remotePadVisible = activeRemoteTab
        activity.updateOrientationPolicy(
            pinLocked = false,
            remoteTab = activeRemoteTab,
            remoteSettingsVisible = remoteSettingsVisible
        )
    }
    var remoteHost by rememberSaveable { mutableStateOf(activity.remoteRuntime.savedHost) }
    var remotePairingCode by rememberSaveable { mutableStateOf("") }
    var remoteConnectionMessage by rememberSaveable { mutableStateOf("Нет соединения") }
    var touchpadDialog by rememberSaveable { mutableStateOf(false) }
    var castMedia by remember { mutableStateOf<CastMedia?>(null) }
    var castDevices by remember { mutableStateOf<List<DlnaDevice>>(emptyList()) }
    var castLoading by remember { mutableStateOf(false) }
    val remoteV2Status by activity.remoteRuntime.remoteV2.status.collectAsState()
    val remoteAdbStatus by activity.remoteRuntime.adb.status.collectAsState()
    val remoteBluetoothStatus by activity.remoteRuntime.bluetooth.status.collectAsState()
    val remoteAirMouseStatus by activity.remoteRuntime.airMouse.status.collectAsState()
    val remoteVoiceStatus by activity.remoteRuntime.voice.status.collectAsState()
    var remoteKeyboardVisible by rememberSaveable { mutableStateOf(false) }
    var remoteTextInput by rememberSaveable { mutableStateOf("") }
    var remoteSavedDevices by remember { mutableStateOf(activity.remoteRuntime.savedDevices()) }
    var remoteBondedDevices by remember { mutableStateOf(emptyList<com.radiotv.control.core.BluetoothRemoteDevice>()) }
    val remoteTextHistory by store.remoteTextHistoryFlow().collectAsState(emptyList())
    val remoteKeyboardFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val remoteKeyboardImeVisible =
        WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0
    var remoteKeyboardImeWasVisible by remember { mutableStateOf(false) }
    LaunchedEffect(remoteKeyboardVisible, remoteKeyboardImeVisible) {
        if (!remoteKeyboardVisible) {
            remoteKeyboardImeWasVisible = false
        } else if (remoteKeyboardImeVisible) {
            remoteKeyboardImeWasVisible = true
        } else if (remoteKeyboardImeWasVisible) {
            // Android's IME may consume Back before Compose receives it.
            remoteKeyboardImeWasVisible = false
            remoteKeyboardVisible = false
        }
    }
    var activeSpeechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    var pendingSearchVoiceCallbacks by remember {
        mutableStateOf<Pair<(String) -> Unit, (String) -> Unit>?>(null)
    }
    var searchSpeechIdleJob by remember { mutableStateOf<Job?>(null) }
    var remoteSpeechActive by remember { mutableStateOf(false) }
    var remoteSpeechTranscript by rememberSaveable { mutableStateOf("") }
    var pendingRemoteSpeechStart by remember { mutableStateOf(false) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var disclaimer by rememberSaveable { mutableStateOf(false) }
    var disclaimerCheckComplete by remember { mutableStateOf(false) }
    var holidayQueue by remember { mutableStateOf(emptyList<HolidayOccurrence>()) }
    var holidayRefreshToken by remember { mutableIntStateOf(0) }
    val holidayNotificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        LogExporter.log("Holiday notifications permission result: " + granted)
        if (granted) {
            scope.launch { runCatching { HolidayManager.scheduleNextAlarm(appContext) } }
        }
    }


    DisposableEffect(activity) {
        val holidayObserver = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START) holidayRefreshToken++
        }
        activity.lifecycle.addObserver(holidayObserver)
        onDispose { activity.lifecycle.removeObserver(holidayObserver) }
    }

    var exit by rememberSaveable { mutableStateOf(false) }
    var quickLockSetup by rememberSaveable { mutableStateOf(false) }
    var restore by remember { mutableStateOf<StreamItem?>(null) }
    var pip by remember { mutableStateOf(true) }
    var sleepUntil by remember { mutableLongStateOf(0L) }
    var sleepRemaining by remember { mutableLongStateOf(0L) }
    var sleepMinutes by remember { mutableLongStateOf(0L) }
    var sleepWarningFor by remember { mutableLongStateOf(0L) }
    var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var updateDownloading by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableFloatStateOf(0f) }
    var updateDownloadedBytes by remember { mutableLongStateOf(0L) }
    var updateTotalBytes by remember { mutableStateOf<Long?>(null) }
    var updateDownloadControl by remember { mutableStateOf<UpdateDownloadControl?>(null) }
    var updateDownloadJob by remember { mutableStateOf<Job?>(null) }
    var updateDownloadPaused by remember { mutableStateOf(false) }

    LaunchedEffect(notificationsEnabled) {
        if (!notificationsEnabled) notification = null
    }

    LaunchedEffect(holidayNotificationsEnabled) {
        if (holidayNotificationsEnabled) runCatching { HolidayManager.scheduleNextAlarm(appContext) }
        else {
            HolidayManager.cancelAlarm(appContext)
            holidayQueue = emptyList()
        }
    }

    // Android 13+ requires a runtime notification grant. Defer the prompt until the first-run
    // disclaimer has been dismissed so the two system/app dialogs never overlap.
    LaunchedEffect(holidayNotificationsEnabled, disclaimerCheckComplete, disclaimer) {
        if (
            holidayNotificationsEnabled &&
            disclaimerCheckComplete &&
            !disclaimer &&
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            val prefs = appContext.getSharedPreferences("holiday_schedule_v1", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("post_notifications_permission_requested", false)) {
                prefs.edit().putBoolean("post_notifications_permission_requested", true).apply()
                holidayNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(
        holidayNotificationsEnabled, disclaimerCheckComplete, disclaimer, settings, pinUnlocked, holidayRefreshToken,
        activity.requestedHolidayDate, activity.requestedHolidayName
    ) {
        if (!holidayNotificationsEnabled || !disclaimerCheckComplete || disclaimer || settings || !pinUnlocked) return@LaunchedEffect
        val requestedDate = activity.requestedHolidayDate
        if (!requestedDate.isNullOrBlank()) {
            val day = runCatching { java.time.LocalDate.parse(requestedDate) }.getOrNull()
            val events = day?.let { HolidayManager.holidaysOn(appContext, it) }.orEmpty()
            val selected = events.firstOrNull { it.holiday.name == activity.requestedHolidayName }
            holidayQueue = if (selected != null) listOf(selected) + events.filterNot { it == selected } else events
            activity.requestedHolidayDate = null
            activity.requestedHolidayName = null
        } else if (holidayQueue.isEmpty()) {
            holidayQueue = HolidayManager.pendingToday(appContext)
        }
    }

    DisposableEffect(activity, settings, disclaimer) {
        if (settings || disclaimer) {
            activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose { activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE) }
    }
    fun notify(message: String, durationMs: Long = 5000L) {
        if (!notificationsEnabled) return
        notification = message
        notificationDuration = durationMs.coerceAtLeast(250L)
        notificationToken += 1L
    }

    var pendingLocalNetworkAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val initialLocalNetworkPermissionGranted = remember(appContext) {
        Build.VERSION.SDK_INT < 37 ||
            ContextCompat.checkSelfPermission(
                appContext,
                "android.permission.ACCESS_LOCAL_NETWORK"
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }
    var localNetworkPermissionGranted by remember {
        mutableStateOf(initialLocalNetworkPermissionGranted)
    }
    var localNetworkPermissionRequested by rememberSaveable {
        mutableStateOf(Build.VERSION.SDK_INT >= 37 && initialLocalNetworkPermissionGranted)
    }
    var localNetworkDenied by rememberSaveable { mutableStateOf(false) }
    var localNetworkExplanationVisible by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(activity, localNetworkPermissionRequested) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && localNetworkPermissionRequested) {
                val granted = Build.VERSION.SDK_INT < 37 ||
                    ContextCompat.checkSelfPermission(
                        appContext,
                        "android.permission.ACCESS_LOCAL_NETWORK"
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                localNetworkPermissionGranted = granted
                localNetworkDenied = !granted
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }

    val localNetworkPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pendingAction = pendingLocalNetworkAction
        pendingLocalNetworkAction = null
        localNetworkPermissionGranted = granted
        localNetworkPermissionRequested = true
        if (granted) {
            localNetworkDenied = false
            LogExporter.log("Android 17 local-network permission granted")
            pendingAction?.invoke()
        } else {
            localNetworkDenied = true
            LogExporter.log("Android 17 local-network permission denied; LAN action skipped")
            notify("Нет доступа к сети. Разрешите в настройках", 6000L)
        }
    }

    fun hasLocalNetworkPermissionNow(): Boolean =
        Build.VERSION.SDK_INT < 37 ||
            ContextCompat.checkSelfPermission(
                appContext,
                "android.permission.ACCESS_LOCAL_NETWORK"
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

    fun withLocalNetworkPermission(action: () -> Unit) {
        if (hasLocalNetworkPermissionNow()) {
            localNetworkPermissionGranted = true
            localNetworkDenied = false
            action()
            return
        }
        localNetworkPermissionGranted = false
        pendingLocalNetworkAction = action
        localNetworkExplanationVisible = true
        LogExporter.log("Showing local-network rationale before the Android 17 permission request")
    }

    fun withRemoteNetworkPermission(action: () -> Unit) {
        // Bluetooth permission group grants are reflected by the same ACCESS_LOCAL_NETWORK check.
        // Don't bypass this check: a remote key may still be routed over Wi-Fi or Companion.
        withLocalNetworkPermission(action)
    }

    LaunchedEffect(activity.requestedNfcPayload, pinUnlocked) {
        val payload = activity.requestedNfcPayload ?: return@LaunchedEffect
        if (!pinUnlocked) return@LaunchedEffect
        val normalized = payload.lowercase(Locale.ROOT)
        val stationIndex = RADIO_STATIONS.indexOfFirst { station ->
            normalized.contains(station.name.lowercase(Locale.ROOT)) ||
                normalized.contains(station.url.lowercase(Locale.ROOT))
        }
        if (stationIndex >= 0) {
            val station = RADIO_STATIONS[stationIndex]
            tv.stop()
            remoteTab = false
            section = Section.RADIO
            settings = false
            scope.launch {
                radio.play(stationIndex)
                store.setSection(Section.RADIO)
                store.saveLastStream(Section.RADIO, station)
            }
            notify("NFC: запускаю " + station.name)
        } else {
            notify("На NFC-метке не найдено название радиостанции")
        }
        activity.requestedNfcPayload = null
    }

    fun refreshRemoteDevices() {
        remoteSavedDevices = activity.remoteRuntime.savedDevices()
        remoteBondedDevices = runCatching { activity.remoteRuntime.bondedBluetoothDevices() }.getOrDefault(emptyList())
    }

    LaunchedEffect(activity.requestedRemotePad) {
        if (activity.requestedRemotePad) {
            section = null
            remoteSettingsVisible = false
            remoteTab = true
            activity.requestedRemotePad = false
        }
    }

    fun performRemoteAutoSearch() {
        if (remoteAutoSearching) return
        activity.companionClient.resume()
        remoteAutoSearching = true
        remoteConnectionMessage = "Поиск телевизоров в локальной сети…"
        LogExporter.log("Remote auto-search started; 10-second discovery window")
        scope.launch {
            val startedAt = android.os.SystemClock.elapsedRealtime()
            try {
                val result = runCatching {
                    kotlinx.coroutines.withTimeoutOrNull(10_000L) {
                        activity.remoteRuntime.autoConnect()
                    }
                }.getOrElse { it.message ?: "Не удалось выполнить поиск телевизоров." }

                val targetFound =
                    activity.remoteRuntime.remoteV2.status.value is RemoteStatus.Connected ||
                    activity.remoteRuntime.remoteV2.status.value is RemoteStatus.AwaitingCode ||
                    activity.remoteRuntime.adb.status.value is AdbRemoteStatus.Connected ||
                    activity.remoteRuntime.bluetooth.status.value is BluetoothHidStatus.Connected ||
                    companionStatus is CompanionConnectionStatus.Connected

                if (targetFound) {
                    remoteConnectionMessage = result ?: "Телевизор найден. Завершите сопряжение."
                    LogExporter.log("Remote auto-search finished: TV found")
                } else {
                    val remaining = (10_000L - (android.os.SystemClock.elapsedRealtime() - startedAt)).coerceAtLeast(0L)
                    if (remaining > 0L) delay(remaining)
                    remoteConnectionMessage = "Телевизор не найден. Проверьте, что вы в одной Wi-Fi сети, или возможно телевизор использует старый протокол подключения"
                    LogExporter.log("Remote auto-search timed out: no compatible TV found")
                }
                refreshRemoteDevices()
                notify(remoteConnectionMessage, 5000L)
            } finally {
                remoteAutoSearching = false
            }
        }
    }

    fun hasWifiOrEthernetDiscoveryTransport(): Boolean {
        val manager = appContext.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    fun startRemoteAutoSearch() {
        if (!hasWifiOrEthernetDiscoveryTransport()) {
            wifiRequiredDialog = true
            return
        }
        withLocalNetworkPermission { performRemoteAutoSearch() }
    }

    fun startSystemSpeechInput(
        onRecognized: ((String) -> Unit)? = null,
        onPartial: ((String) -> Unit)? = null
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext) || !appContext.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_MICROPHONE)) {
            remoteSpeechActive = false
            remoteSpeechTranscript = ""
            onRecognized?.invoke("")
            onPartial?.invoke("")
            Toast.makeText(appContext, "Микрофон или системное распознавание речи недоступны.", Toast.LENGTH_LONG).show()
            return
        }
        runCatching {
            activeSpeechRecognizer?.let { runCatching { it.cancel() }; runCatching { it.destroy() } }
            searchSpeechIdleJob?.cancel()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            activeSpeechRecognizer = recognizer
            val isRemoteDictation = onRecognized == null && onPartial == null
            if (isRemoteDictation) {
                remoteSpeechTranscript = ""
                remoteSpeechActive = true
            }

            fun restartSearchSilenceTimer() {
                searchSpeechIdleJob?.cancel()
                val idleTimeoutMs = if (isRemoteDictation) 15_000L else 4_000L
                searchSpeechIdleJob = scope.launch {
                    delay(idleTimeoutMs)
                    if (activeSpeechRecognizer === recognizer) {
                        // Ask for final recognition first; a short grace period prevents dropping it.
                        runCatching { recognizer.stopListening() }
                        delay(800L)
                        if (activeSpeechRecognizer === recognizer) {
                            activeSpeechRecognizer = null
                            if (isRemoteDictation) {
                                remoteSpeechActive = false
                                val transcript = remoteSpeechTranscript
                                if (transcript.isNotBlank()) {
                                    scope.launch {
                                        delay(650L)
                                        if (remoteSpeechTranscript == transcript) remoteSpeechTranscript = ""
                                    }
                                }
                            }
                            onRecognized?.invoke("")
                            onPartial?.invoke("")
                            LogExporter.log("Voice input: ${idleTimeoutMs / 1000L} seconds of silence; closing voice UI")
                            runCatching { recognizer.cancel() }
                            runCatching { recognizer.destroy() }
                        }
                    }
                }
            }

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    if (isRemoteDictation) remoteSpeechActive = true
                    restartSearchSilenceTimer()
                }
                override fun onBeginningOfSpeech() { restartSearchSilenceTimer() }
                override fun onRmsChanged(rmsdB: Float) {
                    // Keep the four-second silence timer alive while actual voice is reaching the recognizer.
                    if (rmsdB > 2f) restartSearchSilenceTimer()
                }
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() { restartSearchSilenceTimer() }
                override fun onPartialResults(partialResults: Bundle?) {
                    if (activeSpeechRecognizer !== recognizer) return
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim().orEmpty()
                    if (partial.isNotBlank()) {
                        if (onPartial != null) onPartial(partial)
                        else if (isRemoteDictation) remoteSpeechTranscript = partial
                        // Reset the four-second inactivity deadline after every new word/phrase.
                        restartSearchSilenceTimer()
                    }
                }
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
                override fun onResults(results: Bundle?) {
                    if (activeSpeechRecognizer !== recognizer) return
                    searchSpeechIdleJob?.cancel()
                    searchSpeechIdleJob = null
                    val recognized = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim().orEmpty()
                    activeSpeechRecognizer = null
                    runCatching { recognizer.destroy() }
                    if (recognized.isBlank()) {
                        if (isRemoteDictation) {
                            remoteSpeechActive = false
                            scope.launch { delay(650L); remoteSpeechTranscript = "" }
                        }
                        onRecognized?.invoke("")
                        onPartial?.invoke("")
                    } else if (onRecognized != null) {
                        // Render the final transcript first, then fade the TV voice popup.
                        onRecognized(recognized)
                        scope.launch {
                            delay(1_500L)
                            onRecognized("")
                        }
                    } else {
                        remoteSpeechActive = true
                        remoteSpeechTranscript = recognized
                        remoteTextInput = recognized
                        withRemoteNetworkPermission {
                            scope.launch {
                            // Keep the final transcript visible while text is delivered to the TV.
                            delay(1_000L)
                            runCatching { activity.remoteRuntime.sendText(recognized) }
                                .recoverCatching {
                                    if (companionStatus is CompanionConnectionStatus.Connected) activity.companionClient.sendText(recognized)
                                    else throw it
                                }
                                .onSuccess {
                                    store.rememberRemoteText(recognized)
                                    remoteKeyboardVisible = false
                                    keyboardController?.hide()
                                    notify("Голосовой текст отправлен", 2500L)
                                }
                                .onFailure { notify(it.message ?: "Не удалось отправить распознанный текст", 3500L) }
                            remoteSpeechActive = false
                            delay(650L)
                            if (remoteSpeechTranscript == recognized) remoteSpeechTranscript = ""
                            }
                        }
                    }
                }
                override fun onError(error: Int) {
                    if (activeSpeechRecognizer !== recognizer) return
                    searchSpeechIdleJob?.cancel()
                    searchSpeechIdleJob = null
                    if (isRemoteDictation) {
                        remoteSpeechActive = false
                        val transcript = remoteSpeechTranscript
                        scope.launch { delay(1_000L); if (remoteSpeechTranscript == transcript) remoteSpeechTranscript = "" }
                    }
                    activeSpeechRecognizer?.let { runCatching { it.destroy() } }
                    activeSpeechRecognizer = null
                    onRecognized?.invoke("")
                    onPartial?.invoke("")
                }
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, onRecognized != null || onPartial != null || isRemoteDictation)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, if (isRemoteDictation) 15_000 else 4_000)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, if (isRemoteDictation) 15_000 else 4_000)
            }
            recognizer.startListening(intent)
            LogExporter.log(if (onRecognized != null || onPartial != null) "TV voice search recognizer started" else "Remote text dictation started")
        }.onFailure {
            remoteSpeechActive = false
            remoteSpeechTranscript = ""
            searchSpeechIdleJob?.cancel()
            searchSpeechIdleJob = null
            activeSpeechRecognizer?.let { runCatching { it.destroy() } }
            activeSpeechRecognizer = null
            onRecognized?.invoke("")
            onPartial?.invoke("")
            notify(it.message ?: "Не удалось запустить распознавание речи.", 3500L)
        }
    }

    DisposableEffect(activity) {
        onDispose {
            searchSpeechIdleJob?.cancel()
            searchSpeechIdleJob = null
            activeSpeechRecognizer?.let { runCatching { it.cancel() }; runCatching { it.destroy() } }
            activeSpeechRecognizer = null
        }
    }

    val microphonePermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val callbacks = pendingSearchVoiceCallbacks
        pendingSearchVoiceCallbacks = null
        if (granted) {
            if (callbacks != null) {
                startSystemSpeechInput(
                    onRecognized = callbacks.second,
                    onPartial = callbacks.first
                )
            } else if (pendingRemoteSpeechStart) {
                pendingRemoteSpeechStart = false
                startSystemSpeechInput()
            }
        } else {
            pendingRemoteSpeechStart = false
            callbacks?.second?.invoke("")
            callbacks?.first?.invoke("")
            notify("Для голосового ввода нужно разрешение на микрофон", 3000L)
        }
    }
    fun startSearchVoiceInput(
        onPartial: (String) -> Unit,
        onResult: (String) -> Unit
    ) {
        val granted = ContextCompat.checkSelfPermission(appContext, Manifest.permission.RECORD_AUDIO) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        if (granted) {
            startSystemSpeechInput(onRecognized = onResult, onPartial = onPartial)
        } else {
            pendingSearchVoiceCallbacks = onPartial to onResult
            microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    fun stopSystemSpeechInput() {
        searchSpeechIdleJob?.cancel()
        searchSpeechIdleJob = null
        pendingSearchVoiceCallbacks = null
        pendingRemoteSpeechStart = false
        activeSpeechRecognizer?.let {
            runCatching { it.cancel() }
            runCatching { it.destroy() }
        }
        activeSpeechRecognizer = null
        remoteSpeechActive = false
        remoteSpeechTranscript = ""
    }

    fun bluetoothPermissionsGranted(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || listOf(
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_ADVERTISE
        ).all { permission ->
            ContextCompat.checkSelfPermission(appContext, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }

    @Suppress("MissingPermission")
    fun currentBluetoothAdapter(): BluetoothAdapter? = runCatching {
        (appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
            ?: BluetoothAdapter.getDefaultAdapter()
    }.getOrNull()

    @Suppress("MissingPermission")
    fun startBluetoothHidAfterChecks() {
        if (!bluetoothPermissionsGranted()) {
            notify("Ошибка Bluetooth: не выданы разрешения «Устройства поблизости».", 4000L)
            return
        }
        val adapter = currentBluetoothAdapter()
        if (adapter == null) {
            notify("Ошибка Bluetooth: адаптер не найден на этом устройстве.", 4000L)
            return
        }
        val enabled = runCatching { adapter.isEnabled }.getOrElse {
            notify("Ошибка Bluetooth: нет доступа к состоянию адаптера.", 4000L)
            return
        }
        if (!enabled) {
            notify("Ошибка Bluetooth: адаптер выключен. Включите Bluetooth и повторите запуск.", 4000L)
            return
        }
        runCatching { activity.remoteRuntime.startBluetoothHid() }
            .onSuccess {
                refreshRemoteDevices()
                notify("Запрос Bluetooth HID отправлен. Подключение подтвердится после сопряжения с телевизором.", 4500L)
            }
            .onFailure { notify("Ошибка Bluetooth HID: " + (it.message ?: "не удалось запустить профиль"), 4500L) }
    }

    val bluetoothEnableLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val adapter = currentBluetoothAdapter()
        val enabled = bluetoothPermissionsGranted() && runCatching { adapter?.isEnabled == true }.getOrDefault(false)
        if (result.resultCode == android.app.Activity.RESULT_OK && enabled) {
            startBluetoothHidAfterChecks()
        } else if (enabled) {
            startBluetoothHidAfterChecks()
        } else {
            notify("Ошибка Bluetooth: включение отменено или адаптер остался выключен.", 4000L)
        }
    }

    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.all { it } && bluetoothPermissionsGranted()) {
            LogExporter.log("Bluetooth runtime permissions granted")
            val adapter = currentBluetoothAdapter()
            when {
                adapter == null -> notify("Ошибка Bluetooth: адаптер не найден на этом устройстве.", 4000L)
                runCatching { adapter.isEnabled }.getOrDefault(false) -> startBluetoothHidAfterChecks()
                else -> bluetoothEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            }
        } else {
            LogExporter.log("Bluetooth runtime permission request denied")
            val missing = listOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)
                .filter { ContextCompat.checkSelfPermission(appContext, it) != android.content.pm.PackageManager.PERMISSION_GRANTED }
            val permanentlyDenied = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                missing.any { !activity.shouldShowRequestPermissionRationale(it) }
            val message = if (permanentlyDenied) {
                "Разрешение Bluetooth заблокировано Android. Откройте Настройки приложения → Разрешения → Устройства поблизости и включите доступ."
            } else {
                "Разрешение Bluetooth отклонено. Нажмите вкладку Bluetooth ещё раз, чтобы повторить системный запрос."
            }
            notify(message, 5000L)
        }
    }
    val castFilePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { appContext.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            withLocalNetworkPermission {
                scope.launch {
                    castLoading = true
                    runCatching {
                        val media = activity.remoteRuntime.shareLocalMedia(uri)
                        val devices = activity.remoteRuntime.discoverCastDevices()
                        media to devices
                    }.onSuccess { result -> castMedia = result.first; castDevices = result.second }
                        .onFailure { notify(it.message ?: "Не удалось подготовить DLNA Cast", 4000L) }
                    castLoading = false
                }
            }
        }
    }

    fun sendRemoteText(text: String) {
        val normalized = text.trim()
        if (normalized.isEmpty()) { notify("Введите текст"); return }
        withRemoteNetworkPermission {
            scope.launch {
                runCatching { activity.remoteRuntime.sendText(normalized) }
                    .recoverCatching {
                        if (companionStatus is CompanionConnectionStatus.Connected) activity.companionClient.sendText(normalized)
                        else throw it
                    }
                    .onSuccess {
                        store.rememberRemoteText(normalized)
                        remoteKeyboardVisible = false
                        keyboardController?.hide()
                        remoteTextInput = ""
                        notify("Текст отправлен", 2000L)
                    }
                    .onFailure { notify(it.message ?: "Не удалось отправить текст", 3000L) }
            }
        }
    }

    val remoteKeyboardSuggestions = remember(remoteTextHistory) {
        remoteTextHistory.map { query ->
            val firstWord = query.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
            if (firstWord.length < 4) query.take(10) else firstWord
        }.distinct().take(3)
    }

    fun prepareBluetoothMode() {
        if (!bluetoothPermissionsGranted()) {
            LogExporter.log("Bluetooth tab opened without runtime permission; requesting again")
            bluetoothPermissionLauncher.launch(
                arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)
            )
            return
        }
        val adapter = currentBluetoothAdapter()
        if (adapter == null) {
            notify("Ошибка Bluetooth: адаптер не найден на этом устройстве.", 4000L)
            return
        }
        val enabled = runCatching { adapter.isEnabled }.getOrElse {
            notify("Ошибка Bluetooth: нет доступа к состоянию адаптера.", 4000L)
            return
        }
        if (!enabled) {
            bluetoothEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            return
        }
        startBluetoothHidAfterChecks()
    }

    fun sendRemoteLaunch(packageName: String) {
        withRemoteNetworkPermission {
            scope.launch {
                runCatching { activity.remoteRuntime.launchApp(packageName) }
                    .recoverCatching {
                        if (companionStatus is CompanionConnectionStatus.Connected) activity.companionClient.launchApp(packageName)
                        else throw it
                    }
                    .onFailure { notify(it.message ?: "Не удалось запустить приложение на ТВ", 3000L) }
            }
        }
    }

    LaunchedEffect(remoteTab) {
        if (!remoteTab) return@LaunchedEffect
        val hasLocalNetworkAccess = Build.VERSION.SDK_INT < 37 ||
            ContextCompat.checkSelfPermission(
                appContext,
                "android.permission.ACCESS_LOCAL_NETWORK"
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (hasLocalNetworkAccess) {
            activity.companionClient.resume()
            val result = runCatching { activity.remoteRuntime.reconnectAfterResume() }.getOrNull()
            if (!result.isNullOrBlank()) remoteConnectionMessage = result
        } else {
            LogExporter.log("Skipped Companion resume and remote auto-reconnect until ACCESS_LOCAL_NETWORK is granted")
        }
        refreshRemoteDevices()
    }

    LaunchedEffect(companionStatus) {
        val connected = companionStatus as? CompanionConnectionStatus.Connected ?: return@LaunchedEffect
        activity.remoteRuntime.rememberCompanionDevice(connected.host, connected.serviceName)
        remoteSavedDevices = activity.remoteRuntime.savedDevices()
    }

    LaunchedEffect(remoteTab, remoteSettingsVisible, remoteConnectionMethod) {
        if (remoteTab && remoteSettingsVisible) refreshRemoteDevices()
    }

    LaunchedEffect(remoteKeyboardVisible) {
        if (remoteKeyboardVisible) {
            delay(180L)
            runCatching { remoteKeyboardFocusRequester.requestFocus() }
            delay(60L)
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    LaunchedEffect(notificationToken) {
        if (notification == null || notificationToken == 0L) return@LaunchedEffect
        val token = notificationToken
        delay(notificationDuration)
        if (token == notificationToken) notification = null
    }

    LaunchedEffect(section, settings) {
        val trackedSections = if (settings) {
            listOf(Section.TV, Section.RADIO)
        } else {
            listOfNotNull(section)
        }
        if (trackedSections.isEmpty()) return@LaunchedEffect
        coroutineScope {
            trackedSections.forEach { target ->
                launch {
                    when (target) {
                        Section.TV -> UsageTicker(
                            store = store,
                            section = Section.TV,
                            channelIdProvider = { tv.activeChannelId.value },
                            activeProvider = { tv.isPlaying.value }
                        ).run()
                        Section.RADIO -> UsageTicker(
                            store = store,
                            section = Section.RADIO,
                            channelIdProvider = { RADIO_STATIONS.getOrNull(radio.currentIndex.value)?.name },
                            activeProvider = { radio.isPlaying.value && radio.currentIndex.value >= 0 }
                        ).run()
                    }
                }
            }
        }
    }

    LaunchedEffect(activity.requestedSection, pinUnlocked) {
        val requested = activity.requestedSection ?: return@LaunchedEffect
        if (!pinUnlocked) return@LaunchedEffect
        tv.stop()
        radio.stop()
        activity.tvViewing = false
        section = requested
        settings = false
        disclaimer = false
        restore = null
        scope.launch { store.setSection(requested) }
        activity.requestedSection = null
    }

    LaunchedEffect(Unit) {
        try {
            if (!store.disclaimerShown()) {
                disclaimer = true
                store.setDisclaimerShown(true)
            }
        } catch (error: Throwable) {
            CrashLogger.logHandled("First-run DataStore restoration failed", error)
        } finally {
            disclaimerCheckComplete = true
        }
    }

    LaunchedEffect(Unit) {
        delay(250L)
        val powerManager = appContext.getSystemService(android.os.PowerManager::class.java)
        val activityManager = appContext.getSystemService(android.app.ActivityManager::class.java)
        val ignoringBatteryOptimizations = runCatching {
            powerManager?.isIgnoringBatteryOptimizations(appContext.packageName)
        }.getOrNull()
        val backgroundRestricted = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) activityManager?.isBackgroundRestricted else null
        }.getOrNull()
        // Exemption suppresses the warning. Unknown status is not treated as a restriction.
        val shouldWarnAboutBackgroundLimits = when (ignoringBatteryOptimizations) {
            true -> false
            false -> true
            null -> backgroundRestricted == true
        }
        if (shouldWarnAboutBackgroundLimits && store.canShowEnergyWarning()) {
            store.markEnergyWarningShown()
            notify("Фоновая работа Radio.TV может быть ограничена ОС. Добавьте приложение в исключения энергосбережения.", 3000L)
        }
    }

    LaunchedEffect(Unit) {
        try {
            pip = runCatching { store.pipEnabled() }
                .onFailure { CrashLogger.logHandled("PIP preference restoration failed", it) }
                .getOrDefault(true)
            activity.pipEnabled = pip

            if (activity.safeModeStartup) {
                section = null
                restore = null
                remoteTab = false
                remoteSettingsVisible = false
                activity.requestedSection = null
                activity.requestedRemotePad = false
                Toast.makeText(activity, "Приложение восстановлено в безопасном режиме", Toast.LENGTH_LONG).show()
            } else if (launchRemoteImmediately) {
                section = null
                restore = null
                remoteSettingsVisible = false
                remoteTab = true
            } else {
                val last = runCatching { store.lastExitTime() }
                    .onFailure {
                        CrashLogger.logHandled("last_exit_time restoration failed", it)
                        runCatching { store.clearColdStartRestoreState() }
                    }.getOrDefault(0L)
                val savedSection = runCatching { store.lastSection() }
                    .onFailure {
                        CrashLogger.logHandled("lastScreen restoration failed", it)
                        runCatching { store.clearSection() }
                    }.getOrNull()

                if (savedSection != null && last > 0L && System.currentTimeMillis() - last < RESTORE_WINDOW) {
                    section = savedSection
                    restore = if (savedSection == Section.TV) {
                        runCatching { store.lastStream(savedSection) }
                            .onFailure {
                                CrashLogger.logHandled("last TV channel restoration failed", it)
                                runCatching { store.clearColdStartRestoreState() }
                            }.getOrNull()
                    } else null
                }
            }
        } catch (error: Throwable) {
            CrashLogger.logHandled("Cold-start screen/state restoration failed; opening the section picker", error)
            runCatching { store.clearColdStartRestoreState() }
            section = null
            restore = null
            remoteTab = false
            activity.requestedSection = null
            activity.requestedRemotePad = false
        } finally {
            runCatching { store.markStartupSuccessful() }
                .onFailure { CrashLogger.logHandled("Could not reset consecutive crash counter after startup", it) }
        }
    }

    fun armSleep(minutes: Long) {
        tv.cancelFadeOut()
        radio.cancelFadeOut()
        sleepMinutes = minutes.coerceAtLeast(1L)
        sleepUntil = System.currentTimeMillis() + sleepMinutes * 60_000L
        sleepWarningFor = 0L
        notify("Таймер сна — запущен")
    }

    fun cancelSleep() {
        sleepUntil = 0L
        sleepRemaining = 0L
        sleepMinutes = 0L
        sleepWarningFor = 0L
        tv.cancelFadeOut()
        radio.cancelFadeOut()
        notify("Таймер сна — отключён")
    }

    LaunchedEffect(sleepUntil) {
        tv.cancelFadeOut()
        radio.cancelFadeOut()
        if (sleepUntil <= 0L) {
            sleepRemaining = 0L
            return@LaunchedEffect
        }
        var warningShown = false
        while (true) {
            val left = sleepUntil - System.currentTimeMillis()
            if (left <= 15_000L && !warningShown) {
                warningShown = true
                sleepWarningFor = sleepUntil
                notify("Таймер сна сработает через 15 секунд", 3_000L)
                val fadeDuration = left.coerceAtLeast(1L)
                tv.fadeOut(fadeDuration)
                radio.fadeOut(fadeDuration)
            }
            if (left <= 0L) {
                val stopAtExpiration = System.currentTimeMillis()
                tv.pause()
                radio.pause()
                radioTimerStore.pause(stopAtExpiration)
                sleepRemaining = 0L
                sleepMinutes = 0L
                sleepWarningFor = 0L
                tv.cancelFadeOut()
                radio.cancelFadeOut(restore = false)
                if (autoStartEnabled) {
                    sleepUntil = 0L
                } else {
                    // Do this before changing sleepUntil: changing the effect key cancels this coroutine.
                    activity.finishAndRemoveTask()
                }
                break
            }
            sleepRemaining = left
            delay(250L)
        }
    }
    suspend fun checkForUpdates(isManualCheck: Boolean) {
        if (isManualCheck) {
            notify("Запрос на обновление приложения Radio.TV получен. Идёт поиск новой версии", 7000L)
        }
        if (!networkNow(appContext)) {
            if (isManualCheck) notify("Нет подключения к интернету")
            return
        }
        val result = if (isManualCheck) {
            kotlinx.coroutines.withTimeoutOrNull(40_000L) { AppUpdateManager.checkLatest(isManualCheck = true) }
        } else {
            AppUpdateManager.checkLatest(isManualCheck = false)
        }
        if (isManualCheck && result == null) {
            notify("Сервер обновлений не отвечает. Проверьте соединение или попробуйте позже.", 6000L)
            return
        }
        result?.onSuccess { info ->
            if (info == null) {
                if (isManualCheck) notify("У вас последняя версия")
            } else {
                val dismissed = !isManualCheck && runCatching {
                    store.isUpdateDismissed(info.versionName)
                }.getOrDefault(false)
                if (!dismissed) updateInfo = info
            }
        }?.onFailure {
            if (isManualCheck) notify("Сервер обновлений не отвечает. Проверьте соединение или попробуйте позже.", 6000L)
        }
    }

    LaunchedEffect(Unit) {
        delay(1500L)
        checkForUpdates(isManualCheck = false)
    }

    fun leaveSection() {
        section = null
        remoteTab = false
        settings = false
        disclaimer = false
        restore = null
        activity.tvViewing = false
        tv.stop()
        radio.stop()
        scope.launch { store.clearSection(); radioTimerStore.reset() }
    }

    BackHandler {
        when {
            disclaimer -> disclaimer = false
            settings -> settings = false
            remoteSettingsVisible -> remoteSettingsVisible = false
            remoteKeyboardVisible -> {
                remoteKeyboardVisible = false
                keyboardController?.hide()
            }
            remoteTab -> remoteTab = false
            section != null -> leaveSection()
            else -> exit = true
        }
    }

    if (wifiRequiredDialog) {
        AlertDialog(
            onDismissRequest = { wifiRequiredDialog = false },
            title = { Text("Нет подключения к Wi-Fi") },
            text = {
                Text("Для поиска телевизора включите Wi-Fi. Устройства должны быть в одной локальной сети.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        wifiRequiredDialog = false
                        runCatching {
                            activity.startActivity(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS))
                        }.onFailure {
                            notify("Не удалось открыть настройки Wi-Fi", 3000L)
                        }
                    }
                ) { Text("Открыть настройки Wi-Fi") }
            },
            dismissButton = {
                TextButton(onClick = { wifiRequiredDialog = false }) { Text("Отмена") }
            }
        )
    }

    Scaffold(containerColor = if (energySaving) Color.Black else Bg, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { padding ->
        val screenRoot = Modifier.fillMaxSize().padding(padding)
        Box(
            if (section == Section.TV && activity.tvViewing) {
                screenRoot
            } else {
                screenRoot.windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
            }
        ) {
            when {
                disclaimer -> Disclaimer(onBack = { disclaimer = false })
                settings -> Settings(
                    store = store,
                    pip = pip,
                    notificationsEnabled = notificationsEnabled,
                    onNotificationsChange = { enabled -> scope.launch { store.setNotificationsEnabled(enabled) } },
                    holidayNotificationsEnabled = holidayNotificationsEnabled,
                    onHolidayNotificationsChange = { enabled -> scope.launch { store.setHolidayNotificationsEnabled(enabled) } },
                    sleepRemaining = sleepRemaining,
                    sleepUntil = sleepUntil,
                    sleepMinutes = sleepMinutes,
                    onBack = { settings = false },
                    onPip = {
                        pip = it
                        activity.pipEnabled = it
                        scope.launch { store.setPipEnabled(it) }
                    },
                    onSleep = {
                        sleepMinutes = it
                        armSleep(it)
                    },
                    onCancelSleep = {
                        cancelSleep()
                    },
                    onResetStats = { target ->
                        scope.launch {
                            runCatching { store.resetUsage(target) }
                                .onSuccess { notify(if (target == Section.TV) "Счётчик Телевизора сброшен" else "Счётчик Радио сброшен") }
                                .onFailure { notify("Не удалось сбросить счётчик") }
                        }
                    },
                    onSource = { key ->
                        scope.launch {
                            store.setActiveSourceKey(key)
                            notify("Источник сохранён")
                        }
                    },
                    onDisclaimer = { disclaimer = true },
                    notify = ::notify,
                    onCheckUpdate = { scope.launch { checkForUpdates(isManualCheck = true) } },
                    updateAvailable = updateInfo != null,
                    onResetAll = {
                        scope.launch {
                            runCatching {
                                store.resetAll()
                                radioTimerStore.reset()
                            }.onSuccess {
                                    sleepUntil = 0L
                                    sleepRemaining = 0L
                                    sleepMinutes = 0L
                                    pip = true
                                    activity.pipEnabled = true
                                    section = null
                                    settings = false
                                    disclaimer = false
                                    restore = null
                                    notify("Настройки сброшены")
                                }
                                .onFailure { notify("Не удалось сбросить настройки") }
                        }
                    }
                )
                section == null -> AnimatedContent(
                    targetState = remoteTab,
                    label = "home-remote-transition"
                ) { showRemote ->
                    if (showRemote) {
                        val remoteDeviceName = when {
                            remoteV2Status is RemoteStatus.Connected -> "Подключено: Android TV Remote v2"
                            remoteAdbStatus is AdbRemoteStatus.Connected -> "Подключено: ADB"
                            remoteBluetoothStatus is BluetoothHidStatus.Connected -> "Подключено: Bluetooth HID"
                            companionStatus is CompanionConnectionStatus.Connected -> "Подключено: Radio.TV Companion"
                            remoteV2Status is RemoteStatus.AwaitingCode -> "Ожидается код сопряжения"
                            else -> remoteConnectionMessage
                        }
                        if (remoteSettingsVisible && !(localNetworkDenied && Build.VERSION.SDK_INT >= 37)) {
                            TvRemoteSettingsScreen(
                                host = remoteHost,
                                onHostChange = {
                                    remoteHost = it.trim()
                                    activity.remoteRuntime.saveManualHost(it)
                                },
                                pairingCode = remotePairingCode,
                                onPairingCodeChange = { remotePairingCode = it },
                                connectionStatus = remoteDeviceName,
                                bluetoothStatus = when (val status = remoteBluetoothStatus) {
                                    is BluetoothHidStatus.Connected -> "Подключено к Bluetooth HID"
                                    BluetoothHidStatus.Starting -> "Запуск Bluetooth HID…"
                                    BluetoothHidStatus.Ready -> "HID активен. Выберите Radio.TV в настройках Bluetooth телевизора."
                                    is BluetoothHidStatus.Error -> status.message
                                    else -> "Bluetooth HID не подключён"
                                },
                                awaitingPairingCode = remoteV2Status is RemoteStatus.AwaitingCode,
                                connectionMethod = remoteConnectionMethod,
                                onConnectionMethodChange = { method ->
                                    scope.launch { store.setRemoteConnectionMethod(method) }
                                    when (method) {
                                        "bluetooth" -> prepareBluetoothMode()
                                        "auto" -> startRemoteAutoSearch()
                                    }
                                },
                                hapticsEnabled = hapticsEnabled,
                                onHapticsChange = { enabled -> scope.launch { store.setHapticsEnabled(enabled) } },
                                soundEnabled = soundEnabled,
                                onSoundChange = { enabled -> scope.launch { store.setSoundFeedbackEnabled(enabled) } },
                                notificationsEnabled = notificationsEnabled,
                                onNotificationsChange = { enabled -> scope.launch { store.setNotificationsEnabled(enabled) } },
                                onConnect = {
                                    withLocalNetworkPermission {
                                        scope.launch {
                                            remoteConnectionMessage = runCatching { activity.remoteRuntime.connect(remoteHost, true) }
                                                .getOrElse { it.message ?: "Не удалось подключиться к ТВ" }
                                            refreshRemoteDevices()
                                            notify(remoteConnectionMessage, 3500L)
                                        }
                                    }
                                },
                                onStartSearch = { startRemoteAutoSearch() },
                                isSearching = remoteAutoSearching,
                                onCompletePairing = {
                                    withLocalNetworkPermission {
                                        scope.launch {
                                            remoteConnectionMessage = runCatching { activity.remoteRuntime.completePairing(remotePairingCode) }
                                                .getOrElse { it.message ?: "Сопряжение не завершено" }
                                            remotePairingCode = ""
                                        }
                                    }
                                },
                                onStartBluetooth = { prepareBluetoothMode() },
                                savedDevices = remoteSavedDevices.map { RemoteSavedDeviceUi(it.id, it.name, it.connectionType, it.host) },
                                bondedDevices = remoteBondedDevices.map { RemoteBluetoothDeviceUi(it.name, it.address) },
                                onSelectSavedDevice = { id ->
                                    val selectedDevice = remoteSavedDevices.firstOrNull { it.id == id }
                                    val connectAction: () -> Unit = {
                                        scope.launch {
                                            remoteConnectionMessage = runCatching { activity.remoteRuntime.connectSavedDevice(id) }
                                                .getOrElse { it.message ?: "Не удалось подключиться к телевизору." }
                                            refreshRemoteDevices()
                                            notify(remoteConnectionMessage, 3500L)
                                        }
                                        Unit
                                    }
                                    if (selectedDevice?.connectionType == "Bluetooth") connectAction()
                                    else withLocalNetworkPermission(connectAction)
                                },
                                onRenameSavedDevice = { id, name ->
                                    activity.remoteRuntime.renameSavedDevice(id, name)
                                    refreshRemoteDevices()
                                },
                                onRemoveSavedDevice = { id ->
                                    activity.remoteRuntime.removeSavedDevice(id)
                                    refreshRemoteDevices()
                                },
                                onConnectBluetoothDevice = { address ->
                                    scope.launch {
                                        remoteConnectionMessage = runCatching { activity.remoteRuntime.connectBluetoothDevice(address) }
                                            .getOrElse { it.message ?: "Не удалось подключить Bluetooth HID." }
                                        refreshRemoteDevices()
                                        notify(remoteConnectionMessage, 3500L)
                                    }
                                },
                                onBack = { remoteSettingsVisible = false },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (localNetworkDenied && Build.VERSION.SDK_INT >= 37) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Bg).padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Icon(
                                        Icons.Default.WifiOff,
                                        contentDescription = null,
                                        tint = Red,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        "Нет доступа к сети. Разрешите в настройках",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        "Без доступа к локальной сети поиск телевизора и управление по Wi-Fi недоступны.",
                                        color = Gray,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = {
                                            runCatching {
                                                appContext.startActivity(
                                                    Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                        data = android.net.Uri.fromParts("package", appContext.packageName, null)
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                )
                                            }.onFailure {
                                                notify("Не удалось открыть настройки приложения", 3000L)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Red),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("ОТКРЫТЬ НАСТРОЙКИ", color = Color.White)
                                    }
                                    TextButton(
                                        onClick = { withLocalNetworkPermission { } }
                                    ) {
                                        Text("ПОВТОРИТЬ", color = Red, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            TvRemotePadScreen(
                                modifier = Modifier.fillMaxSize(),
                                enabled = remoteV2Status is RemoteStatus.Connected || remoteAdbStatus is AdbRemoteStatus.Connected || remoteBluetoothStatus is BluetoothHidStatus.Connected || companionStatus is CompanionConnectionStatus.Connected,
                                energySaving = energySaving,
                                onButtonFeedback = {
                                    InteractionFeedback.vibrate(appContext, hapticsEnabled, 55L, 180)
                                    InteractionFeedback.beep(appContext, soundEnabled)
                                },
                                deviceName = remoteDeviceName,
                                searching = remoteAutoSearching,
                                onKey = { key ->
                                    withRemoteNetworkPermission {
                                        scope.launch {
                                            val sent = runCatching { activity.remoteRuntime.sendKey(key) }
                                                .recoverCatching {
                                                    if (companionStatus is CompanionConnectionStatus.Connected) activity.companionClient.sendKeyCode(key.toAndroidKeyCode())
                                                    else throw it
                                                }
                                            if (key == RemoteKey.POWER) {
                                                sent.onSuccess { Toast.makeText(appContext, "Команда отправлена", Toast.LENGTH_SHORT).show() }
                                                    .onFailure { Toast.makeText(appContext, it.message ?: "Не удалось отправить команду", Toast.LENGTH_LONG).show() }
                                            } else {
                                                sent.onFailure { notify(it.message ?: "Не удалось отправить команду", 3000L) }
                                            }
                                        }
                                    }
                                },
                                onBack = { remoteSettingsVisible = false; remoteTab = false },
                                onSettings = { remoteSettingsVisible = true },
                                onStartSearch = { startRemoteAutoSearch() },
                                onFeatureAction = { action ->
                                    when (action) {
                                        RemoteFeatureAction.KEYBOARD -> remoteKeyboardVisible = true
                                        RemoteFeatureAction.APP_YOUTUBE -> sendRemoteLaunch("com.google.android.youtube")
                                        RemoteFeatureAction.APP_NETFLIX -> sendRemoteLaunch("com.netflix.ninja")
                                        RemoteFeatureAction.VOICE_INPUT -> {
                                            val hasMicPermission = ContextCompat.checkSelfPermission(appContext, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                            if (!hasMicPermission) {
                                                pendingRemoteSpeechStart = true
                                                microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            } else startSystemSpeechInput()
                                        }
                                        RemoteFeatureAction.AIR_MOUSE -> {
                                            if (remoteBluetoothStatus is BluetoothHidStatus.Connected) {
                                                scope.launch {
                                                    runCatching { activity.remoteRuntime.toggleAirMouse() }
                                                        .onSuccess { notify(it, 2500L) }
                                                        .onFailure { notify(it.message ?: "Air Mouse недоступна", 3500L) }
                                                }
                                            } else {
                                                touchpadDialog = true
                                                notify("Для Air Mouse сначала подключите Bluetooth HID.", 3500L)
                                            }
                                        }
                                        RemoteFeatureAction.TOUCHPAD -> touchpadDialog = true
                                        RemoteFeatureAction.CAST -> castFilePicker.launch(arrayOf("*/*"))
                                    }
                                },
                                touchpadActive = remoteBluetoothStatus is BluetoothHidStatus.Connected,
                                airMouseActive = remoteAirMouseStatus is AirMouseStatus.Active,
                                voiceActive = remoteVoiceStatus is VoiceInputStatus.Recording || remoteSpeechActive,
                                voiceTranscript = remoteSpeechTranscript,
                                onCloseVoiceInput = {
                                    searchSpeechIdleJob?.cancel()
                                    searchSpeechIdleJob = null
                                    activeSpeechRecognizer?.let { recognizer ->
                                        runCatching { recognizer.cancel() }
                                        runCatching { recognizer.destroy() }
                                    }
                                    activeSpeechRecognizer = null
                                    remoteSpeechActive = false
                                    remoteSpeechTranscript = ""
                                },
                                featureMessage = remoteDeviceName
                            )
                        }
                    } else {
                        Home(
                            activity = activity,
                            hapticsEnabled = hapticsEnabled,
                            onHaptic = { InteractionFeedback.click(appContext,hapticsEnabled,soundEnabled,false) },
                            open = {
                                remoteTab = false
                                section = it
                                scope.launch { store.setSection(it) }
                            },
                            onOpenRemote = { remoteTab = true },
                            settings = { settings = true },
                            onCheckUpdate = { scope.launch { checkForUpdates(isManualCheck = true) } }
                        )
                    }
                }
                section == Section.TV -> TvV8Screen(
                    player = tv,
                    store = store,
                    restore = restore,
                    dismissRestore = { restore = null },
                    saveLast = {
                        restore = null
                        scope.launch { store.saveLastStream(Section.TV, it) }
                    },
                    back = ::leaveSection,
                    settings = { settings = true },
                    sleepRemaining = sleepRemaining,
                    sleepUntil = sleepUntil,
                    sleepMinutes = sleepMinutes,
                    onSleep = ::armSleep,
                    onCancelSleep = ::cancelSleep,
                    notify = ::notify,
                    onViewingChanged = { activity.tvViewing = it },
                    pipMode = activity.pipMode,
                    hapticsEnabled = hapticsEnabled,
                    soundEnabled = soundEnabled,
                    radioPlaying = radio.isPlaying.collectAsState(false).value,
                    requestVoiceSearch = ::startSearchVoiceInput,
                    onStopVoiceSearch = ::stopSystemSpeechInput
                )
                else -> Radio(
                    player = radio,
                    store = store,
                    restore = restore,
                    dismissRestore = { restore = null },
                    saveLast = {
                        restore = null
                        scope.launch { store.saveLastStream(Section.RADIO, it) }
                    },
                    back = ::leaveSection,
                    settings = { settings = true },
                    notify = ::notify,
                    sleepRemaining = sleepRemaining,
                    sleepUntil = sleepUntil,
                    sleepMinutes = sleepMinutes,
                    onSleep = ::armSleep,
                    onCancelSleep = ::cancelSleep,
                    hapticsEnabled = hapticsEnabled,
                    soundEnabled = soundEnabled,
                    onQuickLock = { if(pinStore.isEnabled()){pinUnlocked=false;activity.moveTaskToBack(true)}else quickLockSetup=true },
                    requestVoiceSearch = { onResult -> startSearchVoiceInput(onPartial = {}, onResult = onResult) }
                )
            }

            UpdateBannerV38(
                modifier = Modifier.align(Alignment.BottomCenter),
                info = updateInfo,
                downloading = updateDownloading,
                paused = updateDownloadPaused,
                progress = updateProgress,
                downloadedBytes = updateDownloadedBytes,
                totalBytes = updateTotalBytes,
                onUpdate = {
                    val info = updateInfo ?: return@UpdateBannerV38
                    if (updateDownloading) return@UpdateBannerV38
                    val control = UpdateDownloadControl()
                    updateDownloadControl = control
                    updateDownloadPaused = false
                    updateDownloading = true
                    updateProgress = 0f
                    updateDownloadedBytes = 0L
                    updateTotalBytes = null
                    updateDownloadJob = scope.launch {
                        val result = AppUpdateManager.downloadApk(
                            appContext,
                            info,
                            control,
                            onProgress = { value ->
                                activity.runOnUiThread {
                                    updateDownloadedBytes = value.downloadedBytes
                                    updateTotalBytes = value.totalBytes
                                    updateProgress = value.totalBytes?.takeIf { it > 0L }?.let {
                                        (value.downloadedBytes.toDouble() / it.toDouble()).toFloat().coerceIn(0f, 1f)
                                    } ?: 0f
                                }
                            }
                        )
                        updateDownloading = false
                        updateDownloadControl = null
                        updateDownloadJob = null
                        result.onSuccess { apk ->
                            updateProgress = 1f
                            runCatching { AppUpdateManager.install(appContext, apk) }
                                .onSuccess { updateInfo = null }
                                .onFailure { notify("Не удалось открыть установку APK") }
                        }.onFailure {
                            notify(it.message ?: "Не удалось скачать обновление. Проверьте стабильность соединения и попробуйте позже", 6000L)
                        }
                    }
                },
                onPauseResume = {
                    val control = updateDownloadControl ?: return@UpdateBannerV38
                    if (updateDownloadPaused) {
                        control.resume()
                        updateDownloadPaused = false
                    } else {
                        control.pause()
                        updateDownloadPaused = true
                    }
                },
                onCancel = {
                    val info = updateInfo ?: return@UpdateBannerV38
                    updateDownloadControl?.cancel()
                    updateDownloadJob?.cancel()
                    AppUpdateManager.cancelDownload(appContext, info)
                    updateDownloadControl = null
                    updateDownloadJob = null
                    updateDownloading = false
                    updateDownloadPaused = false
                    scope.launch {
                        store.dismissUpdate(info.versionName, System.currentTimeMillis() + 70L * 60L * 60L * 1000L)
                        updateInfo = null
                    }
                },
                onLater = {
                    val info = updateInfo ?: return@UpdateBannerV38
                    scope.launch {
                        store.dismissUpdate(
                            info.versionName,
                            System.currentTimeMillis() + 72L * 60L * 60L * 1000L
                        )
                        updateInfo = null
                    }
                }
            )

            holidayQueue.firstOrNull()?.let { currentHoliday ->
                HolidayDialog(occurrence = currentHoliday) {
                    scope.launch { HolidayManager.markDialogShown(appContext, currentHoliday) }
                    holidayQueue = holidayQueue.drop(1)
                }
            }

            AnimatedVisibility(
                visible = notification != null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .fillMaxWidth(),
                enter = slideInVertically(initialOffsetY = { -it }, animationSpec = spring()) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = spring()) + fadeOut()
            ) {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PanelAlt),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 12.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            notification.orEmpty(),
                            Modifier.weight(1f),
                            fontSize = 13.sp,
                            color = Color.White,
                            maxLines = 4
                        )
                        IconButton(
                            onClick = {
                                InteractionFeedback.vibrate(appContext,hapticsEnabled)
                                InteractionFeedback.beep(appContext,soundEnabled)
                                notification = null
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.Close, "Закрыть уведомление", tint = Red)
                        }
                    }
                }
            }
        }
    }

    if(quickLockSetup){PinSetupDialog(onDismiss={quickLockSetup=false},onSave={pin,hint->if(pinStore.enable(pin,hint)){quickLockSetup=false;pinUnlocked=false;activity.moveTaskToBack(true)}})}

    if (localNetworkExplanationVisible) {
        AlertDialog(
            onDismissRequest = {
                localNetworkExplanationVisible = false
                pendingLocalNetworkAction = null
            },
            containerColor = Panel,
            titleContentColor = Color.White,
            textContentColor = Gray,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WifiOff, contentDescription = null, tint = Red)
                    Spacer(Modifier.width(10.dp))
                    Text("ДОСТУП К ЛОКАЛЬНОЙ СЕТИ", color = Red, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text("Для поиска и управления вашим Телевизором приложению нужен доступ к локальной сети (Wi-Fi). Пожалуйста, разрешите доступ.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        localNetworkExplanationVisible = false
                        localNetworkPermissionRequested = true
                        localNetworkPermissionLauncher.launch("android.permission.ACCESS_LOCAL_NETWORK")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Red)
                ) {
                    Text("Разрешить", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        localNetworkExplanationVisible = false
                        pendingLocalNetworkAction = null
                    }
                ) {
                    Text("Отмена", color = Gray)
                }
            }
        )
    }

    if (touchpadDialog) {
        AlertDialog(
            onDismissRequest = { touchpadDialog = false },
            title = { Text("ТАЧПАД И AIR MOUSE") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TouchpadSurface(
                        enabled = true,
                        onMove = { dx, dy ->
                            if (remoteBluetoothStatus is BluetoothHidStatus.Connected) {
                                scope.launch {
                                    runCatching { activity.remoteRuntime.moveMouse(dx, dy) }
                                        .onFailure { notify(it.message ?: "Ошибка перемещения курсора") }
                                }
                            } else if (kotlin.math.abs(dx) + kotlin.math.abs(dy) >= 5) {
                                val key = if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                                    if (dx > 0) RemoteKey.RIGHT else RemoteKey.LEFT
                                } else {
                                    if (dy > 0) RemoteKey.DOWN else RemoteKey.UP
                                }
                                withRemoteNetworkPermission {
                                    scope.launch {
                                        runCatching { activity.remoteRuntime.sendKey(key) }
                                            .recoverCatching {
                                                if (companionStatus is CompanionConnectionStatus.Connected) activity.companionClient.sendKeyCode(key.toAndroidKeyCode())
                                                else throw it
                                            }
                                            .onFailure { notify(it.message ?: "Ошибка отправки команды", 3000L) }
                                    }
                                }
                            }
                        },
                        onTap = {
                            if (remoteBluetoothStatus is BluetoothHidStatus.Connected) {
                                scope.launch {
                                    runCatching { activity.remoteRuntime.clickMouse() }
                                        .onFailure { notify(it.message ?: "Нет соединения") }
                                }
                            } else {
                                withRemoteNetworkPermission {
                                    scope.launch {
                                        runCatching { activity.remoteRuntime.sendKey(RemoteKey.OK) }
                                            .recoverCatching {
                                                if (companionStatus is CompanionConnectionStatus.Connected) activity.companionClient.sendKeyCode(RemoteKey.OK.toAndroidKeyCode())
                                                else throw it
                                            }
                                            .onFailure { notify(it.message ?: "Нет соединения") }
                                    }
                                }
                            }
                        },
                        onLongPress = {
                            withRemoteNetworkPermission {
                                scope.launch {
                                    runCatching { activity.remoteRuntime.sendKey(RemoteKey.BACK) }
                                        .recoverCatching {
                                            if (companionStatus is CompanionConnectionStatus.Connected) activity.companionClient.sendKeyCode(RemoteKey.BACK.toAndroidKeyCode())
                                            else throw it
                                        }
                                        .onFailure { notify(it.message ?: "Нет соединения") }
                                }
                            }
                        },
                        helperText = if (remoteBluetoothStatus is BluetoothHidStatus.Connected) "Свайп — курсор · тап — клик · долгий тап — меню" else "Свайп — навигация по стрелкам · тап — ОК · долгий тап — Назад"
                    )
                    Button(
                        onClick = {
                            if (remoteBluetoothStatus is BluetoothHidStatus.Connected) {
                                scope.launch {
                                    runCatching { activity.remoteRuntime.toggleAirMouse() }
                                        .onSuccess { notify(it, 2500L) }
                                        .onFailure { notify(it.message ?: "Air Mouse недоступна", 3500L) }
                                }
                            } else {
                                prepareBluetoothMode()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Red)
                    ) { Text(if (remoteAirMouseStatus is AirMouseStatus.Active) "ВЫКЛЮЧИТЬ AIR MOUSE" else "ВКЛЮЧИТЬ AIR MOUSE (BLUETOOTH HID)") }
                }
            },
            confirmButton = { TextButton(onClick = { touchpadDialog = false }) { Text("ЗАКРЫТЬ") } }
        )
    }

    castMedia?.let { media ->
        AlertDialog(
            onDismissRequest = { castMedia = null },
            title = { Text("CAST — УСТРОЙСТВА DLNA") },
            text = {
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(media.title, color = Color.LightGray, fontSize = 12.sp)
                    if (castLoading) Text("Поиск устройств в локальной сети…")
                    if (castDevices.isEmpty() && !castLoading) Text("DLNA-приёмники не найдены. Проверьте одну Wi-Fi сеть.", color = Color.LightGray)
                    castDevices.forEach { device ->
                        TextButton(onClick = {
                            withLocalNetworkPermission {
                                scope.launch {
                                    runCatching { activity.remoteRuntime.castTo(device, media) }
                                        .onSuccess { notify("Трансляция отправлена на " + (device.friendlyName ?: "устройство"), 3000L); castMedia = null }
                                        .onFailure { notify(it.message ?: "Не удалось начать Cast", 4000L) }
                                }
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text(device.friendlyName ?: device.location, color = Color.White) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { castMedia = null }) { Text("ЗАКРЫТЬ") } }
        )
    }

    if (remoteKeyboardVisible) {
        AlertDialog(
            onDismissRequest = { remoteKeyboardVisible = false; keyboardController?.hide() },
            title = { Text("Клавиатурный ввод") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (remoteKeyboardSuggestions.isNotEmpty()) {
                        Text("ПОСЛЕДНИЕ ЗАПРОСЫ", color = Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            remoteKeyboardSuggestions.forEach { suggestion ->
                                AssistChip(
                                    onClick = { sendRemoteText(suggestion) },
                                    label = { Text(suggestion, maxLines = 1) },
                                    border = BorderStroke(1.dp, Color(0xFF666666))
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = remoteTextInput,
                        onValueChange = { remoteTextInput = it },
                        label = { Text("Текст для телевизора") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().focusRequester(remoteKeyboardFocusRequester)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { sendRemoteText(remoteTextInput) }) { Text("Отправить", color = Red) }
            },
            dismissButton = { TextButton(onClick = { remoteKeyboardVisible = false }) { Text("Отмена") } }
        )
    }

    if (exit) {
        AlertDialog(
            onDismissRequest = { exit = false },
            title = { Text("Выйти из приложения?") },
            confirmButton = { TextButton(onClick = { activity.finishAndRemoveTask() }) { Text("Выйти", color = Red) } },
            dismissButton = { TextButton(onClick = { exit = false }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun Home(
    activity: MainActivity,
    hapticsEnabled: Boolean,
    onHaptic: () -> Unit,
    open: (Section) -> Unit,
    onOpenRemote: () -> Unit,
    settings: () -> Unit,
    onCheckUpdate: () -> Unit
) {
    val context = LocalContext.current
    val energySaving = LocalEnergySaving.current
    val transition = rememberInfiniteTransition(label = "home-animations")
    val gearPulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (energySaving) 1f else 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "home-gear-pulse"
    )
    val gearColorAnimated by transition.animateColor(
        initialValue = Color.White,
        targetValue = Color.White,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3000
                Color.White at 0
                Color(0xFF42A5F5) at 1000
                Red at 2000
                Color.White at 3000
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "home-gear-color"
    )
    val gearColor=if(energySaving)Color.White else gearColorAnimated
    var gearTurns by remember { mutableIntStateOf(0) }
    val gearRotation by animateFloatAsState(
        targetValue = if (energySaving) 0f else gearTurns * 90f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "home-gear-rotation"
    )
    val tvOutlineColor = Color.White
    val radioOutlineColor = Color.White

    val recommendPulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (energySaving) 1f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "recommend-text-pulse"
    )

    val widthClass = calculateWindowSizeClass(activity).widthSizeClass

    BoxWithConstraints(Modifier.fillMaxSize().padding(18.dp)) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AnimatedVisibility(
                    visible = LocalConfiguration.current.orientation != Configuration.ORIENTATION_LANDSCAPE,
                    enter = slideInHorizontally(
                        initialOffsetX = { width -> -width },
                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                    ) + fadeIn(tween(220)),
                    exit = slideOutHorizontally(
                        targetOffsetX = { width -> -width },
                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                    ) + fadeOut(tween(220))
                ) {
                    OutlinedButton(
                        onClick = { onHaptic(); onOpenRemote() },
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Red),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                    ) {
                        Text("ПУЛЬТ", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White)) { append("Radio.TV ") }
                        withStyle(SpanStyle(color = Color(0xFF4CAF50))) { append("v$APP_VERSION") }
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.clickable { onCheckUpdate() }
                )
                IconButton(
                    onClick = {
                        onHaptic()
                        gearTurns += 1
                        settings()
                    }
                ) {
                    Icon(
                        Icons.Default.Settings,
                        "Настройки",
                        tint = gearColor,
                        modifier = Modifier.graphicsLayer(
                            rotationZ = gearRotation,
                            scaleX = gearPulse,
                            scaleY = gearPulse
                        )
                    )
                }
            }

            when (widthClass) {
                WindowWidthSizeClass.Compact -> {
                    Column(
                        Modifier.fillMaxWidth().weight(1f).padding(vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HomeCard("ТЕЛЕВИЗОР", R.drawable.start_tv_final, Modifier.fillMaxWidth().weight(1f), tvOutlineColor) { onHaptic(); open(Section.TV) }
                        HomeCard("РАДИО", R.drawable.start_radio_v2, Modifier.fillMaxWidth().weight(1f), radioOutlineColor) { onHaptic(); open(Section.RADIO) }
                    }
                }
                else -> {
                    Row(
                        Modifier.fillMaxWidth().weight(1f).padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HomeCard("ТЕЛЕВИЗОР", R.drawable.start_tv_final, Modifier.weight(1f), tvOutlineColor) { onHaptic(); open(Section.TV) }
                        HomeCard("РАДИО", R.drawable.start_radio_v2, Modifier.weight(1f), radioOutlineColor) { onHaptic(); open(Section.RADIO) }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Card(
                onClick = {
                    InteractionFeedback.click(context, hapticsEnabled, false, allowSound = false)
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Radio.TV", RECOMMEND_MESSAGE))
                    shareText(context, RECOMMEND_MESSAGE, "Рассказать о Radio.TV")
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "рассказать о приложении",
                        color = Red,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.graphicsLayer(scaleX = recommendPulse, scaleY = recommendPulse)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCard(
    title: String,
    logo: Int,
    modifier: Modifier,
    borderColor: Color = Color.White,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val iconModifier = Modifier.fillMaxHeight(0.82f).aspectRatio(1f)
                Box(iconModifier) {
                    val painter = painterResource(logo)
                    val outlineOffsets = listOf(
                        Offset(-1.5f, 0f), Offset(1.5f, 0f),
                        Offset(0f, -1.5f), Offset(0f, 1.5f),
                        Offset(-1.05f, -1.05f), Offset(1.05f, -1.05f),
                        Offset(-1.05f, 1.05f), Offset(1.05f, 1.05f)
                    )
                    outlineOffsets.forEach { shift ->
                        Image(
                            painter = painter,
                            contentDescription = null,
                            modifier = Modifier.matchParentSize().offset(x = shift.x.dp, y = shift.y.dp),
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(borderColor)
                        )
                    }
                    Image(painter = painter, contentDescription = title, modifier = Modifier.matchParentSize())
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ScrollActionButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = .82f, animationSpec = tween(220)),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = .82f, animationSpec = tween(220))
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(52.dp)
                .background(Red, CircleShape)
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


private fun onHapticFeedback(context: Context,hapticsEnabled:Boolean,soundEnabled:Boolean){InteractionFeedback.click(context,hapticsEnabled,soundEnabled,false)}
private fun performRadioTvHaptic(view: android.view.View, enabled: Boolean, constant: Int) {
    if (enabled) view.performHapticFeedback(constant)
}

internal fun performFavoriteHaptic(view: android.view.View, enabled: Boolean, adding: Boolean) {
    if (!enabled) return
    view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
    if (adding) {
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (view.isAttachedToWindow) {
                view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }, 70L)
    }
}

internal fun fuzzyMatch(query: String, text: String): Boolean {
    val q = query.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
    if (q.isBlank()) return true
    val normalizedText = text.lowercase(Locale.ROOT)
    if (normalizedText.contains(q)) return true
    val aliases = when (q.removeSuffix("ы").removeSuffix("и")) {
        "спорт" -> listOf("спорт", "sport")
        "фильм", "кино" -> listOf("фильм", "кино", "movie")
        "музык" -> listOf("музык", "music", "радио")
        "новост" -> listOf("новост", "news")
        "детск" -> listOf("детск", "children", "kids")
        "познавател" -> listOf("познавател", "документ", "science")
        "развлекател" -> listOf("развлекател", "entertainment")
        else -> emptyList()
    }
    if (aliases.any { normalizedText.contains(it) }) return true
    return normalizedText.split(Regex("[^\\p{L}\\p{Nd}]+"))
        .filter { it.isNotBlank() }
        .any { levenshtein(q, it) <= maxOf(1, q.length / 4) }
}

private fun levenshtein(a: String, b: String): Int {
    if (a == b) return 0
    if (a.isEmpty()) return b.length
    if (b.isEmpty()) return a.length
    var prev = IntArray(b.length + 1) { it }
    for (i in a.indices) {
        val cur = IntArray(b.length + 1)
        cur[0] = i + 1
        for (j in b.indices) {
            cur[j + 1] = minOf(prev[j + 1] + 1, cur[j] + 1, prev[j] + if (a[i] == b[j]) 0 else 1)
        }
        prev = cur
    }
    return prev[b.length]
}

internal fun fuzzyFilter(items: List<StreamItem>, query: String): List<StreamItem> =
    if (query.isBlank()) items else items.filter { fuzzyMatch(query, it.name) || fuzzyMatch(query, it.groupTitle.orEmpty()) }

@Composable
fun SearchHistoryPanel(
    history: List<String>,
    onPick: (String) -> Unit,
    onClear: () -> Unit
) {
    if (history.isEmpty()) return
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("ПОСЛЕДНИЕ ПОИСКИ", color = Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        history.forEach { q ->
            TextButton(
                onClick = { onPick(q) },
                modifier = Modifier.fillMaxWidth().height(34.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
            ) { Text(q, Modifier.fillMaxWidth(), textAlign = TextAlign.Start, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        TextButton(
            onClick = onClear,
            modifier = Modifier.align(Alignment.End).height(32.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
        ) { Text("Очистить историю", color = Red, fontSize = 11.sp) }
    }
}

@Composable
private fun Header(
    title: String,
    timer: String,
    back: () -> Unit,
    settings: (() -> Unit)?,
    searchOpen: Boolean,
    query: String,
    onSearchOpen: () -> Unit,
    onQuery: (String) -> Unit,
    onSearchClose: () -> Unit,
    onRefresh: (() -> Unit)? = null,
    extraAction: (@Composable () -> Unit)? = null,
    onVoiceSearch: (() -> Unit)? = null,
    showSearch: Boolean = true,
    showTimer: Boolean = true
) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = back) { Icon(Icons.Default.ArrowBack, "Назад", tint = Red) }
            Text(title, Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            if (showTimer && timer.isNotBlank()) Text(timer, fontSize = 11.sp, color = Red)
            if (!searchOpen) {
                onRefresh?.let { IconButton(onClick = it) { Icon(Icons.Default.Refresh, "Обновить", tint = Red) } }
                if (showSearch) IconButton(onClick = onSearchOpen) { Icon(Icons.Default.Search, "Поиск", tint = Red) }
                extraAction?.invoke()
                settings?.let { IconButton(onClick = it) { Icon(Icons.Default.Settings, "Настройки", tint = Red) } }
            } else if (showSearch) {
                IconButton(onClick = onSearchClose) { Icon(Icons.Default.Close, "Закрыть", tint = Red) }
            }
        }
        if (searchOpen && showSearch) {
            OutlinedTextField(
                value = query,
                onValueChange = onQuery,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
                singleLine = true,
                maxLines = 1,
                placeholder = { Text("Поиск…") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Red) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onVoiceSearch != null) {
                            IconButton(onClick = onVoiceSearch) { Icon(Icons.Default.Mic, "Голосовой поиск", tint = Red) }
                        }
                        if (query.isNotEmpty()) IconButton(onClick = onSearchClose) { Icon(Icons.Default.Close, null) }
                    }
                }
            )
        }
    }
}

@Composable
private fun SearchAutoClose(open: Boolean, query: String, stamp: Long, close: () -> Unit) {
    LaunchedEffect(open, query, stamp) {
        if (!open) return@LaunchedEffect
        val current = stamp
        delay(if (query.isBlank()) 5000L else 15000L)
        if (open && current == stamp) close()
    }
}

@Composable
private fun Radio(
    player: RadioMediaController,
    store: SettingsStore,
    restore: StreamItem?,
    dismissRestore: () -> Unit,
    saveLast: (StreamItem) -> Unit,
    back: () -> Unit,
    settings: () -> Unit,
    notify: (String) -> Unit,
    sleepRemaining: Long,
    sleepUntil: Long,
    sleepMinutes: Long,
    onSleep: (Long) -> Unit,
    onCancelSleep: () -> Unit,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    onQuickLock: () -> Unit,
    requestVoiceSearch: ((String) -> Unit) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var sleepMenu by remember { mutableStateOf(false) }
    val index by player.currentIndex.collectAsState()
    val playing by player.isPlaying.collectAsState()
    val listeningTimeMs by player.listeningTimeMs.collectAsState()
    val error by player.error.collectAsState()
    val connected by player.connected.collectAsState()
    val network by rememberNetworkState()
    val list = rememberLazyListState()
    val activeStationFocusRequester = remember { FocusRequester() }
    var radioResumeEpoch by remember { mutableIntStateOf(0) }
    var isRestoringActiveScroll by remember { mutableStateOf(false) }
    val radioActivity = context as? ComponentActivity
    val radioIsTelevision =
        (LocalConfiguration.current.uiMode and android.content.res.Configuration.UI_MODE_TYPE_MASK) ==
            android.content.res.Configuration.UI_MODE_TYPE_TELEVISION
    val radioIsLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val radioShowInfoButton = radioIsTelevision || radioIsLandscape
    var favorites by remember { mutableStateOf(emptySet<String>()) }
    var favoriteTimes by remember { mutableStateOf(emptyMap<String, Long>()) }
    var availability by remember { mutableStateOf<Map<String, AvailabilityStatus>>(emptyMap()) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var searchStamp by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var searchHistory by remember { mutableStateOf(emptyList<String>()) }
    var radioBumpNonce by remember { mutableIntStateOf(0) }
    var eqDialog by remember { mutableStateOf(false) }
    var infoStation by remember { mutableStateOf<StreamItem?>(null) }
    val eqSettings by store.radioEqualizerFlow().collectAsState(SettingsStore.RadioEqualizerSettings())
    val energySaving = LocalEnergySaving.current
    val radioTimerContext = LocalContext.current.applicationContext
    val timerStore = remember(radioTimerContext) { RadioTimerStore(radioTimerContext) }

    KeepSystemBarsVisible()

    LaunchedEffect(Unit) {
        try {
            favorites = store.favorites(Section.RADIO)
            favoriteTimes = store.favoriteAddedAt(Section.RADIO)
            searchHistory = store.searchHistory(Section.RADIO)
            val saved = store.scrollPosition(Section.RADIO)
            list.scrollToItem(saved.first.coerceAtMost(RADIO_STATIONS.lastIndex), saved.second)
            val savedStationId = timerStore.lastStationId()
            if (player.currentIndex.value !in RADIO_STATIONS.indices && savedStationId != null) {
                val savedIndex = RADIO_STATIONS.indexOfFirst {
                    it.url == savedStationId || it.key == savedStationId
                }
                if (savedIndex in RADIO_STATIONS.indices) player.restoreSelectedIndex(savedIndex)
            }
        } catch (error: Throwable) {
            CrashLogger.logHandled("Radio last station/favorites/scroll restoration failed", error)
            favorites = emptySet()
            favoriteTimes = emptyMap()
            searchHistory = emptyList()
            runCatching { list.scrollToItem(0) }
        }
    }

    LaunchedEffect(Unit) {
        availability = scanRadioAvailability(RADIO_STATIONS)
    }

    LaunchedEffect(energySaving) {
        if (energySaving) return@LaunchedEffect
        while (true) {
            delay(40 * 60 * 1000L)
            availability = availability + scanRadioAvailability(RADIO_STATIONS)
        }
    }

    LaunchedEffect(error) {
        if (error != null && index >= 0) {
            RADIO_STATIONS.getOrNull(index)?.let { availability = availability + (it.url to AvailabilityStatus.OFFLINE) }
            notify(error ?: "Поток недоступен")
        }
    }

    LaunchedEffect(playing, player.currentIndex.value, energySaving) {
        if (!playing || energySaving) return@LaunchedEffect
        val stationKey = RADIO_STATIONS.getOrNull(player.currentIndex.value)?.key ?: return@LaunchedEffect
        while (playing && !energySaving) {
            delay(Random.nextLong(30 * 60 * 1000L, 50 * 60 * 1000L + 1L))
            if (playing && RADIO_STATIONS.getOrNull(player.currentIndex.value)?.key == stationKey) radioBumpNonce += 1
        }
    }

    LaunchedEffect(searchOpen, query, searchStamp) {
        if (!searchOpen) return@LaunchedEffect
        val token = searchStamp
        delay(if (query.isBlank()) 5000L else 15000L)
        if (token == searchStamp) {
            if (query.isNotBlank()) store.rememberSearch(Section.RADIO, query)
            searchOpen = false
            query = ""
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow {
            list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset
        }.collect { current ->
            store.saveScrollPosition(Section.RADIO, current.first, current.second)
        }
    }

    suspend fun playNewStation(i: Int, station: StreamItem) {
        if (i !in RADIO_STATIONS.indices) return
        player.pause()
        player.resetListeningTimer()
        player.play(i)
        availability = availability + (station.url to AvailabilityStatus.ONLINE)
        saveLast(station)
    }

    suspend fun toggleActiveStation(i: Int, station: StreamItem) {
        if (i !in RADIO_STATIONS.indices) return
        if (player.isPlaying.value) {
            player.pause()
        } else {
            player.play(i)
            availability = availability + (station.url to AvailabilityStatus.ONLINE)
            saveLast(station)
        }
    }

    val current = RADIO_STATIONS.getOrNull(index)
    val orderedStations = remember(favorites, favoriteTimes) {
        RADIO_STATIONS.sortedWith(
            compareByDescending<StreamItem> { favorites.contains(it.key) }
                .thenByDescending { favoriteTimes[it.key] ?: 0L }
                .thenBy { it.name.lowercase(Locale.ROOT) }
        )
    }

    val filteredStations = fuzzyFilter(orderedStations, query)

    DisposableEffect(radioActivity, player) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                player.refreshPlaybackState()
                radioResumeEpoch += 1
            }
        }
        radioActivity?.lifecycle?.addObserver(observer)
        onDispose { radioActivity?.lifecycle?.removeObserver(observer) }
    }

    LaunchedEffect(connected, radioResumeEpoch, index, filteredStations) {
        if (!connected || index !in RADIO_STATIONS.indices) return@LaunchedEffect
        val activeStation = RADIO_STATIONS[index]
        val targetIndex = filteredStations.indexOfFirst { it.key == activeStation.key }
        if (targetIndex !in filteredStations.indices) return@LaunchedEffect
        // Always prioritize the currently playing station over a previously saved scroll offset.
        isRestoringActiveScroll = true
        try {
            list.animateScrollToItem(targetIndex)
        } finally {
            isRestoringActiveScroll = false
        }
        if (radioIsTelevision) {
            runCatching { activeStationFocusRequester.requestFocus() }
        }
    }

    // The service calculates and publishes the monotonic listening time.
    val displayedTimerMs = listeningTimeMs.coerceAtLeast(0L)

    Surface(Modifier.fillMaxSize(), color = Bg) {
        Column(Modifier.fillMaxSize()) {
            if (!network) NetworkBanner()

            Header(
                title = "РАДИО",
                timer = "",
                back = back,
                settings = settings,
                extraAction = {
                    Row(verticalAlignment=Alignment.CenterVertically){
                        IconButton(onClick={InteractionFeedback.vibrate(context,hapticsEnabled,42L,105);eqDialog=true}){Icon(Icons.Default.Equalizer,"Эквалайзер",tint=Red)}
                        IconButton(onClick={InteractionFeedback.vibrate(context,hapticsEnabled,42L,105);onQuickLock()}){Icon(Icons.Default.Lock,"Блокировка",tint=Red)}
                        Box {
                            IconButton(onClick={
                                InteractionFeedback.vibrate(context,hapticsEnabled)
                                InteractionFeedback.beep(context,soundEnabled)
                                sleepMenu=!sleepMenu
                            }) {
                                Icon(Icons.Default.AccessTime,"Таймер сна",tint=Red)
                            }
                            androidx.compose.material3.DropdownMenu(
                                expanded = sleepMenu,
                                onDismissRequest = { sleepMenu = false },
                                modifier = Modifier.width(240.dp)
                            ) {
                                androidx.compose.material3.Surface(color = Color.Black.copy(alpha = .88f), shape = RoundedCornerShape(14.dp)) {
                                    Column(Modifier.padding(10.dp).heightIn(max=380.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                        Text("Таймер сна",color=Color.White,fontWeight=FontWeight.Bold)
                                        FlowRow(horizontalArrangement=Arrangement.spacedBy(7.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
                                            SleepOptions.forEach{(minutes,label)->
                                                val active=minutes==sleepMinutes&&sleepUntil>System.currentTimeMillis()
                                                Card(onClick={
                                                    InteractionFeedback.vibrate(context,hapticsEnabled)
                                                    InteractionFeedback.beep(context,soundEnabled)
                                                    if(active)onCancelSleep()else onSleep(minutes)
                                                    sleepMenu=false
                                                },modifier=Modifier.size(68.dp),colors=CardDefaults.cardColors(containerColor=if(active)Red else PanelAlt),shape=CircleShape,border=BorderStroke(1.dp,if(active)Red else Gray)){
                                                    Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){
                                                        Text(if(active)formatTimerCircle(sleepRemaining)else label,color=Color.White,fontSize=11.sp,textAlign=TextAlign.Center)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                searchOpen = searchOpen,
                query = query,
                onSearchOpen = {
                    searchOpen = true
                    searchStamp = System.currentTimeMillis()
                    scope.launch { searchHistory = store.searchHistory(Section.RADIO) }
                },
                onQuery = {
                    query = it
                    searchStamp = System.currentTimeMillis()
                },
                onSearchClose = {
                    if (query.isNotBlank()) scope.launch { store.rememberSearch(Section.RADIO, query) }
                    searchOpen = false
                    query = ""
                    searchStamp = System.currentTimeMillis()
                },
                onVoiceSearch = {
                    requestVoiceSearch { recognized ->
                        query = recognized
                        searchStamp = System.currentTimeMillis()
                    }
                },
                showSearch = false,
                showTimer = false
            )

            if (searchOpen && query.isBlank()) {
                SearchHistoryPanel(
                    history = searchHistory,
                    onPick = {
                        query = it
                        searchStamp = System.currentTimeMillis()
                    },
                    onClear = {
                        scope.launch {
                            store.clearSearchHistory(Section.RADIO)
                            searchHistory = emptyList()
                        }
                    }
                )
            }

            restore?.let { item ->
                RestoreBanner(
                    item = item,
                    onContinue = {
                        scope.launch {
                            val i = RADIO_STATIONS.indexOfFirst { station ->
                                station.url == item.url || station.name.equals(item.name, ignoreCase = true)
                            }
                            if (i >= 0) {
                                player.play(i)
                                saveLast(RADIO_STATIONS[i])
                            } else {
                                notify("Сохранённая станция больше не найдена")
                            }
                        }
                    },
                    onClose = dismissRestore
                )
            }

            Box(Modifier.fillMaxSize()) {
                LazyColumn(
                    state = list,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(filteredStations, key = { it.key }) { station ->
                        val favorite = favorites.contains(station.key)
                        val active = station.url == current?.url
                        ChannelRow(
                            item = station,
                            favorite = favorite,
                            playing = active && playing,
                            offline = availability[station.url] == AvailabilityStatus.OFFLINE,
                            onPlay = {
                                val i = RADIO_STATIONS.indexOf(station)
                                if (i >= 0) {
                                    scope.launch {
                                        if (active) {
                                            toggleActiveStation(i, station)
                                        } else {
                                            playNewStation(i, station)
                                        }
                                    }
                                }
                            },
                            onFavorite = {
                                scope.launch {
                                    runCatching {
                                        store.setFavorite(Section.RADIO, station.key, !favorite)
                                        favorites = store.favorites(Section.RADIO)
                                        favoriteTimes = store.favoriteAddedAt(Section.RADIO)
                                        notify(if (!favorite) "Добавлено в избранное" else "Удалено из избранного")
                                    }.onFailure {
                                        notify("Не удалось обновить избранное")
                                    }
                                }
                            },
                            logoSize = 96.dp,
                            isRadio = true,
                            hapticsEnabled = hapticsEnabled,
                            soundEnabled = soundEnabled,
                            activeRadio = active,
                            radioStatus = if (active) {
                                when {
                                    error != null -> "ошибка"
                                    playing -> "играет"
                                    else -> "пауза"
                                }
                            } else null,
                            radioTimer = if (active) formatShortTimer(displayedTimerMs / 1000L) else null,
                            radioBump = if (active && playing) radioBumpNonce else 0,
                            radioPlaying = active && playing,
                            activeFocusRequester = if (active) activeStationFocusRequester else null,
                            showRadioInfo = radioShowInfoButton,
                            onInfo = { infoStation = station },
                            onToggle = if (active) {
                                {
                                    val activeIndex = RADIO_STATIONS.indexOf(station)
                                    if (activeIndex >= 0) scope.launch { toggleActiveStation(activeIndex, station) }
                                }
                            } else null
                        )
                    }
                }


                if (eqDialog) {
                    RadioEqualizerDialog(
                        settings = eqSettings,
                        onDismiss = { eqDialog = false },
                        onSave = { updated ->
                            scope.launch { store.setRadioEqualizer(updated) }
                            eqDialog = false
                        }
                    )
                }

                infoStation?.let { station ->
                    RadioStationInfoDialog(
                        station = station,
                        onDismiss = { infoStation = null }
                    )
                }

                ScrollTopButtonV37(
                    listState = list,
                    hapticsEnabled = hapticsEnabled,
                    soundEnabled = soundEnabled,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.displayCutout))
                        .padding(12.dp),
                    ignoreProgrammaticScroll = isRestoringActiveScroll
                )
            }

        }
    }
}

@Composable
private fun Tv(
    player: PlayerController,
    store: SettingsStore,
    restore: StreamItem?,
    dismissRestore: () -> Unit,
    saveLast: (StreamItem) -> Unit,
    back: () -> Unit,
    settings: () -> Unit,
    fullChanged: (Boolean) -> Unit,
    sleepRemaining: Long,
    sleepUntil: Long,
    sleepMinutes: Long,
    onSleep: (Long) -> Unit,
    onCancelSleep: () -> Unit,
    notify: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val repo = remember(context, store) { PlaylistRepository(context.applicationContext, store) }
    val list = rememberLazyListState()
    val network by rememberNetworkState()
    val error by player.error.collectAsState()
    val waiting by player.waitingForNetwork.collectAsState()
    val isPlaying by player.isPlaying.collectAsState()
    var channels by remember { mutableStateOf(emptyList<StreamItem>()) }
    var favorites by remember { mutableStateOf(emptySet<String>()) }
    var health by remember { mutableStateOf(emptyMap<String, AvailabilityStatus>()) }
    var full by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var query by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var stamp by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var loading by remember { mutableStateOf(true) }
    var refreshing by remember { mutableStateOf(false) }
    var fallbackMessage by remember { mutableStateOf<String?>(null) }
    var playbackJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    KeepSystemBarsVisible()

    suspend fun loadSource() {
        val sourceKey = store.activeSourceKey()
        repo.loadCached(sourceKey)?.let { channels = it; loading = false }
        repo.loadSource(sourceKey)
            .onSuccess { channels = it; loading = false; repo.warmFallbacks() }
            .onFailure { loading = false; notify("Возникла проблема. Обсуждаем решения в Telegram.") }
    }

    LaunchedEffect(Unit) {
        favorites = store.favorites(Section.TV)
        val saved = store.scrollPosition(Section.TV)
        list.scrollToItem(saved.first.coerceAtLeast(0), saved.second)
        loadSource()
    }
    LaunchedEffect(Unit) {
        UsageTicker(
            store,
            Section.TV,
            channelIdProvider = { channels.getOrNull(selected)?.name },
            activeProvider = { full && player.isPlaying.value }
        ).run()
    }
    LaunchedEffect(list) {
        snapshotFlow { list.firstVisibleItemIndex to list.firstVisibleItemScrollOffset }
            .collect { (first, offset) -> store.saveScrollPosition(Section.TV, first, offset) }
    }
    LaunchedEffect(channels) {
        if (channels.isNotEmpty()) health = scanAvailability(channels.take(18), health)
    }
    LaunchedEffect(list.firstVisibleItemIndex, channels, health) {
        if (channels.isEmpty()) return@LaunchedEffect
        val first = list.firstVisibleItemIndex.coerceIn(0, channels.lastIndex)
        val end = minOf(channels.size, first + 20)
        if (end > first) {
            val pending = channels.subList(first, end).filter { health[it.url] == null }
            if (pending.isNotEmpty()) health = scanAvailability(pending, health)
        }
    }
    LaunchedEffect(error) { if (error != null && full) notify("Возникла проблема. Обсуждаем решения в Telegram.") }
    SearchAutoClose(searchOpen, query, stamp) {
        query = ""
        searchOpen = false
    }
    BackHandler(enabled = searchOpen && !full) {
        query = ""
        searchOpen = false
        stamp = System.currentTimeMillis()
    }
    LaunchedEffect(full) { fullChanged(full) }

    fun candidates(item: StreamItem): List<String> = listOf(item.url) + repo.fallbackUrlsFor(item.name)

    fun previousIndex(start: Int): Int {
        if (channels.isEmpty()) return -1
        var cursor = start
        repeat(channels.size - 1) {
            cursor = (cursor - 1 + channels.size) % channels.size
            if (health[channels[cursor].url] != AvailabilityStatus.OFFLINE) return cursor
        }
        return -1
    }

    fun nextIndex(start: Int): Int {
        if (channels.isEmpty()) return -1
        var cursor = start
        repeat(channels.size - 1) {
            cursor = (cursor + 1 + channels.size) % channels.size
            if (health[channels[cursor].url] != AvailabilityStatus.OFFLINE) return cursor
        }
        return -1
    }

    fun startPlayback(startIndex: Int) {
        playbackJob?.cancel()
        playbackJob = scope.launch {
            if (channels.isEmpty()) return@launch
            var cursor = startIndex.coerceIn(0, channels.lastIndex)
            repeat(channels.size) {
                selected = cursor
                fallbackMessage = null
                val result = player.playWithFallback(candidates(channels[cursor]))
                if (result >= 0) {
                    saveLast(channels[cursor])
                    return@launch
                }
                fallbackMessage = "Канал временно недоступен — переключаю на следующий"
                delay(3000L)
                cursor = nextIndex(cursor)
                if (cursor < 0) {
                    full = false
                    fallbackMessage = null
                    return@launch
                }
            }
            full = false
            fallbackMessage = null
        }
    }

    if (full && selected in channels.indices) {
        TvPlayer(
            player = player,
            channel = channels[selected],
            error = if (fallbackMessage == null) error else null,
            waiting = waiting || !network,
            isPlaying = isPlaying,
            noticeMessage = fallbackMessage,
            onBack = { playbackJob?.cancel(); full = false },
            onPrev = {
                val i = previousIndex(selected)
                if (i >= 0) startPlayback(i)
            },
            onNext = {
                val i = nextIndex(selected)
                if (i >= 0) startPlayback(i)
            },
            onPause = { player.toggle() },
            onResetZoom = { zoomByChannel.remove(channels[selected].key) },
            sleepRemaining = sleepRemaining,
            sleepUntil = sleepUntil,
            sleepMinutes = sleepMinutes,
            onSleep = onSleep,
            onCancelSleep = onCancelSleep
        )
        return
    }

    val ordered = channels.sortedWith(compareByDescending<StreamItem> { favorites.contains(it.key) }.thenBy { it.name.lowercase(Locale.ROOT) })
    val filtered = fuzzyFilter(ordered, query)

    Surface(Modifier.fillMaxSize(), color = Bg) {
        Column(Modifier.fillMaxSize()) {
            Header(
                title = "ТЕЛЕВИЗОР",
                timer = "",
                back = back,
                settings = settings,
                searchOpen = searchOpen,
                query = query,
                onSearchOpen = { searchOpen = true; stamp = System.currentTimeMillis() },
                onQuery = { query = it; stamp = System.currentTimeMillis() },
                onSearchClose = { query = ""; searchOpen = false; stamp = System.currentTimeMillis() },
                onRefresh = {
                    scope.launch {
                        refreshing = true
                        repo.loadSource(store.activeSourceKey())
                            .onSuccess { channels = it; health = emptyMap(); repo.warmFallbacks() }
                            .onFailure { notify("Возникла проблема. Обсуждаем решения в Telegram.") }
                        refreshing = false
                    }
                }
            )
            restore?.let { item ->
                RestoreBanner(
                    item = item,
                    onContinue = {
                        val i = channels.indexOfFirst { it.url == item.url || it.name.equals(item.name, ignoreCase = true) }
                        if (i >= 0) { selected = i; full = true; startPlayback(i) }
                        else notify("Сохранённый канал больше не найден")
                    },
                    onClose = dismissRestore
                )
            }
            when {
                loading -> SkeletonList()
                filtered.isEmpty() -> if (query.isBlank()) EmptyPlaylistState() else EmptySearchState()
                else -> PullToRefreshBox(
                    isRefreshing = refreshing,
                    onRefresh = {
                        scope.launch {
                            refreshing = true
                            repo.loadSource(store.activeSourceKey())
                                .onSuccess { channels = it; health = emptyMap(); repo.warmFallbacks() }
                                .onFailure { notify("Возникла проблема. Обсуждаем решения в Telegram.") }
                            refreshing = false
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        state = list,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(10.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        items(filtered, key = { it.key }) { channel ->
                            val offline = health[channel.url] == AvailabilityStatus.OFFLINE
                            val favorite = favorites.contains(channel.key)
                            ChannelRow(
                                item = channel,
                                favorite = favorite,
                                playing = false,
                                offline = offline,
                                onPlay = {
                                    val i = channels.indexOfFirst { it.key == channel.key }
                                    if (i >= 0) { selected = i; full = true; startPlayback(i) }
                                },
                                onFavorite = {
                                    scope.launch {
                                        runCatching {
                                            store.setFavorite(Section.TV, channel.key, !favorite)
                                            favorites = store.favorites(Section.TV)
                                            notify(if (!favorite) "Добавлено в избранное" else "Удалено из избранного")
                                        }.onFailure { notify("Не удалось обновить избранное") }
                                    }
                                },
                                logoSize = 56.dp,
                                preferRemoteLogo = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun TvPlayer(
    player: PlayerController,
    channel: StreamItem,
    error: String?,
    waiting: Boolean,
    isPlaying: Boolean,
    noticeMessage: String?,
    onBack: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onPause: () -> Unit,
    onResetZoom: () -> Unit,
    sleepRemaining: Long,
    sleepUntil: Long,
    sleepMinutes: Long,
    onSleep: (Long) -> Unit,
    onCancelSleep: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val settingsStore = remember(context) { SettingsStore(context.applicationContext) }
    val hapticsEnabled by settingsStore.hapticsFlow().collectAsState(true)
    val soundEnabled by settingsStore.soundFeedbackFlow().collectAsState(true)
    val portrait = LocalConfiguration.current.screenWidthDp < LocalConfiguration.current.screenHeightDp
    val haptic = LocalHapticFeedback.current
    var controls by remember(channel.key) { mutableStateOf(true) }
    var taps by remember(channel.key) { mutableIntStateOf(0) }
    var zoom by remember(channel.key) { mutableFloatStateOf(zoomByChannel[channel.key] ?: 1f) }
    var sleepMenu by remember(channel.key) { mutableStateOf(false) }
    var sleepMenuToken by remember(channel.key) { mutableIntStateOf(0) }
    val controller = remember(activity) { activity?.let { WindowInsetsControllerCompat(it.window, it.window.decorView) } }

    fun showBars() { controller?.show(WindowInsetsCompat.Type.systemBars()) }
    fun hideBars() { controller?.hide(WindowInsetsCompat.Type.systemBars()) }

    LaunchedEffect(Unit) { hideBars() }
    LaunchedEffect(controls) {
        if (controls) {
            showBars()
            delay(5000L)
            controls = false
            hideBars()
        } else hideBars()
    }
    LaunchedEffect(sleepMenu, sleepMenuToken) {
        if (sleepMenu) {
            delay(5000L)
            sleepMenu = false
        }
    }
    DisposableEffect(Unit) { onDispose { showBars() } }
    BackHandler { if (sleepMenu) sleepMenu = false else onBack() }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .pointerInput(channel.key) {
                detectTapGestures(onTap = {
                    controls = true
                    taps++
                    if (taps >= 3) {
                        zoom = 1f
                        zoomByChannel.remove(channel.key)
                        onResetZoom()
                        taps = 0
                    }
                    showBars()
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                })
            }
            .pointerInput(channel.key) {
                detectTransformGestures { _, _, gestureZoom, _ ->
                    zoom = (zoom * gestureZoom).coerceIn(1f, 3f)
                    zoomByChannel[channel.key] = zoom
                    controls = true
                    showBars()
                }
            }
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = zoom, scaleY = zoom),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    this.player = player.player
                    setShutterBackgroundColor(AColor.BLACK)
                    setKeepContentOnPlayerReset(true)
                }
            }
        )
        AnimatedVisibility(
            visible = controls,
            modifier = Modifier.fillMaxSize(),
            enter = slideInVertically(initialOffsetY = { -it }, animationSpec = spring()) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = spring()) + fadeOut()
        ) {
            Box(Modifier.fillMaxSize().padding(top = 8.dp)) {
                Row(
                    Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.displayCutout),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    IconButton(onClick = { showBars(); onBack() }) {
                        Icon(Icons.Default.ArrowBack, "Назад", tint = Red, modifier = Modifier.size(28.dp))
                    }
                    Row {
                        IconButton(onClick = { zoom = 1f; zoomByChannel.remove(channel.key); showBars(); onResetZoom() }) {
                            Icon(Icons.Default.Refresh, "Сбросить зум", tint = Red, modifier = Modifier.size(26.dp))
                        }
                        IconButton(onClick = {
                            InteractionFeedback.vibrate(context,hapticsEnabled)
                            InteractionFeedback.beep(context,soundEnabled)
                            showBars(); sleepMenu = !sleepMenu; sleepMenuToken++
                        }) {
                            Icon(Icons.Default.AccessTime, "Таймер сна", tint = Red, modifier = Modifier.size(26.dp))
                        }
                    }
                }
                Row(
                    Modifier.align(Alignment.Center).padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    IconButton(onClick = { showBars(); onPrev() }, Modifier.size(58.dp)) {
                        Icon(Icons.Default.SkipPrevious, "Предыдущий канал", tint = Red, modifier = Modifier.size(42.dp))
                    }
                    IconButton(onClick = { showBars(); onPause() }, Modifier.size(78.dp)) {
                        Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Пауза", tint = Red, modifier = Modifier.size(60.dp))
                    }
                    IconButton(onClick = { showBars(); onNext() }, Modifier.size(58.dp)) {
                        Icon(Icons.Default.SkipNext, "Следующий канал", tint = Red, modifier = Modifier.size(42.dp))
                    }
                }
                Text(
                    channel.name,
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp, start = 16.dp, end = 16.dp),
                    color = Color.White,
                    fontSize = if (portrait) 12.sp else 14.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
        if (sleepMenu) {
            Popup(
                alignment = Alignment.TopEnd,
                onDismissRequest = { sleepMenu = false },
                properties = PopupProperties(focusable = true, dismissOnBackPress = true, dismissOnClickOutside = true)
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(top = 56.dp, end = 8.dp).width(240.dp)
                ) {
                    Column(Modifier.padding(10.dp).heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                        Text("Таймер сна", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SleepOptions.forEach { (minutes, label) ->
                                val active = minutes == sleepMinutes && sleepUntil > System.currentTimeMillis()
                                Card(
                                    onClick = {
                                        InteractionFeedback.vibrate(context,hapticsEnabled)
                                        InteractionFeedback.beep(context,soundEnabled)
                                        if (active) onCancelSleep() else onSleep(minutes)
                                        sleepMenu = false
                                    },
                                    modifier = Modifier.size(68.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (active) Red else PanelAlt),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, if (active) Red else Gray)
                                ) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text(
                                            if (active) formatTimerCircle(sleepRemaining) else label,
                                            color = if (active) Color(0xFFFFD6D6) else Color.White,
                                            fontSize = if (active) 11.sp else 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                        if (sleepUntil > System.currentTimeMillis()) {
                            Spacer(Modifier.height(6.dp))
                            Text("Нажмите активный таймер, чтобы отменить", color = Color.LightGray, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
        noticeMessage?.let { Text(it, Modifier.align(Alignment.Center).padding(horizontal = 24.dp), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center) }
        if (waiting) Text("Сигнал утерян, перепроверьте подключение к сети", Modifier.align(Alignment.BottomCenter).padding(12.dp), color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center)
        if (error != null && noticeMessage == null) Text("Возникла проблема. Обсуждаем решения в Telegram.", Modifier.align(Alignment.Center).padding(24.dp), color = Color.White, textAlign = TextAlign.Center)
    }
}
@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun Settings(
    store: SettingsStore,
    pip: Boolean,
    sleepRemaining: Long,
    sleepUntil: Long,
    sleepMinutes: Long,
    onBack: () -> Unit,
    onPip: (Boolean) -> Unit,
    onSleep: (Long) -> Unit,
    onCancelSleep: () -> Unit,
    onResetStats: (Section) -> Unit,
    onSource: (String) -> Unit,
    onDisclaimer: () -> Unit,
    notify: (String, Long) -> Unit,
    notificationsEnabled: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    holidayNotificationsEnabled: Boolean,
    onHolidayNotificationsChange: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    updateAvailable: Boolean,
    onResetAll: () -> Unit
) {
    val tvUsage by store.usageFlow(Section.TV).collectAsState(0L)
    val radioUsage by store.usageFlow(Section.RADIO).collectAsState(0L)
    val tvChannels by store.channelUsageFlow(Section.TV).collectAsState(emptyMap())
    val radioStations by store.channelUsageFlow(Section.RADIO).collectAsState(emptyMap())
    var statsNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val tvSession by store.usageSessionFlow(Section.TV).collectAsState(initial = null)
    val radioSession by store.usageSessionFlow(Section.RADIO).collectAsState(initial = null)
    LaunchedEffect(Unit) {
        while (true) {
            statsNow = System.currentTimeMillis()
            delay(10_000L)
        }
    }
    val tvElapsed = ((statsNow - (tvSession?.startedAtMs ?: statsNow)).coerceAtLeast(0L) / 1000L)
    val radioElapsed = ((statsNow - (radioSession?.startedAtMs ?: statsNow)).coerceAtLeast(0L) / 1000L)
    val tvProjectedUsage = maxOf(tvUsage, (tvSession?.baseTotalSeconds ?: tvUsage) + tvElapsed)
    val radioProjectedUsage = maxOf(radioUsage, (radioSession?.baseTotalSeconds ?: radioUsage) + radioElapsed)
    val tvChannelsLive = remember(tvChannels, tvSession, statsNow) {
        tvChannels.toMutableMap().apply {
            tvSession?.let { session ->
                val projected = session.baseChannelSeconds + tvElapsed
                this[session.channelId] = maxOf(this[session.channelId] ?: 0L, projected)
            }
        }
    }
    val radioStationsLive = remember(radioStations, radioSession, statsNow) {
        radioStations.toMutableMap().apply {
            radioSession?.let { session ->
                val projected = session.baseChannelSeconds + radioElapsed
                this[session.channelId] = maxOf(this[session.channelId] ?: 0L, projected)
            }
        }
    }
    val scope = rememberCoroutineScope()
    val settingsContext = LocalContext.current.applicationContext
    val tvRepo = remember(settingsContext, store) { TvPlaylistRepositoryV8(settingsContext, store) }
    var tvCatalog by remember { mutableStateOf(emptyList<StreamItem>()) }
    var activeSourceKey by remember { mutableStateOf(builtinSourceKey(0)) }
    val hiddenChannels by store.hiddenChannelsFlow(activeSourceKey).collectAsState(emptySet())
    var userPlaylists by remember { mutableStateOf(emptyList<UserPlaylist>()) }
    var sourceDialog by remember { mutableStateOf(false) }
    var addDialog by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<UserPlaylist?>(null) }
    var newName by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }
    var addDialogError by remember { mutableStateOf<String?>(null) }
    val energyMode by store.energySavingModeFlow().collectAsState("OFF")
    val systemPowerSave = rememberSystemPowerSave()
    val energySaving = energyMode == "ON" || (energyMode == "AUTO" && systemPowerSave)
    val hapticsEnabled by store.hapticsFlow().collectAsState(true)
    val soundEnabled by store.soundFeedbackFlow().collectAsState(true)
    val autoStart by store.autoStartFlow().collectAsState(true)
    val logShareTransition = rememberInfiniteTransition(label = "log-share-pulse")
    val logSharePulse by logShareTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(tween(750), repeatMode = RepeatMode.Reverse),
        label = "log-share-pulse-scale"
    )
    val logShareScale = if (energySaving) 1f else logSharePulse
    var pinEnabled by remember { mutableStateOf(false) }
    var pinDialog by remember { mutableStateOf(false) }
    var pinDisableDialog by remember { mutableStateOf(false) }
    var logDialogText by remember { mutableStateOf<String?>(null) }
    var resetAllConfirm by remember { mutableStateOf(false) }
    val pinStore = remember(settingsContext) { PinSecurityStore(settingsContext) }
    val backupImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val raw = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        val input = settingsContext.contentResolver.openInputStream(uri)
                            ?: error("Не удалось открыть файл резервной копии.")
                        input.use { stream ->
                            val output = java.io.ByteArrayOutputStream()
                            val buffer = ByteArray(8192)
                            var total = 0
                            while (true) {
                                val count = stream.read(buffer)
                                if (count < 0) break
                                total += count
                                require(total <= 2_000_000) { "Файл резервной копии слишком большой." }
                                output.write(buffer, 0, count)
                            }
                            String(output.toByteArray(), Charsets.UTF_8)
                        }
                    }
                    store.importSettingsBackup(raw)
                    val currentSource = store.activeSourceKey()
                    activeSourceKey = currentSource
                    userPlaylists = store.userPlaylists()
                    store.hiddenChannels(currentSource)
                }.onSuccess {
                    notify("Настройки загружены", 3000L)
                }.onFailure {
                    notify(it.message ?: "Не удалось загрузить настройки", 4000L)
                }
            }
        }
    }

    fun toggleFeedback() {
        InteractionFeedback.vibrate(settingsContext, hapticsEnabled, 55L, 180)
        InteractionFeedback.beep(settingsContext, soundEnabled)
    }

    LaunchedEffect(Unit) { pinEnabled = pinStore.isEnabled() }

    KeepSystemBarsVisible()

    LaunchedEffect(Unit) {
        val currentSource = store.activeSourceKey()
        activeSourceKey = currentSource
        store.hiddenChannels(currentSource)
        userPlaylists = store.userPlaylists()
    }
    LaunchedEffect(hiddenChannels, activeSourceKey) {
        if (hiddenChannels.isEmpty()) {
            tvCatalog = emptyList()
        } else {
            val cached = runCatching { tvRepo.cached(activeSourceKey) }.getOrNull()
            tvCatalog = cached?.items.orEmpty()
            if (tvCatalog.isEmpty()) {
                tvCatalog = runCatching { tvRepo.load(activeSourceKey).getOrNull()?.items.orEmpty() }.getOrDefault(emptyList())
            }
        }
    }

    val selectedSourceName = when {
        activeSourceKey.startsWith(BUILTIN_SOURCE_PREFIX) ->
            activeSourceKey.removePrefix(BUILTIN_SOURCE_PREFIX).toIntOrNull()
                ?.let { TV_SOURCES.getOrNull(it)?.name }
                ?: TV_SOURCES.firstOrNull()?.name.orEmpty()
        activeSourceKey.startsWith(USER_SOURCE_PREFIX) ->
            userPlaylists.firstOrNull { it.key == activeSourceKey }?.name ?: "Мой плейлист"
        else -> TV_SOURCES.firstOrNull()?.name.orEmpty()
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Red) }
                Text("НАСТРОЙКИ", fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("ТАЙМЕР СНА", color = Red, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    SleepGrid(
                        remaining = sleepRemaining,
                        until = sleepUntil,
                        duration = sleepMinutes,
                        onSelect = onSleep,
                        onCancel = onCancelSleep,
                        hapticsEnabled = hapticsEnabled,
                        soundEnabled = soundEnabled
                    )
                }
            }
        }
        item { DonationCard() }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("СТАТИСТИКА", color = Red, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)

                    Spacer(Modifier.height(8.dp))
                    Text("ТЕЛЕВИЗОР", color = Pink, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    UsageLine("Общее время просмотра Телевизора", tvProjectedUsage)
                    Spacer(Modifier.height(4.dp))
                    Text("ТОП-3 Активных канала:", color = Orange, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    TopStats(tvChannelsLive)
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { onResetStats(Section.TV) },
                        modifier = Modifier.height(40.dp).align(Alignment.Start),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PanelAlt)
                    ) { Text("Сбросить счётчик просмотров", fontSize = 13.sp, maxLines = 1, softWrap = false) }

                    Spacer(Modifier.height(12.dp))
                    Text("РАДИО", color = Pink, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    UsageLine("Общее время прослушивания Радио", radioProjectedUsage)
                    Spacer(Modifier.height(4.dp))
                    Text("ТОП-3 Активных станции:", color = Orange, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    TopStats(radioStationsLive)
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { onResetStats(Section.RADIO) },
                        modifier = Modifier.height(40.dp).align(Alignment.Start),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PanelAlt)
                    ) { Text("Сбросить счётчик прослушивания", fontSize = 13.sp, maxLines = 1, softWrap = false) }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("ИСТОЧНИК ТВ-ПЛЕЙЛИСТА", color = Red, fontWeight = FontWeight.Bold)
                    Text(selectedSourceName, color = Orange, fontSize = 12.sp, maxLines = 2)
                    Button(
                        onClick = { sourceDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Red)
                    ) { Text("ВЫБРАТЬ ИСТОЧНИК") }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ЭНЕРГОСБЕРЕЖЕНИЕ", color = if (energySaving) Red else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("AMOLED-чёрный фон и облегчённые анимации", fontSize = 11.sp, color = Gray)
                        }
                        Switch(
                            checked = energySaving,
                            onCheckedChange = { enabled ->
                                toggleFeedback()
                                scope.launch { store.setEnergySavingMode(if (enabled) "ON" else "OFF") }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Red, uncheckedThumbColor = Color.White, uncheckedTrackColor = Gray)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Режим: " + when (energyMode) {
                                "ON" -> "ВКЛ"
                                "OFF" -> "ВЫКЛ"
                                else -> "АВТО"
                            },
                            color = Gray, fontSize = 10.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = { scope.launch { store.setEnergySavingMode("AUTO") } }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                            Text("АВТО", color = Red, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("АВТОЗАПУСК", fontSize = 16.sp)
                        Text("Экран не будет блокироваться, пока приложение активно", fontSize = 11.sp, color = Gray)
                    }
                    Switch(
                        checked = autoStart,
                        onCheckedChange = { enabled -> toggleFeedback(); scope.launch { store.setAutoStartEnabled(enabled) } },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Red, uncheckedThumbColor = Color.White, uncheckedTrackColor = Gray)
                    )
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ВИБРАЦИОННЫЙ ОТКЛИК", fontSize = 16.sp)
                    }
                    Switch(
                        checked = hapticsEnabled,
                        onCheckedChange = { enabled -> toggleFeedback(); scope.launch { store.setHapticsEnabled(enabled) } },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Red, uncheckedThumbColor = Color.White, uncheckedTrackColor = Gray)
                    )
                }
            }
        }
        item {
            Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(14.dp)){
                Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f)){Text("ЗВУКОВОЙ ОТКЛИК",fontSize=16.sp)}
                    Switch(checked = soundEnabled, onCheckedChange = { enabled -> toggleFeedback(); scope.launch { store.setSoundFeedbackEnabled(enabled) } }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Red, uncheckedThumbColor = Color.White, uncheckedTrackColor = Gray))
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ПОКАЗЫВАТЬ УВЕДОМЛЕНИЯ", fontSize = 16.sp)
                        Text("Всплывающие сообщения о действиях приложения", color = Gray, fontSize = 12.sp)
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { enabled -> toggleFeedback(); onNotificationsChange(enabled) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Red,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Gray
                        )
                    )
                }
            }
        }
        item {
            val nearestHoliday = HolidayManager.nextUpcoming(settingsContext, java.time.LocalDate.now())
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Оповещать о памятных датах в России", fontSize = 16.sp)
                        Text(
                            nearestHoliday?.let {
                                "Ближайшая дата: " + HolidayManager.formatDateShort(it.date) + " — " + it.name
                            } ?: "Ближайшая дата: не указана",
                            color = Gray,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = holidayNotificationsEnabled,
                        onCheckedChange = { enabled -> toggleFeedback(); onHolidayNotificationsChange(enabled) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Red,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Gray
                        )
                    )
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("КАРТИНКА В КАРТИНКЕ", fontSize = 16.sp)
                    }
                    Switch(
                        checked = pip,
                        onCheckedChange = { enabled -> toggleFeedback(); onPip(enabled) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Red,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Gray
                        )
                    )
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Pin-код на вход", color = if (pinEnabled) Red else Color.White, modifier = Modifier.weight(1f))
                    Switch(
                        checked = pinEnabled,
                        onCheckedChange = { enabled ->
                            toggleFeedback()
                            if (enabled) pinDialog = true else pinDisableDialog = true
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Red,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Gray
                        )
                    )
                }
            }
        }
        item {
            Card(
                onClick = {
                    scope.launch {
                        runCatching { LogExporter.buildText(settingsContext, store) }
                            .onSuccess { logDialogText = it }
                            .onFailure { notify("Не удалось подготовить логи", 3000L) }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ЭКСПОРТ ЛОГОВ", fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.Share, "Показать логи", tint = Red, modifier = Modifier.graphicsLayer(scaleX = logShareScale, scaleY = logShareScale))
                }
            }
        }
        item {
            Card(
                onClick = {
                    scope.launch {
                        runCatching {
                            val json = store.exportSettingsBackup()
                            val timestamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT)
                                .format(java.util.Date())
                            val file = java.io.File(settingsContext.cacheDir, "RadioTV_Настройки_$timestamp.json")
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                file.writeText(json, Charsets.UTF_8)
                            }
                            val uri = androidx.core.content.FileProvider.getUriForFile(
                                settingsContext,
                                "${settingsContext.packageName}.fileprovider",
                                file
                            )
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                clipData = ClipData.newUri(settingsContext.contentResolver, "Radio.TV settings", uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            settingsContext.startActivity(
                                Intent.createChooser(sendIntent, "Поделиться настройками Radio.TV")
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }.onFailure {
                            notify(it.message ?: "Не удалось сохранить настройки", 4000L)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("СОХРАНИТЬ НАСТРОЙКИ", fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Icon(
                        Icons.Default.Share,
                        "Поделиться настройками",
                        tint = Red,
                        modifier = Modifier.graphicsLayer(scaleX = logShareScale, scaleY = logShareScale)
                    )
                }
            }
        }
        item {
            Card(
                onClick = { backupImportLauncher.launch("application/json") },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("ЗАГРУЗИТЬ НАСТРОЙКИ", fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.FolderOpen, "Выбрать файл настроек", tint = Red)
                }
            }
        }
        if (hiddenChannels.isNotEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("СКРЫТЫЕ КАНАЛЫ", color = Red, fontWeight = FontWeight.Bold)
                        hiddenChannels.sorted().forEach { key ->
                            val item = tvCatalog.firstOrNull { it.key == key }
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))) {
                                    if (!item?.logoUrl.isNullOrBlank()) {
                                        RemoteLogoImage(
                                            item!!.logoUrl!!,
                                            item.name,
                                            Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(
                                            Modifier.fillMaxSize().background(PanelAlt, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) { Text("NO", color = Gray, fontSize = 8.sp) }
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    item?.name ?: "Скрытый канал",
                                    Modifier.weight(1f),
                                    color = Color.LightGray,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                TextButton(
                                    onClick = { scope.launch { store.removeHiddenChannel(key, activeSourceKey); notify("Канал восстановлен",3000L) } },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) { Text("Восстановить", color = Red, fontSize = 11.sp) }
                            }
                        }
                        Button(
                            onClick = { scope.launch { store.clearHiddenChannels(activeSourceKey); notify("Канал восстановлен",3000L) } },
                            modifier = Modifier.fillMaxWidth().height(38.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PanelAlt)
                        ) { Text("ВОССТАНОВИТЬ ВСЕ", fontSize = 12.sp) }
                    }
                }
            }
        }
        item {
            Button(
                onClick = { resetAllConfirm = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PanelAlt)
            ) { Text("ВОССТАНОВИТЬ ПО УМОЛЧАНИЮ") }
        }
        item {
            OutlinedButton(onClick = onDisclaimer, modifier = Modifier.fillMaxWidth()) {
                Text("ОТКАЗ ОТ ОТВЕТСТВЕННОСТИ")
            }
        }
        item {
            Card(
                onClick = onCheckUpdate,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = CardDefaults.cardColors(containerColor = if (updateAvailable) Color(0xFF2E7D32) else Red),
                shape = RoundedCornerShape(14.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "ОБНОВИТЬ ПРИЛОЖЕНИЕ",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (resetAllConfirm) {
        AlertDialog(
            onDismissRequest = { resetAllConfirm = false },
            text = { Text("Восстановить настройки по умолчанию?") },
            confirmButton = {
                TextButton(onClick = {
                    resetAllConfirm = false
                    onResetAll()
                }) { Text("Да", color = Red) }
            },
            dismissButton = {
                TextButton(onClick = { resetAllConfirm = false }) { Text("Нет") }
            }
        )
    }

    logDialogText?.let { logText ->
        AlertDialog(
            onDismissRequest = { logDialogText = null },
            title = { Text("ЭКСПОРТ ЛОГОВ") },
            text = {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(logText, color = Color.LightGray, fontSize = 10.sp)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val clipboard = settingsContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Radio.TV logs", logText))
                        val shared = shareText(settingsContext, logText, "Поделиться логами Radio.TV", showFailureToast = false)
                        notify("Скопировано", if (shared) 3000L else 2000L)
                    }
                ) { Text("СКОПИРОВАТЬ", color = Red) }
            },
            dismissButton = {
                TextButton(onClick = { logDialogText = null }) { Text("ЗАКРЫТЬ") }
            }
        )
    }

    if (sourceDialog) {
        AlertDialog(
            onDismissRequest = { sourceDialog = false },
            title = { Text("ИСТОЧНИК ТВ-ПЛЕЙЛИСТА") },
            text = {
                val config = LocalConfiguration.current
                val landscape = config.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
                val sourceListMaxHeight = if (landscape) (config.screenHeightDp.dp - 250.dp).coerceAtLeast(90.dp) else 420.dp
                Column(Modifier.fillMaxWidth()) {
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = sourceListMaxHeight)) {
                        if (userPlaylists.isNotEmpty()) {
                            item {
                                Text("МОИ ПЛЕЙЛИСТЫ", color = Red, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
                            }
                            items(userPlaylists, key = { it.key }) { playlist ->
                                Row(
                                    Modifier.fillMaxWidth().combinedClickable(onClick = {
                                        activeSourceKey = playlist.key
                                        sourceDialog = false
                                        onSource(playlist.key)
                                    }),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = activeSourceKey == playlist.key,
                                        onClick = {
                                            activeSourceKey = playlist.key
                                            sourceDialog = false
                                            onSource(playlist.key)
                                        }
                                    )
                                    Text(
                                        playlist.name,
                                        Modifier.padding(6.dp).weight(1f),
                                        color = if (activeSourceKey == playlist.key) Orange else Color.White,
                                        maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                    IconButton(onClick = { deleteCandidate = playlist }) {
                                        Icon(Icons.Default.Delete, "Удалить плейлист", tint = Red)
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text("ВСТРОЕННЫЕ ИСТОЧНИКИ", color = Red, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
                        }
                        items(TV_SOURCES) { source ->
                            val i = TV_SOURCES.indexOf(source)
                            val key = builtinSourceKey(i)
                            Row(
                                Modifier.fillMaxWidth().combinedClickable(onClick = {
                                    activeSourceKey = key
                                    sourceDialog = false
                                    onSource(key)
                                }),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = activeSourceKey == key,
                                    onClick = {
                                        activeSourceKey = key
                                        sourceDialog = false
                                        onSource(key)
                                    }
                                )
                                Text(
                                    source.name,
                                    Modifier.padding(6.dp).weight(1f),
                                    color = if (activeSourceKey == key) Orange else Color.White
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            newName = ""
                            newUrl = ""
                            addDialogError = null
                            sourceDialog = false
                            addDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Red)
                    ) { Text("ДОБАВИТЬ СВОЙ ПЛЕЙЛИСТ") }
                }
            },
            confirmButton = { TextButton(onClick = { sourceDialog = false }) { Text("ЗАКРЫТЬ") } }
        )
    }

    if (addDialog) {
        val urlOk = newUrl.trim().startsWith("http://", true) || newUrl.trim().startsWith("https://", true)
        AlertDialog(
            onDismissRequest = { addDialog = false },
            title = { Text("ДОБАВИТЬ СВОЙ ПЛЕЙЛИСТ") },
            text = {
                val config = LocalConfiguration.current
                val landscape = config.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
                val formModifier = if (landscape) Modifier.fillMaxWidth().heightIn(max = (config.screenHeightDp.dp - 170.dp).coerceAtLeast(100.dp)).verticalScroll(rememberScrollState()) else Modifier
                Column(formModifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it; addDialogError = null }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Название плейлиста") })
                    OutlinedTextField(value = newUrl, onValueChange = { newUrl = it; addDialogError = null }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("URL плейлиста") }, placeholder = { Text("https://.../playlist.m3u") })
                    addDialogError?.let { message ->
                        Text(message, color = Red, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(top = 2.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = newName.trim()
                        val url = newUrl.trim()
                        val valid = name.isNotBlank() && (url.startsWith("http://", true) || url.startsWith("https://", true))
                        if (!valid) return@TextButton
                        addDialogError = null
                        scope.launch {
                            if (store.userPlaylists().size >= 5) {
                                addDialogError = "Можно добавить не более 5 пользовательских плейлистов"
                                return@launch
                            }
                            val added = runCatching { store.addUserPlaylist(name, url) }.getOrDefault(false)
                            if (added) {
                                userPlaylists = store.userPlaylists()
                                addDialog = false
                                addDialogError = null
                            } else {
                                addDialogError = "Не удалось добавить плейлист. Проверьте URL и отсутствие дубликата."
                            }
                        }
                    },
                    enabled = newName.isNotBlank() && urlOk
                ) { Text("ДОБАВИТЬ", color = Red) }
            },
            dismissButton = { TextButton(onClick = { addDialog = false }) { Text("ОТМЕНА") } }
        )
    }

    deleteCandidate?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Удаление плейлиста") },
            text = { Text("Удалить плейлист «${item.name}»?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            store.removeUserPlaylist(item.url)
                            userPlaylists = store.userPlaylists()
                            if (activeSourceKey == item.key) {
                                activeSourceKey = builtinSourceKey(0)
                                onSource(activeSourceKey)
                            }
                            deleteCandidate = null
                        }
                    }
                ) { Text("Удалить", color = Red) }
            },
            dismissButton = { TextButton(onClick = { deleteCandidate = null }) { Text("Отмена") } }
        )
    }

    if (pinDialog) {
        PinSetupDialog(
            onDismiss = { pinDialog = false },
            onSave = { pin, hint ->
                if (pinStore.enable(pin, hint)) {
                    pinEnabled = true
                    pinDialog = false
                }
            }
        )
    }

    if (pinDisableDialog) {
        PinDisableDialog(
            onDismiss = { pinDisableDialog = false },
            onDisable = {
                pinStore.disable()
                pinEnabled = false
                pinDisableDialog = false
            }
        )
    }
}

@Composable
private fun PinSetupDialog(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PIN-код на вход") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it.filter(Char::isDigit).take(4) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("4 цифры") }
                )
                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it.take(15) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Подсказка (до 15 символов)") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(pin, hint) }, enabled = pin.length == 4) {
                Text("Сохранить", color = Red)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun PinDisableDialog(
    onDismiss: () -> Unit,
    onDisable: () -> Unit
) {
    val context = LocalContext.current
    val store = remember(context) { PinSecurityStore(context) }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Отключить PIN") },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it.filter(Char::isDigit).take(4); error = false },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Текущий PIN") },
                isError = error
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (store.verify(pin)) onDisable() else error = true
                },
                enabled = pin.length == 4
            ) { Text("Отключить", color = Red) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun PinGate(
    activity: MainActivity,
    store: PinSecurityStore,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current

    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var biometricAvailable by rememberSaveable { mutableStateOf(false) }
    var showPinEntry by rememberSaveable { mutableStateOf(false) }
    var failedAttempts by remember { mutableIntStateOf(store.failedAttempts()) }
    var lockoutUntil by remember { mutableLongStateOf(store.lockoutUntil()) }
    var lockoutRemaining by remember { mutableLongStateOf(store.lockoutRemainingMs()) }
    val settingsStore = remember(context) { SettingsStore(context.applicationContext) }
    val hapticsEnabled by settingsStore.hapticsFlow().collectAsState(true)
    val soundEnabled by settingsStore.soundFeedbackFlow().collectAsState(true)
    val notificationsEnabled by settingsStore.notificationsEnabledFlow().collectAsState(true)

    LaunchedEffect(lockoutUntil) {
        while (true) {
            lockoutRemaining = store.lockoutRemainingMs()
            if (lockoutRemaining <= 0L) {
                lockoutUntil = 0L
                failedAttempts = store.failedAttempts()
                break
            }
            delay(250L)
        }
    }

    fun promptBiometric() {
        if (!biometricAvailable) return
        val executor = ContextCompat.getMainExecutor(context)
        BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    store.registerSuccess()
                    failedAttempts = 0
                    onUnlocked()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    showPinEntry = true
                }
            }
        ).authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle("\u00a0")
                .setSubtitle("\u00a0")
                .setNegativeButtonText("Ввести PIN")
                .build()
        )
    }

    LaunchedEffect(Unit) {
        val authenticators =
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        biometricAvailable =
            BiometricManager.from(context).canAuthenticate(authenticators) ==
                BiometricManager.BIOMETRIC_SUCCESS
        if (biometricAvailable) promptBiometric() else showPinEntry = true
    }

    fun tryPin(value: String) {
        if (lockoutRemaining > 0L || value.length != 4) return
        if (store.verify(value)) {
            store.registerSuccess()
            failedAttempts = 0
            lockoutUntil = 0L
            pin = ""
            onUnlocked()
        } else {
            pin = ""
            error = true
            failedAttempts = store.registerFailure()
            lockoutUntil = store.lockoutUntil()
            lockoutRemaining = store.lockoutRemainingMs()
            InteractionFeedback.error(context, hapticsEnabled)
            InteractionFeedback.beep(context, soundEnabled)
        }
    }

    fun appendDigit(digit: Char) {
        if (lockoutRemaining > 0L || pin.length >= 4) return
        error = false
        val next = pin + digit
        pin = next
        if (next.length == 4) tryPin(next)
    }

    val redFlash by animateColorAsState(
        targetValue = if (error) Color(0xFF5A1111).copy(alpha = .72f) else Color.Transparent,
        animationSpec = tween(220),
        label = "pin-error-flash"
    )
    LaunchedEffect(error) {
        if (error) {
            delay(1200L)
            error = false
        }
    }

    val landscape = LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val pinButtonSize = if (landscape) 52.dp else 74.dp
    val pinContent = Modifier
        .fillMaxSize()
        .padding(horizontal = if (landscape) 12.dp else 20.dp, vertical = if (landscape) 4.dp else 18.dp)
    Surface(Modifier.fillMaxSize(), color = Color.Black) {
        Box(Modifier.fillMaxSize()) {
            Column(
                if (landscape) pinContent.verticalScroll(rememberScrollState()) else pinContent,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = if (landscape) Arrangement.Top else Arrangement.Center
            ) {
                Icon(Icons.Default.Fingerprint, "Биометрическая проверка", tint = Red, modifier = Modifier.size(if (landscape) 34.dp else 46.dp))
                Spacer(Modifier.height(if (landscape) 4.dp else 10.dp))
                if (!showPinEntry) {
                    TextButton(onClick = { showPinEntry = true }) {
                        Text("Ввести PIN", color = Red, fontSize = 14.sp)
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(if (landscape) 8.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { i ->
                            Box(
                                Modifier
                                    .size(if (landscape) 12.dp else 15.dp)
                                    .background(if (i < pin.length) Red else PanelAlt, CircleShape)
                                    .border(1.dp, if (error) Red else Gray, CircleShape)
                            )
                        }
                    }
                    Spacer(Modifier.height(if (landscape) 6.dp else 12.dp))
                    if (lockoutRemaining > 0L) {
                        val seconds = (lockoutRemaining + 999L) / 1000L
                        Text(
                            "Ввод заблокирован на 5 минут • %02d:%02d".format(seconds / 60L, seconds % 60L),
                            color = Red,
                            fontSize = if (landscape) 10.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    } else if (failedAttempts > 0) {
                        Text("Неверных попыток: $failedAttempts/5", color = Red, fontSize = if (landscape) 10.sp else 11.sp)
                    }
                    Spacer(Modifier.height(if (landscape) 4.dp else 10.dp))
                    val rows = listOf(
                        listOf('1', '2', '3'),
                        listOf('4', '5', '6'),
                        listOf('7', '8', '9')
                    )
                    rows.forEach { row ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (landscape) 8.dp else 10.dp, Alignment.CenterHorizontally)
                        ) {
                            row.forEach { digit ->
                                Button(
                                    onClick = {
                                        InteractionFeedback.click(context, hapticsEnabled, soundEnabled, allowSound = false)
                                        appendDigit(digit)
                                    },
                                    enabled = lockoutRemaining <= 0L && pin.length < 4,
                                    modifier = Modifier.size(pinButtonSize),
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Panel,
                                        contentColor = Color.White,
                                        disabledContainerColor = PanelAlt
                                    ),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(digit.toString(), fontSize = if (landscape) 19.sp else 24.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                        Spacer(Modifier.height(if (landscape) 4.dp else 10.dp))
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (landscape) 8.dp else 10.dp, Alignment.CenterHorizontally)
                    ) {
                        Button(
                            onClick = {
                                InteractionFeedback.click(context, hapticsEnabled, soundEnabled, allowSound = false)
                                if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                error = false
                            },
                            enabled = lockoutRemaining <= 0L && pin.isNotEmpty(),
                            modifier = Modifier.size(pinButtonSize),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Panel, disabledContainerColor = PanelAlt),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Delete, "Удалить последнюю цифру", tint = Color.White, modifier = Modifier.size(if (landscape) 20.dp else 25.dp))
                        }
                        Button(
                            onClick = {
                                InteractionFeedback.click(context, hapticsEnabled, soundEnabled, allowSound = false)
                                appendDigit('0')
                            },
                            enabled = lockoutRemaining <= 0L && pin.length < 4,
                            modifier = Modifier.size(pinButtonSize),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Panel,
                                contentColor = Color.White,
                                disabledContainerColor = PanelAlt
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("0", fontSize = if (landscape) 19.sp else 24.sp, fontWeight = FontWeight.Medium)
                        }
                        Button(
                            onClick = { promptBiometric() },
                            enabled = biometricAvailable,
                            modifier = Modifier.size(pinButtonSize),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Panel, disabledContainerColor = PanelAlt),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Fingerprint, "Переключиться на биометрию", tint = Red, modifier = Modifier.size(if (landscape) 23.dp else 28.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = {
                        if (notificationsEnabled) {
                            Toast.makeText(context, "Подсказка: " + store.hint(), Toast.LENGTH_LONG).show()
                        }
                    }) {
                        Text("Забыли PIN?", color = Red, fontSize = if (landscape) 10.sp else 12.sp)
                    }
                }
            }
            Box(Modifier.matchParentSize().background(redFlash))
        }
    }
}

@Composable
private fun UsageLine(label: String, seconds: Long) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.LightGray, modifier = Modifier.weight(1f), maxLines = 2)
        Text(formatUsage(seconds), color = Red, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun TopStats(stats: Map<String, Long>) {
    val top = stats.entries
        .filter { it.value >= 60L }
        .sortedWith(
            compareByDescending<Map.Entry<String, Long>> { it.value }
                .thenBy { it.key.lowercase(Locale.ROOT) }
        )
        .take(3)
    if (top.isEmpty()) {
        Text("Пока нет данных", color = Color.Gray, fontSize = 12.sp)
    } else {
        val rankColors = listOf(Color(0xFF00E676), Color(0xFFB388FF), Color(0xFFFFD740))
        top.forEachIndexed { i, entry ->
            val rankColor = rankColors.getOrElse(i) { Color.White }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = rankColor, fontWeight = FontWeight.Bold)) { append((i + 1).toString() + ". ") }
                        withStyle(SpanStyle(color = Color.LightGray)) { append(entry.key) }
                    },
                    Modifier.weight(1f),
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(formatUsage(entry.value), color = Red, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun SleepGrid(
    remaining: Long,
    until: Long,
    duration: Long,
    onSelect: (Long) -> Unit,
    onCancel: () -> Unit,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean
) {
    val options = SleepOptions
    val context = LocalContext.current
    val energySaving = LocalEnergySaving.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        options.forEach { (minutes, label) ->
            val active = minutes == duration && until > System.currentTimeMillis()
            val background by animateColorAsState(if (active) Red else PanelAlt, label = "sleep-$minutes")
            val pulseScale by animateFloatAsState(
                targetValue = if (active && !energySaving) 1.035f else 1f,
                animationSpec = if (active && !energySaving) {
                    infiniteRepeatable(
                        animation = tween(500, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                } else tween(120),
                label = "sleep-$minutes-pulse"
            )
            Card(
                onClick = {
                    InteractionFeedback.click(context,hapticsEnabled,soundEnabled)
                    if (active) onCancel() else onSelect(minutes)
                },
                modifier = Modifier.size(66.dp).graphicsLayer(scaleX = pulseScale, scaleY = pulseScale),
                colors = CardDefaults.cardColors(containerColor = background),
                shape = CircleShape,
                border = BorderStroke(1.dp, if (active) Red else Gray)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (active) formatTimerCircle(remaining) else label,
                        color = if (active) Color(0xFFFFD6D6) else Color.White,
                        fontSize = if (active) 11.sp else 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun DonationCard() {
    val context = LocalContext.current
    val energySaving = LocalEnergySaving.current
    val hapticsEnabled by SettingsStore(context.applicationContext).hapticsFlow().collectAsState(true)
    val transition = rememberInfiniteTransition(label = "donation-heart-transition")
    val heartColorAnimated by transition.animateColor(
        initialValue = Color.White,
        targetValue = Color.White,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3000
                Color.White at 0
                Color(0xFF42A5F5) at 1000
                Color(0xFFF06292) at 2000
                Color.White at 3000
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "donation-heart-color"
    )
    val heartColor=if(energySaving)Color.White else heartColorAnimated
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = if(energySaving)1f else 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "donation-heart-pulse"
    )
    val heartScale by animateFloatAsState(
        targetValue = pulse,
        animationSpec = tween(80, easing = FastOutSlowInEasing),
        label = "donation-heart-scale"
    )
    val starTransition = rememberInfiniteTransition(label = "donation-star")
    val starPulse by starTransition.animateFloat(
        initialValue = 1f,
        targetValue = if(energySaving)1f else 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "donation-star-pulse"
    )

    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Red.copy(alpha = .4f))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Favorite,
                    null,
                    tint = heartColor,
                    modifier = Modifier.graphicsLayer(scaleX = heartScale, scaleY = heartScale)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = Red)) { append("ПОДДЕРЖАТЬ ПРОЕКТ ") }
                        withStyle(SpanStyle(color = Color(0xFFA5D6A7))) { append("USDT (TRC20)") }
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(WALLET, color = Color.LightGray, fontSize = 12.sp, textAlign = TextAlign.Center)
            Button(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Wallet", WALLET))
                    InteractionFeedback.success(context, hapticsEnabled)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Red)
            ) { Text("Копировать") }
            Spacer(Modifier.height(10.dp))
            Surface(Modifier.size(180.dp), color = Color.White, shape = RoundedCornerShape(8.dp)) {
                DonationQrImage(
                    contentDescription = "QR-код для пожертвований",
                    modifier = Modifier.fillMaxSize().padding(4.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Card(
                    onClick = { InteractionFeedback.click(context,hapticsEnabled,false,false); openTelegramOrBrowser(context, TELEGRAM_DONATION) },
                    modifier = Modifier.height(46.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF229ED9)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp).fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("Telegram", color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Canvas(
                            Modifier.size(22.dp).graphicsLayer(scaleX = starPulse, scaleY = starPulse)
                        ) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val outerRadius = size.minDimension * 0.48f
                            val innerRadius = outerRadius * 0.46f
                            val points = (0 until 10).map { index ->
                                val angle = -Math.PI / 2.0 + index * Math.PI / 5.0
                                val radius = if (index % 2 == 0) outerRadius else innerRadius
                                Offset(
                                    center.x + kotlin.math.cos(angle).toFloat() * radius,
                                    center.y + kotlin.math.sin(angle).toFloat() * radius
                                )
                            }
                            val path = androidx.compose.ui.graphics.Path()
                            points.indices.forEach { index ->
                                val previous = points[(index + points.size - 1) % points.size]
                                val current = points[index]
                                val next = points[(index + 1) % points.size]
                                val cut = outerRadius * if (index % 2 == 0) 0.12f else 0.10f
                                fun toward(target: Offset): Offset {
                                    val dx = target.x - current.x
                                    val dy = target.y - current.y
                                    val distance = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
                                    return Offset(
                                        current.x + dx / distance * cut,
                                        current.y + dy / distance * cut
                                    )
                                }
                                val start = toward(previous)
                                val end = toward(next)
                                if (index == 0) path.moveTo(start.x, start.y)
                                else path.lineTo(start.x, start.y)
                                path.quadraticTo(current.x, current.y, end.x, end.y)
                            }
                            path.close()
                            drawPath(path, Color(0xFFFFD740))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DonationQrImage(
    contentDescription: String,
    modifier: Modifier
) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(Unit) {
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("qr_donate.png").use { input ->
                    BitmapFactory.decodeStream(input)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }
    bitmap?.let {
        Image(
            bitmap = it,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = androidx.compose.ui.layout.ContentScale.Fit
        )
    } ?: Box(
        modifier = modifier.background(Color.White),
        contentAlignment = Alignment.Center
    ) {}
}

@Composable
private fun Disclaimer(onBack: () -> Unit) {
    val context = LocalContext.current
    var interactionToken by remember { mutableLongStateOf(0L) }
    var fingerDown by remember { mutableStateOf(false) }

    LaunchedEffect(interactionToken, fingerDown) {
        if (fingerDown) return@LaunchedEffect
        val token = interactionToken
        delay(10_000L)
        if (!fingerDown && token == interactionToken) onBack()
    }

    val scrollConnection = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
            ): Offset {
                interactionToken += 1L
                return Offset.Zero
            }
        }
    }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .nestedScroll(scrollConnection)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        fingerDown = true
                        interactionToken += 1L
                        tryAwaitRelease()
                        fingerDown = false
                        interactionToken += 1L
                    }
                )
            },
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Назад", tint = Red) }
                Text("Отказ от ответственности", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Text(
                """Приложение работает с открытых источников трансляции, которые находятся в свободном доступе. Приложение является бесплатным и работает на добровольных пожертвованиях. Все авторские права сохранены за авторами контента.

При использовании сторонних M3U/M3U8-плейлистов и других внешних источников возможны изменения, блокировки, недоступность, ошибки воспроизведения и прекращение отдельных трансляций. Пользователь самостоятельно принимает решение об использовании таких источников и несёт ответственность за свои действия и соблюдение применимых правил и законодательства.

Приложение не хранит, не распространяет и не модифицирует транслируемый контент. Технически приложение только получает данные и пытается воспроизвести поток, предоставленный сторонним источником. Разработчик не контролирует содержание сторонних трансляций, их доступность, качество и стабильность и не гарантирует бесперебойную работу источников.

Функциональность, внешний вид, источники, способы загрузки и другие возможности приложения могут изменяться или отключаться без предварительного уведомления. Используя приложение, пользователь подтверждает, что понимает эти ограничения.

Пользование приложением разрешено только совершеннолетним. Используя приложение, вы подтверждаете свой возраст. Если вам нет 18 лет — позовите родителей.""",
                color = Color.LightGray,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }
        item {
            Card(
                onClick = { openTelegramOrBrowser(context, TELEGRAM) },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Send, "Telegram", tint = Color(0xFF229ED9), modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Telegram", color = Red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun RadioEqualizerDialog(
    settings: SettingsStore.RadioEqualizerSettings,
    onDismiss: () -> Unit,
    onSave: (SettingsStore.RadioEqualizerSettings) -> Unit
) {
    var bass by remember(settings) { mutableFloatStateOf(settings.bass.toFloat()) }
    var mid by remember(settings) { mutableFloatStateOf(settings.mid.toFloat()) }
    var treble by remember(settings) { mutableFloatStateOf(settings.treble.toFloat()) }
    var preset by remember(settings) { mutableStateOf(settings.preset) }
    val presets = listOf("Flat","Rock","Pop","Jazz","Classical","Dance","Bass Boost","Treble Boost","Vocal","Hip-Hop","Lounge","Live","Virtualizer")
    fun applyPreset(name: String) {
        preset = name
        when (name) {
            "Flat" -> { bass = 0f; mid = 0f; treble = 0f }
            "Bass Boost" -> { bass = 1100f; mid = 0f; treble = 350f }
            "Rock" -> { bass = 900f; mid = 150f; treble = 800f }
            "Pop" -> { bass = 500f; mid = -100f; treble = 500f }
            "Jazz" -> { bass=400f;mid=-150f;treble=350f }
            "Classical" -> { bass=250f;mid=0f;treble=450f }
            "Dance" -> { bass=900f;mid=100f;treble=700f }
            "Treble Boost" -> { bass=100f;mid=0f;treble=950f }
            "Vocal" -> { bass=-150f;mid=550f;treble=250f }
            "Hip-Hop" -> { bass=850f;mid=50f;treble=500f }
            "Lounge" -> { bass=300f;mid=100f;treble=250f }
            "Live" -> { bass=650f;mid=150f;treble=500f }
            "Virtualizer" -> { bass=0f;mid=0f;treble=0f }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ЭКВАЛАЙЗЕР РАДИО") },
        text = {
            val landscape = LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
            val dialogMaxHeight = (LocalConfiguration.current.screenHeightDp - 150).coerceAtLeast(140).dp
            val contentModifier = if (landscape) {
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = dialogMaxHeight)
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier
            }
            Column(
                modifier = contentModifier,
                verticalArrangement = Arrangement.spacedBy(if (landscape) 3.dp else 6.dp)
            ) {
                Text("Bass", color = Gray, fontSize = if (landscape) 10.sp else 11.sp)
                Slider(value = bass, onValueChange = { bass = it; preset = "Flat" }, valueRange = -1500f..1500f, modifier = Modifier.fillMaxWidth())
                Text("Mid", color = Gray, fontSize = if (landscape) 10.sp else 11.sp)
                Slider(value = mid, onValueChange = { mid = it; preset = "Flat" }, valueRange = -1500f..1500f, modifier = Modifier.fillMaxWidth())
                Text("Treble", color = Gray, fontSize = if (landscape) 10.sp else 11.sp)
                Slider(value = treble, onValueChange = { treble = it; preset = "Flat" }, valueRange = -1500f..1500f, modifier = Modifier.fillMaxWidth())
                Text("Пресет", color = Gray, fontSize = 11.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    presets.forEach { name ->
                        AssistChip(
                            onClick = { applyPreset(name) },
                            label = {
                                Text(
                                    name,
                                    color = if (preset == name) Color(0xFFB6FF5C) else Color.White,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(SettingsStore.RadioEqualizerSettings(bass.toInt(), mid.toInt(), treble.toInt(), preset, false))
            }) { Text("СОХРАНИТЬ", color = Red) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("ОТМЕНА") } }
    )
}

@Composable
private fun ChannelRow(
    item: StreamItem,
    favorite: Boolean,
    playing: Boolean,
    offline: Boolean,
    onPlay: () -> Unit,
    onFavorite: () -> Unit,
    logoSize: Dp,
    isRadio: Boolean = false,
    activeRadio: Boolean = false,
    radioStatus: String? = null,
    radioTimer: String? = null,
    onToggle: (() -> Unit)? = null,
    preferRemoteLogo: Boolean = false,
    radioBump: Int = 0,
    radioPlaying: Boolean = activeRadio,
    activeFocusRequester: FocusRequester? = null,
    hapticsEnabled: Boolean = true,
    soundEnabled: Boolean = true,
    showRadioInfo: Boolean = false,
    onInfo: (() -> Unit)? = null
) {
    val energySaving=LocalEnergySaving.current
    val iconColorAnimated by animateColorAsState(if (favorite) Red else Color.White, label = "favorite-color")
    val iconColor=if(energySaving)if(favorite)Red else Color.White else iconColorAnimated
    val scaleAnimated by animateFloatAsState(if(favorite)1.14f else 1f,animationSpec=spring(),label="favorite-scale")
    val scale=if(energySaving)1f else scaleAnimated
    val feedbackContext=LocalContext.current
    val cardModifier = Modifier.fillMaxWidth().then(
        activeFocusRequester?.let { Modifier.focusRequester(it) } ?: Modifier
    ).then(
        if (isRadio) {
            Modifier.combinedClickable(
                onClick = {
                    InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,false)
                    onPlay()
                },
                onLongClick = if (onInfo != null) {
                    { onInfo() }
                } else null
            )
        } else {
            Modifier.clickable {
                InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,false)
                onPlay()
            }
        }
    )
    Card(
        modifier = cardModifier,
        colors = CardDefaults.cardColors(containerColor = if (favorite) Red.copy(alpha = .08f) else Panel),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            LogoImage(item = item, size = logoSize, dimmed = offline, preferRemote = preferRemoteLogo, overlayText = radioTimer, activeRadio = activeRadio, isRadio = isRadio, radioBump = radioBump, radioPlaying = radioPlaying)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.name.uppercase(Locale.ROOT),
                    color = if (offline) Gray else Color.White,
                    fontWeight = if (playing) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    fontSize = 14.sp
                )
                radioStatus?.let {
                    Text(it, color = if (it == "ошибка") Red else Orange, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                if (offline && !isRadio) Text("• временно недоступен", color = Gray, fontSize = 10.sp)
            }
            if (isRadio) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,false); onFavorite() },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                "Избранное",
                                tint = iconColor,
                                modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale)
                            )
                        }
                        if (showRadioInfo && onInfo != null) {
                            IconButton(
                                onClick = {
                                    InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,false)
                                    onInfo()
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Panel)
                                    .border(1.dp, Gray.copy(alpha = .65f), CircleShape)
                            ) {
                                Icon(Icons.Default.Info, "Описание станции", tint = Color(0xFFE0E0E0), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    if (activeRadio && onToggle != null) {
                        IconButton(
                            onClick = { InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,false); onToggle() },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, "Старт / пауза", tint = Orange, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            } else {
                IconButton(
                    onClick = { InteractionFeedback.click(feedbackContext,hapticsEnabled,soundEnabled,false); onFavorite() },
                    modifier = Modifier.graphicsLayer(scaleX = scale, scaleY = scale)
                ) {
                    Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Избранное", tint = iconColor)
                }
            }
        }
    }
}
@Composable
private fun RadioStationInfoDialog(
    station: StreamItem,
    onDismiss: () -> Unit
) {
    var visible by remember(station.key) { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val descriptionScrollState = rememberScrollState()
    val maxDialogHeight = (configuration.screenHeightDp - 48).coerceAtLeast(220).dp
    val descriptionMaxHeight = (configuration.screenHeightDp * 0.30f).coerceAtLeast(70f).dp

    LaunchedEffect(station.key) {
        visible = true
        delay(120_000L)
        visible = false
    }
    LaunchedEffect(visible) {
        if (!visible) {
            delay(180L)
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = { visible = false },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)) + scaleIn(animationSpec = tween(180), initialScale = 0.96f),
            exit = fadeOut(tween(150)) + scaleOut(animationSpec = tween(150), targetScale = 0.96f)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .widthIn(max = 560.dp)
                    .heightIn(max = maxDialogHeight)
                    .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                color = Panel,
                border = BorderStroke(1.dp, Red.copy(alpha = 0.38f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        station.name.uppercase(Locale.ROOT),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("О СТАНЦИИ", color = Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(Modifier.fillMaxWidth().heightIn(min = 70.dp, max = descriptionMaxHeight)) {
                        Text(
                            text = RADIO_STATION_DESCRIPTIONS[station.name]
                                ?: "Описание для этой станции пока не добавлено.",
                            modifier = Modifier.fillMaxWidth()
                                .verticalScroll(descriptionScrollState)
                                .padding(end = 10.dp),
                            color = Color.White.copy(alpha = 0.90f),
                            fontSize = 14.sp,
                            lineHeight = 21.sp
                        )
                        if (descriptionScrollState.maxValue > 0) {
                            Canvas(Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(4.dp)) {
                                val viewport = size.height
                                val thumbHeight = (viewport * viewport / (viewport + descriptionScrollState.maxValue)).coerceAtLeast(20f)
                                val thumbTop = (descriptionScrollState.value / descriptionScrollState.maxValue.toFloat()).coerceIn(0f, 1f) * (viewport - thumbHeight)
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.16f),
                                    topLeft = androidx.compose.ui.geometry.Offset(size.width / 2f - 0.5f, 0f),
                                    size = androidx.compose.ui.geometry.Size(1.dp.toPx(), viewport),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.dp.toPx())
                                )
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.58f),
                                    topLeft = androidx.compose.ui.geometry.Offset(0f, thumbTop),
                                    size = androidx.compose.ui.geometry.Size(size.width, thumbHeight),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width, size.width)
                                )
                            }
                        }
                    }
                    TextButton(onClick = { visible = false }, modifier = Modifier.align(Alignment.End)) {
                        Text("ЗАКРЫТЬ", color = Red, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LogoImage(
    item: StreamItem,
    size: Dp,
    dimmed: Boolean = false,
    preferRemote: Boolean = false,
    overlayText: String? = null,
    activeRadio: Boolean = false,
    isRadio: Boolean = false,
    radioBump: Int = 0,
    radioPlaying: Boolean = activeRadio
) {
    val context = LocalContext.current
    val energySaving = LocalEnergySaving.current
    val resourceName = localLogoName(item.name)
    val resourceId = remember(resourceName) {
        context.resources.getIdentifier(resourceName, "drawable", context.packageName)
    }
    val localRadioImage = remember(item.name, isRadio) {
        if (!isRadio) null
        else when {
            item.name.equals("РАДИУС FM", ignoreCase = true) ->
                BitmapFactory.decodeResource(context.resources, R.drawable.radius_fm_logo)?.asImageBitmap()
            item.name.equals("ЮНИСТАР", ignoreCase = true) ->
                BitmapFactory.decodeResource(context.resources, R.drawable.unistar_logo)?.asImageBitmap()
            item.name.equals("GASTRO", ignoreCase = true) ->
                BitmapFactory.decodeResource(context.resources, R.drawable.gastro_logo)?.asImageBitmap()
            else -> RadioLogoAssets.image(item.name)
                ?: RadioLogoAssetsV38.image(context, item.name)
        }
    }

    val pulse = if (activeRadio && radioPlaying && !energySaving) {
        val pulseTransition = rememberInfiniteTransition(label = "radio-logo-pulse-active")
        val activePulse by pulseTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100),
                repeatMode = RepeatMode.Reverse
            ),
            label = "radio-logo-pulse-value"
        )
        activePulse
    } else 0f

    var bumping by remember(item.name) { mutableStateOf(false) }
    LaunchedEffect(radioBump) {
        if (radioBump > 0 && radioPlaying) {
            bumping = true
            delay(170L)
            bumping = false
        }
    }
    val targetScale = if (activeRadio && !energySaving) 1.05f + (if (radioPlaying) (0.03f * pulse) else 0f) + if (bumping) 0.08f else 0f else 1f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(),
        label = "active-logo-scale"
    )
    val borderColor = when {
        !activeRadio -> Color.Transparent
        radioPlaying && !energySaving -> Red.copy(alpha = 0.45f + (0.25f * pulse))
        else -> Red.copy(alpha = 0.70f)
    }

    Box(
        Modifier.size(size).graphicsLayer(scaleX = scale, scaleY = scale),
        contentAlignment = Alignment.BottomCenter
    ) {
        val logoContainerModifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (activeRadio) Modifier.border(2.dp, borderColor, RoundedCornerShape(12.dp))
                else Modifier
            )
        Box(logoContainerModifier, contentAlignment = Alignment.Center) {
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(if (activeRadio) 3.dp else 2.dp)
                .clip(RoundedCornerShape(9.dp))
                .alpha(if (dimmed) .4f else 1f)
            val remoteUrl = item.logoUrl ?: item.epgLogoUrl
            if (localRadioImage != null) {
                Image(
                    bitmap = localRadioImage,
                    contentDescription = item.name,
                    modifier = contentModifier,
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            } else if (isRadio) {
                Box(
                    contentModifier.background(Color(0xFF2A2A2A), RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("NO Image", color = Color.Gray, fontSize = 9.sp, textAlign = TextAlign.Center)
                }
            } else if (preferRemote && !remoteUrl.isNullOrBlank()) {
                RemoteLogoImage(remoteUrl, item.name, contentModifier)
            } else if (resourceId != 0) {
                Image(
                    painter = painterResource(resourceId),
                    contentDescription = item.name,
                    modifier = contentModifier,
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            } else {
                Box(
                    contentModifier.background(Color(0xFF2A2A2A), RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("NO Image", color = Color.Gray, fontSize = 9.sp, textAlign = TextAlign.Center)
                }
            }
        }

        overlayText?.let {
            val energySaving = LocalEnergySaving.current
            val timerText = it
            Text(
                timerText,
                color = Red,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                style = TextStyle(
                    shadow = Shadow(Color.Black.copy(alpha = if (energySaving) .35f else .55f), blurRadius = 2.2f)
                ),
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }
    }
}

private fun averageTimerOutline(name: String): Color {
    val bitmap = RadioLogoAssets.bitmap(name) ?: return Color.White
    val startY = (bitmap.height * 0.62f).toInt().coerceAtLeast(0)
    var sum = 0.0
    var count = 0
    val stepX = (bitmap.width / 24).coerceAtLeast(1)
    val stepY = (bitmap.height / 12).coerceAtLeast(1)
    var y = startY
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            val c = bitmap.getPixel(x, y)
            sum += 0.2126 * android.graphics.Color.red(c) +
                0.7152 * android.graphics.Color.green(c) +
                0.0722 * android.graphics.Color.blue(c)
            count++
            x += stepX
        }
        y += stepY
    }
    return if (count > 0 && sum / count > 170.0) Color.Black else Color.White
}


private suspend fun scanRadioAvailability(items: List<StreamItem>): Map<String, AvailabilityStatus> = coroutineScope {
    val result = ConcurrentHashMap<String, AvailabilityStatus>()
    val semaphore = Semaphore(4)
    items.map { item ->
        launch(Dispatchers.IO) {
            semaphore.withPermit {
                val status = runCatching {
                    logoHttpClient.newCall(
                        Request.Builder()
                            .url(item.url)
                            .header("Range", "bytes=0-1024")
                            .header("User-Agent", "Radio.TV/4.8")
                            .build()
                    ).execute().use { response ->
                        if (response.isSuccessful || response.code == 206 || response.code == 416) AvailabilityStatus.ONLINE
                        else AvailabilityStatus.OFFLINE
                    }
                }.getOrDefault(AvailabilityStatus.OFFLINE)
                result[item.url] = status
            }
        }
    }.forEach { it.join() }
    result.toMap()
}

@Composable
private fun RemoteLogoImage(
    url: String,
    contentDescription: String,
    modifier: Modifier
) {
    val context = LocalContext.current
    val cache = remember(context.applicationContext) { TvLogoCache(context.applicationContext) }
    var bitmap by remember(url) { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(url) {
        bitmap = cache.loadImageBitmap(url)
    }
    bitmap?.let {
        Image(
            bitmap = it,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = androidx.compose.ui.layout.ContentScale.Fit
        )
    } ?: Box(
        modifier.background(Color(0xFF2A2A2A), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("NO Image", color = Color.Gray, fontSize = 9.sp, textAlign = TextAlign.Center)
    }
}

internal fun localLogoName(name: String): String = when (name.uppercase(Locale.ROOT)) {
    "RECORD" -> "logo_record"
    "CHOCOLATE" -> "logo_chocolate"
    "ЭНЕРДЖИ" -> "logo_energy"
    "ULTRA" -> "logo_ultra"
    "КАЛЬЯН РЭП" -> "logo_kalyan"
    "PIRATE STATION" -> "logo_pirate"
    "VOCAL DRUM" -> "logo_vocal"
    "CHILL HOUSE" -> "logo_chill"
    "PSY TRANCE" -> "logo_psy"
    "METALCORE" -> "logo_metalcore"
    "RELAX" -> "logo_relax"
    "COMEDY CLUB" -> "logo_comedy"
    "АВТОРАДИО" -> "logo_autoradio"
    "ЮГ МОЛОДОЙ" -> "logo_yug"
    "ЕВРОПА ПЛЮС" -> "logo_europa"
    "РЕТРО FM" -> "logo_retro"
    "ХИТ FM" -> "logo_hit"
    "НАШЕ РАДИО" -> "logo_nashe"
    "DATASET [AI]" -> "logo_dataset_ai"
    "ГАМАЮН" -> "logo_gamaun"
    "GASTRO" -> "gastro_logo"
    else -> "logo_fallback"
}

@Composable
private fun RestoreBanner(item: StreamItem, onContinue: () -> Unit, onClose: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = PanelAlt),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text("Продолжить [${item.name}]?", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = onContinue, Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                    Text("Продолжить", maxLines = 1)
                }
                OutlinedButton(onClick = onClose, Modifier.weight(1f)) { Text("Закрыть", maxLines = 1) }
            }
        }
    }
}

@Composable
private fun NetworkBanner() {
    Row(
        Modifier.fillMaxWidth().background(Color(0xFF2B1B1B)).padding(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.WifiOff, null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Сигнал утерян, перепроверьте подключение к сети", color = Color.LightGray, fontSize = 12.sp)
    }
}

@Composable
private fun NoticeBanner(notice: String?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AnimatedVisibility(
        visible = notice != null,
        enter = slideInVertically(initialOffsetY = { it }, animationSpec = spring()) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }, animationSpec = spring()) + fadeOut()
    ) {
        Card(
            Modifier.fillMaxWidth().padding(10.dp),
            colors = CardDefaults.cardColors(containerColor = PanelAlt),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(notice.orEmpty(), Modifier.weight(1f), fontSize = 12.sp)
                TextButton(onClick = { openTelegramOrBrowser(context, TELEGRAM); onDismiss() }) { Text("Перейти", color = Red) }
                TextButton(onClick = onDismiss) { Text("Закрыть") }
            }
        }
    }
}

@Composable
private fun EmptySearchState() {
    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
        Text("Ничего не найдено", color = Color.Gray)
    }
}

@Composable
private fun EmptyPlaylistState() {
    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
        Text("Плейлист пуст", color = Color.Gray)
    }
}

@Composable
private fun SkeletonList() {
    LazyColumn(contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        items(8) {
            Box(Modifier.fillMaxWidth().height(82.dp).background(PanelAlt, RoundedCornerShape(12.dp)))
        }
    }
}

@Composable
private fun KeepSystemBarsVisible() {
    val activity = LocalContext.current as? ComponentActivity
    DisposableEffect(activity) {
        val controller = activity?.let { WindowInsetsControllerCompat(it.window, it.window.decorView) }
        controller?.show(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

private fun formatShortTimer(seconds: Long): String {
    val total = seconds.coerceAtLeast(0L)
    return "%02d:%02d".format(total / 60L, total % 60L)
}

private fun formatTime(seconds: Long): String {
    return if (seconds < 3600L) {
        "%02d:%02d".format(seconds / 60L, seconds % 60L)
    } else {
        "%02d:%02d:%02d".format(seconds / 3600L, (seconds / 60L) % 60L, seconds % 60L)
    }
}

private fun formatUsage(seconds: Long): String = "${seconds / 3600L} ч ${(seconds / 60L) % 60L} мин"

private fun formatTimerCircle(milliseconds: Long): String {
    val total = max(0L, milliseconds / 1000L)
    val hours = total / 3600L
    val minutes = (total / 60L) % 60L
    val seconds = total % 60L
    return if (hours > 0L) "%02d:%02d".format(hours, minutes) else "%02d:%02d".format(minutes, seconds)
}

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.onFailure {
        Toast.makeText(context, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show()
    }
}

private fun openTelegramOrBrowser(context: Context, url: String) {
    val originalUri = android.net.Uri.parse(url)
    val parts = originalUri.pathSegments
    val isTelegramPost = originalUri.host.equals("t.me", ignoreCase = true) &&
        parts.size == 2 &&
        parts[0].isNotBlank() &&
        parts[1].toLongOrNull() != null
    if (!isTelegramPost) {
        openUrl(context, url)
        return
    }
    val deepLink = android.net.Uri.Builder()
        .scheme("tg")
        .authority("resolve")
        .appendQueryParameter("domain", parts[0])
        .appendQueryParameter("post", parts[1])
        .build()
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, deepLink).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.onFailure {
        openUrl(context, url)
    }
}

private fun networkNow(context: Context): Boolean {
    val manager = context.getSystemService(ConnectivityManager::class.java)
    return manager.allNetworks.any { network ->
        manager.getNetworkCapabilities(network)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    }
}

@Composable
private fun rememberNetworkState(): androidx.compose.runtime.State<Boolean> {
    val context = LocalContext.current
    return androidx.compose.runtime.produceState(initialValue = networkNow(context)) {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        value = networkNow(context)
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { value = true }
            override fun onLost(network: Network) { value = networkNow(context) }
        }
        runCatching { manager.registerDefaultNetworkCallback(callback) }
        awaitDispose { runCatching { manager.unregisterNetworkCallback(callback) } }
    }
}

private suspend fun scanAvailability(
    items: List<StreamItem>,
    current: Map<String, AvailabilityStatus>
): Map<String, AvailabilityStatus> {
    if (items.isEmpty()) return current
    val client = OkHttpClient.Builder().connectTimeout(3, TimeUnit.SECONDS).readTimeout(2, TimeUnit.SECONDS).callTimeout(4, TimeUnit.SECONDS).build()
    val semaphore = Semaphore(3)
    val output = ConcurrentHashMap<String, AvailabilityStatus>()
    kotlinx.coroutines.coroutineScope {
        items.map { item ->
            launch(Dispatchers.IO) {
                semaphore.acquire()
                try {
                    output[item.url] = runCatching {
                        client.newCall(
                            Request.Builder().url(item.url)
                                .header("Range", "bytes=0-1")
                                .header("User-Agent", "Radio.TV/4.8")
                                .get().build()
                        ).execute().use {
                            if (it.isSuccessful || it.code in 300..399 || it.code == 416) AvailabilityStatus.ONLINE else AvailabilityStatus.OFFLINE
                        }
                    }.getOrDefault(AvailabilityStatus.OFFLINE)
                } finally { semaphore.release() }
            }
        }.forEach { it.join() }
    }
    return current + output
}
internal class UsageTicker(
    private val store: SettingsStore,
    private val section: Section,
    private val channelIdProvider: () -> String?,
    private val activeProvider: () -> Boolean
) {
    private suspend fun flushSession(local: UsageSession, now: Long, keepSession: Boolean): UsageSession? {
        val persisted = store.usageSession(section)
        val session = if (
            persisted != null &&
            persisted.channelId == local.channelId &&
            persisted.startedAtMs > local.startedAtMs
        ) persisted else local
        // Display = previous total + (now - saved playback-start timestamp).
        val elapsedSeconds = ((now - session.startedAtMs).coerceAtLeast(0L) / 1000L)
        if (elapsedSeconds > 0L) store.addPlaybackUsage(section, mapOf(session.channelId to elapsedSeconds))
        if (!keepSession) {
            store.clearUsageSession(section)
            return null
        }
        if (elapsedSeconds == 0L) {
            store.saveUsageSession(section, session)
            return session
        }
        val rebased = UsageSession(
            channelId = session.channelId,
            startedAtMs = now,
            baseTotalSeconds = store.usageTotalSeconds(section),
            baseChannelSeconds = store.channelUsageSnapshot(section)[session.channelId] ?: 0L
        )
        store.saveUsageSession(section, rebased)
        return rebased
    }

    suspend fun run() {
        var session: UsageSession? = null
        var inactiveSessionChecked = false
        var lastActiveTickMs = 0L
        try {
            while (true) {
                delay(1000L)
                val now = System.currentTimeMillis()
                val activeId = if (runCatching { activeProvider() }.getOrDefault(false)) {
                    runCatching { channelIdProvider()?.trim()?.takeIf { it.isNotBlank() } }.getOrNull()
                } else null
                val current = session
                if (activeId == null) {
                    if (current != null) {
                        val stoppedAt = lastActiveTickMs.takeIf { it >= current.startedAtMs } ?: current.startedAtMs
                        session = flushSession(current, stoppedAt, keepSession = false)
                    } else if (!inactiveSessionChecked) {
                        if (store.usageSession(section) != null) store.clearUsageSession(section)
                        inactiveSessionChecked = true
                    }
                    lastActiveTickMs = 0L
                    continue
                }
                inactiveSessionChecked = false
                if (current == null || current.channelId != activeId) {
                    if (current != null) {
                        val switchedAt = lastActiveTickMs.takeIf { it >= current.startedAtMs } ?: current.startedAtMs
                        flushSession(current, switchedAt, keepSession = false)
                    }
                    val saved = store.usageSession(section)
                    val reusable = saved?.takeIf {
                        it.channelId == activeId && now >= it.startedAtMs && now - it.startedAtMs <= 15_000L
                    }
                    val started = reusable ?: UsageSession(
                        channelId = activeId,
                        startedAtMs = now,
                        baseTotalSeconds = store.usageTotalSeconds(section),
                        baseChannelSeconds = store.channelUsageSnapshot(section)[activeId] ?: 0L
                    )
                    store.saveUsageSession(section, started)
                    session = started
                    lastActiveTickMs = now
                } else {
                    lastActiveTickMs = now
                    if (now - current.startedAtMs >= 10_000L) {
                        session = flushSession(current, now, keepSession = true)
                    }
                }
            }
        } finally {
            withContext(NonCancellable) {
                val current = session
                val currentId = runCatching {
                    if (activeProvider()) channelIdProvider()?.trim()?.takeIf { it.isNotBlank() } else null
                }.getOrNull()
                if (current != null) {
                    val stoppedAt = lastActiveTickMs.takeIf { it >= current.startedAtMs } ?: current.startedAtMs
                    flushSession(current, stoppedAt, keepSession = currentId == current.channelId)
                } else if (currentId == null && store.usageSession(section) != null) {
                    store.clearUsageSession(section)
                }
            }
        }
    }
}
