package com.example

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.network.AppUpdateInfo
import com.example.data.network.LiveOtaPatchService
import com.example.model.CinemaPlayerLaunchData
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import com.example.security.configureAppCheck
import com.example.ui.AppTab
import com.example.ui.WebNexusViewModel
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.CinemaVideoPlayerOverlay
import com.example.ui.components.GovPortalRedirectDialog
import com.example.ui.components.MidnightAtmosphereBackground
import com.example.ui.components.PremiumPasswordDialog
import com.example.ui.components.WebNexusSplashOverlay
import com.example.ui.components.WebsiteDetailSheet
import com.example.ui.screens.CategoryHubScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.EducationPremiumScreen
import com.example.ui.screens.GamingPremiumScreen
import com.example.ui.screens.GovtServicesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MusicPremiumScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.SearchResultsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WebNexusTheme
import kotlinx.coroutines.launch
import java.util.Locale

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import com.example.service.MusicPlaybackService

class MainActivity : ComponentActivity() {
    private var openMusicStudioNonce by mutableIntStateOf(0)
    private var pendingSharedText by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        if (intent?.getBooleanExtra(MusicPlaybackService.EXTRA_OPEN_MUSIC_STUDIO, false) == true) {
            openMusicStudioNonce++
        }
        extractSharedText(intent)?.let { pendingSharedText = it }

        enableEdgeToEdge()
        setContent {
            WebNexusTheme {
                WebNexusAppRoot(
                    openMusicStudioNonce = openMusicStudioNonce,
                    incomingSharedText = pendingSharedText,
                    onConsumeIncomingSharedText = { pendingSharedText = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(MusicPlaybackService.EXTRA_OPEN_MUSIC_STUDIO, false)) {
            openMusicStudioNonce++
        }
        extractSharedText(intent)?.let { pendingSharedText = it }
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
        tab = AppTab.ENTERTAINMENT,
        labelRes = R.string.nav_entertainment,
        selectedIcon = Icons.Rounded.Movie,
        unselectedIcon = Icons.Outlined.Movie,
        testTag = "nav_entertainment"
    ),
    TabNavMeta(
        tab = AppTab.GOVERNMENT,
        labelRes = R.string.nav_government,
        selectedIcon = Icons.Rounded.AccountBalance,
        unselectedIcon = Icons.Outlined.AccountBalance,
        testTag = "nav_government"
    ),
    TabNavMeta(
        tab = AppTab.SHOPPING,
        labelRes = R.string.nav_shopping,
        selectedIcon = Icons.Rounded.ShoppingBag,
        unselectedIcon = Icons.Outlined.ShoppingBag,
        testTag = "nav_shopping"
    ),
    TabNavMeta(
        tab = AppTab.TOOLS,
        labelRes = R.string.nav_tools,
        selectedIcon = Icons.Rounded.Security,
        unselectedIcon = Icons.Outlined.Security,
        testTag = "nav_tools"
    ),
    TabNavMeta(
        tab = AppTab.EDUCATION,
        labelRes = R.string.nav_education,
        selectedIcon = Icons.Rounded.School,
        unselectedIcon = Icons.Outlined.School,
        testTag = "nav_education"
    ),
    TabNavMeta(
        tab = AppTab.GAMING,
        labelRes = R.string.nav_gaming,
        selectedIcon = Icons.Rounded.SportsEsports,
        unselectedIcon = Icons.Outlined.SportsEsports,
        testTag = "nav_gaming"
    )
)

@Composable
fun WebNexusAppRoot(
    viewModel: WebNexusViewModel = viewModel(),
    openMusicStudioNonce: Int = 0,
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
    val govtSearchQuery by viewModel.govtSearchQuery.collectAsStateWithLifecycle()
    val govtSearchUiState by viewModel.govtSearchUiState.collectAsStateWithLifecycle()
    val pendingGovPortalRedirect by viewModel.pendingGovPortalRedirect.collectAsStateWithLifecycle()
    val resolvedPosterUrls by viewModel.resolvedPosterUrls.collectAsStateWithLifecycle()
    val websitePreviewUrls by viewModel.websitePreviewUrls.collectAsStateWithLifecycle()
    val isFetchingPosters by viewModel.isFetchingPosters.collectAsStateWithLifecycle()
    val isPremiumUnlocked by viewModel.isPremiumUnlocked.collectAsStateWithLifecycle()
    val isGamingPremiumUnlocked by viewModel.isGamingPremiumUnlocked.collectAsStateWithLifecycle()
    val isEducationPremiumUnlocked by viewModel.isEducationPremiumUnlocked.collectAsStateWithLifecycle()
    val isMusicPremiumUnlocked by viewModel.isMusicPremiumUnlocked.collectAsStateWithLifecycle()

    var activeTab by rememberSaveable { mutableStateOf(AppTab.DISCOVER) }
    var showPremiumPasswordDialog by rememberSaveable { mutableStateOf(false) }
    var showGamingPremiumPasswordDialog by rememberSaveable { mutableStateOf(false) }
    var showEducationPremiumPasswordDialog by rememberSaveable { mutableStateOf(false) }
    var showMusicPremiumPasswordDialog by rememberSaveable { mutableStateOf(false) }
    var activeCinemaPlayerData by remember { mutableStateOf<CinemaPlayerLaunchData?>(null) }
    var splashFinished by rememberSaveable { mutableStateOf(false) }
    var revealProgress by remember { mutableFloatStateOf(if (splashFinished) 1f else 0f) }

    LaunchedEffect(openMusicStudioNonce) {
        if (openMusicStudioNonce > 0) {
            if (isMusicPremiumUnlocked) {
                activeTab = AppTab.MUSIC_PREMIUM
            } else {
                showMusicPremiumPasswordDialog = true
            }
        }
    }

    LaunchedEffect(incomingSharedText) {
        val text = incomingSharedText?.trim().orEmpty()
        if (text.isNotBlank()) {
            onConsumeIncomingSharedText()
            viewModel.openLinkInspectorWithText(text)
            activeTab = AppTab.TOOLS
        }
    }

    val requestPremiumAccess: () -> Unit = {
        if (isPremiumUnlocked) {
            activeTab = AppTab.PREMIUM
        } else {
            showPremiumPasswordDialog = true
        }
    }

    val requestGamingPremiumAccess: () -> Unit = {
        if (isGamingPremiumUnlocked) {
            activeTab = AppTab.GAMING_PREMIUM
        } else {
            showGamingPremiumPasswordDialog = true
        }
    }

    val requestEducationPremiumAccess: () -> Unit = {
        if (isEducationPremiumUnlocked) {
            activeTab = AppTab.EDUCATION_PREMIUM
        } else {
            showEducationPremiumPasswordDialog = true
        }
    }

    val requestMusicPremiumAccess: () -> Unit = {
        if (isMusicPremiumUnlocked) {
            activeTab = AppTab.MUSIC_PREMIUM
        } else {
            showMusicPremiumPasswordDialog = true
        }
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

    if (activeTab != AppTab.DISCOVER && !isShowingResults && !isShowingDirectory && !isShowingTools) {
        BackHandler {
            activeTab = when (activeTab) {
                AppTab.GAMING_PREMIUM -> AppTab.GAMING
                AppTab.EDUCATION_PREMIUM -> AppTab.EDUCATION
                AppTab.MUSIC_PREMIUM -> AppTab.ENTERTAINMENT
                else -> AppTab.DISCOVER
            }
        }
    }

    val showNavigationChrome = !isShowingResults && !isShowingDirectory && !isShowingTools &&
        activeCinemaPlayerData == null &&
        activeTab != AppTab.GAMING_PREMIUM &&
        activeTab != AppTab.EDUCATION_PREMIUM &&
        activeTab != AppTab.MUSIC_PREMIUM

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
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!isWideScreen && showNavigationChrome) {
                        NavigationBar(
                            containerColor = MidnightSurface.copy(alpha = 0.94f),
                            tonalElevation = 0.dp
                        ) {
                            mainTabs.forEach { item ->
                                val selected = activeTab == item.tab
                                val label = stringResource(item.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = item.tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ElectricCyan,
                                        selectedTextColor = ElectricCyan,
                                        indicatorColor = ElectricCyanContainer,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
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
                            containerColor = MidnightSurface.copy(alpha = 0.9f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                        ) {
                            Spacer(modifier = Modifier.width(8.dp))
                            mainTabs.forEach { item ->
                                val selected = activeTab == item.tab
                                val label = stringResource(item.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = item.tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ElectricCyan,
                                        selectedTextColor = ElectricCyan,
                                        indicatorColor = ElectricCyanContainer,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("rail_${item.testTag}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        AnimatedContent(
                            targetState = listOf(isShowingResults, isShowingDirectory, isShowingTools, activeTab),
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220)) togetherWith
                                    fadeOut(animationSpec = tween(180))
                            },
                            label = "main_navigation"
                        ) { stateList ->
                            val showingResults = stateList[0] as Boolean
                            val showingDirectory = stateList[1] as Boolean
                            val showingTools = stateList[2] as Boolean
                            val tab = stateList[3] as AppTab
                            when {
                                showingResults -> {
                                    SearchResultsScreen(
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
                                }

                                showingDirectory -> {
                                    DirectoryScreen(
                                        websites = filteredDirectory,
                                        selectedCategory = selectedDirCategory,
                                        filterQuery = directoryFilterQuery,
                                        onSelectCategory = viewModel::selectDirectoryCategory,
                                        onFilterQueryChange = viewModel::updateDirectoryFilter,
                                        onOpenWebsite = openWebsiteInBrowser,
                                        onShowDetails = viewModel::openWebsiteDetails,
                                        onBack = viewModel::closeDirectoryOverlay
                                    )
                                }

                                showingTools -> {
                                    ToolsScreen(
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

                                else -> when (tab) {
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
                                        onCategoryClick = { category ->
                                            when (category) {
                                                WebsiteCategory.ENTERTAINMENT -> activeTab = AppTab.ENTERTAINMENT
                                                WebsiteCategory.GOVERNMENT_SERVICES -> activeTab = AppTab.GOVERNMENT
                                                WebsiteCategory.GAMING -> activeTab = AppTab.GAMING
                                                WebsiteCategory.EDUCATION -> activeTab = AppTab.EDUCATION
                                                WebsiteCategory.SHOPPING -> activeTab = AppTab.SHOPPING
                                                else -> viewModel.openDirectoryForCategory(category)
                                            }
                                        },
                                        onOpenAllDirectory = {
                                            viewModel.openDirectoryForCategory(null)
                                        },
                                        onOpenPremium = requestPremiumAccess,
                                        onOpenTools = { toolTab ->
                                            viewModel.openToolsOverlay(toolTab)
                                            activeTab = AppTab.TOOLS
                                        },
                                        onOpenWebsite = openWebsiteInBrowser
                                    )

                                    AppTab.ENTERTAINMENT -> CategoryHubScreen(
                                        category = WebsiteCategory.ENTERTAINMENT,
                                        allSites = catalogWebsites,
                                        onOpenWebsite = openWebsiteInBrowser,
                                        onShowDetails = viewModel::openWebsiteDetails,
                                        onAskAiTask = { prompt ->
                                            activeTab = AppTab.DISCOVER
                                            viewModel.submitSearch(prompt)
                                        },
                                        onOpenMusicPremium = requestMusicPremiumAccess
                                    )

                                    AppTab.MUSIC_PREMIUM -> if (isMusicPremiumUnlocked) {
                                        MusicPremiumScreen(
                                            onOpenUrl = { url ->
                                                if (url.isNotBlank() && !openExternalUrl(context, url)) {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(browserUnavailableMsg)
                                                    }
                                                }
                                            },
                                            onBack = { activeTab = AppTab.ENTERTAINMENT }
                                        )
                                    } else {
                                        androidx.compose.runtime.LaunchedEffect(Unit) {
                                            activeTab = AppTab.ENTERTAINMENT
                                            showMusicPremiumPasswordDialog = true
                                        }
                                    }

                                    AppTab.GOVERNMENT -> GovtServicesScreen(
                                        allSites = catalogWebsites,
                                        searchQuery = govtSearchQuery,
                                        searchUiState = govtSearchUiState,
                                        matchInline = viewModel::matchApprovedGovtInline,
                                        onSearchQueryChange = viewModel::onGovtSearchQueryChanged,
                                        onSubmitSearch = viewModel::submitGovtSearch,
                                        onClearSearch = viewModel::clearGovtSearch,
                                        onOpenWebsite = openWebsiteInBrowser,
                                        onShowDetails = viewModel::openWebsiteDetails,
                                        onOpenTool = { toolTab ->
                                            viewModel.openToolsOverlay(toolTab)
                                            activeTab = AppTab.TOOLS
                                        }
                                    )

                                    AppTab.GAMING -> CategoryHubScreen(
                                        category = WebsiteCategory.GAMING,
                                        allSites = catalogWebsites,
                                        onOpenWebsite = openWebsiteInBrowser,
                                        onShowDetails = viewModel::openWebsiteDetails,
                                        onAskAiTask = { prompt ->
                                            activeTab = AppTab.DISCOVER
                                            viewModel.submitSearch(prompt)
                                        },
                                        onOpenGamingPremium = requestGamingPremiumAccess
                                    )

                                    AppTab.GAMING_PREMIUM -> if (isGamingPremiumUnlocked) {
                                        GamingPremiumScreen(
                                            onBack = { activeTab = AppTab.GAMING }
                                        )
                                    } else {
                                        androidx.compose.runtime.LaunchedEffect(Unit) {
                                            activeTab = AppTab.GAMING
                                            showGamingPremiumPasswordDialog = true
                                        }
                                    }

                                    AppTab.EDUCATION -> CategoryHubScreen(
                                        category = WebsiteCategory.EDUCATION,
                                        allSites = catalogWebsites,
                                        onOpenWebsite = openWebsiteInBrowser,
                                        onShowDetails = viewModel::openWebsiteDetails,
                                        onAskAiTask = { prompt ->
                                            activeTab = AppTab.DISCOVER
                                            viewModel.submitSearch(prompt)
                                        },
                                        onOpenEducationPremium = requestEducationPremiumAccess
                                    )

                                    AppTab.EDUCATION_PREMIUM -> if (isEducationPremiumUnlocked) {
                                        EducationPremiumScreen(
                                            onOpenUrl = { url ->
                                                if (!openExternalUrl(context, url)) {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(browserUnavailableMsg)
                                                    }
                                                }
                                            },
                                            onBack = { activeTab = AppTab.EDUCATION }
                                        )
                                    } else {
                                        androidx.compose.runtime.LaunchedEffect(Unit) {
                                            activeTab = AppTab.EDUCATION
                                            showEducationPremiumPasswordDialog = true
                                        }
                                    }

                                    AppTab.TOOLS -> ToolsScreen(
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
                                        onBack = { activeTab = AppTab.DISCOVER }
                                    )

                                    AppTab.SHOPPING -> CategoryHubScreen(
                                        category = WebsiteCategory.SHOPPING,
                                        allSites = catalogWebsites,
                                        onOpenWebsite = openWebsiteInBrowser,
                                        onShowDetails = viewModel::openWebsiteDetails,
                                        onAskAiTask = { prompt ->
                                            activeTab = AppTab.DISCOVER
                                            viewModel.submitSearch(prompt)
                                        }
                                    )

                                    AppTab.PREMIUM -> if (isPremiumUnlocked) {
                                        PremiumScreen(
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
                                    } else {
                                        androidx.compose.runtime.LaunchedEffect(Unit) {
                                            activeTab = AppTab.DISCOVER
                                            showPremiumPasswordDialog = true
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

    if (showPremiumPasswordDialog) {
        PremiumPasswordDialog(
            onSubmitPassword = { entered ->
                val unlocked = viewModel.unlockPremium(entered)
                if (unlocked) {
                    showPremiumPasswordDialog = false
                    activeTab = AppTab.PREMIUM
                }
                unlocked
            },
            onDismiss = { showPremiumPasswordDialog = false }
        )
    }

    if (showGamingPremiumPasswordDialog) {
        PremiumPasswordDialog(
            onSubmitPassword = { entered ->
                val unlocked = viewModel.unlockGamingPremium(entered)
                if (unlocked) {
                    showGamingPremiumPasswordDialog = false
                    activeTab = AppTab.GAMING_PREMIUM
                }
                unlocked
            },
            onDismiss = { showGamingPremiumPasswordDialog = false },
            titleText = "Gaming Premium Access",
            subtitleText = "Enter the Gaming Premium passkey to unlock this section."
        )
    }

    if (showEducationPremiumPasswordDialog) {
        PremiumPasswordDialog(
            onSubmitPassword = { entered ->
                val unlocked = viewModel.unlockEducationPremium(entered)
                if (unlocked) {
                    showEducationPremiumPasswordDialog = false
                    activeTab = AppTab.EDUCATION_PREMIUM
                }
                unlocked
            },
            onDismiss = { showEducationPremiumPasswordDialog = false },
            titleText = "Education Premium Access",
            subtitleText = "Enter the Education Premium passkey to unlock this section."
        )
    }

    if (showMusicPremiumPasswordDialog) {
        PremiumPasswordDialog(
            onSubmitPassword = { entered ->
                val unlocked = viewModel.unlockMusicPremium(entered)
                if (unlocked) {
                    showMusicPremiumPasswordDialog = false
                    activeTab = AppTab.MUSIC_PREMIUM
                }
                unlocked
            },
            onDismiss = { showMusicPremiumPasswordDialog = false },
            titleText = "Music Premium Access",
            subtitleText = "Enter the Music Premium passkey to unlock this section."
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

private fun openExternalUrl(context: Context, url: String): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}
