package com.example

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.analytics.AnalyticsTracker
import com.example.data.music.authStateFlow
import com.example.data.network.MusicOnlineSearchService
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.security.configureAppCheck
import com.example.security.ensureFirebaseInitialized
import com.example.service.MusicMediaMapper
import com.example.service.MusicPlaybackService
import com.example.service.MusicRgbStateHolder
import com.example.ui.components.BmwRgbAmbientOverlay
import com.example.ui.components.CarRgbPrefsStore
import com.example.ui.components.WebNexusSplashOverlay
import com.example.ui.components.WinterFrostIdleOverlay
import com.example.ui.components.trackFrostTouch
import com.example.ui.components.music.SpotifyGoogleAuthScreen
import com.example.ui.screens.MusicPremiumScreen
import com.example.ui.theme.WebNexusTheme
import com.example.voice.service.NaxoraVoiceService
import com.google.common.util.concurrent.ListenableFuture
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class MainActivity : ComponentActivity() {
    private var openRgbShowNonce by mutableIntStateOf(0)
    private var openVoiceAssistantNonce by mutableIntStateOf(0)
    private var startVoiceCommandNonce by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure FirebaseApp is reliably initialized before any UI or Firebase operations
        ensureFirebaseInitialized(applicationContext)

        // Configure App Check with launch intent
        configureAppCheck(this, intent)

        // Ensure Firebase Analytics collection is active from app launch
        AnalyticsTracker.initialize(applicationContext)

        handleLaunchIntentExtras(intent)

        enableEdgeToEdge()
        setContent {
            WebNexusTheme {
                NaxoraMusicRoot(
                    openRgbShowNonce = openRgbShowNonce,
                    openVoiceAssistantNonce = openVoiceAssistantNonce,
                    startVoiceCommandNonce = startVoiceCommandNonce
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntentExtras(intent)
    }

    private fun handleLaunchIntentExtras(intent: Intent?) {
        if (intent == null) return
        val wantsCustomizer = intent.getBooleanExtra(MusicPlaybackService.EXTRA_OPEN_RGB_CUSTOMIZER, false)
        val hasSetRgb = intent.hasExtra(MusicPlaybackService.EXTRA_SET_RGB_SHOW)
        val wantsToggleRgb = intent.getBooleanExtra(MusicPlaybackService.EXTRA_TOGGLE_RGB_SHOW, false)
        val wantsOpenRgb = intent.getBooleanExtra(MusicPlaybackService.EXTRA_OPEN_RGB_SHOW, false)

        if (intent.getBooleanExtra(MusicPlaybackService.EXTRA_OPEN_MUSIC_STUDIO, false)) {
            intent.removeExtra(MusicPlaybackService.EXTRA_OPEN_MUSIC_STUDIO)
        }
        val isAskAction = intent.action == NaxoraVoiceService.ACTION_ASK_NAXORA
        val wantsOpenVoice = intent.getBooleanExtra(NaxoraVoiceService.EXTRA_OPEN_VOICE_ASSISTANT, false)
        val wantsStartVoice = intent.getBooleanExtra(NaxoraVoiceService.EXTRA_START_VOICE_COMMAND, false)
        if (isAskAction || wantsOpenVoice || wantsStartVoice) {
            intent.removeExtra(NaxoraVoiceService.EXTRA_OPEN_VOICE_ASSISTANT)
            intent.removeExtra(NaxoraVoiceService.EXTRA_START_VOICE_COMMAND)
            openVoiceAssistantNonce++
            if (isAskAction || wantsStartVoice) {
                startVoiceCommandNonce++
            }
        }

        if (wantsCustomizer) {
            intent.removeExtra(MusicPlaybackService.EXTRA_OPEN_RGB_CUSTOMIZER)
            intent.removeExtra(MusicPlaybackService.EXTRA_SET_RGB_SHOW)
            intent.removeExtra(MusicPlaybackService.EXTRA_OPEN_RGB_SHOW)
            MusicRgbStateHolder.requestOpenCustomizer()
            AnalyticsTracker.logRgbShowToggle(this, true)
            openRgbShowNonce++
        } else when {
            hasSetRgb -> {
                val active = intent.getBooleanExtra(MusicPlaybackService.EXTRA_SET_RGB_SHOW, false)
                intent.removeExtra(MusicPlaybackService.EXTRA_SET_RGB_SHOW)
                intent.removeExtra(MusicPlaybackService.EXTRA_OPEN_RGB_SHOW)
                intent.removeExtra(MusicPlaybackService.EXTRA_TOGGLE_RGB_SHOW)
                MusicRgbStateHolder.setActive(active)
                AnalyticsTracker.logRgbShowToggle(this, active)
                if (active) {
                    openRgbShowNonce++
                }
            }
            wantsToggleRgb -> {
                intent.removeExtra(MusicPlaybackService.EXTRA_TOGGLE_RGB_SHOW)
                val active = MusicRgbStateHolder.toggle()
                AnalyticsTracker.logRgbShowToggle(this, active)
                if (active) {
                    openRgbShowNonce++
                }
            }
            wantsOpenRgb -> {
                intent.removeExtra(MusicPlaybackService.EXTRA_OPEN_RGB_SHOW)
                MusicRgbStateHolder.setActive(true)
                AnalyticsTracker.logRgbShowToggle(this, true)
                openRgbShowNonce++
            }
        }
    }
}

@Composable
fun NaxoraMusicRoot(
    openRgbShowNonce: Int = 0,
    openVoiceAssistantNonce: Int = 0,
    startVoiceCommandNonce: Int = 0
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val browserUnavailableMsg = stringResource(R.string.browser_unavailable)

    val isFirebaseReady = remember(context) {
        ensureFirebaseInitialized(context) && FirebaseApp.getApps(context).isNotEmpty()
    }
    val currentFirebaseUser by remember(isFirebaseReady) {
        if (isFirebaseReady) {
            try {
                Firebase.auth.authStateFlow()
            } catch (_: Exception) {
                flowOf(null)
            }
        } else {
            flowOf(null)
        }
    }.collectAsStateWithLifecycle(
        initialValue = if (isFirebaseReady) {
            try { Firebase.auth.currentUser } catch (_: Exception) { null }
        } else null
    )

    val prefs = remember(context) {
        context.getSharedPreferences("webnexus_music_prefs", Context.MODE_PRIVATE)
    }
    var isGuestSession by remember {
        mutableStateOf(prefs.getBoolean("is_guest_session", false))
    }

    val isRgbShowActive by MusicRgbStateHolder.isRgbShowActive.collectAsStateWithLifecycle()
    val rgbActiveTrack by MusicRgbStateHolder.activeTrack.collectAsStateWithLifecycle()
    val rgbIsPlaying by MusicRgbStateHolder.isPlaying.collectAsStateWithLifecycle()
    val rgbQueueTracks by MusicRgbStateHolder.queueTracks.collectAsStateWithLifecycle()
    val rgbConfigVersion by MusicRgbStateHolder.configVersion.collectAsStateWithLifecycle()
    var rgbMediaController by remember { mutableStateOf<MediaController?>(null) }

    var splashFinished by rememberSaveable { mutableStateOf(false) }
    var revealProgress by remember { mutableFloatStateOf(if (splashFinished) 1f else 0f) }

    LaunchedEffect(Unit) {
        AnalyticsTracker.initialize(context)
        AnalyticsTracker.logScreenView(context, "NAXORA_MUSIC")
    }

    LaunchedEffect(currentFirebaseUser?.uid, isGuestSession) {
        val signedInUser = currentFirebaseUser
        if (signedInUser != null) {
            if (isGuestSession) {
                prefs.edit().putBoolean("is_guest_session", false).apply()
                isGuestSession = false
            }
            AnalyticsTracker.onUserAuthenticated(context, signedInUser, viaInteractiveSignIn = false)
            AnalyticsTracker.logScreenView(context, "NAXORA_HOME")
        } else if (isGuestSession) {
            AnalyticsTracker.logScreenView(context, "NAXORA_GUEST_HOME")
        } else {
            AnalyticsTracker.logScreenView(context, "NAXORA_GOOGLE_LOGIN")
        }
    }

    LaunchedEffect(openRgbShowNonce, openVoiceAssistantNonce, isRgbShowActive) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            (context as? Activity)?.apply {
                setShowWhenLocked(isRgbShowActive)
                setTurnScreenOn(isRgbShowActive)
            }
        }
        if (openRgbShowNonce > 0 || openVoiceAssistantNonce > 0 || isRgbShowActive) {
            splashFinished = true
            revealProgress = 1f
        }
    }

    DisposableEffect(isRgbShowActive) {
        if (!isRgbShowActive) {
            onDispose {}
        } else {
            val sessionToken = SessionToken(context, ComponentName(context, MusicPlaybackService::class.java))
            val controllerFuture: ListenableFuture<MediaController> =
                MediaController.Builder(context, sessionToken).buildAsync()
            controllerFuture.addListener(
                {
                    runCatching {
                        val controller = controllerFuture.get()
                        rgbMediaController = controller
                        val current = MusicMediaMapper.fromMediaItem(controller.currentMediaItem)
                        val queue = (0 until controller.mediaItemCount).mapNotNull { idx ->
                            MusicMediaMapper.fromMediaItem(controller.getMediaItemAt(idx))
                        }
                        if (current != null || queue.isNotEmpty()) {
                            MusicRgbStateHolder.updatePlaybackSnapshot(current, controller.isPlaying, queue)
                        }
                    }
                },
                ContextCompat.getMainExecutor(context)
            )
            onDispose {
                rgbMediaController = null
                MediaController.releaseFuture(controllerFuture)
            }
        }
    }

    val contentScale = if (splashFinished) 1f else 0.94f + 0.06f * revealProgress
    val contentAlpha = if (splashFinished) 1f else revealProgress.coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .trackFrostTouch()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = contentScale
                    scaleY = contentScale
                    alpha = contentAlpha
                }
        ) {
            val activeUser = currentFirebaseUser
            if (activeUser == null && !isGuestSession) {
                SpotifyGoogleAuthScreen(
                    onAuthenticated = {
                        prefs.edit().putBoolean("is_guest_session", false).apply()
                        isGuestSession = false
                        AnalyticsTracker.logScreenView(context, "NAXORA_HOME")
                    },
                    onContinueAsGuest = {
                        prefs.edit().putBoolean("is_guest_session", true).apply()
                        isGuestSession = true
                    }
                )
            } else {
                val sessionKey = activeUser?.uid ?: "guest_local"
                key(sessionKey) {
                    Scaffold(
                        containerColor = Color(0xFF121212),
                        contentWindowInsets = if (isRgbShowActive) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            MusicPremiumScreen(
                                initialOpenRgbShowNonce = openRgbShowNonce,
                                initialOpenVoiceNonce = openVoiceAssistantNonce,
                                initialStartVoiceCommandNonce = startVoiceCommandNonce,
                                isGuestMode = activeUser == null,
                                onExitGuestToSignIn = {
                                    prefs.edit().putBoolean("is_guest_session", false).apply()
                                    isGuestSession = false
                                },
                                canPromptPermissions = splashFinished,
                                showBackButton = false,
                                onOpenUrl = { url ->
                                    if (url.isNotBlank() && !openExternalUrl(context, url)) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(browserUnavailableMsg)
                                        }
                                    }
                                },
                                onBack = {}
                            )
                        }
                    }
                }
            }
        }

        if (isRgbShowActive) {
            val loadedRgbConfig = remember(rgbConfigVersion) {
                CarRgbPrefsStore.load(context)
            }
            val playSelectedRgbTrack: (MusicTrack) -> Unit = { selectedTrack ->
                val controller = rgbMediaController
                if (controller != null) {
                    val directUrl = selectedTrack.previewAudioUrl
                    if (!directUrl.isNullOrBlank() &&
                        !directUrl.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)
                    ) {
                        MusicMediaMapper.toMediaItem(selectedTrack, directUrl)?.let { item ->
                            controller.setMediaItem(item)
                            controller.prepare()
                            controller.play()
                            MusicRgbStateHolder.updatePlaybackSnapshot(
                                selectedTrack,
                                true,
                                (listOf(selectedTrack) + rgbQueueTracks.filterNot { it.id == selectedTrack.id })
                            )
                        }
                    } else {
                        scope.launch {
                            val resolved = withTimeoutOrNull(4_500L) {
                                if (!directUrl.isNullOrBlank()) {
                                    MusicOnlineSearchService.resolveFinalStreamUrl(directUrl, selectedTrack.isLiveRadio)
                                } else {
                                    MusicOnlineSearchService.findFirstPlayableFullStream(selectedTrack.title, selectedTrack.artist).orEmpty()
                                }
                            }.orEmpty()
                            if (resolved.isNotBlank() && !resolved.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                                val updated = selectedTrack.copy(previewAudioUrl = resolved, isFullStream = true)
                                MusicMediaMapper.toMediaItem(updated, resolved)?.let { item ->
                                    controller.setMediaItem(item)
                                    controller.prepare()
                                    controller.play()
                                    MusicRgbStateHolder.updatePlaybackSnapshot(
                                        updated,
                                        true,
                                        (listOf(updated) + rgbQueueTracks.filterNot { it.id == updated.id })
                                    )
                                }
                            }
                        }
                    }
                }
            }

            BmwRgbAmbientOverlay(
                track = rgbActiveTrack,
                isPlaying = rgbIsPlaying,
                style = loadedRgbConfig.edition,
                activeMood = rgbActiveTrack?.mood?.takeIf { it != MusicMood.ALL },
                customization = loadedRgbConfig,
                quickCatalogTracks = rgbQueueTracks,
                onSelectTrack = playSelectedRgbTrack,
                onTogglePlayPause = {
                    val controller = rgbMediaController
                    if (controller != null) {
                        if (controller.isPlaying) {
                            controller.pause()
                        } else {
                            if (controller.playbackState == Player.STATE_IDLE) {
                                controller.prepare()
                            }
                            controller.play()
                        }
                    }
                },
                onPreviousTrack = {
                    rgbMediaController?.let { controller ->
                        if (controller.hasPreviousMediaItem()) {
                            controller.seekToPreviousMediaItem()
                        } else {
                            controller.seekTo(0L)
                        }
                    }
                },
                onNextTrack = {
                    rgbMediaController?.let { controller ->
                        if (controller.hasNextMediaItem()) {
                            controller.seekToNextMediaItem()
                        }
                    }
                },
                onClose = {
                    MusicRgbStateHolder.setActive(false)
                    AnalyticsTracker.logRgbShowToggle(context, false, loadedRgbConfig.edition.id)
                }
            )
        }

        if (!splashFinished) {
            WebNexusSplashOverlay(
                onRevealProgressChanged = { progress -> revealProgress = progress },
                onFinished = {
                    revealProgress = 1f
                    splashFinished = true
                }
            )
        } else {
            WinterFrostIdleOverlay(
                enabled = true,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun openExternalUrl(context: Context, url: String): Boolean {
    return try {
        val customTabExtras = Bundle().apply {
            putBinder("android.support.customtabs.extra.SESSION", null)
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            putExtras(customTabExtras)
            putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", 0xFF06070A.toInt())
            putExtra("android.support.customtabs.extra.ENABLE_URLBAR_HIDING", true)
            putExtra("android.support.customtabs.extra.TITLE_VISIBILITY", 0)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}
