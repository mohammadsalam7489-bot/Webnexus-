package com.example

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.SportsMma
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.analytics.AnalyticsTracker
import com.example.data.network.AppUpdateInfo
import com.example.data.network.LiveOtaPatchService
import com.example.data.network.MusicOnlineSearchService
import com.example.ffmusic.FfMonitorService
import com.example.ffmusic.FfMusicPreferencesStore
import com.example.ffmusic.FfMusicRuntimeBus
import com.example.ffmusic.FfMusicSettingsScreen
import com.example.ffmusic.FfPermissionHelper
import com.example.ffmusic.FfPreferencesState
import com.example.model.CinemaPlayerLaunchData
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.model.SportsCategory
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import com.example.security.configureAppCheck
import com.example.security.ensureFirebaseInitialized
import com.example.service.MusicMediaMapper
import com.example.service.MusicPlaybackService
import com.example.service.MusicRgbStateHolder
import com.example.ui.AppTab
import com.example.ui.WebNexusViewModel
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.BmwRgbAmbientOverlay
import com.example.ui.components.CarRgbPrefsStore
import com.example.ui.components.ChristmasTreeSticker
import com.example.ui.components.CinemaVideoPlayerOverlay
import com.example.ui.components.GovPortalRedirectDialog
import com.example.ui.components.HolidayFairyLightsStrip
import com.example.ui.components.MidnightAtmosphereBackground
import com.example.ui.components.SantaHatSticker
import com.example.ui.components.SnowflakeCrestSticker
import com.example.ui.components.WebNexusSplashOverlay
import com.example.ui.components.WebsiteDetailSheet
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MusicPremiumScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.SearchResultsScreen
import com.example.ui.screens.SportsPremiumScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.ChristmasSnow
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.WebNexusTheme
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var openMusicStudioNonce by mutableIntStateOf(0)
    private var openRgbShowNonce by mutableIntStateOf(0)
    private var openFfMusicNonce by mutableIntStateOf(0)
    private var pendingSharedText by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure FirebaseApp is reliably initialized before any UI or Firebase operations
        ensureFirebaseInitialized(applicationContext)

        // Configure App Check with launch intent
        configureAppCheck(this, intent)

        handleLaunchIntentExtras(intent)

        enableEdgeToEdge()
        setContent {
            WebNexusTheme {
                WebNexusAppRoot(
                    openMusicStudioNonce = openMusicStudioNonce,
                    openRgbShowNonce = openRgbShowNonce,
                    openFfMusicNonce = openFfMusicNonce,
                    incomingSharedText = pendingSharedText,
                    onConsumeIncomingSharedText = { pendingSharedText = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntentExtras(intent)
    }

    override fun onResume() {
        super.onResume()
        if (FfPermissionHelper.hasUsageStatsPermission(applicationContext)) {
            lifecycleScope.launch {
                val enabled = runCatching { FfMusicPreferencesStore.getSnapshot(applicationContext).enabled }.getOrDefault(false)
                if (enabled) {
                    FfMonitorService.startSafely(applicationContext)
                }
            }
        }
    }

    private fun handleLaunchIntentExtras(intent: Intent?) {
        if (intent == null) return
        val wantsCustomizer = intent.getBooleanExtra(MusicPlaybackService.EXTRA_OPEN_RGB_CUSTOMIZER, false)
        val hasSetRgb = intent.hasExtra(MusicPlaybackService.EXTRA_SET_RGB_SHOW)
        val wantsToggleRgb = intent.getBooleanExtra(MusicPlaybackService.EXTRA_TOGGLE_RGB_SHOW, false)
        val wantsOpenRgb = intent.getBooleanExtra(MusicPlaybackService.EXTRA_OPEN_RGB_SHOW, false)

        val isRgbLaunch = wantsCustomizer || hasSetRgb || wantsToggleRgb || wantsOpenRgb

        if (intent.getBooleanExtra(FfMusicRuntimeBus.EXTRA_OPEN_FF_MUSIC_SETTINGS, false)) {
            intent.removeExtra(FfMusicRuntimeBus.EXTRA_OPEN_FF_MUSIC_SETTINGS)
            openFfMusicNonce++
        }

        if (intent.getBooleanExtra(MusicPlaybackService.EXTRA_OPEN_MUSIC_STUDIO, false)) {
            intent.removeExtra(MusicPlaybackService.EXTRA_OPEN_MUSIC_STUDIO)
            if (!isRgbLaunch) {
                openMusicStudioNonce++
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
        extractSharedText(intent)?.let {
            pendingSharedText = it
            intent.removeExtra(Intent.EXTRA_TEXT)
        }
    }

    private fun extractSharedText(intent: Intent?): String? {
        if (intent?.action != Intent.ACTION_SEND || intent.type != "text/plain") return null
        return intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()?.takeIf { it.isNotBlank() }
    }
}

private data class TabNavMeta(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainTabs = listOf(
    TabNavMeta(
        tab = AppTab.DISCOVER,
        labelRes = R.string.nav_discover,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_discover"
    ),
    TabNavMeta(
        tab = AppTab.PREMIUM,
        labelRes = R.string.nav_movies_premium,
        selectedIcon = Icons.Rounded.Movie,
        unselectedIcon = Icons.Outlined.Movie,
        testTag = "nav_premium"
    ),
    TabNavMeta(
        tab = AppTab.MUSIC_PREMIUM,
        labelRes = R.string.nav_music_premium,
        selectedIcon = Icons.Rounded.MusicNote,
        unselectedIcon = Icons.Outlined.MusicNote,
        testTag = "nav_music_premium"
    ),
    TabNavMeta(
        tab = AppTab.SPORTS_PREMIUM,
        labelRes = R.string.nav_ufc_premium,
        selectedIcon = Icons.Rounded.SportsMma,
        unselectedIcon = Icons.Outlined.SportsMma,
        testTag = "nav_sports_premium"
    )
)

private fun accentForAppTab(tab: AppTab): Color = when (tab) {
    AppTab.DISCOVER -> ElectricCyan
    AppTab.PREMIUM -> ChampagneGold
    AppTab.MUSIC_PREMIUM -> VerifiedGreen
    AppTab.SPORTS_PREMIUM -> NetflixRed
}

@Composable
fun WebNexusAppRoot(
    viewModel: WebNexusViewModel = viewModel(),
    openMusicStudioNonce: Int = 0,
    openRgbShowNonce: Int = 0,
    openFfMusicNonce: Int = 0,
    incomingSharedText: String? = null,
    onConsumeIncomingSharedText: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchUiState by viewModel.searchUiState.collectAsStateWithLifecycle()
    val isShowingResults by viewModel.isShowingResultsScreen.collectAsStateWithLifecycle()
    val isShowingDirectory by viewModel.isShowingDirectoryOverlay.collectAsStateWithLifecycle()
    val isShowingTools by viewModel.isShowingToolsOverlay.collectAsStateWithLifecycle()
    val selectedToolTab by viewModel.selectedToolTab.collectAsStateWithLifecycle()
    val sharedToolText by viewModel.sharedToolText.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val pricingFilter by viewModel.pricingFilter.collectAsStateWithLifecycle()
    val catalogWebsites by viewModel.catalogWebsites.collectAsStateWithLifecycle()
    val filteredDirectory by viewModel.filteredCatalogWebsites.collectAsStateWithLifecycle()
    val selectedDirCategory by viewModel.selectedDirectoryCategory.collectAsStateWithLifecycle()
    val directoryFilterQuery by viewModel.directorySearchFilter.collectAsStateWithLifecycle()
    val selectedDetail by viewModel.selectedWebsiteDetail.collectAsStateWithLifecycle()
    val linkCheckResults by viewModel.linkCheckResults.collectAsStateWithLifecycle()
    val checkingLinkIds by viewModel.checkingLinkIds.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateState.collectAsStateWithLifecycle()
    val isUpdateBannerDismissed by viewModel.isUpdateBannerDismissed.collectAsStateWithLifecycle()
    val isUpdateDialogOpen by viewModel.isUpdateDialogOpen.collectAsStateWithLifecycle()
    val otaPatchState by viewModel.otaPatchState.collectAsStateWithLifecycle()
    val isOtaBannerDismissed by viewModel.isOtaBannerDismissed.collectAsStateWithLifecycle()
    val otaAnnouncementBanner by viewModel.otaAnnouncementBanner.collectAsStateWithLifecycle()
    val premiumMovies by viewModel.premiumMovies.collectAsStateWithLifecycle()
    val pendingGovPortalRedirect by viewModel.pendingGovPortalRedirect.collectAsStateWithLifecycle()
    val resolvedPosterUrls by viewModel.resolvedPosterUrls.collectAsStateWithLifecycle()
    val websitePreviewUrls by viewModel.websitePreviewUrls.collectAsStateWithLifecycle()
    val isFetchingPosters by viewModel.isFetchingPosters.collectAsStateWithLifecycle()

    val isRgbShowActive by MusicRgbStateHolder.isRgbShowActive.collectAsStateWithLifecycle()
    val rgbActiveTrack by MusicRgbStateHolder.activeTrack.collectAsStateWithLifecycle()
    val rgbIsPlaying by MusicRgbStateHolder.isPlaying.collectAsStateWithLifecycle()
    val rgbQueueTracks by MusicRgbStateHolder.queueTracks.collectAsStateWithLifecycle()
    val rgbConfigVersion by MusicRgbStateHolder.configVersion.collectAsStateWithLifecycle()
    var rgbMediaController by remember { mutableStateOf<MediaController?>(null) }

    val ffPrefs by FfMusicPreferencesStore.observe(context).collectAsStateWithLifecycle(
        initialValue = FfPreferencesState()
    )
    var showFfMusicScreen by rememberSaveable { mutableStateOf(false) }

    var activeTab by rememberSaveable { mutableStateOf(AppTab.DISCOVER) }
    var activeCinemaPlayerData by remember { mutableStateOf<CinemaPlayerLaunchData?>(null) }
    var splashFinished by rememberSaveable { mutableStateOf(false) }
    var revealProgress by remember { mutableFloatStateOf(if (splashFinished) 1f else 0f) }

    LaunchedEffect(ffPrefs.enabled) {
        if (ffPrefs.enabled && FfPermissionHelper.hasUsageStatsPermission(context)) {
            FfMonitorService.startSafely(context)
        }
    }

    LaunchedEffect(openFfMusicNonce) {
        if (openFfMusicNonce > 0) {
            splashFinished = true
            revealProgress = 1f
            activeCinemaPlayerData = null
            showFfMusicScreen = true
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

    val pagerState = rememberPagerState(
        initialPage = mainTabs.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0),
        pageCount = { mainTabs.size }
    )
    var isProgrammaticTabScroll by remember { mutableStateOf(false) }

    LaunchedEffect(activeTab) {
        AnalyticsTracker.logScreenView(context, activeTab.name)
        val targetIdx = mainTabs.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0)
        if (pagerState.currentPage != targetIdx) {
            isProgrammaticTabScroll = true
            try {
                pagerState.animateScrollToPage(
                    page = targetIdx,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            } finally {
                isProgrammaticTabScroll = false
            }
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            if (!isProgrammaticTabScroll) {
                val swipedTab = mainTabs.getOrNull(page)?.tab
                if (swipedTab != null && activeTab != swipedTab) {
                    activeTab = swipedTab
                }
            }
        }
    }

    LaunchedEffect(openMusicStudioNonce) {
        if (openMusicStudioNonce > 0) {
            splashFinished = true
            revealProgress = 1f
            activeCinemaPlayerData = null
            viewModel.returnToHomeSearch()
            viewModel.closeDirectoryOverlay()
            viewModel.closeToolsOverlay()
            viewModel.closeWebsiteDetails()
            viewModel.dismissGovRedirectDialog()
            viewModel.dismissUpdateDialog()
            activeTab = AppTab.MUSIC_PREMIUM
        }
    }

    LaunchedEffect(openRgbShowNonce, isRgbShowActive) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            (context as? Activity)?.apply {
                setShowWhenLocked(isRgbShowActive)
                setTurnScreenOn(isRgbShowActive)
            }
        }
        if (openRgbShowNonce > 0 || isRgbShowActive) {
            splashFinished = true
            revealProgress = 1f
            activeCinemaPlayerData = null
        }
    }

    LaunchedEffect(incomingSharedText) {
        val text = incomingSharedText?.trim().orEmpty()
        if (text.isNotBlank()) {
            onConsumeIncomingSharedText()
            viewModel.openLinkInspectorWithText(text)
            activeTab = AppTab.DISCOVER
        }
    }

    val requestPremiumAccess: () -> Unit = {
        activeTab = AppTab.PREMIUM
    }

    val voiceUnavailableMsg = stringResource(R.string.voice_unavailable)
    val browserUnavailableMsg = stringResource(R.string.browser_unavailable)

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                activeTab = AppTab.DISCOVER
                viewModel.submitSearch(spoken)
            }
        }
    }

    val launchVoiceSearch: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe the task you want to do")
        }
        try {
            voiceLauncher.launch(intent)
        } catch (_: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar(voiceUnavailableMsg)
            }
        }
    }

    val launchUrlDirectly: (WebsiteEntry) -> Unit = { website ->
        if (!openExternalUrl(context, website.officialUrl)) {
            scope.launch {
                snackbarHostState.showSnackbar(browserUnavailableMsg)
            }
        }
    }

    val openWebsiteInBrowser: (WebsiteEntry) -> Unit = { website ->
        if (!website.isEnabled) {
            scope.launch {
                snackbarHostState.showSnackbar("This service link is currently disabled pending verification.")
            }
        } else if (website.category == WebsiteCategory.GOVERNMENT_SERVICES) {
            viewModel.requestGovPortalRedirect(website)
        } else {
            launchUrlDirectly(website)
        }
    }

    val openUpdateDownload: (AppUpdateInfo, Boolean) -> Unit = { update, forceReleasePage ->
        val targetUrl = if (forceReleasePage) {
            update.releasePageUrl.ifBlank { update.apkDownloadUrl.orEmpty() }
        } else {
            update.apkDownloadUrl ?: update.releasePageUrl
        }
        if (targetUrl.isBlank() || !openExternalUrl(context, targetUrl)) {
            scope.launch {
                snackbarHostState.showSnackbar(browserUnavailableMsg)
            }
        }
    }

    if (activeTab != AppTab.DISCOVER && !isRgbShowActive && !showFfMusicScreen && !isShowingResults && !isShowingDirectory && !isShowingTools) {
        BackHandler {
            activeTab = AppTab.DISCOVER
        }
    }

    val showNavigationChrome = !isRgbShowActive &&
        !showFfMusicScreen &&
        !isShowingResults && !isShowingDirectory && !isShowingTools &&
        activeCinemaPlayerData == null

    val contentScale = if (splashFinished) 1f else 0.94f + 0.06f * revealProgress
    val contentAlpha = if (splashFinished) 1f else revealProgress.coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        MidnightAtmosphereBackground(
            modifier = Modifier.graphicsLayer {
                scaleX = contentScale
                scaleY = contentScale
                alpha = contentAlpha
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 640.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = if (isRgbShowActive) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!isWideScreen && showNavigationChrome) {
                            AnimatedGlassBottomNavDock(
                                tabs = mainTabs,
                                activeTab = activeTab,
                                onSelectTab = { selected -> activeTab = selected }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isWideScreen && showNavigationChrome) {
                            NavigationRail(
                                containerColor = MidnightBg.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .statusBarsPadding()
                            ) {
                                Spacer(modifier = Modifier.width(8.dp))
                                ChristmasTreeSticker(
                                    size = 28.dp,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                mainTabs.forEach { item ->
                                    val selected = activeTab == item.tab
                                    val label = stringResource(item.labelRes)
                                    val activeTint = accentForAppTab(item.tab)
                                    val iconScale by animateFloatAsState(
                                        targetValue = if (selected) 1.15f else 1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        ),
                                        label = "rail_scale_${item.testTag}"
                                    )
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { activeTab = item.tab },
                                        icon = {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = label,
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .graphicsLayer {
                                                            scaleX = iconScale
                                                            scaleY = iconScale
                                                        }
                                                )
                                                if (selected) {
                                                    SantaHatSticker(
                                                        size = 15.dp,
                                                        tiltDegrees = 16f,
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .offset(x = 6.dp, y = (-6).dp)
                                                    )
                                                }
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = activeTint,
                                            selectedTextColor = activeTint,
                                            indicatorColor = activeTint.copy(alpha = 0.16f),
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted
                                        ),
                                        modifier = Modifier.testTag("rail_${item.testTag}")
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            // Clean, lag-free HorizontalPager swipe across Discover <-> Movies <-> Song <-> UFC
                            HorizontalPager(
                                state = pagerState,
                                userScrollEnabled = showNavigationChrome,
                                beyondViewportPageCount = 1,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("main_tab_pager")
                            ) { page ->
                                when (mainTabs[page].tab) {
                                    AppTab.DISCOVER -> HomeScreen(
                                        searchQuery = searchQuery,
                                        catalogSites = catalogWebsites,
                                        websitePreviewUrls = websitePreviewUrls,
                                        isWideScreen = isWideScreen,
                                        currentAppVersion = viewModel.currentAppVersion,
                                        appUpdateState = appUpdateState,
                                        isUpdateBannerDismissed = isUpdateBannerDismissed,
                                        otaPatchState = otaPatchState,
                                        isOtaBannerDismissed = isOtaBannerDismissed,
                                        otaAnnouncementBanner = otaAnnouncementBanner,
                                        onCheckUpdatesClick = viewModel::openUpdateDialog,
                                        onUpdateNowClick = { update -> openUpdateDownload(update, false) },
                                        onOpenUpdateDetailsClick = viewModel::openUpdateDialog,
                                        onDismissUpdateBanner = viewModel::dismissUpdateBanner,
                                        onDownloadOtaPatch = viewModel::downloadAndApplyOtaPatch,
                                        onRestartAppForPatch = { LiveOtaPatchService.restartAppInPlace(context) },
                                        onDismissOtaBanner = viewModel::dismissOtaBanner,
                                        onQueryChange = viewModel::onSearchQueryChanged,
                                        onSubmitSearch = { q -> viewModel.submitSearch(q) },
                                        onVoiceSearchClick = launchVoiceSearch,
                                        onCategoryClick = {},
                                        onOpenAllDirectory = {
                                            viewModel.openDirectoryForCategory(null)
                                        },
                                        onOpenPremium = requestPremiumAccess,
                                        onOpenTools = { toolTab ->
                                            viewModel.openToolsOverlay(toolTab)
                                        },
                                        onOpenWebsite = openWebsiteInBrowser,
                                        onShowDetails = viewModel::openWebsiteDetails,
                                        isFfMusicEnabled = ffPrefs.enabled,
                                        onOpenFfMusic = { showFfMusicScreen = true }
                                    )

                                    AppTab.PREMIUM -> PremiumScreen(
                                        movies = premiumMovies,
                                        resolvedPosterUrls = resolvedPosterUrls,
                                        isFetchingPosters = isFetchingPosters,
                                        onRefreshPosters = { viewModel.refreshMoviePosters(forceRefresh = true) },
                                        onOpenMovieUrl = { url ->
                                            if (url.isNotBlank() && !openExternalUrl(context, url)) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(browserUnavailableMsg)
                                                }
                                            }
                                        },
                                        onLaunchInAppPlayer = { launchData ->
                                            activeCinemaPlayerData = launchData
                                        },
                                        onShowCinemaMessage = { msg ->
                                            scope.launch {
                                                snackbarHostState.showSnackbar(msg)
                                            }
                                        },
                                        onUpcomingMovieClick = { upcoming ->
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "${upcoming.title} releases on ${upcoming.upcomingReleaseDate}. Download is locked until release."
                                                )
                                            }
                                        }
                                    )

                                    AppTab.MUSIC_PREMIUM -> MusicPremiumScreen(
                                        initialOpenRgbShowNonce = openRgbShowNonce,
                                        showBackButton = false,
                                        onOpenUrl = { url ->
                                            if (url.isNotBlank() && !openExternalUrl(context, url)) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(browserUnavailableMsg)
                                                }
                                            }
                                        },
                                        onBack = { activeTab = AppTab.DISCOVER },
                                        isFfMusicEnabled = ffPrefs.enabled,
                                        onOpenFfMusic = { showFfMusicScreen = true }
                                    )

                                    AppTab.SPORTS_PREMIUM -> SportsPremiumScreen(
                                        initialCategory = SportsCategory.UFC,
                                        showBackButton = false,
                                        onOpenUrl = { url ->
                                            if (url.isNotBlank() && !openExternalUrl(context, url)) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(browserUnavailableMsg)
                                                }
                                            }
                                        },
                                        onLaunchMxPlayer = { launchData ->
                                            activeCinemaPlayerData = launchData
                                        },
                                        onBack = { activeTab = AppTab.DISCOVER }
                                    )
                                }
                            }

                            // Fullscreen Overlays (Results, Full Directory, Safety Tools)
                            AnimatedContent(
                                targetState = Triple(isShowingResults, isShowingDirectory, isShowingTools),
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(220)) togetherWith
                                        fadeOut(animationSpec = tween(180))
                                },
                                label = "overlay_navigation"
                            ) { (showingResults, showingDirectory, showingTools) ->
                                when {
                                    showingResults -> SearchResultsScreen(
                                        searchQuery = searchQuery,
                                        uiState = searchUiState,
                                        sortOption = sortOption,
                                        pricingFilter = pricingFilter,
                                        applySortAndFilter = viewModel::applySortAndFilter,
                                        onQueryChange = viewModel::onSearchQueryChanged,
                                        onSubmitSearch = { q, force -> viewModel.submitSearch(q, force) },
                                        onSortChange = viewModel::onSortOptionSelected,
                                        onPricingFilterChange = viewModel::onPricingFilterSelected,
                                        onOpenWebsite = openWebsiteInBrowser,
                                        onShowDetails = viewModel::openWebsiteDetails,
                                        onBack = viewModel::returnToHomeSearch,
                                        onBrowseDirectory = {
                                            viewModel.returnToHomeSearch()
                                            viewModel.openDirectoryForCategory(null)
                                        }
                                    )

                                    showingDirectory -> DirectoryScreen(
                                        websites = filteredDirectory,
                                        selectedCategory = selectedDirCategory,
                                        filterQuery = directoryFilterQuery,
                                        onSelectCategory = viewModel::selectDirectoryCategory,
                                        onFilterQueryChange = viewModel::updateDirectoryFilter,
                                        onOpenWebsite = openWebsiteInBrowser,
                                        onShowDetails = viewModel::openWebsiteDetails,
                                        onBack = viewModel::closeDirectoryOverlay
                                    )

                                    showingTools -> ToolsScreen(
                                        initialTab = selectedToolTab,
                                        sharedLinkText = sharedToolText,
                                        onConsumeSharedLink = viewModel::consumeSharedToolText,
                                        onOpenOfficialUrl = { url ->
                                            if (!openExternalUrl(context, url)) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(browserUnavailableMsg)
                                                }
                                            }
                                        },
                                        onBack = viewModel::closeToolsOverlay
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        selectedDetail?.let { website ->
            WebsiteDetailSheet(
                website = website,
                liveCheckResult = linkCheckResults[website.id],
                isCheckingLink = website.id in checkingLinkIds,
                onDismiss = viewModel::closeWebsiteDetails,
                onOpenWebsite = openWebsiteInBrowser,
                onVerifyLinkLive = viewModel::verifyWebsiteLinkLive
            )
        }

        pendingGovPortalRedirect?.let { govWebsite ->
            GovPortalRedirectDialog(
                website = govWebsite,
                onConfirmOpen = {
                    viewModel.dismissGovRedirectDialog()
                    viewModel.closeWebsiteDetails()
                    launchUrlDirectly(govWebsite)
                },
                onDismiss = viewModel::dismissGovRedirectDialog
            )
        }

        if (isUpdateDialogOpen) {
            AppUpdateDialog(
                currentVersion = viewModel.currentAppVersion,
                appliedPatchVersion = viewModel.appliedPatchVersion,
                updateState = appUpdateState,
                otaPatchState = otaPatchState,
                onDownloadPatch = viewModel::downloadAndApplyOtaPatch,
                onRestartApp = { LiveOtaPatchService.restartAppInPlace(context) },
                onDownloadApk = { update -> openUpdateDownload(update, false) },
                onOpenReleasePage = { update -> openUpdateDownload(update, true) },
                onRetryCheck = { viewModel.checkForUpdates(manual = true) },
                onDismiss = viewModel::dismissUpdateDialog
            )
        }

        activeCinemaPlayerData?.let { playerData ->
            CinemaVideoPlayerOverlay(
                launchData = playerData,
                onClose = { activeCinemaPlayerData = null },
                onOpenInBrowser = { url ->
                    activeCinemaPlayerData = null
                    if (url.isNotBlank() && !openExternalUrl(context, url)) {
                        scope.launch {
                            snackbarHostState.showSnackbar(browserUnavailableMsg)
                        }
                    }
                }
            )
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

        if (showFfMusicScreen) {
            FfMusicSettingsScreen(
                onBack = { showFfMusicScreen = false }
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
        }
    }
}

@Composable
private fun AnimatedGlassBottomNavDock(
    tabs: List<TabNavMeta>,
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccent by animateColorAsState(
        targetValue = accentForAppTab(activeTab),
        animationSpec = tween(260),
        label = "nav_dock_accent"
    )

    Surface(
        color = Color(0xF2080A12),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    ChristmasCrimson.copy(alpha = 0.55f),
                    ChristmasGold.copy(alpha = 0.65f),
                    ChristmasPine.copy(alpha = 0.55f),
                    activeAccent.copy(alpha = 0.65f)
                )
            )
        ),
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HolidayFairyLightsStrip(
                bulbCount = 14,
                stripHeight = 12.dp,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { item ->
                    val selected = activeTab == item.tab
                    val label = stringResource(item.labelRes)
                    val tabColor = accentForAppTab(item.tab)
                    val contentTint by animateColorAsState(
                        targetValue = if (selected) tabColor else TextMuted,
                        animationSpec = tween(250),
                        label = "tab_tint_${item.testTag}"
                    )
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) tabColor.copy(alpha = 0.16f) else Color.Transparent,
                        animationSpec = tween(260),
                        label = "tab_pill_${item.testTag}"
                    )
                    val pillWidth by animateDpAsState(
                        targetValue = if (selected) 58.dp else 32.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "tab_pill_width_${item.testTag}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.18f else 0.96f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "tab_icon_scale_${item.testTag}"
                    )
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 16.dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "tab_dot_${item.testTag}"
                    )

                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelectTab(item.tab) }
                            )
                            .padding(vertical = 3.dp)
                            .testTag(item.testTag)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(pillWidth)
                                .height(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(pillColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = label,
                                    tint = contentTint,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                            }
                            if (selected) {
                                SantaHatSticker(
                                    size = 15.dp,
                                    tiltDegrees = 16f,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-5).dp)
                                )
                            } else {
                                SnowflakeCrestSticker(
                                    size = 10.dp,
                                    tint = ChristmasSnow.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2).dp)
                                )
                            }
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                letterSpacing = if (selected) 0.2.sp else 0.sp
                            ),
                            color = contentTint,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .width(dotWidth)
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(if (selected) tabColor else Color.Transparent)
                        )
                    }
                }
            }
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
