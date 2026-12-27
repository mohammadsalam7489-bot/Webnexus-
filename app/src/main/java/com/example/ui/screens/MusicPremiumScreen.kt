package com.example.ui.screens

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.analytics.AnalyticsTracker
import com.example.data.local.LocalPhoneAudioHelper
import com.example.data.local.MusicCatalogRepository
import com.example.data.local.OfflineMusicManager
import com.example.data.music.AiDjUiState
import com.example.data.music.ArtistAlbumSummary
import com.example.data.music.ArtistProfileBundle
import com.example.data.music.BlockedTracksStore
import com.example.data.music.CloudListState
import com.example.data.music.DjVoiceSpeaker
import com.example.data.music.LyricsLookupState
import com.example.data.music.MusicAiDjService
import com.example.data.music.MusicCloudViewModel
import com.example.data.music.MusicEcosystemService
import com.example.data.music.MusicFirestoreRepository
import com.example.data.music.MusicLocalPlaylistStore
import com.example.data.music.MusicLyricsService
import com.example.data.music.MusicPlaylist
import com.example.data.music.MusicPlaylistLogic
import com.example.data.music.MusicTasteEngine
import com.example.data.music.MusicTasteLogic
import com.example.data.music.PodcastShow
import com.example.data.music.TasteSignalType
import com.example.data.music.TrackFilterLogic
import com.example.data.music.WrappedCardExporter
import com.example.data.music.authStateFlow
import com.example.data.music.signOutFromMusicCloud
import com.example.data.music.trackFromFirestoreMap
import com.example.data.network.MusicOnlineSearchService
import com.example.data.network.MusicOnlineSearchState
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.service.MusicAudioFxController
import com.example.service.MusicMediaMapper
import com.example.service.MusicPlaybackService
import com.example.service.MusicRgbStateHolder
import com.example.service.MusicSleepTimerManager
import com.example.ui.components.music.AddToPlaylistPickerSheet
import com.example.ui.components.music.AiDjAndWeeklySheet
import com.example.ui.components.music.AlbumDetailSheet
import com.example.ui.components.music.ArtistProfileSheet
import com.example.ui.components.music.BlockedSongsSheet
import com.example.ui.components.music.CreateOrEditPlaylistDialog
import com.example.ui.components.music.CustomPlaylistRowCard
import com.example.ui.components.music.FollowedArtistsRowCard
import com.example.ui.components.music.HomeFeedFilter
import com.example.ui.components.music.LibrarySectionFilter
import com.example.ui.components.music.LibrarySortOrder
import com.example.ui.components.music.ListeningHistorySheet
import com.example.ui.components.music.MadeForYouSection
import com.example.ui.components.music.MusicEqualizerSheet
import com.example.ui.components.music.MusicLyricsSheet
import com.example.ui.components.music.NaxoraFloatingListeningOrbHud
import com.example.ui.components.music.NaxoraWrappedSheet
import com.example.ui.components.music.PlaylistDetailSheet
import com.example.ui.components.music.PlaylistsHubHeaderCard
import com.example.ui.components.music.PodcastsHeaderAndShowsCard
import com.example.ui.components.music.SocialJamBlendSheet
import com.example.ui.components.music.SpotifyBottomNavigationBar
import com.example.ui.components.music.SpotifyCreateMenuOverlay
import com.example.ui.components.music.SpotifyHomeTopBarAndPills
import com.example.ui.components.music.SpotifyLibraryGridCard
import com.example.ui.components.music.SpotifyLibraryHeaderAndPills
import com.example.ui.components.music.SpotifyLibraryPinnedTile
import com.example.ui.components.music.SpotifyNavTab
import com.example.ui.components.music.SpotifyNavigationRail
import com.example.ui.components.music.SpotifyPillChip
import com.example.ui.components.music.SpotifyProfileToolsSheet
import com.example.ui.components.music.SpotifySearchTopAndWhiteBar
import com.example.ui.components.music.SpotifyStudioCollageHero
import com.example.data.update.GitHubReleaseInfo
import com.example.data.update.GitHubUpdateChecker
import com.example.data.update.GitHubUpdateLogic
import com.example.data.update.UpdateCheckResult
import com.example.ui.components.music.TrackOptionsBottomSheet
import com.example.ui.components.music.UpdateAvailableDialog
import com.example.ui.components.music.VoiceAssistantOverlay
import com.example.voice.AssistantPhase
import com.example.voice.NaxoraVoiceAssistantManager
import com.example.voice.playback.VoicePlaybackBridge
import com.example.voice.service.NaxoraVoiceService
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.security.ensureFirebaseInitialized
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

@Suppress("UNUSED_PARAMETER")
@Composable
fun MusicPremiumScreen(
    initialOpenRgbShowNonce: Int = 0,
    initialOpenVoiceNonce: Int = 0,
    initialStartVoiceCommandNonce: Int = 0,
    isGuestMode: Boolean = false,
    onExitGuestToSignIn: () -> Unit = {},
    canPromptPermissions: Boolean = true,
    showBackButton: Boolean = false,
    onOpenUrl: (String) -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isRgbShowActive by MusicRgbStateHolder.isRgbShowActive.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val prefs = remember(context) {
        context.getSharedPreferences("webnexus_music_prefs", Context.MODE_PRIVATE)
    }

    var activeTab by rememberSaveable { mutableStateOf(SpotifyNavTab.HOME) }
    LaunchedEffect(activeTab) {
        AnalyticsTracker.logScreenView(context, "TAB_${activeTab.name}")
    }
    var homeFilter by rememberSaveable { mutableStateOf(HomeFeedFilter.ALL) }
    var libraryFilter by rememberSaveable { mutableStateOf(LibrarySectionFilter.ALL) }
    var selectedMood by rememberSaveable { mutableStateOf(MusicMood.ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showFullPlayerSheet by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showVoiceOverlay by remember { mutableStateOf(false) }
    var showCreateMenu by remember { mutableStateOf(false) }
    var showProfileToolsSheet by remember { mutableStateOf(false) }
    var showBlockedSongsSheet by remember { mutableStateOf(false) }
    var availableGitHubUpdate by remember { mutableStateOf<GitHubReleaseInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isLibraryGridView by rememberSaveable { mutableStateOf(false) }
    var librarySortOrder by rememberSaveable { mutableStateOf(LibrarySortOrder.RECENTS) }
    var socialJamInitialTab by remember { mutableIntStateOf(0) }
    var selectedRadioPreset by remember { mutableStateOf(MusicCatalogRepository.radioPresets.first()) }
    var liveRadioStations by remember { mutableStateOf<List<MusicTrack>>(emptyList()) }
    var isLoadingRadioStations by remember { mutableStateOf(false) }

    BackHandler(
        enabled = !isRgbShowActive && (
            showCreateMenu ||
                showProfileToolsSheet ||
                showBlockedSongsSheet ||
                activeTab != SpotifyNavTab.HOME ||
                homeFilter != HomeFeedFilter.ALL ||
                libraryFilter != LibrarySectionFilter.ALL ||
                showBackButton
            )
    ) {
        when {
            showBlockedSongsSheet -> showBlockedSongsSheet = false
            showCreateMenu -> showCreateMenu = false
            showProfileToolsSheet -> showProfileToolsSheet = false
            activeTab == SpotifyNavTab.LIBRARY && libraryFilter != LibrarySectionFilter.ALL -> {
                libraryFilter = LibrarySectionFilter.ALL
            }
            activeTab == SpotifyNavTab.HOME && homeFilter != HomeFeedFilter.ALL -> {
                homeFilter = HomeFeedFilter.ALL
            }
            activeTab != SpotifyNavTab.HOME -> {
                activeTab = SpotifyNavTab.HOME
            }
            else -> onBack()
        }
    }

    val voiceManager = remember(context) { NaxoraVoiceAssistantManager.getInstance(context) }
    val voiceUiState by voiceManager.uiState.collectAsStateWithLifecycle()
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var pendingMicAction by remember { mutableStateOf<String?>(null) }

    var hudManuallyDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(voiceUiState.phase) {
        if (voiceUiState.phase == AssistantPhase.GREETING_SPEAKING ||
            voiceUiState.phase == AssistantPhase.LISTENING_COMMAND ||
            voiceUiState.phase == AssistantPhase.THINKING ||
            voiceUiState.phase == AssistantPhase.EXECUTING_MUSIC
        ) {
            hudManuallyDismissed = false
        }
    }

    LaunchedEffect(Unit) {
        // Strict zero-auto-mic policy: clear any legacy continuous wake-word flag so Android's mic
        // NEVER opens automatically in the background or cuts/stutters music playback.
        if (!prefs.getBoolean("naxora_strict_zero_automic_v3", false)) {
            prefs.edit()
                .putBoolean("naxora_wake_handsfree_v2", false)
                .putBoolean("naxora_strict_zero_automic_v3", true)
                .apply()
        }
        NaxoraVoiceService.stop(context)
        voiceManager.stopWakeWordLoop()
    }

    LaunchedEffect(initialOpenVoiceNonce) {
        if (initialOpenVoiceNonce > 0) {
            showVoiceOverlay = false
            hudManuallyDismissed = false
        }
    }

    // 6-Pillar Music Experience State (Taste, Playlists, Cloud Auth, AI DJ, Wrapped, Artist/Album, Podcasts)
    val tasteEngine = remember(context) { MusicTasteEngine(context) }
    val localPlaylistStore = remember(context) { MusicLocalPlaylistStore(context) }
    val isFirebaseReady = remember(context) {
        ensureFirebaseInitialized(context) && FirebaseApp.getApps(context).isNotEmpty()
    }
    val firestoreRepo = remember(context, isFirebaseReady) {
        if (isFirebaseReady) MusicFirestoreRepository.create(context) else null
    }
    val djVoiceSpeaker = remember(context) {
        DjVoiceSpeaker(context) { speaking ->
            MusicAudioFxController.setDjSpeakingDuck(speaking)
        }
    }
    DisposableEffect(djVoiceSpeaker) {
        onDispose {
            MusicAudioFxController.setDjSpeakingDuck(false)
            djVoiceSpeaker.release()
        }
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

    val cloudVm: MusicCloudViewModel? = if (currentFirebaseUser != null && firestoreRepo != null) {
        key(currentFirebaseUser!!.uid) {
            viewModel(
                key = currentFirebaseUser!!.uid,
                factory = viewModelFactory {
                    initializer {
                        MusicCloudViewModel(
                            repository = firestoreRepo,
                            userId = currentFirebaseUser!!.uid
                        )
                    }
                }
            )
        }
    } else {
        null
    }

    var listeningHistory by remember { mutableStateOf(tasteEngine.loadHistory()) }
    var followedArtists by remember { mutableStateOf(tasteEngine.loadFollowedArtists()) }
    var customPlaylists by remember { mutableStateOf(localPlaylistStore.loadAll()) }
    val blockedTracksStore = remember(context) { BlockedTracksStore(context) }
    var blockedTracks by remember { mutableStateOf(blockedTracksStore.loadAll()) }
    val blockedIds by remember(blockedTracks) {
        derivedStateOf { blockedTracks.map { it.id }.toSet() }
    }
    val blockedKeys by remember(blockedTracks) {
        derivedStateOf { blockedTracks.map { it.canonicalKey }.filter { it.isNotBlank() }.toSet() }
    }
    val visibleCustomPlaylists by remember(customPlaylists, blockedIds, blockedKeys) {
        derivedStateOf {
            customPlaylists.map { pl ->
                pl.copy(tracks = TrackFilterLogic.filterOutBlocked(pl.tracks, blockedIds, blockedKeys))
            }
        }
    }

    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var activeDetailPlaylistId by remember { mutableStateOf<String?>(null) }
    var trackForPlaylistPicker by remember { mutableStateOf<MusicTrack?>(null) }
    var trackForOptionsMenu by remember { mutableStateOf<MusicTrack?>(null) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showAiDjSheet by remember { mutableStateOf(false) }
    var autoSpeakDjIntro by remember {
        mutableStateOf(prefs.getBoolean("ai_dj_auto_speak", true))
    }
    var aiDjUiState by remember { mutableStateOf<AiDjUiState>(AiDjUiState.Idle) }
    var showWrappedSheet by remember { mutableStateOf(false) }
    var showSocialJamSheet by remember { mutableStateOf(false) }
    var showLyricsSheet by remember { mutableStateOf(false) }
    var lyricsLookupState by remember { mutableStateOf<LyricsLookupState>(LyricsLookupState.Idle) }
    var showEqualizerSheet by remember { mutableStateOf(false) }

    val audioFxState by MusicAudioFxController.state.collectAsStateWithLifecycle()
    LaunchedEffect(context) {
        MusicAudioFxController.init(context)
    }

    var activeArtistSheetName by remember { mutableStateOf<String?>(null) }
    var artistProfileBundle by remember { mutableStateOf<ArtistProfileBundle?>(null) }
    var isLoadingArtist by remember { mutableStateOf(false) }
    var activeAlbumDetail by remember { mutableStateOf<ArtistAlbumSummary?>(null) }

    val podcastCategories = remember {
        listOf("Trending India", "Comedy & Stories", "Tech & AI", "Motivation", "Crime & Mystery")
    }
    var selectedPodcastCategory by rememberSaveable { mutableStateOf("Trending India") }
    var podcastShows by remember { mutableStateOf<List<PodcastShow>>(emptyList()) }
    var selectedPodcastShow by remember { mutableStateOf<PodcastShow?>(null) }
    var podcastEpisodes by remember { mutableStateOf<List<MusicTrack>>(emptyList()) }
    var isLoadingPodcastShows by remember { mutableStateOf(false) }
    var isLoadingPodcastEpisodes by remember { mutableStateOf(false) }
    val podcastProgressMap = remember {
        mutableStateMapOf<String, Long>().apply {
            putAll(deserializePodcastProgress(prefs.getString("podcast_progress_json", null)))
        }
    }

    var recentSearchQueries by remember {
        mutableStateOf(
            prefs.getString("recent_searches_csv", "")
                .orEmpty()
                .split("||")
                .map { it.trim() }
                .filter { it.isNotBlank() }
        )
    }
    val recordSearchQuery: (String) -> Unit = { q ->
        val cleaned = q.trim()
        if (cleaned.length >= 2) {
            val next = (listOf(cleaned) + recentSearchQueries.filterNot { it.equals(cleaned, ignoreCase = true) }).take(8)
            recentSearchQueries = next
            prefs.edit().putString("recent_searches_csv", next.joinToString("||")).apply()
        }
    }

    LaunchedEffect(isRgbShowActive) {
        if (isRgbShowActive) {
            showFullPlayerSheet = false
            showQueueSheet = false
            showSleepTimerDialog = false
            showAiDjSheet = false
            showWrappedSheet = false
            showSocialJamSheet = false
            showLyricsSheet = false
            showEqualizerSheet = false
            trackForOptionsMenu = null
        }
    }

    // Spotify Sleep Timer, Shuffle, Repeat Loop, Speed, Recently Played & Group Radio
    val sleepTimerRemainingSec by MusicSleepTimerManager.remainingSeconds.collectAsStateWithLifecycle()
    val stopAfterCurrentTrack by MusicSleepTimerManager.stopAfterCurrentTrack.collectAsStateWithLifecycle()
    val sleepTimerConfiguredMinutes by MusicSleepTimerManager.configuredMinutes.collectAsStateWithLifecycle()

    var isShuffleEnabled by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var autoGroupRadioEnabled by remember {
        mutableStateOf(prefs.getBoolean("auto_group_radio_enabled", true))
    }
    var activeGroupMood by remember { mutableStateOf<MusicMood?>(null) }
    val groupAutoPageMap = remember { mutableStateMapOf<MusicMood, Int>() }
    var isAutoAppendingGroup by remember { mutableStateOf(false) }
    var recentTracks by remember {
        mutableStateOf(deserializeRecentTracks(prefs.getString("recent_tracks_json", null)))
    }
    val recordRecentTrack: (MusicTrack) -> Unit = { track ->
        val canonicalKey = TrackFilterLogic.canonicalTitleKey(track.title)
        val updated = (
            listOf(track) + recentTracks.filterNot { existing ->
                existing.id == track.id ||
                    (canonicalKey.isNotBlank() && TrackFilterLogic.canonicalTitleKey(existing.title) == canonicalKey)
            }
            ).take(10)
        recentTracks = updated
        prefs.edit().putString("recent_tracks_json", serializeRecentTracks(updated)).apply()
    }
    val recordTasteSignal: (MusicTrack, TasteSignalType, Long) -> Unit = { track, type, ms ->
        if (!track.isLiveRadio) {
            listeningHistory = tasteEngine.recordSignal(track, type, ms)
            cloudVm?.pushListenEvent(track, type, ms)
        }
    }

    // Offline Local Phone MP3 / Audio tracks (Zero-permission SAF)
    val savedPhoneTracks = remember {
        mutableStateListOf<MusicTrack>().apply {
            addAll(LocalPhoneAudioHelper.loadSavedPhoneTracks(context))
        }
    }

    LaunchedEffect(Unit) {
        OfflineMusicManager.init(context)
    }

    val downloadedTracks by OfflineMusicManager.downloadedTracks.collectAsStateWithLifecycle()
    val downloadingIds by OfflineMusicManager.downloadingIds.collectAsStateWithLifecycle()
    var offlineFilterMode by rememberSaveable { mutableStateOf("ALL") }

    val isDownloaded: (String) -> Boolean = { trackId ->
        OfflineMusicManager.isDownloaded(trackId)
    }
    val isDownloading: (String) -> Boolean = { trackId ->
        OfflineMusicManager.isDownloading(trackId)
    }

    // Favorites persistence
    var favoriteIds by remember {
        mutableStateOf(prefs.getStringSet("favorite_track_ids", emptySet()).orEmpty().toSet())
    }
    val favoriteTracksMap = remember {
        mutableStateMapOf<String, MusicTrack>().apply {
            savedPhoneTracks.forEach { put(it.id, it) }
        }
    }

    // Live Viral Reel Carousel State
    var viralReelTracks by remember { mutableStateOf<List<MusicTrack>>(emptyList()) }
    var isLoadingViralReels by remember { mutableStateOf(false) }

    val loadViralReels: () -> Unit = {
        scope.launch {
            isLoadingViralReels = true
            val fetched = MusicOnlineSearchService.fetchViralReelShowcase()
            fetched.forEach { if (it.id in favoriteIds) favoriteTracksMap[it.id] = it }
            viralReelTracks = fetched
            isLoadingViralReels = false
        }
    }

    LaunchedEffect(Unit) {
        loadViralReels()
    }

    // Real Live Mood Feed Cache (Zero fake/dummy tracks)
    val moodTracksCache = remember { mutableStateMapOf<MusicMood, List<MusicTrack>>() }
    val moodPageCache = remember { mutableStateMapOf<MusicMood, Int>() }
    var isLoadingMoodFeed by remember { mutableStateOf(false) }

    val loadMoodFeed: (MusicMood, Boolean) -> Unit = { mood, loadNextPage ->
        scope.launch {
            val nextPage = if (loadNextPage) (moodPageCache[mood] ?: 0) + 1 else 0
            if (loadNextPage || moodTracksCache[mood].isNullOrEmpty()) {
                isLoadingMoodFeed = true
                val fetched = MusicOnlineSearchService.fetchLiveMoodFeed(mood, nextPage)
                fetched.forEach { if (it.id in favoriteIds) favoriteTracksMap[it.id] = it }
                val merged = if (loadNextPage) {
                    (moodTracksCache[mood].orEmpty() + fetched).distinctBy { it.id }
                } else {
                    fetched
                }
                if (merged.isNotEmpty()) {
                    moodTracksCache[mood] = merged
                    moodPageCache[mood] = nextPage
                }
                isLoadingMoodFeed = false
            }
        }
    }

    LaunchedEffect(selectedMood) {
        if (moodTracksCache[selectedMood].isNullOrEmpty()) {
            loadMoodFeed(selectedMood, false)
        }
    }

    // Live Online Search + Trending Full Ad-Free Songs
    var onlineSearchState by remember { mutableStateOf<MusicOnlineSearchState>(MusicOnlineSearchState.Idle) }
    var trendingAdFreeTracks by remember { mutableStateOf<List<MusicTrack>>(emptyList()) }
    var isLoadingTrending by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoadingTrending = true
        trendingAdFreeTracks = MusicOnlineSearchService.fetchTrendingAdFreeTracks()
        isLoadingTrending = false
    }

    // Automatic GitHub Releases update check (throttled to once every 30 minutes)
    LaunchedEffect(Unit) {
        delay(2500L)
        val result = GitHubUpdateChecker.checkForUpdate(context = context, isManual = false)
        if (result is UpdateCheckResult.UpdateAvailable) {
            availableGitHubUpdate = result.release
            if (!GitHubUpdateChecker.isTagDismissed(context, result.release.tagName)) {
                showUpdateDialog = true
            }
        }
    }

    val triggerManualUpdateCheck: () -> Unit = {
        if (!isCheckingUpdate) {
            isCheckingUpdate = true
            Toast.makeText(context, "Checking GitHub for updates…", Toast.LENGTH_SHORT).show()
            scope.launch {
                val result = GitHubUpdateChecker.checkForUpdate(context = context, isManual = true)
                isCheckingUpdate = false
                when (result) {
                    is UpdateCheckResult.UpdateAvailable -> {
                        availableGitHubUpdate = result.release
                        showUpdateDialog = true
                    }
                    is UpdateCheckResult.UpToDate -> {
                        val vLabel = GitHubUpdateLogic.formatDisplayVersion(result.currentVersion)
                        Toast.makeText(context, "You're on the latest version ($vLabel)", Toast.LENGTH_SHORT).show()
                    }
                    is UpdateCheckResult.Error -> {
                        Toast.makeText(context, "${result.message} Opening latest releases…", Toast.LENGTH_SHORT).show()
                        GitHubUpdateChecker.openReleaseUrl(
                            context = context,
                            preferredUrl = result.fallbackReleasesUrl
                        )
                    }
                }
            }
        }
    }

    val triggerOnlineSearch: (String) -> Unit = { queryToRun ->
        val cleaned = queryToRun.trim()
        if (cleaned.length >= 2) {
            recordSearchQuery(cleaned)
            AnalyticsTracker.logSearch(context, cleaned)
            activeTab = SpotifyNavTab.SEARCH
            onlineSearchState = MusicOnlineSearchState.Loading(cleaned)
            scope.launch {
                val res = MusicOnlineSearchService.searchOnlineSongs(query = cleaned)
                val normalizedRes = if (res is MusicOnlineSearchState.Results) {
                    res.tracks.forEach { if (it.id in favoriteIds) favoriteTracksMap[it.id] = it }
                    val cleanTracks = TrackFilterLogic.deduplicateBySongTitle(
                        TrackFilterLogic.filterOutBlocked(res.tracks, blockedIds, blockedKeys)
                    )
                    if (cleanTracks.isNotEmpty()) {
                        MusicOnlineSearchState.Results(
                            query = res.query,
                            tracks = cleanTracks,
                            matchedByLyrics = res.matchedByLyrics,
                            lyricMatchLabel = res.lyricMatchLabel
                        )
                    } else {
                        MusicOnlineSearchState.Empty(res.query, "No unblocked songs found for \"${res.query}\".")
                    }
                } else {
                    res
                }
                onlineSearchState = normalizedRes
            }
        }
    }

    // Instant Spotify-style debounced search while typing in Search tab
    LaunchedEffect(searchQuery, activeTab) {
        val cleaned = searchQuery.trim()
        if (activeTab == SpotifyNavTab.SEARCH && cleaned.length >= 3) {
            val currentLoadedQuery = when (val st = onlineSearchState) {
                is MusicOnlineSearchState.Results -> st.query
                is MusicOnlineSearchState.Loading -> st.query
                else -> null
            }
            if (!cleaned.equals(currentLoadedQuery, ignoreCase = true)) {
                val wordCount = cleaned.split(Regex("\\s+")).size
                delay(if (wordCount >= 3) 420L else 260L)
                triggerOnlineSearch(cleaned)
            }
        }
    }

    val activeMoodTracks = moodTracksCache[selectedMood].orEmpty()

    val visibleDiscoverTracks by remember(activeMoodTracks, searchQuery, blockedIds, blockedKeys) {
        derivedStateOf {
            val allowed = TrackFilterLogic.deduplicateBySongTitle(
                TrackFilterLogic.filterOutBlocked(activeMoodTracks, blockedIds, blockedKeys)
            )
            val q = searchQuery.trim().lowercase()
            if (q.isBlank()) {
                allowed
            } else {
                allowed.filter { t ->
                    t.title.lowercase().contains(q) ||
                        t.artist.lowercase().contains(q) ||
                        t.album.lowercase().contains(q)
                }
            }
        }
    }

    val visibleViralReelTracks by remember(viralReelTracks, blockedIds, blockedKeys) {
        derivedStateOf {
            TrackFilterLogic.deduplicateBySongTitle(
                TrackFilterLogic.filterOutBlocked(viralReelTracks, blockedIds, blockedKeys)
            )
        }
    }

    val visibleTrendingTracks by remember(trendingAdFreeTracks, blockedIds, blockedKeys) {
        derivedStateOf {
            TrackFilterLogic.deduplicateBySongTitle(
                TrackFilterLogic.filterOutBlocked(trendingAdFreeTracks, blockedIds, blockedKeys)
            )
        }
    }

    val visibleRecentTracks by remember(recentTracks, blockedIds, blockedKeys) {
        derivedStateOf {
            TrackFilterLogic.deduplicateBySongTitle(
                TrackFilterLogic.filterOutBlocked(recentTracks, blockedIds, blockedKeys)
            ).distinctBy { track ->
                track.artworkUrl?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: track.id
            }
        }
    }

    val visibleOfflineTracks by remember(searchQuery, savedPhoneTracks.size, downloadedTracks, offlineFilterMode, blockedIds, blockedKeys) {
        derivedStateOf {
            val base = TrackFilterLogic.filterOutBlocked(
                when (offlineFilterMode) {
                    "DOWNLOADED" -> downloadedTracks
                    "DEVICE" -> savedPhoneTracks.toList()
                    else -> (downloadedTracks + savedPhoneTracks).distinctBy { it.id }
                },
                blockedIds,
                blockedKeys
            )
            val q = searchQuery.trim().lowercase()
            if (q.isBlank()) {
                base
            } else {
                base.filter { t ->
                    t.title.lowercase().contains(q) ||
                        t.artist.lowercase().contains(q) ||
                        t.album.lowercase().contains(q)
                }
            }
        }
    }

    val visiblePhoneTracks by remember(visibleOfflineTracks) {
        derivedStateOf { visibleOfflineTracks }
    }

    val visibleFavorites by remember(favoriteIds, activeMoodTracks, viralReelTracks, trendingAdFreeTracks, downloadedTracks, blockedIds, blockedKeys) {
        derivedStateOf {
            val allKnown = (
                viralReelTracks +
                    activeMoodTracks +
                    trendingAdFreeTracks +
                    savedPhoneTracks +
                    downloadedTracks +
                    favoriteTracksMap.values
                ).associateBy { it.id }
            TrackFilterLogic.filterOutBlocked(
                favoriteIds.mapNotNull { allKnown[it] },
                blockedIds,
                blockedKeys
            )
        }
    }

    val tasteProfileSummary by remember(listeningHistory, visibleFavorites, followedArtists) {
        derivedStateOf {
            MusicTasteLogic.computeTasteProfile(
                history = listeningHistory,
                favoriteTracks = visibleFavorites,
                followedArtists = followedArtists
            )
        }
    }

    LaunchedEffect(tasteProfileSummary) {
        voiceManager.contextManager.updateTasteProfile(tasteProfileSummary)
    }

    val madeForYouMixes by remember(
        tasteProfileSummary,
        activeMoodTracks,
        viralReelTracks,
        trendingAdFreeTracks,
        recentTracks,
        blockedIds,
        blockedKeys
    ) {
        derivedStateOf {
            val pool = TrackFilterLogic.deduplicateBySongTitle(
                TrackFilterLogic.filterOutBlocked(
                    (viralReelTracks + trendingAdFreeTracks + activeMoodTracks + visibleFavorites + recentTracks)
                        .distinctBy { it.id },
                    blockedIds,
                    blockedKeys
                )
            )
            MusicTasteLogic.generateMadeForYouMixes(tasteProfileSummary, pool)
        }
    }

    val wrappedSummary by remember(listeningHistory, tasteProfileSummary) {
        derivedStateOf {
            MusicTasteLogic.computeWrappedSummary(listeningHistory, tasteProfileSummary)
        }
    }

    // Merge Local + Cloud Playlists when signed in
    if (cloudVm != null) {
        val cloudPlaylistsState by cloudVm.cloudPlaylistsState.collectAsStateWithLifecycle()
        LaunchedEffect(cloudPlaylistsState) {
            if (cloudPlaylistsState is CloudListState.Success) {
                val merged = MusicPlaylistLogic.mergeLocalAndCloud(
                    local = customPlaylists,
                    cloud = (cloudPlaylistsState as CloudListState.Success).data
                )
                customPlaylists = merged
                localPlaylistStore.saveAll(merged)
            }
        }
    }

    // Load Podcasts automatically when entering PODCASTS tab or changing category
    val loadPodcastsForCategory: (String) -> Unit = { cat ->
        scope.launch {
            isLoadingPodcastShows = true
            val query = when (cat) {
                "Trending India" -> "hindi india top podcast"
                "Comedy & Stories" -> "hindi comedy storytelling podcast"
                "Tech & AI" -> "technology podcast india"
                "Motivation" -> "motivation mindfulness hindi"
                else -> "crime mystery hindi podcast"
            }
            val loaded = MusicEcosystemService.loadFeaturedShowsByCategory(query)
            podcastShows = loaded
            isLoadingPodcastShows = false
            val first = loaded.firstOrNull()
            if (first != null && (selectedPodcastShow == null || loaded.none { it.showId == selectedPodcastShow?.showId })) {
                selectedPodcastShow = first
                isLoadingPodcastEpisodes = true
                podcastEpisodes = MusicEcosystemService.fetchPodcastEpisodes(first)
                isLoadingPodcastEpisodes = false
            }
        }
    }

    val shouldLoadPodcasts = (activeTab == SpotifyNavTab.LIBRARY && libraryFilter == LibrarySectionFilter.PODCASTS) ||
        (activeTab == SpotifyNavTab.HOME && homeFilter == HomeFeedFilter.PODCASTS)
    LaunchedEffect(shouldLoadPodcasts, selectedPodcastCategory) {
        if (shouldLoadPodcasts) {
            loadPodcastsForCategory(selectedPodcastCategory)
        }
    }

    val loadRadioStations: (com.example.data.local.RadioCategoryPreset) -> Unit = { preset ->
        scope.launch {
            isLoadingRadioStations = true
            liveRadioStations = MusicOnlineSearchService.fetchLiveRadioStations(
                queryOrTag = preset.searchTag,
                byTag = true,
                limit = 20
            )
            isLoadingRadioStations = false
        }
    }

    LaunchedEffect(activeTab, homeFilter, selectedRadioPreset.id) {
        if (activeTab == SpotifyNavTab.HOME && homeFilter == HomeFeedFilter.RADIO) {
            loadRadioStations(selectedRadioPreset)
        }
    }

    val openArtistSheet: (String) -> Unit = { rawArtist ->
        val clean = MusicTasteLogic.primaryArtistName(rawArtist).ifBlank { rawArtist.trim() }
        if (clean.isNotBlank()) {
            activeArtistSheetName = clean
            isLoadingArtist = true
            artistProfileBundle = null
            scope.launch {
                artistProfileBundle = MusicEcosystemService.loadArtistProfile(clean)
                isLoadingArtist = false
            }
        }
    }

    val openAlbumSheetFromTrack: (String, String) -> Unit = { albumTitle, artistName ->
        scope.launch {
            activeAlbumDetail = MusicEcosystemService.loadAlbumBundle(albumTitle, artistName)
        }
    }

    val triggerAiDjGeneration: (String?) -> Unit = { moodPrompt ->
        scope.launch {
            aiDjUiState = AiDjUiState.Loading("Mixing your AI DJ set & Discover Weekly...")
            try {
                val payload = MusicAiDjService.generatePersonalizedShow(tasteProfileSummary, moodPrompt)
                aiDjUiState = AiDjUiState.Success(payload)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                aiDjUiState = AiDjUiState.Error(e.localizedMessage ?: "Could not reach AI DJ right now.")
            }
        }
    }

    // Runtime permissions (Notifications Android 13+ & Mic) prompted cleanly on login
    var askedNotificationPermission by rememberSaveable { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Playback continues either way; notification appears automatically when permitted.
    }

    val startupPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val micGranted = results[Manifest.permission.RECORD_AUDIO]
            ?: (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
        hasMicPermission = micGranted
    }

    val ensureNotificationPermissionRequested: () -> Unit = {
        if (!askedNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            askedNotificationPermission = true
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Real Media3 MediaController connected to foreground MusicPlaybackService
    var mediaController by remember { mutableStateOf<MediaController?>(null) }
    var activePlayerTrack by remember { mutableStateOf<MusicTrack?>(null) }
    var isAudioPlaying by remember { mutableStateOf(false) }
    var isAudioBuffering by remember { mutableStateOf(false) }
    var playerStatusNote by remember { mutableStateOf<String?>(null) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var totalDurationMs by remember { mutableLongStateOf(0L) }
    var pendingPlayAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val toggleOfflineDownload: (MusicTrack) -> Unit = { track ->
        if (track.isLiveRadio) {
            playerStatusNote = "Live radio cannot be saved offline"
        } else if (OfflineMusicManager.isDownloaded(track.id)) {
            val removed = OfflineMusicManager.removeDownloadedTrack(context, track.id)
            if (removed) {
                playerStatusNote = "Removed \"${track.title}\" from Offline Vault"
            }
        } else if (OfflineMusicManager.isDownloading(track.id)) {
            playerStatusNote = "Download already in progress..."
        } else {
            playerStatusNote = "Downloading \"${track.title}\"..."
            scope.launch {
                val result = OfflineMusicManager.downloadTrack(context, track) { status ->
                    playerStatusNote = status
                }
                result.onSuccess {
                    playerStatusNote = "Saved \"${track.title}\" to Offline Vault!"
                }.onFailure { err ->
                    playerStatusNote = "Download failed: ${err.message ?: "Network error"}"
                }
            }
        }
    }

    var toastMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(playerStatusNote) {
        val msg = playerStatusNote
        if (!msg.isNullOrBlank()) {
            toastMessage = msg
            delay(2_800L)
            if (toastMessage == msg) {
                toastMessage = null
            }
        }
    }

    val loadLyricsForTrack: (MusicTrack) -> Unit = { target ->
        showLyricsSheet = true
        lyricsLookupState = LyricsLookupState.Loading(target.title)
        scope.launch {
            val res = MusicLyricsService.fetchLyrics(target)
            if (activePlayerTrack?.id == target.id || showLyricsSheet) {
                lyricsLookupState = res
            }
        }
    }

    val shareTrackExternally: (MusicTrack) -> Unit = { track ->
        val shareText = "Listening to \"${track.title}\" by ${track.artist} on Naxora Music!"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, track.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Share Song"))
        }.onFailure {
            playerStatusNote = "Unable to open share menu"
        }
    }

    val syncFromController: (MediaController) -> Unit = { controller ->
        isShuffleEnabled = controller.shuffleModeEnabled
        repeatMode = controller.repeatMode
        playbackSpeed = controller.playbackParameters.speed
        val mapped = MusicMediaMapper.fromMediaItem(controller.currentMediaItem)
        if (mapped != null) {
            activePlayerTrack = mapped
            if (mapped.mood != MusicMood.ALL) {
                activeGroupMood = mapped.mood
            }
            isAudioPlaying = controller.isPlaying
            isAudioBuffering = controller.playbackState == Player.STATE_BUFFERING
            val dur = controller.duration.takeIf { it > 0L }
                ?: mapped.durationMillis.takeIf { it > 0L }
                ?: 0L
            totalDurationMs = if (mapped.isLiveRadio) 0L else dur
            val pos = controller.currentPosition.coerceAtLeast(0L)
            currentPositionMs = if (mapped.isLiveRadio || dur <= 0L) 0L else pos.coerceAtMost(dur)
            playbackProgress = when {
                mapped.isLiveRadio -> 1f
                dur > 0L -> (currentPositionMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                else -> 0f
            }
            playerStatusNote = when {
                mapped.isLiveRadio -> "Live Radio"
                mapped.previewAudioUrl?.startsWith("content://") == true -> "Offline Audio"
                else -> null
            }
        } else if (controller.mediaItemCount == 0) {
            isAudioPlaying = false
            isAudioBuffering = false
        }
    }

    DisposableEffect(context) {
        val sessionToken = SessionToken(
            context,
            ComponentName(context, MusicPlaybackService::class.java)
        )
        val controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        var attachedListener: Player.Listener? = null

        controllerFuture.addListener(
            {
                try {
                    val controller = controllerFuture.get()
                    val listener = object : Player.Listener {
                        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                            val mapped = MusicMediaMapper.fromMediaItem(mediaItem)
                            if (mapped != null) {
                                activePlayerTrack = mapped
                                recordRecentTrack(mapped)
                                cloudVm?.syncHostPlayback(mapped, controller.isPlaying, 0L)
                                if (mapped.mood != MusicMood.ALL) {
                                    activeGroupMood = mapped.mood
                                }
                                currentPositionMs = 0L
                                playbackProgress = if (mapped.isLiveRadio) 1f else 0f
                                totalDurationMs = if (mapped.isLiveRadio) 0L else mapped.durationMillis
                                playerStatusNote = when {
                                    mapped.isLiveRadio -> "Live Radio"
                                    mapped.previewAudioUrl?.startsWith("content://") == true -> "Offline Audio"
                                    else -> null
                                }
                                if (showLyricsSheet) {
                                    loadLyricsForTrack(mapped)
                                }
                            }
                        }

                        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                            isShuffleEnabled = shuffleModeEnabled
                        }

                        override fun onRepeatModeChanged(newRepeatMode: Int) {
                            repeatMode = newRepeatMode
                        }

                        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
                            playbackSpeed = playbackParameters.speed
                        }

                        override fun onIsPlayingChanged(isPlaying: Boolean) {
                            isAudioPlaying = isPlaying
                            if (isPlaying && playerStatusNote?.let {
                                    it.contains("busy", ignoreCase = true) ||
                                        it.contains("Switching", ignoreCase = true) ||
                                        it.contains("unavailable", ignoreCase = true)
                                } == true
                            ) {
                                playerStatusNote = null
                            }
                            activePlayerTrack?.let { cur ->
                                cloudVm?.syncHostPlayback(cur, isPlaying, controller.currentPosition)
                            }
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            isAudioBuffering = playbackState == Player.STATE_BUFFERING
                            if (playbackState == Player.STATE_READY) {
                                val dur = controller.duration.takeIf { it > 0L }
                                if (dur != null && activePlayerTrack?.isLiveRadio != true) {
                                    totalDurationMs = dur
                                }
                                if (playerStatusNote?.let {
                                        it.contains("busy", ignoreCase = true) ||
                                            it.contains("Switching", ignoreCase = true)
                                    } == true
                                ) {
                                    playerStatusNote = null
                                }
                            } else if (playbackState == Player.STATE_IDLE && controller.mediaItemCount == 0) {
                                isAudioPlaying = false
                                isAudioBuffering = false
                            }
                        }

                        override fun onPlayerError(error: PlaybackException) {
                            isAudioBuffering = false
                            isAudioPlaying = false
                            val isLocal = activePlayerTrack?.previewAudioUrl?.startsWith("content://") == true
                            playerStatusNote = if (isLocal) {
                                "File unavailable. Re-add from Local MP3."
                            } else {
                                "Stream busy. Tap Next song."
                            }
                        }
                    }
                    attachedListener = listener
                    controller.addListener(listener)
                    mediaController = controller
                    syncFromController(controller)
                    pendingPlayAction?.invoke()
                    pendingPlayAction = null
                } catch (_: Exception) {
                }
            },
            ContextCompat.getMainExecutor(context)
        )

        onDispose {
            attachedListener?.let { listener ->
                mediaController?.removeListener(listener)
            }
            mediaController = null
            MediaController.releaseFuture(controllerFuture)
        }
    }

    LaunchedEffect(isAudioPlaying, activePlayerTrack?.id, mediaController) {
        var tickCounter = 0
        while (isAudioPlaying) {
            val track = activePlayerTrack
            val controller = mediaController
            if (track?.isLiveRadio == true) {
                totalDurationMs = 0L
                currentPositionMs = 0L
                playbackProgress = 1f
            } else if (controller != null) {
                try {
                    val dur = controller.duration.takeIf { it > 0L }
                        ?: track?.durationMillis?.takeIf { it > 0L }
                        ?: 30_000L
                    val pos = controller.currentPosition.coerceAtLeast(0L)
                    totalDurationMs = dur
                    currentPositionMs = pos.coerceAtMost(dur)
                    playbackProgress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                    tickCounter++
                    if (track != null && tickCounter % 8 == 0 && (track.id.startsWith("ep_") || track.sourceBadge.contains("Podcast", ignoreCase = true))) {
                        podcastProgressMap[track.id] = currentPositionMs
                        prefs.edit().putString("podcast_progress_json", serializePodcastProgress(podcastProgressMap)).apply()
                    }
                } catch (_: Exception) {
                }
            }
            delay(if (showLyricsSheet) 80L else 300L)
        }
    }

    // Buffering watchdog: if an online track stays stuck spinning > 10s, recover automatically via another mirror
    LaunchedEffect(activePlayerTrack?.id, isAudioBuffering, isAudioPlaying) {
        val stuckTrack = activePlayerTrack ?: return@LaunchedEffect
        val rawUrl = stuckTrack.previewAudioUrl.orEmpty()
        val isLocal = rawUrl.startsWith("content://") || rawUrl.startsWith("file://")
        if (isAudioBuffering && !isAudioPlaying && !isLocal && !stuckTrack.isLiveRadio) {
            delay(10_000L)
            if (activePlayerTrack?.id == stuckTrack.id && isAudioBuffering && !isAudioPlaying) {
                playerStatusNote = "Switching to a faster mirror…"
                MusicOnlineSearchService.invalidateCachedStream(rawUrl)
                val backupUrl = withTimeoutOrNull(5_000L) {
                    MusicOnlineSearchService.findFirstPlayableFullStream(
                        title = stuckTrack.title,
                        artist = stuckTrack.artist,
                        excludeUrl = rawUrl
                    )
                }
                if (activePlayerTrack?.id != stuckTrack.id) return@LaunchedEffect
                val controller = mediaController
                if (!backupUrl.isNullOrBlank() && controller != null) {
                    val idx = controller.currentMediaItemIndex
                    val refreshed = MusicMediaMapper.toMediaItem(
                        stuckTrack.copy(previewAudioUrl = backupUrl, isFullStream = true),
                        backupUrl
                    )
                    if (refreshed != null && idx in 0 until controller.mediaItemCount) {
                        controller.replaceMediaItem(idx, refreshed)
                        controller.seekTo(idx, 0L)
                        controller.prepare()
                        controller.play()
                    }
                } else if (controller != null && controller.hasNextMediaItem()) {
                    playerStatusNote = "Mirror slow — playing next song"
                    controller.seekToNextMediaItem()
                    controller.prepare()
                    controller.play()
                } else {
                    isAudioBuffering = false
                    playerStatusNote = "Stream busy right now. Try Next or another song."
                }
            }
        }
    }

    val activePlaybackPool: () -> List<MusicTrack> = {
        val rawPool = when (activeTab) {
            SpotifyNavTab.SEARCH -> (onlineSearchState as? MusicOnlineSearchState.Results)?.tracks
                ?: visibleTrendingTracks
            SpotifyNavTab.STUDIO -> madeForYouMixes.firstOrNull()?.tracks.orEmpty().ifEmpty { visibleViralReelTracks }
            SpotifyNavTab.LIBRARY -> when (libraryFilter) {
                LibrarySectionFilter.PLAYLISTS -> visibleCustomPlaylists.firstOrNull()?.tracks.orEmpty()
                LibrarySectionFilter.LIKED -> visibleFavorites
                LibrarySectionFilter.PODCASTS -> podcastEpisodes
                LibrarySectionFilter.OFFLINE -> visiblePhoneTracks
                else -> (visibleFavorites + visibleCustomPlaylists.firstOrNull()?.tracks.orEmpty() + visiblePhoneTracks).distinctBy { it.id }
            }
            SpotifyNavTab.HOME -> when (homeFilter) {
                HomeFeedFilter.PODCASTS -> podcastEpisodes
                HomeFeedFilter.RADIO -> liveRadioStations
                else -> visibleDiscoverTracks.ifEmpty { visibleViralReelTracks }
            }
        }
        TrackFilterLogic.filterOutBlocked(rawPool, blockedIds, blockedKeys)
    }

    lateinit var playTrack: (MusicTrack) -> Unit
    val playNextTrack: () -> Unit = {
        activePlayerTrack?.let { current ->
            if (playbackProgress < 0.35f) {
                recordTasteSignal(current, TasteSignalType.SKIP, currentPositionMs)
            } else if (playbackProgress >= 0.7f) {
                recordTasteSignal(current, TasteSignalType.COMPLETE, currentPositionMs)
            }
        }
        val controller = mediaController
        if (controller != null && controller.mediaItemCount > 1) {
            controller.seekToNextMediaItem()
            controller.play()
        } else {
            val currentTitle = activePlayerTrack?.title.orEmpty()
            val rawPool = if (activeTab == SpotifyNavTab.SEARCH) {
                visibleTrendingTracks + visibleDiscoverTracks + visibleViralReelTracks
            } else {
                activePlaybackPool()
            }
            val pool = TrackFilterLogic.filterOutBlocked(rawPool, blockedIds, blockedKeys)
                .filter { cand ->
                    cand.id != activePlayerTrack?.id &&
                        (currentTitle.isBlank() || !TrackFilterLogic.titlesAreTooSimilar(currentTitle, cand.title))
                }
            if (pool.isNotEmpty()) {
                playTrack(pool.first())
            }
        }
    }

    val playPreviousTrack: () -> Unit = {
        val controller = mediaController
        if (controller != null && controller.mediaItemCount > 1) {
            controller.seekToPreviousMediaItem()
            controller.play()
        } else {
            val pool = activePlaybackPool()
            val currIdx = pool.indexOfFirst { it.id == activePlayerTrack?.id }
            if (pool.isNotEmpty()) {
                val prevIdx = if (currIdx <= 0) pool.lastIndex else currIdx - 1
                playTrack(pool[prevIdx])
            }
        }
    }

    // Continuous Spotify-style Smart Radio Auto-Play (never repeats identical song versions)
    LaunchedEffect(activePlayerTrack?.id, isAudioPlaying, autoGroupRadioEnabled, repeatMode) {
        val track = activePlayerTrack ?: return@LaunchedEffect
        val controller = mediaController ?: return@LaunchedEffect
        if (!autoGroupRadioEnabled || track.isLiveRadio || repeatMode == Player.REPEAT_MODE_ONE) return@LaunchedEffect
        if (track.previewAudioUrl?.startsWith("content://") == true) return@LaunchedEffect

        val groupMood = activeGroupMood ?: MusicCatalogRepository.detectGroupFromTrackOrQuery(
            trackTitle = track.title,
            trackArtist = track.artist,
            trackLanguage = track.language,
            trackMood = track.mood,
            queryHint = searchQuery
        )
        val remaining = (controller.mediaItemCount - 1) - controller.currentMediaItemIndex
        if (remaining <= 3 && !isAutoAppendingGroup) {
            isAutoAppendingGroup = true
            try {
                val nextPage = (groupAutoPageMap[groupMood] ?: moodPageCache[groupMood] ?: 0) + 1
                val existingIds = mutableSetOf<String>()
                val existingKeys = mutableSetOf<String>()
                val existingTitles = mutableSetOf<String>()
                existingTitles += track.title
                if (searchQuery.trim().length >= 3) existingTitles += searchQuery.trim()
                for (i in 0 until controller.mediaItemCount) {
                    val item = controller.getMediaItemAt(i)
                    existingIds += item.mediaId
                    MusicMediaMapper.fromMediaItem(item)?.let { mapped ->
                        existingKeys += TrackFilterLogic.canonicalTitleKey(mapped.title)
                        existingTitles += mapped.title
                    }
                }
                val fetched = MusicOnlineSearchService.fetchSmartUpNextTracks(
                    seedTrack = track,
                    detectedMood = groupMood,
                    excludeCanonicalKeys = existingKeys,
                    page = nextPage,
                    excludeTitleHints = existingTitles
                )
                if (fetched.isNotEmpty()) {
                    groupAutoPageMap[groupMood] = nextPage
                    val merged = (moodTracksCache[groupMood].orEmpty() + fetched).distinctBy { it.id }
                    moodTracksCache[groupMood] = merged
                    val freshTracks = TrackFilterLogic.deduplicateBySimilarTitle(
                        TrackFilterLogic.filterOutBlocked(
                            fetched.filter { cand ->
                                cand.id !in existingIds &&
                                    TrackFilterLogic.canonicalTitleKey(cand.title) !in existingKeys &&
                                    existingTitles.none { prev -> TrackFilterLogic.titlesAreTooSimilar(prev, cand.title) } &&
                                    !cand.previewAudioUrl.isNullOrBlank() &&
                                    !cand.isLiveRadio
                            },
                            blockedIds,
                            blockedKeys
                        )
                    )
                    val extras = freshTracks.mapNotNull { MusicMediaMapper.toMediaItem(it) }
                    if (extras.isNotEmpty()) {
                        controller.addMediaItems(extras)
                        scope.launch { MusicOnlineSearchService.prewarmTrackStreams(freshTracks) }
                    }
                }
            } catch (_: Exception) {
            } finally {
                isAutoAppendingGroup = false
            }
        }
    }

    val startStreamUrl: (MusicTrack, String, String?) -> Unit = { track, rawStreamUrl, note ->
        ensureNotificationPermissionRequested()
        AnalyticsTracker.logMusicPlay(context, track.title, track.isLiveRadio)
        val signalType = if (activePlayerTrack?.id == track.id) TasteSignalType.REPEAT else TasteSignalType.PLAY
        recordTasteSignal(track, signalType, track.durationMillis.coerceAtLeast(180_000L))
        activePlayerTrack = track
        recordRecentTrack(track)
        cloudVm?.syncHostPlayback(track, true, 0L)
        isAudioBuffering = true
        playerStatusNote = note
        playbackProgress = if (track.isLiveRadio) 1f else 0f
        currentPositionMs = 0L
        totalDurationMs = if (track.isLiveRadio) 0L else track.durationMillis
        val targetId = track.id
        val isLocalContent = rawStreamUrl.startsWith("content://") || rawStreamUrl.startsWith("file://")
        val startedFromSearch = activeTab == SpotifyNavTab.SEARCH
        val poolSnapshot = activePlaybackPool()
        val detectedGroup = if (!isLocalContent && !track.isLiveRadio) {
            MusicCatalogRepository.detectGroupFromTrackOrQuery(
                trackTitle = track.title,
                trackArtist = track.artist,
                trackLanguage = track.language,
                trackMood = track.mood,
                queryHint = if (startedFromSearch) searchQuery else null
            ).also { activeGroupMood = it }
        } else {
            null
        }

        val launchWithUrl: (String) -> Unit = { resolvedUrl ->
            if (activePlayerTrack?.id == targetId) {
                if (resolvedUrl.isBlank()) {
                    val fallbackTrack = (poolSnapshot + trendingAdFreeTracks + viralReelTracks).firstOrNull { cand ->
                        val u = cand.previewAudioUrl.orEmpty()
                        cand.id != targetId &&
                            !cand.isLiveRadio &&
                            u.startsWith("https://") &&
                            !TrackFilterLogic.isBlocked(cand, blockedIds, blockedKeys)
                    }
                    if (fallbackTrack != null && !fallbackTrack.previewAudioUrl.isNullOrBlank()) {
                        playerStatusNote = "Mirror busy — playing ${fallbackTrack.title}"
                        playTrack(fallbackTrack)
                    } else {
                        isAudioBuffering = false
                        isAudioPlaying = false
                        playerStatusNote = "Stream busy right now. Try Next or another song."
                    }
                } else {
                    val updatedTrack = track.copy(previewAudioUrl = resolvedUrl)
                    val cachedGroupPool = if (autoGroupRadioEnabled && detectedGroup != null) {
                        moodTracksCache[detectedGroup].orEmpty().filter { !it.isLiveRadio }
                    } else {
                        emptyList()
                    }
                    val relatedMoodPool = if (autoGroupRadioEnabled && detectedGroup != null) {
                        MusicCatalogRepository.relatedMoodsFor(detectedGroup)
                            .flatMap { m -> moodTracksCache[m].orEmpty() }
                            .filter { !it.isLiveRadio }
                    } else {
                        emptyList()
                    }

                    val titleHints = buildSet {
                        add(updatedTrack.title)
                        if (startedFromSearch && searchQuery.trim().length >= 3) {
                            add(searchQuery.trim())
                        }
                    }

                    val candidatePool = buildList {
                        if (autoGroupRadioEnabled && detectedGroup != null && !isLocalContent && !track.isLiveRadio) {
                            addAll(cachedGroupPool)
                            addAll(relatedMoodPool)
                            if (!startedFromSearch) {
                                addAll(poolSnapshot)
                            } else {
                                // Spotify-style: NEVER pull other matching-name songs from Search results!
                                addAll(trendingAdFreeTracks)
                                addAll(viralReelTracks)
                            }
                        } else if (!startedFromSearch) {
                            addAll(poolSnapshot)
                        }
                    }.filter { !it.previewAudioUrl.isNullOrBlank() }

                    val combinedQueue = if (!isLocalContent && !track.isLiveRadio) {
                        TrackFilterLogic.buildSameLanguageMoodQueue(
                            leadTrack = updatedTrack,
                            candidatePool = candidatePool,
                            blockedIds = blockedIds,
                            blockedKeys = blockedKeys,
                            extraBlockedTitleHints = titleHints
                        ).take(16)
                    } else {
                        listOf(updatedTrack) + TrackFilterLogic.filterOutBlocked(
                            poolSnapshot.filter { it.id != updatedTrack.id && !it.previewAudioUrl.isNullOrBlank() },
                            blockedIds,
                            blockedKeys
                        )
                    }
                    val seenKeys = combinedQueue
                        .map { TrackFilterLogic.canonicalTitleKey(it.title) }
                        .filter { it.isNotBlank() }
                        .toMutableSet()
                    val seenTitles = (combinedQueue.map { it.title } + titleHints).toMutableSet()

                    val mediaItems = combinedQueue.mapNotNull { item ->
                        MusicMediaMapper.toMediaItem(
                            track = item,
                            resolvedStreamUrl = if (item.id == updatedTrack.id) resolvedUrl else null
                        )
                    }
                    val startIndex = mediaItems.indexOfFirst { it.mediaId == updatedTrack.id }.coerceAtLeast(0)

                    val dispatchToController: (MediaController) -> Unit = { controller ->
                        if (mediaItems.isNotEmpty()) {
                            controller.shuffleModeEnabled = isShuffleEnabled
                            controller.repeatMode = repeatMode
                            val savedPodPos = if (updatedTrack.id.startsWith("ep_") || updatedTrack.sourceBadge.contains("Podcast", ignoreCase = true)) {
                                (podcastProgressMap[updatedTrack.id] ?: 0L).takeIf { it >= 5_000L } ?: 0L
                            } else {
                                0L
                            }
                            controller.setMediaItems(mediaItems, startIndex, savedPodPos)
                            controller.prepare()
                            controller.play()

                            val upcomingTracks = combinedQueue.drop(1)
                            if (upcomingTracks.isNotEmpty()) {
                                scope.launch {
                                    delay(4_500L)
                                    if (activePlayerTrack?.id == targetId) {
                                        MusicOnlineSearchService.prewarmTrackStreams(upcomingTracks)
                                    }
                                }
                            }

                            // Defer Smart Spotify Up-Next enrichment slightly so initial track buffers uncontested
                            if (autoGroupRadioEnabled && detectedGroup != null && !isLocalContent && !track.isLiveRadio && (startedFromSearch || mediaItems.size < 10)) {
                                scope.launch {
                                    delay(1_400L)
                                    if (activePlayerTrack?.id != targetId) return@launch
                                    val smartNext = MusicOnlineSearchService.fetchSmartUpNextTracks(
                                        seedTrack = updatedTrack,
                                        detectedMood = detectedGroup,
                                        excludeCanonicalKeys = seenKeys,
                                        page = 0,
                                        excludeTitleHints = seenTitles
                                    )
                                    if (activePlayerTrack?.id != targetId) return@launch
                                    if (smartNext.isNotEmpty()) {
                                        val existingMerged = (moodTracksCache[detectedGroup].orEmpty() + smartNext).distinctBy { it.id }
                                        moodTracksCache[detectedGroup] = existingMerged
                                        val queuedIds = mediaItems.map { it.mediaId }.toSet()
                                        val freshAdditions = TrackFilterLogic.buildSameLanguageMoodQueue(
                                            leadTrack = updatedTrack,
                                            candidatePool = smartNext.filter { cand ->
                                                cand.id !in queuedIds &&
                                                    !cand.previewAudioUrl.isNullOrBlank() &&
                                                    !cand.isLiveRadio &&
                                                    TrackFilterLogic.canonicalTitleKey(cand.title) !in seenKeys &&
                                                    seenTitles.none { prev -> TrackFilterLogic.titlesAreTooSimilar(prev, cand.title) }
                                            },
                                            blockedIds = blockedIds,
                                            blockedKeys = blockedKeys,
                                            extraBlockedTitleHints = seenTitles
                                        ).drop(1)
                                        freshAdditions.forEach {
                                            seenKeys.add(TrackFilterLogic.canonicalTitleKey(it.title))
                                            seenTitles.add(it.title)
                                        }
                                        val extraItems = freshAdditions.mapNotNull { MusicMediaMapper.toMediaItem(it) }
                                        if (extraItems.isNotEmpty()) {
                                            controller.addMediaItems(extraItems)
                                            delay(2_000L)
                                            if (activePlayerTrack?.id == targetId) {
                                                MusicOnlineSearchService.prewarmTrackStreams(freshAdditions)
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            isAudioBuffering = false
                            isAudioPlaying = false
                        }
                    }

                    val controller = mediaController
                    if (controller != null) {
                        dispatchToController(controller)
                    } else {
                        pendingPlayAction = {
                            mediaController?.let(dispatchToController)
                        }
                    }
                }
            }
        }

        // Fast-path: Direct HTTPS/content URLs start in 0ms without blocking network preflight!
        if (isLocalContent || track.isLiveRadio || !rawStreamUrl.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
            launchWithUrl(rawStreamUrl)
        } else {
            scope.launch {
                val primary = MusicOnlineSearchService.resolveFinalStreamUrl(rawStreamUrl, track.isLiveRadio)
                val finalUrl = if (primary.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                    MusicOnlineSearchService.findFirstPlayableFullStream(track.title, track.artist).orEmpty()
                } else {
                    primary
                }
                launchWithUrl(finalUrl)
            }
        }
    }

    playTrack = { track ->
        val controller = mediaController
        if (TrackFilterLogic.isBlocked(track, blockedIds, blockedKeys)) {
            playerStatusNote = "\"${track.title}\" is blocked. Unblock it in Profile → Blocked Songs."
        } else if (activePlayerTrack?.id == track.id && controller != null && controller.mediaItemCount > 0 && !isAudioBuffering) {
            if (controller.isPlaying) {
                controller.pause()
            } else {
                ensureNotificationPermissionRequested()
                if (controller.playbackState == Player.STATE_IDLE) {
                    controller.prepare()
                }
                controller.play()
            }
        } else {
            val directPreview = track.previewAudioUrl
            if (!directPreview.isNullOrBlank() && (track.isFullStream || track.isLiveRadio || directPreview.startsWith("content://") || directPreview.startsWith("file://"))) {
                val streamNote = when {
                    directPreview.startsWith("content://") || directPreview.startsWith("file://") -> "Offline • 320kbps"
                    track.isLiveRadio -> "Live Radio"
                    else -> null
                }
                startStreamUrl(track, directPreview, streamNote)
            } else {
                activePlayerTrack = track
                isAudioBuffering = true
                playerStatusNote = null
                val targetId = track.id
                scope.launch {
                    val foundUrl = withTimeoutOrNull(2500L) {
                        MusicOnlineSearchService.findFirstPlayableFullStream(track.title, track.artist)
                    }
                    if (activePlayerTrack?.id != targetId) return@launch
                    when {
                        !foundUrl.isNullOrBlank() -> {
                            startStreamUrl(
                                track.copy(previewAudioUrl = foundUrl, isFullStream = true),
                                foundUrl,
                                null
                            )
                        }
                        !directPreview.isNullOrBlank() -> {
                            startStreamUrl(track, directPreview, null)
                        }
                        else -> {
                            isAudioBuffering = false
                            isAudioPlaying = false
                            playerStatusNote = "Track unavailable right now. Try Next."
                        }
                    }
                }
            }
        }
    }

    val addToQueue: (MusicTrack) -> Unit = { track ->
        val controller = mediaController
        if (TrackFilterLogic.isBlocked(track, blockedIds, blockedKeys)) {
            playerStatusNote = "\"${track.title}\" is blocked."
        } else if (controller == null || controller.mediaItemCount == 0) {
            playTrack(track)
        } else {
            val rawUrl = track.previewAudioUrl
            if (!rawUrl.isNullOrBlank() && !rawUrl.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                MusicMediaMapper.toMediaItem(track)?.let { item ->
                    controller.addMediaItem(item)
                    playerStatusNote = "Added to queue: ${track.title}"
                }
            } else {
                scope.launch {
                    val resolved = withTimeoutOrNull(3000L) {
                        if (!rawUrl.isNullOrBlank()) {
                            MusicOnlineSearchService.resolveFinalStreamUrl(rawUrl, track.isLiveRadio)
                        } else {
                            MusicOnlineSearchService.findFirstPlayableFullStream(track.title, track.artist).orEmpty()
                        }
                    }.orEmpty()
                    if (resolved.isNotBlank() && !resolved.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                        MusicMediaMapper.toMediaItem(track, resolved)?.let { item ->
                            controller.addMediaItem(item)
                            playerStatusNote = "Added to queue: ${track.title}"
                        }
                    } else {
                        playerStatusNote = "Could not queue ${track.title}"
                    }
                }
            }
        }
    }

    val playNextInQueue: (MusicTrack) -> Unit = { track ->
        val controller = mediaController
        if (TrackFilterLogic.isBlocked(track, blockedIds, blockedKeys)) {
            playerStatusNote = "\"${track.title}\" is blocked."
        } else if (controller == null || controller.mediaItemCount == 0) {
            playTrack(track)
        } else {
            val insertIdx = (controller.currentMediaItemIndex + 1).coerceIn(0, controller.mediaItemCount)
            val rawUrl = track.previewAudioUrl
            if (!rawUrl.isNullOrBlank() && !rawUrl.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                MusicMediaMapper.toMediaItem(track)?.let { item ->
                    controller.addMediaItem(insertIdx, item)
                    playerStatusNote = "Playing next: ${track.title}"
                }
            } else {
                scope.launch {
                    val resolved = withTimeoutOrNull(3000L) {
                        if (!rawUrl.isNullOrBlank()) {
                            MusicOnlineSearchService.resolveFinalStreamUrl(rawUrl, track.isLiveRadio)
                        } else {
                            MusicOnlineSearchService.findFirstPlayableFullStream(track.title, track.artist).orEmpty()
                        }
                    }.orEmpty()
                    if (resolved.isNotBlank() && !resolved.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                        MusicMediaMapper.toMediaItem(track, resolved)?.let { item ->
                            val safeIdx = (controller.currentMediaItemIndex + 1).coerceIn(0, controller.mediaItemCount)
                            controller.addMediaItem(safeIdx, item)
                            playerStatusNote = "Playing next: ${track.title}"
                        }
                    } else {
                        playerStatusNote = "Could not queue next: ${track.title}"
                    }
                }
            }
        }
    }

    val pickPhoneAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val imported = LocalPhoneAudioHelper.importAudioUris(context, uris)
            if (imported.isNotEmpty()) {
                val existingIds = savedPhoneTracks.map { it.id }.toSet()
                val newOnes = imported.filter { it.id !in existingIds }
                if (newOnes.isNotEmpty()) {
                    savedPhoneTracks.addAll(0, newOnes)
                    LocalPhoneAudioHelper.savePhoneTracks(context, savedPhoneTracks.toList())
                }
                activeTab = SpotifyNavTab.LIBRARY
                libraryFilter = LibrarySectionFilter.OFFLINE
                playTrack(imported.first())
            }
        }
    }

    val playTracksQueue: (List<MusicTrack>, Boolean) -> Unit = { rawTracks, shuffle ->
        val allowed = TrackFilterLogic.filterOutBlocked(rawTracks, blockedIds, blockedKeys)
        val valid = TrackFilterLogic.deduplicateBySongTitle(
            allowed.filter { !it.previewAudioUrl.isNullOrBlank() || it.isFullStream }
        )
        if (valid.isNotEmpty()) {
            val ordered = if (shuffle) {
                valid.shuffled()
            } else {
                TrackFilterLogic.buildSameLanguageMoodQueue(
                    leadTrack = valid.first(),
                    candidatePool = valid.drop(1),
                    blockedIds = blockedIds,
                    blockedKeys = blockedKeys
                )
            }
            isShuffleEnabled = shuffle
            mediaController?.shuffleModeEnabled = shuffle
            scope.launch {
                val first = ordered.first()
                val firstUrl = withTimeoutOrNull(3500L) {
                    val direct = first.previewAudioUrl.orEmpty()
                    when {
                        direct.startsWith("content://") || direct.startsWith("file://") -> direct
                        direct.startsWith(MusicOnlineSearchService.WEBYT_SCHEME) -> {
                            val r = MusicOnlineSearchService.resolveFinalStreamUrl(direct, first.isLiveRadio)
                            if (r.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                                MusicOnlineSearchService.findFirstPlayableFullStream(first.title, first.artist).orEmpty()
                            } else r
                        }
                        direct.isNotBlank() -> direct
                        else -> MusicOnlineSearchService.findFirstPlayableFullStream(first.title, first.artist).orEmpty()
                    }
                }.orEmpty()

                if (firstUrl.isBlank()) {
                    playerStatusNote = "Unable to stream first track. Try again."
                    return@launch
                }

                val firstTrackResolved = first.copy(previewAudioUrl = firstUrl, isFullStream = true)
                val readyItems = ordered.mapNotNull { cand ->
                    when {
                        cand.id == first.id -> MusicMediaMapper.toMediaItem(firstTrackResolved, firstUrl)
                        !cand.previewAudioUrl.isNullOrBlank() && !cand.previewAudioUrl.startsWith(MusicOnlineSearchService.WEBYT_SCHEME) ->
                            MusicMediaMapper.toMediaItem(cand)
                        else -> null
                    }
                }
                val controller = mediaController
                if (controller != null && readyItems.isNotEmpty()) {
                    ensureNotificationPermissionRequested()
                    activePlayerTrack = firstTrackResolved
                    recordRecentTrack(firstTrackResolved)
                    recordTasteSignal(firstTrackResolved, TasteSignalType.PLAY, firstTrackResolved.durationMillis)
                    cloudVm?.syncHostPlayback(firstTrackResolved, true, 0L)
                    controller.shuffleModeEnabled = shuffle
                    controller.repeatMode = repeatMode
                    controller.setMediaItems(readyItems, 0, 0L)
                    controller.prepare()
                    controller.play()
                    playerStatusNote = if (shuffle) "Shuffling ${ordered.size} songs" else "Playing ${ordered.size} songs"
                } else {
                    playTrack(firstTrackResolved)
                }

                // Safely resolve and append any remaining non-direct tracks after controller initialized
                val deferredRest = ordered.drop(1).filter {
                    !TrackFilterLogic.isBlocked(it, blockedIds, blockedKeys) &&
                        (it.previewAudioUrl.isNullOrBlank() || it.previewAudioUrl.startsWith(MusicOnlineSearchService.WEBYT_SCHEME))
                }.take(10)
                deferredRest.forEach { pending ->
                    if (activePlayerTrack?.id != firstTrackResolved.id) return@forEach
                    if (TrackFilterLogic.isBlocked(pending, blockedIds, blockedKeys)) return@forEach
                    val resolved = withTimeoutOrNull(2500L) {
                        val raw = pending.previewAudioUrl.orEmpty()
                        if (raw.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                            MusicOnlineSearchService.resolveFinalStreamUrl(raw, pending.isLiveRadio)
                        } else {
                            MusicOnlineSearchService.findFirstPlayableFullStream(pending.title, pending.artist).orEmpty()
                        }
                    }.orEmpty()
                    if (resolved.isNotBlank() && !resolved.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                        MusicMediaMapper.toMediaItem(pending, resolved)?.let { item ->
                            if (activePlayerTrack?.id == firstTrackResolved.id) {
                                mediaController?.addMediaItem(item)
                            }
                        }
                    }
                }
            }
        }
    }

    val startSongRadio: (MusicTrack) -> Unit = { seed ->
        playerStatusNote = "Starting ${seed.title} Radio..."
        scope.launch {
            val detected = MusicCatalogRepository.detectGroupFromTrackOrQuery(
                trackTitle = seed.title,
                trackArtist = seed.artist,
                trackLanguage = seed.language,
                trackMood = seed.mood,
                queryHint = null
            )
            activeGroupMood = detected
            val seedKey = MusicOnlineSearchService.canonicalTrackKey(seed)
            val upNext = MusicOnlineSearchService.fetchSmartUpNextTracks(
                seedTrack = seed,
                detectedMood = detected,
                excludeCanonicalKeys = setOf(seedKey),
                page = 0,
                excludeTitleHints = setOf(seed.title)
            )
            val radioQueue = TrackFilterLogic.buildSameLanguageMoodQueue(
                leadTrack = seed,
                candidatePool = upNext,
                blockedIds = blockedIds,
                blockedKeys = blockedKeys,
                extraBlockedTitleHints = setOf(seed.title)
            )
            playTracksQueue(radioQueue, false)
        }
    }

    // Real-Time Guest Jam Sync: follow Host playback & room transitions automatically
    val activeJamRoomState = cloudVm?.activeJamRoom?.collectAsStateWithLifecycle()?.value
    var lastGuestJamTrackSig by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(
        activeJamRoomState?.roomCode,
        activeJamRoomState?.currentTrack?.get("trackId"),
        activeJamRoomState?.playingState,
        activeJamRoomState?.status
    ) {
        val room = activeJamRoomState ?: return@LaunchedEffect
        val myUid = currentFirebaseUser?.uid ?: return@LaunchedEffect
        if (room.hostId == myUid) return@LaunchedEffect
        if (room.status != "ACTIVE") {
            playerStatusNote = "Host ended the Live Jam room"
            return@LaunchedEffect
        }
        val remoteTrack = trackFromFirestoreMap(room.currentTrack) ?: return@LaunchedEffect
        val sig = "${room.roomCode}:${remoteTrack.id}"
        val controller = mediaController
        if (lastGuestJamTrackSig != sig || activePlayerTrack?.id != remoteTrack.id) {
            lastGuestJamTrackSig = sig
            playTrack(remoteTrack)
            delay(600L)
            if (room.positionMs > 3_000L && controller != null && activePlayerTrack?.id == remoteTrack.id) {
                runCatching { controller.seekTo(room.positionMs) }
            }
            if (!room.playingState) {
                controller?.pause()
            }
            playerStatusNote = "Synced with ${room.hostName}'s Jam"
        } else if (controller != null) {
            if (room.playingState && !controller.isPlaying) {
                controller.play()
            } else if (!room.playingState && controller.isPlaying) {
                controller.pause()
            }
        }
    }

    val toggleFavorite: (MusicTrack) -> Unit = { track ->
        val willLike = track.id !in favoriteIds
        val updated = if (!willLike) {
            favoriteIds - track.id
        } else {
            favoriteTracksMap[track.id] = track
            favoriteIds + track.id
        }
        favoriteIds = updated
        prefs.edit().putStringSet("favorite_track_ids", updated).apply()
        AnalyticsTracker.logFavoriteToggle(context, willLike)
        if (willLike) {
            recordTasteSignal(track, TasteSignalType.LIKE, 0L)
        }
    }

    val toggleBlockTrack: (MusicTrack) -> Unit = { track ->
        val currentlyBlocked = TrackFilterLogic.isBlocked(track, blockedIds, blockedKeys)
        if (currentlyBlocked) {
            val targetKey = TrackFilterLogic.canonicalTitleArtistKey(track.title, track.artist)
            val entryId = blockedTracks.firstOrNull { it.id == track.id || it.canonicalKey == targetKey }?.id ?: track.id
            blockedTracks = blockedTracksStore.unblock(entryId)
            playerStatusNote = "Unblocked \"${track.title}\""
        } else {
            val updated = blockedTracksStore.block(track)
            blockedTracks = updated
            val newIds = updated.map { it.id }.toSet()
            val newKeys = updated.map { it.canonicalKey }.filter { it.isNotBlank() }.toSet()
            val controller = mediaController
            if (controller != null) {
                // Remove blocked song from active queue right away
                for (i in controller.mediaItemCount - 1 downTo 0) {
                    val item = controller.getMediaItemAt(i)
                    val mapped = MusicMediaMapper.fromMediaItem(item)
                    if (item.mediaId == track.id || (mapped != null && TrackFilterLogic.isBlocked(mapped, newIds, newKeys))) {
                        if (i != controller.currentMediaItemIndex) {
                            runCatching { controller.removeMediaItem(i) }
                        }
                    }
                }
                val isCurrentBlocked = activePlayerTrack?.let {
                    it.id == track.id || TrackFilterLogic.isBlocked(it, newIds, newKeys)
                } == true
                if (isCurrentBlocked) {
                    val curIdx = controller.currentMediaItemIndex
                    if (controller.hasNextMediaItem()) {
                        runCatching {
                            controller.seekToNextMediaItem()
                            controller.removeMediaItem(curIdx)
                            controller.play()
                        }
                    } else {
                        runCatching {
                            controller.pause()
                            controller.clearMediaItems()
                        }
                        activePlayerTrack = null
                        isAudioPlaying = false
                        isAudioBuffering = false
                        showFullPlayerSheet = false
                    }
                }
            }
            playerStatusNote = "Blocked \"${track.title}\" — won't play until unblocked"
        }
    }

    val seekToFraction: (Float) -> Unit = { frac ->
        val controller = mediaController
        val dur = totalDurationMs
        if (controller != null && dur > 0L && !isAudioBuffering && activePlayerTrack?.isLiveRadio != true) {
            try {
                val targetMs = (frac.coerceIn(0f, 1f) * dur.toFloat()).toLong()
                controller.seekTo(targetMs)
                currentPositionMs = targetMs
                playbackProgress = frac.coerceIn(0f, 1f)
            } catch (_: Exception) {
            }
        }
    }

    val toggleShuffle: () -> Unit = {
        val next = !isShuffleEnabled
        isShuffleEnabled = next
        mediaController?.shuffleModeEnabled = next
        playerStatusNote = if (next) "Shuffle ON" else "Shuffle OFF"
    }

    val cycleRepeatMode: () -> Unit = {
        val nextMode = when (repeatMode) {
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_OFF
            else -> Player.REPEAT_MODE_ALL
        }
        repeatMode = nextMode
        mediaController?.repeatMode = nextMode
        playerStatusNote = when (nextMode) {
            Player.REPEAT_MODE_ONE -> "Repeat: 1 Song"
            Player.REPEAT_MODE_ALL -> "Repeat: Loop Queue"
            else -> "Repeat: Off"
        }
    }

    val cyclePlaybackSpeed: () -> Unit = {
        val speeds = listOf(1.0f, 1.2f, 1.5f, 0.85f)
        val currIdx = speeds.indexOfFirst { kotlin.math.abs(it - playbackSpeed) < 0.05f }
        val next = speeds[(currIdx + 1) % speeds.size]
        playbackSpeed = next
        mediaController?.setPlaybackSpeed(next)
        playerStatusNote = "Speed ${next}x"
    }

    val toggleAutoGroupRadio: () -> Unit = {
        val next = !autoGroupRadioEnabled
        autoGroupRadioEnabled = next
        prefs.edit().putBoolean("auto_group_radio_enabled", next).apply()
        playerStatusNote = if (next) {
            "Auto-Play: ${activeGroupMood?.label ?: "On"}"
        } else {
            "Auto-Play Off"
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        val action = pendingMicAction
        pendingMicAction = null
        if (granted) {
            when (action) {
                "TALK" -> {
                    hudManuallyDismissed = false
                    voiceManager.triggerPushToTalk()
                }
                "ENABLE_HELLO" -> {
                    prefs.edit().putBoolean("naxora_wake_handsfree_v2", true).apply()
                    ensureNotificationPermissionRequested()
                    if (!NaxoraVoiceService.start(context, gamingMode = false)) {
                        voiceManager.startWakeWordLoop(gamingMode = false)
                    }
                    playerStatusNote = "Ready! Say \"Hey Naxora\" anytime"
                }
                "WAKE" -> {
                    ensureNotificationPermissionRequested()
                    NaxoraVoiceService.start(context, gamingMode = false)
                }
                "GAMING_WAKE" -> {
                    ensureNotificationPermissionRequested()
                    NaxoraVoiceService.start(context, gamingMode = true)
                }
            }
        } else {
            playerStatusNote = "Mic permission needed for \"Hey Naxora\". You can still type commands!"
        }
    }

    LaunchedEffect(initialStartVoiceCommandNonce) {
        if (initialStartVoiceCommandNonce > 0) {
            showVoiceOverlay = false
            hudManuallyDismissed = false
            val currentlyGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            hasMicPermission = currentlyGranted
            if (currentlyGranted) {
                voiceManager.triggerPushToTalk()
            } else {
                pendingMicAction = "TALK"
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    LaunchedEffect(canPromptPermissions) {
        if (canPromptPermissions && !prefs.getBoolean("startup_perms_requested_v1", false)) {
            prefs.edit().putBoolean("startup_perms_requested_v1", true).apply()
            val toRequest = buildList {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    add(Manifest.permission.RECORD_AUDIO)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            askedNotificationPermission = true
            if (toRequest.isNotEmpty()) {
                startupPermissionsLauncher.launch(toRequest.toTypedArray())
            }
        }
    }

    val handleToggleWakeWord: (Boolean, Boolean) -> Unit = { enable, gaming ->
        if (!enable) {
            prefs.edit()
                .putBoolean("naxora_wake_handsfree_v2", false)
                .putBoolean("naxora_wake_handsfree_user_disabled", true)
                .apply()
            NaxoraVoiceService.stop(context)
            voiceManager.stopWakeWordLoop()
            if (!gaming) {
                voiceManager.setGamingModeActive(false)
            }
            playerStatusNote = "Hey Naxora hands-free off"
        } else {
            prefs.edit()
                .putBoolean("naxora_wake_handsfree_v2", true)
                .putBoolean("naxora_wake_handsfree_user_disabled", false)
                .apply()
            val currentlyGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            hasMicPermission = currentlyGranted
            if (currentlyGranted) {
                ensureNotificationPermissionRequested()
                NaxoraVoiceService.start(context, gamingMode = gaming)
                playerStatusNote = "Listening for \"Hey Naxora\""
            } else {
                pendingMicAction = if (gaming) "GAMING_WAKE" else "WAKE"
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val handleOrbTap: () -> Unit = {
        val currentlyGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        hasMicPermission = currentlyGranted
        if (!currentlyGranted) {
            pendingMicAction = "TALK"
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            val busy = voiceUiState.phase == AssistantPhase.LISTENING_COMMAND ||
                voiceUiState.phase == AssistantPhase.SPEAKING_RESPONSE ||
                voiceUiState.phase == AssistantPhase.GREETING_SPEAKING
            if (busy) {
                voiceManager.stopCurrentListeningOrSpeech()
            } else {
                hudManuallyDismissed = false
                voiceManager.triggerPushToTalk()
            }
        }
    }

    DisposableEffect(voiceManager) {
        val bridge = object : VoicePlaybackBridge {
            override fun getMediaController(): MediaController? = mediaController
            override fun getFavoriteIds(): Set<String> = favoriteIds
            override fun getFavoriteTracks(): List<MusicTrack> = visibleFavorites
            override fun getCustomPlaylists(): List<MusicPlaylist> = visibleCustomPlaylists
            override fun getCachedMoodTracks(): List<MusicTrack> =
                TrackFilterLogic.filterOutBlocked(moodTracksCache.values.flatten(), blockedIds, blockedKeys)
            override fun toggleFavorite(track: MusicTrack): Boolean {
                val willBeFav = track.id !in favoriteIds
                toggleFavorite(track)
                return willBeFav
            }
            override fun playNext(): Boolean {
                playNextTrack()
                return true
            }
            override fun playPrevious(): Boolean {
                playPreviousTrack()
                return true
            }
            override fun setShuffle(enabled: Boolean) {
                isShuffleEnabled = enabled
                mediaController?.shuffleModeEnabled = enabled
            }
            override fun setRepeatMode(mode: Int) {
                repeatMode = mode
                mediaController?.repeatMode = mode
            }
            override fun openGamingTab() {
                activeTab = SpotifyNavTab.HOME
                homeFilter = HomeFeedFilter.MUSIC
                selectedMood = MusicMood.WORKOUT_PHONK
                loadMoodFeed(MusicMood.WORKOUT_PHONK, false)
            }
        }
        voiceManager.attachPlaybackBridge(bridge)
        onDispose {
            voiceManager.detachPlaybackBridge(bridge)
        }
    }

    LaunchedEffect(activePlayerTrack?.id, isAudioPlaying, favoriteIds) {
        val snap = voiceManager.playbackController.getNowPlayingSnapshot()
        voiceManager.contextManager.updateNowPlaying(
            track = activePlayerTrack,
            isPlaying = isAudioPlaying,
            isFavorite = activePlayerTrack?.id in favoriteIds,
            volumePercent = snap.volumePercent
        )
    }

    val userInitial = remember(currentFirebaseUser?.displayName, currentFirebaseUser?.email, isGuestMode) {
        currentFirebaseUser?.displayName?.trim()?.firstOrNull()?.uppercase()
            ?: currentFirebaseUser?.email?.trim()?.firstOrNull()?.uppercase()
            ?: if (isGuestMode) "G" else "N"
    }

    val collageArtworks by remember(visibleRecentTracks, viralReelTracks, activeMoodTracks, trendingAdFreeTracks, visibleFavorites) {
        derivedStateOf {
            val topRecentArt = visibleRecentTracks.firstOrNull()?.artworkUrl?.trim()?.lowercase()
            val uniqueCatalogArts = TrackFilterLogic.deduplicateBySongTitle(
                viralReelTracks + trendingAdFreeTracks + activeMoodTracks + visibleFavorites + visibleRecentTracks
            ).mapNotNull { it.artworkUrl?.trim()?.takeIf(String::isNotEmpty) }
                .distinctBy { it.lowercase() }
            // Keep the hero "Jump back in" song's cover out of the top quick tiles when enough diverse artwork exists
            val withoutTopRecent = if (!topRecentArt.isNullOrEmpty() && uniqueCatalogArts.size >= 8) {
                uniqueCatalogArts.filterNot { it.lowercase() == topRecentArt }
            } else {
                uniqueCatalogArts
            }
            withoutTopRecent
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Box(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    SpotifyNavigationRail(
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it },
                        onOpenCreateMenu = { showCreateMenu = true }
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 860.dp)
                            .fillMaxSize()
                    ) {
                        if (showBackButton) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF282828))
                                        .testTag("music_premium_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }
                            }
                        }

                        if (activeJamRoomState != null && activeJamRoomState.status == "ACTIVE") {
                            Surface(
                                onClick = {
                                    socialJamInitialTab = 0
                                    showSocialJamSheet = true
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF1F2D24),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Radio, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(15.dp))
                                        Text(
                                            text = "LIVE JAM • ${activeJamRoomState.roomCode} (${activeJamRoomState.participantNames.size} listening)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = VerifiedGreen
                                        )
                                    }
                                    Text("Open", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = !toastMessage.isNullOrBlank(),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            toastMessage?.let { msg ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF282828),
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .fillMaxWidth()
                                ) {
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        val sortedPlaylists = remember(visibleCustomPlaylists, librarySortOrder) {
                            when (librarySortOrder) {
                                LibrarySortOrder.RECENTS -> visibleCustomPlaylists.sortedByDescending { it.updatedAtMs }
                                LibrarySortOrder.ALPHABETICAL -> visibleCustomPlaylists.sortedBy { it.name.lowercase() }
                                LibrarySortOrder.MOST_SONGS -> visibleCustomPlaylists.sortedByDescending { it.tracks.size }
                            }
                        }
                        val sortedFavorites = remember(visibleFavorites, librarySortOrder) {
                            when (librarySortOrder) {
                                LibrarySortOrder.RECENTS -> visibleFavorites
                                LibrarySortOrder.ALPHABETICAL -> visibleFavorites.sortedBy { it.title.lowercase() }
                                LibrarySortOrder.MOST_SONGS -> visibleFavorites.sortedBy { it.artist.lowercase() }
                            }
                        }
                        val sortedOfflineTracks = remember(visibleOfflineTracks, librarySortOrder) {
                            when (librarySortOrder) {
                                LibrarySortOrder.RECENTS -> visibleOfflineTracks
                                LibrarySortOrder.ALPHABETICAL -> visibleOfflineTracks.sortedBy { it.title.lowercase() }
                                LibrarySortOrder.MOST_SONGS -> visibleOfflineTracks.sortedBy { it.artist.lowercase() }
                            }
                        }
                        val sortedArtists = remember(followedArtists, librarySortOrder) {
                            if (librarySortOrder == LibrarySortOrder.ALPHABETICAL) {
                                followedArtists.toList().sorted()
                            } else {
                                followedArtists.toList().reversed()
                            }
                        }

                        // Main Scrollable Spotify Content Area
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            when (activeTab) {
                                SpotifyNavTab.HOME -> {
                                    // Spotify Home Top Row: [Blue Avatar] [All] [Music] [Podcasts] [Radio] [Rotating Naxora Orb]
                                    item {
                                        SpotifyHomeTopBarAndPills(
                                            userInitial = userInitial,
                                            selectedFilter = homeFilter,
                                            onOpenProfileTools = { showProfileToolsSheet = true },
                                            onSelectFilter = { filter -> homeFilter = filter },
                                            isVoiceWakeActive = voiceUiState.isWakeWordActive,
                                            voicePhase = voiceUiState.phase,
                                            voiceRmsLevel = voiceUiState.micRmsLevel,
                                            onOpenVoiceAssistant = {
                                                hudManuallyDismissed = false
                                                showVoiceOverlay = false
                                                handleOrbTap()
                                            }
                                        )
                                    }

                                    when (homeFilter) {
                                        HomeFeedFilter.PODCASTS -> {
                                            item {
                                                PodcastsHeaderAndShowsCard(
                                                    categories = podcastCategories,
                                                    selectedCategory = selectedPodcastCategory,
                                                    shows = podcastShows,
                                                    selectedShow = selectedPodcastShow,
                                                    episodes = podcastEpisodes,
                                                    episodeProgressMsMap = podcastProgressMap,
                                                    isLoadingShows = isLoadingPodcastShows,
                                                    isLoadingEpisodes = isLoadingPodcastEpisodes,
                                                    onSelectCategory = { cat ->
                                                        selectedPodcastCategory = cat
                                                        loadPodcastsForCategory(cat)
                                                    },
                                                    onSelectShow = { show ->
                                                        selectedPodcastShow = show
                                                        scope.launch {
                                                            isLoadingPodcastEpisodes = true
                                                            podcastEpisodes = MusicEcosystemService.fetchPodcastEpisodes(show)
                                                            isLoadingPodcastEpisodes = false
                                                        }
                                                    },
                                                    onPlayEpisode = { episode -> playTrack(episode) }
                                                )
                                            }
                                        }

                                        HomeFeedFilter.RADIO -> {
                                            item {
                                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    items(MusicCatalogRepository.radioPresets, key = { it.id }) { preset ->
                                                        SpotifyPillChip(
                                                            label = preset.label,
                                                            selected = selectedRadioPreset.id == preset.id,
                                                            onClick = { selectedRadioPreset = preset }
                                                        )
                                                    }
                                                }
                                            }
                                            if (isLoadingRadioStations && liveRadioStations.isEmpty()) {
                                                item {
                                                    Row(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        CircularProgressIndicator(color = VerifiedGreen, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                                        Text(
                                                            text = "Tuning ${selectedRadioPreset.label} 24/7 radio...",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextSecondary
                                                        )
                                                    }
                                                }
                                            } else if (liveRadioStations.isEmpty()) {
                                                item {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MidnightSurfaceElevated,
                                                        border = BorderStroke(1.dp, MidnightBorder),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(16.dp),
                                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            Text(
                                                                text = "Could not load ${selectedRadioPreset.label} stations.",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = TextSecondary
                                                            )
                                                            OutlinedButton(
                                                                onClick = { loadRadioStations(selectedRadioPreset) },
                                                                border = BorderStroke(1.dp, VerifiedGreen),
                                                                modifier = Modifier.minimumInteractiveComponentSize()
                                                            ) {
                                                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                Text("Retry Radio", color = VerifiedGreen)
                                                            }
                                                        }
                                                    }
                                                }
                                            } else {
                                                items(liveRadioStations, key = { "radio_${it.id}" }) { station ->
                                                    MusicTrackRowCard(
                                                        track = station,
                                                        isActiveTrack = activePlayerTrack?.id == station.id,
                                                        isPlayingNow = isAudioPlaying,
                                                        isBufferingThisTrack = activePlayerTrack?.id == station.id && isAudioBuffering,
                                                        isFavorite = station.id in favoriteIds,
                                                        onPlayClick = { playTrack(station) },
                                                        onToggleFavorite = { toggleFavorite(station) }
                                                    )
                                                }
                                            }
                                        }

                                        HomeFeedFilter.ALL, HomeFeedFilter.MUSIC -> {
                                            // Spotify 8-Tile (4x2) 56dp Shortcut Grid
                                            item {
                                                MusicHeroVinylBanner(
                                                    loadedLibraryCount = activeMoodTracks.size + viralReelTracks.size,
                                                    favoritesCount = favoriteIds.size,
                                                    phoneSongsCount = savedPhoneTracks.size,
                                                    offlineVaultCount = (downloadedTracks + savedPhoneTracks).distinctBy { it.id }.size,
                                                    previewArtworks = collageArtworks,
                                                    onJumpToOnlineSearch = {
                                                        activeTab = SpotifyNavTab.SEARCH
                                                        if (onlineSearchState is MusicOnlineSearchState.Idle && searchQuery.trim().length >= 2) {
                                                            triggerOnlineSearch(searchQuery)
                                                        }
                                                    },
                                                    onOpenOfflineVault = {
                                                        activeTab = SpotifyNavTab.LIBRARY
                                                        libraryFilter = LibrarySectionFilter.OFFLINE
                                                    },
                                                    onPickPhoneSongs = { pickPhoneAudioLauncher.launch(arrayOf("audio/*")) },
                                                    onSelectMoodGroup = { mood ->
                                                        selectedMood = mood
                                                    },
                                                    onOpenFavorites = {
                                                        activeTab = SpotifyNavTab.LIBRARY
                                                        libraryFilter = LibrarySectionFilter.LIKED
                                                    },
                                                    onOpenAiDj = {
                                                        showAiDjSheet = true
                                                        if (aiDjUiState is AiDjUiState.Idle) {
                                                            triggerAiDjGeneration(null)
                                                        }
                                                    }
                                                )
                                            }

                                            // Recommended Stations (152dp Borderless Square Mixes)
                                            item {
                                                MadeForYouSection(
                                                    summary = tasteProfileSummary,
                                                    mixes = madeForYouMixes,
                                                    reservedArtworks = buildSet {
                                                        visibleRecentTracks.take(2).mapNotNullTo(this) { it.artworkUrl }
                                                        collageArtworks.firstOrNull()?.let(::add)
                                                    },
                                                    fallbackArtworks = collageArtworks.drop(1) + collageArtworks,
                                                    onPlayMix = { mix ->
                                                        if (mix.tracks.isNotEmpty()) {
                                                            playTracksQueue(mix.tracks, false)
                                                        } else {
                                                            val firstQ = mix.queryTerms.firstOrNull() ?: mix.mood.label
                                                            playerStatusNote = "Loading ${mix.title}..."
                                                            scope.launch {
                                                                val res = MusicOnlineSearchService.searchOnlineSongs(firstQ)
                                                                val found = (res as? MusicOnlineSearchState.Results)?.tracks.orEmpty()
                                                                if (found.isNotEmpty()) {
                                                                    playTracksQueue(found.take(15), false)
                                                                } else {
                                                                    triggerOnlineSearch(firstQ)
                                                                }
                                                            }
                                                        }
                                                    },
                                                    onOpenAiDj = {
                                                        showAiDjSheet = true
                                                        if (aiDjUiState is AiDjUiState.Idle) {
                                                            triggerAiDjGeneration(null)
                                                        }
                                                    },
                                                    onOpenWrapped = { showWrappedSheet = true },
                                                    onOpenPlaylists = {
                                                        activeTab = SpotifyNavTab.LIBRARY
                                                        libraryFilter = LibrarySectionFilter.PLAYLISTS
                                                    },
                                                    onOpenSocialJam = {
                                                        socialJamInitialTab = 0
                                                        showSocialJamSheet = true
                                                    }
                                                )
                                            }

                                            // Jump Back In (146dp Recent Covers)
                                            if (visibleRecentTracks.isNotEmpty()) {
                                                item {
                                                    SpotifyRecentlyPlayedRow(
                                                        tracks = visibleRecentTracks,
                                                        activeTrackId = activePlayerTrack?.id,
                                                        onPlayTrack = playTrack
                                                    )
                                                }
                                            }

                                            // Trending Now Carousel
                                            if (homeFilter == HomeFeedFilter.ALL) {
                                                item {
                                                    TrendingReelsCarousel(
                                                        tracks = visibleViralReelTracks,
                                                        isLoading = isLoadingViralReels,
                                                        activeTrackId = activePlayerTrack?.id,
                                                        isPlayingNow = isAudioPlaying,
                                                        isBufferingTrackId = if (isAudioBuffering) activePlayerTrack?.id else null,
                                                        onPlayTrack = playTrack,
                                                        onRetryLoad = loadViralReels
                                                    )
                                                }
                                            }

                                            // Spotify Borderless Mood Filter Pills
                                            item {
                                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    items(MusicMood.entries) { mood ->
                                                        SpotifyPillChip(
                                                            label = mood.label,
                                                            selected = selectedMood == mood,
                                                            onClick = { selectedMood = mood }
                                                        )
                                                    }
                                                }
                                            }

                                            if (isLoadingMoodFeed && visibleDiscoverTracks.isEmpty()) {
                                                item {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MidnightSurfaceElevated,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(16.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                        ) {
                                                            CircularProgressIndicator(color = VerifiedGreen, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                                                            Text(
                                                                text = "Loading ${selectedMood.label}...",
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = TextPrimary
                                                            )
                                                        }
                                                    }
                                                }
                                            } else if (visibleDiscoverTracks.isEmpty()) {
                                                item {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MidnightSurfaceElevated,
                                                        border = BorderStroke(1.dp, MidnightBorder),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(16.dp),
                                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            Text(
                                                                text = "Could not load ${selectedMood.label}.",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = TextSecondary
                                                            )
                                                            OutlinedButton(
                                                                onClick = { loadMoodFeed(selectedMood, false) },
                                                                border = BorderStroke(1.dp, VerifiedGreen),
                                                                modifier = Modifier.minimumInteractiveComponentSize()
                                                            ) {
                                                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                Text("Retry", color = VerifiedGreen)
                                                            }
                                                        }
                                                    }
                                                }
                                            } else {
                                                items(visibleDiscoverTracks, key = { "disc_${it.id}" }) { track ->
                                                    MusicTrackRowCard(
                                                        track = track,
                                                        isActiveTrack = activePlayerTrack?.id == track.id,
                                                        isPlayingNow = isAudioPlaying,
                                                        isBufferingThisTrack = activePlayerTrack?.id == track.id && isAudioBuffering,
                                                        isFavorite = track.id in favoriteIds,
                                                        isDownloaded = isDownloaded(track.id),
                                                        isDownloading = isDownloading(track.id),
                                                        onPlayClick = { playTrack(track) },
                                                        onToggleFavorite = { toggleFavorite(track) },
                                                        onToggleOfflineDownload = { toggleOfflineDownload(track) },
                                                        onAddToQueue = { addToQueue(track) },
                                                        onAddToPlaylist = { trackForPlaylistPicker = track },
                                                        onMoreOptionsClick = { trackForOptionsMenu = track },
                                                        onArtistClick = openArtistSheet
                                                    )
                                                }

                                                item {
                                                    OutlinedButton(
                                                        onClick = { loadMoodFeed(selectedMood, true) },
                                                        enabled = !isLoadingMoodFeed,
                                                        border = BorderStroke(1.dp, MidnightBorder),
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("load_more_live_music_btn")
                                                    ) {
                                                        if (isLoadingMoodFeed) {
                                                            CircularProgressIndicator(color = VerifiedGreen, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text("Loading...", color = TextPrimary)
                                                        } else {
                                                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(18.dp))
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text(
                                                                text = "Load More",
                                                                color = TextPrimary,
                                                                style = MaterialTheme.typography.labelLarge
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                SpotifyNavTab.SEARCH -> {
                                    // Screenshot 3 Header + Iconic Solid White Spotify Search Bar
                                    item {
                                        SpotifySearchTopAndWhiteBar(
                                            userInitial = userInitial,
                                            query = searchQuery,
                                            onQueryChange = { next ->
                                                searchQuery = next
                                                if (next.trim().length < 2) {
                                                    onlineSearchState = MusicOnlineSearchState.Idle
                                                }
                                            },
                                            onSubmitSearch = {
                                                focusManager.clearFocus()
                                                if (searchQuery.trim().length >= 2) {
                                                    triggerOnlineSearch(searchQuery)
                                                }
                                            },
                                            onClearQuery = {
                                                searchQuery = ""
                                                onlineSearchState = MusicOnlineSearchState.Idle
                                            },
                                            onOpenVoiceSearch = {
                                                hudManuallyDismissed = false
                                                showVoiceOverlay = false
                                                handleOrbTap()
                                            },
                                            onOpenProfileTools = { showProfileToolsSheet = true }
                                        )
                                    }

                                    item {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(MusicCatalogRepository.trendingArtistPills) { artistQuery ->
                                                SpotifyPillChip(
                                                    label = artistQuery,
                                                    selected = searchQuery.equals(artistQuery, ignoreCase = true),
                                                    onClick = {
                                                        searchQuery = artistQuery
                                                        triggerOnlineSearch(artistQuery)
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    when (val st = onlineSearchState) {
                                        is MusicOnlineSearchState.Idle -> {
                                            if (recentSearchQueries.isNotEmpty() && searchQuery.isBlank()) {
                                                item {
                                                    RecentSearchesRow(
                                                        recentQueries = recentSearchQueries,
                                                        onSelectQuery = { q ->
                                                            searchQuery = q
                                                            triggerOnlineSearch(q)
                                                        },
                                                        onClearHistory = {
                                                            recentSearchQueries = emptyList()
                                                            prefs.edit().remove("recent_searches_csv").apply()
                                                        }
                                                    )
                                                }
                                            }
                                            item {
                                                BrowseGenresGrid(
                                                    onSelectGenreQuery = { q ->
                                                        searchQuery = q
                                                        triggerOnlineSearch(q)
                                                    },
                                                    previewArtworks = collageArtworks
                                                )
                                            }
                                            if (isLoadingTrending && visibleTrendingTracks.isEmpty()) {
                                                item {
                                                    Row(
                                                        modifier = Modifier.padding(8.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        CircularProgressIndicator(color = VerifiedGreen, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                                        Text("Loading Trending Songs...", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                                    }
                                                }
                                            } else if (visibleTrendingTracks.isNotEmpty()) {
                                                item {
                                                    Text(
                                                        text = "Trending Songs",
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = TextPrimary
                                                    )
                                                }
                                                items(visibleTrendingTracks, key = { "trend_${it.id}" }) { track ->
                                                    MusicTrackRowCard(
                                                        track = track,
                                                        isActiveTrack = activePlayerTrack?.id == track.id,
                                                        isPlayingNow = isAudioPlaying,
                                                        isBufferingThisTrack = activePlayerTrack?.id == track.id && isAudioBuffering,
                                                        isFavorite = track.id in favoriteIds,
                                                        isDownloaded = isDownloaded(track.id),
                                                        isDownloading = isDownloading(track.id),
                                                        onPlayClick = { playTrack(track) },
                                                        onToggleFavorite = { toggleFavorite(track) },
                                                        onToggleOfflineDownload = { toggleOfflineDownload(track) },
                                                        onAddToQueue = { addToQueue(track) },
                                                        onAddToPlaylist = { trackForPlaylistPicker = track },
                                                        onMoreOptionsClick = { trackForOptionsMenu = track },
                                                        onArtistClick = openArtistSheet
                                                    )
                                                }
                                            }
                                        }

                                        is MusicOnlineSearchState.Loading -> {
                                            item {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = MidnightSurfaceElevated,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(16.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                    ) {
                                                        CircularProgressIndicator(color = VerifiedGreen, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                                                        Text(
                                                            text = "Searching \"${st.query}\"...",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = TextPrimary
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        is MusicOnlineSearchState.Empty -> {
                                            item {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = MidnightSurfaceElevated,
                                                    border = BorderStroke(1.dp, MidnightBorder),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(16.dp),
                                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        Text(
                                                            text = st.message,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextSecondary
                                                        )
                                                        Button(
                                                            onClick = { activeTab = SpotifyNavTab.HOME },
                                                            colors = ButtonDefaults.buttonColors(
                                                                containerColor = VerifiedGreen,
                                                                contentColor = TextOnAccent
                                                            ),
                                                            shape = RoundedCornerShape(12.dp),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .minimumInteractiveComponentSize()
                                                                .testTag("music_empty_back_home_btn")
                                                        ) {
                                                            Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text("Browse Top Full Songs", fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        is MusicOnlineSearchState.Results -> {
                                            val displayTracks = TrackFilterLogic.deduplicateBySongTitle(
                                                TrackFilterLogic.filterOutBlocked(st.tracks, blockedIds, blockedKeys)
                                            )
                                            item {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    if (st.matchedByLyrics && !st.lyricMatchLabel.isNullOrBlank()) {
                                                        Surface(
                                                            shape = RoundedCornerShape(999.dp),
                                                            color = VerifiedGreen.copy(alpha = 0.14f),
                                                            border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.38f)),
                                                            modifier = Modifier.testTag("lyric_match_badge")
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.GraphicEq,
                                                                    contentDescription = null,
                                                                    tint = VerifiedGreen,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                                Text(
                                                                    text = "Found from lyrics • ${st.lyricMatchLabel}",
                                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                                    color = VerifiedGreen,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        text = "Results (${displayTracks.size})",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = VerifiedGreen
                                                    )
                                                }
                                            }
                                            items(displayTracks, key = { it.id }) { track ->
                                                MusicTrackRowCard(
                                                    track = track,
                                                    isActiveTrack = activePlayerTrack?.id == track.id,
                                                    isPlayingNow = isAudioPlaying,
                                                    isBufferingThisTrack = activePlayerTrack?.id == track.id && isAudioBuffering,
                                                    isFavorite = track.id in favoriteIds,
                                                    isDownloaded = isDownloaded(track.id),
                                                    isDownloading = isDownloading(track.id),
                                                    onPlayClick = { playTrack(track) },
                                                    onToggleFavorite = { toggleFavorite(track) },
                                                    onToggleOfflineDownload = { toggleOfflineDownload(track) },
                                                    onAddToQueue = { addToQueue(track) },
                                                    onAddToPlaylist = { trackForPlaylistPicker = track },
                                                    onMoreOptionsClick = { trackForOptionsMenu = track },
                                                    onArtistClick = openArtistSheet
                                                )
                                            }
                                        }
                                    }
                                }

                                SpotifyNavTab.LIBRARY -> {
                                    val allOfflineCount = (downloadedTracks + savedPhoneTracks).distinctBy { it.id }.size

                                    item {
                                        SpotifyLibraryHeaderAndPills(
                                            userInitial = userInitial,
                                            selectedFilter = libraryFilter,
                                            playlistsCount = visibleCustomPlaylists.size,
                                            likedCount = visibleFavorites.size,
                                            offlineCount = allOfflineCount,
                                            artistsCount = followedArtists.size,
                                            isGridView = isLibraryGridView,
                                            sortOrder = librarySortOrder,
                                            onOpenProfileTools = { showProfileToolsSheet = true },
                                            onJumpToSearch = { activeTab = SpotifyNavTab.SEARCH },
                                            onSelectFilter = { libraryFilter = it },
                                            onCreatePlaylist = { showCreatePlaylistDialog = true },
                                            onToggleGridView = { isLibraryGridView = !isLibraryGridView },
                                            onCycleSortOrder = { librarySortOrder = librarySortOrder.next() },
                                            onImportLocalMp3 = { pickPhoneAudioLauncher.launch(arrayOf("audio/*")) }
                                        )
                                    }

                                    when (libraryFilter) {
                                        LibrarySectionFilter.ALL -> {
                                            if (isLibraryGridView) {
                                                item {
                                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            SpotifyLibraryGridCard(
                                                                title = "Liked Songs",
                                                                subtitle = "Playlist • ${visibleFavorites.size} songs",
                                                                icon = Icons.Rounded.Favorite,
                                                                gradient = listOf(Color(0xFF450AF5), Color(0xFFC4EFD9)),
                                                                onClick = { libraryFilter = LibrarySectionFilter.LIKED },
                                                                modifier = Modifier.weight(1f).testTag("library_grid_liked")
                                                            )
                                                            SpotifyLibraryGridCard(
                                                                title = "Offline Vault",
                                                                subtitle = "Downloaded • $allOfflineCount songs",
                                                                icon = Icons.Rounded.DownloadDone,
                                                                gradient = listOf(Color(0xFF006450), Color(0xFF1ED760)),
                                                                onClick = { libraryFilter = LibrarySectionFilter.OFFLINE },
                                                                modifier = Modifier.weight(1f).testTag("library_grid_offline")
                                                            )
                                                        }
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            SpotifyLibraryGridCard(
                                                                title = "Podcasts & Shows",
                                                                subtitle = "Curated Indian podcasts",
                                                                icon = Icons.Rounded.Podcasts,
                                                                gradient = listOf(Color(0xFF1E3264), Color(0xFF8D67AB)),
                                                                onClick = { libraryFilter = LibrarySectionFilter.PODCASTS },
                                                                modifier = Modifier.weight(1f).testTag("library_grid_podcasts")
                                                            )
                                                            val firstArtist = sortedArtists.firstOrNull()
                                                            if (firstArtist != null) {
                                                                SpotifyLibraryGridCard(
                                                                    title = firstArtist,
                                                                    subtitle = "Followed Artist",
                                                                    icon = Icons.Rounded.GraphicEq,
                                                                    gradient = listOf(Color(0xFF282828), Color(0xFF1A3A2E)),
                                                                    isCircular = true,
                                                                    onClick = { openArtistSheet(firstArtist) },
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                            } else {
                                                                Spacer(modifier = Modifier.weight(1f))
                                                            }
                                                        }
                                                    }
                                                }
                                            } else {
                                                item {
                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        SpotifyLibraryPinnedTile(
                                                            title = "Liked Songs",
                                                            subtitle = "Playlist • ${visibleFavorites.size} songs",
                                                            icon = Icons.Rounded.Favorite,
                                                            gradient = listOf(Color(0xFF450AF5), Color(0xFFC4EFD9)),
                                                            pinned = true,
                                                            onClick = { libraryFilter = LibrarySectionFilter.LIKED },
                                                            modifier = Modifier.testTag("library_pinned_liked")
                                                        )
                                                        SpotifyLibraryPinnedTile(
                                                            title = "Offline Vault & Local MP3",
                                                            subtitle = "Downloaded • $allOfflineCount songs",
                                                            icon = Icons.Rounded.DownloadDone,
                                                            gradient = listOf(Color(0xFF006450), Color(0xFF1ED760)),
                                                            pinned = true,
                                                            onClick = { libraryFilter = LibrarySectionFilter.OFFLINE },
                                                            modifier = Modifier.testTag("library_pinned_offline")
                                                        )
                                                        SpotifyLibraryPinnedTile(
                                                            title = "Podcasts & Shows",
                                                            subtitle = "Curated Indian podcasts",
                                                            icon = Icons.Rounded.Podcasts,
                                                            gradient = listOf(Color(0xFF1E3264), Color(0xFF8D67AB)),
                                                            pinned = true,
                                                            onClick = { libraryFilter = LibrarySectionFilter.PODCASTS },
                                                            modifier = Modifier.testTag("library_pinned_podcasts")
                                                        )
                                                    }
                                                }

                                                if (followedArtists.isNotEmpty()) {
                                                    item {
                                                        FollowedArtistsRowCard(
                                                            followedArtists = followedArtists,
                                                            onOpenArtist = openArtistSheet
                                                        )
                                                    }
                                                }
                                            }

                                            if (sortedPlaylists.isEmpty()) {
                                                item {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MidnightSurfaceElevated,
                                                        border = BorderStroke(1.dp, MidnightBorder),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(
                                                            text = "Tap + above to create your first playlist or save any song to build your collection.",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextSecondary,
                                                            modifier = Modifier.padding(16.dp)
                                                        )
                                                    }
                                                }
                                            } else if (isLibraryGridView) {
                                                items(sortedPlaylists.chunked(2), key = { row -> "lib_all_grid_${row.first().id}" }) { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        pair.forEach { playlist ->
                                                            SpotifyLibraryGridCard(
                                                                title = playlist.name,
                                                                subtitle = "Playlist • ${playlist.tracks.size} songs",
                                                                artworkUrl = playlist.tracks.firstOrNull { !it.artworkUrl.isNullOrBlank() }?.artworkUrl,
                                                                gradient = listOf(Color(playlist.coverColorHex).copy(alpha = 0.7f), Color(0xFF282828)),
                                                                onClick = { activeDetailPlaylistId = playlist.id },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            } else {
                                                items(sortedPlaylists, key = { "lib_all_pl_${it.id}" }) { playlist ->
                                                    CustomPlaylistRowCard(
                                                        playlist = playlist,
                                                        onOpen = { activeDetailPlaylistId = playlist.id },
                                                        onPlayAll = { playTracksQueue(playlist.tracks, false) }
                                                    )
                                                }
                                            }
                                        }

                                        LibrarySectionFilter.PLAYLISTS -> {
                                            item {
                                                PlaylistsHubHeaderCard(
                                                    playlistsCount = sortedPlaylists.size,
                                                    historyCount = listeningHistory.size,
                                                    isCloudSignedIn = currentFirebaseUser != null,
                                                    onCreatePlaylist = { showCreatePlaylistDialog = true },
                                                    onOpenHistory = { showHistorySheet = true }
                                                )
                                            }
                                            if (sortedPlaylists.isEmpty()) {
                                                item {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MidnightSurfaceElevated,
                                                        border = BorderStroke(1.dp, MidnightBorder),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(
                                                            text = "No custom playlists yet. Tap 'New' above or '+' on any song to build your collection.",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextSecondary,
                                                            modifier = Modifier.padding(16.dp)
                                                        )
                                                    }
                                                }
                                            } else if (isLibraryGridView) {
                                                items(sortedPlaylists.chunked(2), key = { row -> "pl_grid_${row.first().id}" }) { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        pair.forEach { playlist ->
                                                            SpotifyLibraryGridCard(
                                                                title = playlist.name,
                                                                subtitle = "Playlist • ${playlist.tracks.size} songs",
                                                                artworkUrl = playlist.tracks.firstOrNull { !it.artworkUrl.isNullOrBlank() }?.artworkUrl,
                                                                gradient = listOf(Color(playlist.coverColorHex).copy(alpha = 0.7f), Color(0xFF282828)),
                                                                onClick = { activeDetailPlaylistId = playlist.id },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            } else {
                                                items(sortedPlaylists, key = { "pl_${it.id}" }) { playlist ->
                                                    CustomPlaylistRowCard(
                                                        playlist = playlist,
                                                        onOpen = { activeDetailPlaylistId = playlist.id },
                                                        onPlayAll = { playTracksQueue(playlist.tracks, false) }
                                                    )
                                                }
                                            }
                                        }

                                        LibrarySectionFilter.LIKED -> {
                                            if (sortedFavorites.isEmpty()) {
                                                item {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MidnightSurfaceElevated,
                                                        border = BorderStroke(1.dp, MidnightBorder),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(18.dp),
                                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Text(
                                                                text = "No Liked Songs Yet",
                                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                                color = TextPrimary
                                                            )
                                                            Text(
                                                                text = "Tap the heart icon on any song to save it here.",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = TextSecondary
                                                            )
                                                        }
                                                    }
                                                }
                                            } else {
                                                item {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Button(
                                                            onClick = { playTracksQueue(sortedFavorites, false) },
                                                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                                                            shape = RoundedCornerShape(999.dp),
                                                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                                        ) {
                                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text("Play Liked (${sortedFavorites.size})", fontWeight = FontWeight.Bold)
                                                        }
                                                        OutlinedButton(
                                                            onClick = { playTracksQueue(sortedFavorites, true) },
                                                            border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.65f)),
                                                            shape = RoundedCornerShape(999.dp),
                                                            modifier = Modifier.minimumInteractiveComponentSize()
                                                        ) {
                                                            Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle Liked", tint = VerifiedGreen, modifier = Modifier.size(18.dp))
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text("Shuffle", color = VerifiedGreen, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                                if (isLibraryGridView) {
                                                    items(sortedFavorites.chunked(2), key = { row -> "fav_grid_${row.first().id}" }) { pair ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            pair.forEach { track ->
                                                                SpotifyLibraryGridCard(
                                                                    title = track.title,
                                                                    subtitle = track.artist,
                                                                    artworkUrl = track.artworkUrl,
                                                                    gradient = listOf(Color(track.accentHex).copy(alpha = 0.55f), Color(0xFF282828)),
                                                                    onClick = { playTrack(track) },
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                            }
                                                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                        }
                                                    }
                                                } else {
                                                    items(sortedFavorites, key = { "fav_${it.id}" }) { track ->
                                                        MusicTrackRowCard(
                                                            track = track,
                                                            isActiveTrack = activePlayerTrack?.id == track.id,
                                                            isPlayingNow = isAudioPlaying,
                                                            isBufferingThisTrack = activePlayerTrack?.id == track.id && isAudioBuffering,
                                                            isFavorite = true,
                                                            isDownloaded = isDownloaded(track.id),
                                                            isDownloading = isDownloading(track.id),
                                                            onPlayClick = { playTrack(track) },
                                                            onToggleFavorite = { toggleFavorite(track) },
                                                            onToggleOfflineDownload = { toggleOfflineDownload(track) },
                                                            onAddToQueue = { addToQueue(track) },
                                                            onAddToPlaylist = { trackForPlaylistPicker = track },
                                                            onMoreOptionsClick = { trackForOptionsMenu = track },
                                                            onArtistClick = openArtistSheet
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        LibrarySectionFilter.PODCASTS -> {
                                            item {
                                                PodcastsHeaderAndShowsCard(
                                                    categories = podcastCategories,
                                                    selectedCategory = selectedPodcastCategory,
                                                    shows = podcastShows,
                                                    selectedShow = selectedPodcastShow,
                                                    episodes = podcastEpisodes,
                                                    episodeProgressMsMap = podcastProgressMap,
                                                    isLoadingShows = isLoadingPodcastShows,
                                                    isLoadingEpisodes = isLoadingPodcastEpisodes,
                                                    onSelectCategory = { cat ->
                                                        selectedPodcastCategory = cat
                                                        loadPodcastsForCategory(cat)
                                                    },
                                                    onSelectShow = { show ->
                                                        selectedPodcastShow = show
                                                        scope.launch {
                                                            isLoadingPodcastEpisodes = true
                                                            podcastEpisodes = MusicEcosystemService.fetchPodcastEpisodes(show)
                                                            isLoadingPodcastEpisodes = false
                                                        }
                                                    },
                                                    onPlayEpisode = { episode -> playTrack(episode) }
                                                )
                                            }
                                        }

                                        LibrarySectionFilter.OFFLINE -> {
                                            item {
                                                val totalBytes = remember(downloadedTracks.size) {
                                                    OfflineMusicManager.getOfflineTotalSizeBytes(context)
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = MidnightSurfaceElevated,
                                                    border = BorderStroke(1.dp, MidnightBorder),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(14.dp),
                                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Rounded.DownloadDone,
                                                                        contentDescription = null,
                                                                        tint = VerifiedGreen,
                                                                        modifier = Modifier.size(18.dp)
                                                                    )
                                                                    Text(
                                                                        text = "Offline Music Vault",
                                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                                        color = TextPrimary
                                                                    )
                                                                }
                                                                Text(
                                                                    text = "$allOfflineCount Songs • ${OfflineMusicManager.formatBytes(totalBytes)} • Offline Ready",
                                                                    style = MaterialTheme.typography.bodySmall,
                                                                    color = TextSecondary
                                                                )
                                                            }

                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Button(
                                                                    onClick = { pickPhoneAudioLauncher.launch(arrayOf("audio/*")) },
                                                                    colors = ButtonDefaults.buttonColors(
                                                                        containerColor = VerifiedGreen,
                                                                        contentColor = TextOnAccent
                                                                    ),
                                                                    shape = RoundedCornerShape(999.dp),
                                                                    modifier = Modifier
                                                                        .minimumInteractiveComponentSize()
                                                                        .testTag("music_add_phone_mp3_btn")
                                                                ) {
                                                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                                    Spacer(modifier = Modifier.width(4.dp))
                                                                    Text("Import MP3", fontWeight = FontWeight.Bold)
                                                                }

                                                                if (downloadedTracks.isNotEmpty() || savedPhoneTracks.isNotEmpty()) {
                                                                    IconButton(
                                                                        onClick = {
                                                                            savedPhoneTracks.clear()
                                                                            LocalPhoneAudioHelper.savePhoneTracks(context, emptyList())
                                                                            OfflineMusicManager.clearAllDownloads(context)
                                                                            playerStatusNote = "Cleared offline vault"
                                                                        },
                                                                        modifier = Modifier
                                                                            .minimumInteractiveComponentSize()
                                                                            .testTag("music_clear_phone_mp3_btn")
                                                                    ) {
                                                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear Vault", tint = TextSecondary)
                                                                    }
                                                                }
                                                            }
                                                        }

                                                        Row(
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            FilterChip(
                                                                selected = offlineFilterMode == "ALL",
                                                                onClick = { offlineFilterMode = "ALL" },
                                                                label = { Text("All ($allOfflineCount)") },
                                                                colors = FilterChipDefaults.filterChipColors(
                                                                    selectedContainerColor = VerifiedGreenBg,
                                                                    selectedLabelColor = VerifiedGreen
                                                                )
                                                            )
                                                            FilterChip(
                                                                selected = offlineFilterMode == "DOWNLOADED",
                                                                onClick = { offlineFilterMode = "DOWNLOADED" },
                                                                label = { Text("Downloaded (${downloadedTracks.size})") },
                                                                colors = FilterChipDefaults.filterChipColors(
                                                                    selectedContainerColor = VerifiedGreenBg,
                                                                    selectedLabelColor = VerifiedGreen
                                                                )
                                                            )
                                                            FilterChip(
                                                                selected = offlineFilterMode == "DEVICE",
                                                                onClick = { offlineFilterMode = "DEVICE" },
                                                                label = { Text("Phone MP3s (${savedPhoneTracks.size})") },
                                                                colors = FilterChipDefaults.filterChipColors(
                                                                    selectedContainerColor = VerifiedGreenBg,
                                                                    selectedLabelColor = VerifiedGreen
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            if (sortedOfflineTracks.isEmpty()) {
                                                item {
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MidnightSurfaceElevated,
                                                        border = BorderStroke(1.dp, MidnightBorder),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(16.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.DownloadDone,
                                                                contentDescription = null,
                                                                tint = VerifiedGreen,
                                                                modifier = Modifier.size(24.dp)
                                                            )
                                                            Text(
                                                                text = when (offlineFilterMode) {
                                                                    "DOWNLOADED" -> "No downloaded songs yet. Tap Download on any song to save it offline!"
                                                                    "DEVICE" -> "No device MP3s added yet. Tap 'Import MP3' to add phone audio."
                                                                    else -> "Offline Vault is empty. Download any song from Search or import your phone's MP3s to play offline!"
                                                                },
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = TextSecondary
                                                            )
                                                        }
                                                    }
                                                }
                                            } else if (isLibraryGridView) {
                                                items(sortedOfflineTracks.chunked(2), key = { row -> "offline_grid_${row.first().id}" }) { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        pair.forEach { track ->
                                                            SpotifyLibraryGridCard(
                                                                title = track.title,
                                                                subtitle = track.artist,
                                                                artworkUrl = track.artworkUrl,
                                                                icon = Icons.Rounded.DownloadDone,
                                                                gradient = listOf(Color(0xFF006450), Color(0xFF1ED760)),
                                                                onClick = { playTrack(track) },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            } else {
                                                items(sortedOfflineTracks, key = { "offline_${it.id}" }) { track ->
                                                    val trackIsDownloaded = isDownloaded(track.id)
                                                    val trackIsDownloading = isDownloading(track.id)
                                                    MusicTrackRowCard(
                                                        track = track,
                                                        isActiveTrack = activePlayerTrack?.id == track.id,
                                                        isPlayingNow = isAudioPlaying,
                                                        isBufferingThisTrack = activePlayerTrack?.id == track.id && isAudioBuffering,
                                                        isFavorite = track.id in favoriteIds,
                                                        isDownloaded = trackIsDownloaded,
                                                        isDownloading = trackIsDownloading,
                                                        onPlayClick = { playTrack(track) },
                                                        onToggleFavorite = { toggleFavorite(track) },
                                                        onToggleOfflineDownload = { toggleOfflineDownload(track) },
                                                        onAddToQueue = { addToQueue(track) },
                                                        onMoreOptionsClick = { trackForOptionsMenu = track },
                                                        onRemoveTrack = {
                                                            if (trackIsDownloaded) {
                                                                OfflineMusicManager.removeDownloadedTrack(context, track.id)
                                                            }
                                                            savedPhoneTracks.removeAll { it.id == track.id }
                                                            LocalPhoneAudioHelper.savePhoneTracks(context, savedPhoneTracks.toList())
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        LibrarySectionFilter.ARTISTS -> {
                                            if (sortedArtists.isNotEmpty()) {
                                                if (isLibraryGridView) {
                                                    items(sortedArtists.chunked(2), key = { row -> "artist_grid_${row.first()}" }) { pair ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            pair.forEach { artist ->
                                                                SpotifyLibraryGridCard(
                                                                    title = artist,
                                                                    subtitle = "Followed Artist",
                                                                    icon = Icons.Rounded.GraphicEq,
                                                                    gradient = listOf(Color(0xFF282828), Color(0xFF1A3A2E)),
                                                                    isCircular = true,
                                                                    onClick = { openArtistSheet(artist) },
                                                                    modifier = Modifier.weight(1f)
                                                                )
                                                            }
                                                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                        }
                                                    }
                                                } else {
                                                    item {
                                                        FollowedArtistsRowCard(
                                                            followedArtists = sortedArtists.toSet(),
                                                            onOpenArtist = openArtistSheet
                                                        )
                                                    }
                                                }
                                            } else {
                                                item {
                                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                        Text(
                                                            text = "Follow Artists You Love",
                                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                            color = TextPrimary
                                                        )
                                                        Text(
                                                            text = "Tap any artist below to browse albums & follow.",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextSecondary
                                                        )
                                                        MusicCatalogRepository.trendingArtistPills
                                                            .drop(2)
                                                            .take(6)
                                                            .chunked(2)
                                                            .forEach { pair ->
                                                                Row(
                                                                    modifier = Modifier.fillMaxWidth(),
                                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                                ) {
                                                                    pair.forEach { artistName ->
                                                                        SpotifyLibraryGridCard(
                                                                            title = artistName,
                                                                            subtitle = "Tap to explore",
                                                                            icon = Icons.Rounded.GraphicEq,
                                                                            gradient = listOf(Color(0xFF282828), Color(0xFF1E3264)),
                                                                            isCircular = true,
                                                                            onClick = { openArtistSheet(artistName) },
                                                                            modifier = Modifier.weight(1f)
                                                                        )
                                                                    }
                                                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                                                }
                                                            }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                SpotifyNavTab.STUDIO -> {
                                    item(key = "studio_collage_hero") {
                                        SpotifyStudioCollageHero(
                                            artworkUrls = collageArtworks,
                                            onLaunchAiDj = {
                                                showAiDjSheet = true
                                                if (aiDjUiState is AiDjUiState.Idle) {
                                                    triggerAiDjGeneration(null)
                                                }
                                            },
                                            onOpenEqualizer = { showEqualizerSheet = true },
                                            onOpenOfflineVault = {
                                                activeTab = SpotifyNavTab.LIBRARY
                                                libraryFilter = LibrarySectionFilter.OFFLINE
                                            },
                                            onOpenSocialJam = {
                                                socialJamInitialTab = 0
                                                showSocialJamSheet = true
                                            },
                                            onOpenWrapped = { showWrappedSheet = true },
                                            onOpenCarRgb = { MusicRgbStateHolder.setActive(true) },
                                            onOpenVoiceAssistant = {
                                                hudManuallyDismissed = false
                                                showVoiceOverlay = false
                                                handleOrbTap()
                                            }
                                        )
                                    }
                                    item {
                                        MadeForYouSection(
                                            summary = tasteProfileSummary,
                                            mixes = madeForYouMixes,
                                            onPlayMix = { mix ->
                                                if (mix.tracks.isNotEmpty()) {
                                                    playTracksQueue(mix.tracks, false)
                                                } else {
                                                    val firstQ = mix.queryTerms.firstOrNull() ?: mix.mood.label
                                                    playerStatusNote = "Loading ${mix.title}..."
                                                    scope.launch {
                                                        val res = MusicOnlineSearchService.searchOnlineSongs(firstQ)
                                                        val found = (res as? MusicOnlineSearchState.Results)?.tracks.orEmpty()
                                                        if (found.isNotEmpty()) {
                                                            playTracksQueue(found.take(15), false)
                                                        } else {
                                                            triggerOnlineSearch(firstQ)
                                                        }
                                                    }
                                                }
                                            },
                                            onOpenAiDj = {
                                                showAiDjSheet = true
                                                if (aiDjUiState is AiDjUiState.Idle) {
                                                    triggerAiDjGeneration(null)
                                                }
                                            },
                                            onOpenWrapped = { showWrappedSheet = true },
                                            onOpenPlaylists = {
                                                activeTab = SpotifyNavTab.LIBRARY
                                                libraryFilter = LibrarySectionFilter.PLAYLISTS
                                            },
                                            onOpenSocialJam = {
                                                socialJamInitialTab = 0
                                                showSocialJamSheet = true
                                            }
                                        )
                                    }
                                }
                            }

                            item { Spacer(modifier = Modifier.height(12.dp)) }
                        }

                        // Persistent Floating Spotify Mini Player Bar (54dp)
                        activePlayerTrack?.let { currentTrack ->
                            MusicMiniPlayerDock(
                                track = currentTrack,
                                isPlaying = isAudioPlaying,
                                isBuffering = isAudioBuffering,
                                statusNote = playerStatusNote,
                                progressFraction = playbackProgress,
                                currentPositionMs = currentPositionMs,
                                totalDurationMs = totalDurationMs,
                                onSeekToFraction = seekToFraction,
                                onTogglePlayPause = { playTrack(currentTrack) },
                                onNextTrack = playNextTrack,
                                onClosePlayer = {
                                    showFullPlayerSheet = false
                                    mediaController?.apply {
                                        stop()
                                        clearMediaItems()
                                    }
                                    isAudioPlaying = false
                                    isAudioBuffering = false
                                    playbackProgress = 0f
                                    currentPositionMs = 0L
                                    totalDurationMs = 0L
                                    activePlayerTrack = null
                                    activeGroupMood = null
                                    playerStatusNote = null
                                },
                                onExpandPlayer = { showFullPlayerSheet = true },
                                isFavorite = currentTrack.id in favoriteIds,
                                onToggleFavorite = { toggleFavorite(currentTrack) },
                                isShuffleEnabled = isShuffleEnabled,
                                repeatMode = repeatMode,
                                sleepTimerRemainingSec = sleepTimerRemainingSec,
                                stopAfterCurrentTrack = stopAfterCurrentTrack,
                                activeGroupLabel = if (autoGroupRadioEnabled) activeGroupMood?.label else null,
                                onToggleShuffle = toggleShuffle,
                                onCycleRepeatMode = cycleRepeatMode,
                                onOpenSleepTimer = { showSleepTimerDialog = true },
                                onOpenQueue = { showQueueSheet = true },
                                onOpenLyrics = { loadLyricsForTrack(currentTrack) },
                                onOpenEqualizer = { showEqualizerSheet = true }
                            )
                        }

                        if (!useNavigationRail) {
                            SpotifyBottomNavigationBar(
                                activeTab = activeTab,
                                onSelectTab = {
                                    showCreateMenu = false
                                    activeTab = it
                                },
                                onOpenCreateMenu = { showCreateMenu = true },
                                isCreateMenuOpen = showCreateMenu
                            )
                        }
                    }
                }
            }

            SpotifyCreateMenuOverlay(
                visible = showCreateMenu,
                onCreatePlaylist = { showCreatePlaylistDialog = true },
                onCreateCollaborative = {
                    socialJamInitialTab = 2
                    showSocialJamSheet = true
                },
                onOpenBlend = {
                    socialJamInitialTab = 1
                    showSocialJamSheet = true
                },
                onDismiss = { showCreateMenu = false },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (!useNavigationRail) 62.dp else 0.dp)
            )

            val showFloatingListeningOrb = !showVoiceOverlay &&
                !isRgbShowActive &&
                !hudManuallyDismissed &&
                (voiceUiState.phase == AssistantPhase.GREETING_SPEAKING ||
                    voiceUiState.phase == AssistantPhase.LISTENING_COMMAND ||
                    voiceUiState.phase == AssistantPhase.THINKING ||
                    voiceUiState.phase == AssistantPhase.EXECUTING_MUSIC ||
                    voiceUiState.phase == AssistantPhase.SPEAKING_RESPONSE ||
                    voiceUiState.phase == AssistantPhase.ERROR)

            NaxoraFloatingListeningOrbHud(
                visible = showFloatingListeningOrb,
                uiState = voiceUiState,
                onTapOrb = handleOrbTap,
                onOpenFullAssistant = {},
                onDismissHud = {
                    hudManuallyDismissed = true
                    voiceManager.stopCurrentListeningOrSpeech()
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        bottom = when {
                            !useNavigationRail && activePlayerTrack != null -> 124.dp
                            !useNavigationRail -> 68.dp
                            activePlayerTrack != null -> 68.dp
                            else -> 12.dp
                        }
                    )
            )
        }
    }

    if (showProfileToolsSheet) {
        val credentialManager = remember(context) { CredentialManager.create(context) }
        val effectiveGuest = isGuestMode || currentFirebaseUser == null
        SpotifyProfileToolsSheet(
            userDisplayName = if (effectiveGuest) {
                "Guest Listener"
            } else {
                currentFirebaseUser?.displayName?.takeIf { it.isNotBlank() } ?: "Naxora Listener"
            },
            userEmail = currentFirebaseUser?.email.orEmpty(),
            userInitial = userInitial,
            isGuestMode = effectiveGuest,
            isWakeWordActive = voiceUiState.isWakeWordActive,
            sleepTimerRemainingSec = sleepTimerRemainingSec,
            onOpenVoiceAssistant = {
                hudManuallyDismissed = false
                showVoiceOverlay = false
                handleOrbTap()
            },
            onOpenQueue = { showQueueSheet = true },
            onOpenEqualizer = { showEqualizerSheet = true },
            onOpenSleepTimer = { showSleepTimerDialog = true },
            onOpenAiDj = {
                showAiDjSheet = true
                if (aiDjUiState is AiDjUiState.Idle) {
                    triggerAiDjGeneration(null)
                }
            },
            onOpenWrapped = { showWrappedSheet = true },
            onOpenHistory = { showHistorySheet = true },
            onOpenCarRgb = { MusicRgbStateHolder.setActive(true) },
            blockedCount = blockedTracks.size,
            onOpenBlockedSongs = { showBlockedSongsSheet = true },
            currentVersionName = GitHubUpdateChecker.currentVersionName,
            availableUpdateVersion = availableGitHubUpdate?.let { GitHubUpdateLogic.formatDisplayVersion(it.tagName) },
            isCheckingUpdate = isCheckingUpdate,
            onCheckForUpdates = {
                val existing = availableGitHubUpdate
                if (existing != null) {
                    showUpdateDialog = true
                } else {
                    triggerManualUpdateCheck()
                }
            },
            onSignInWithGoogle = {
                NaxoraVoiceService.stop(context)
                voiceManager.stopWakeWordLoop()
                onExitGuestToSignIn()
            },
            onSignOut = {
                NaxoraVoiceService.stop(context)
                voiceManager.stopWakeWordLoop()
                if (effectiveGuest) {
                    onExitGuestToSignIn()
                } else {
                    AnalyticsTracker.onUserSignedOut(context)
                    signOutFromMusicCloud(
                        credentialManager = credentialManager,
                        scope = scope
                    )
                }
            },
            onDismiss = { showProfileToolsSheet = false }
        )
    }

    if (showUpdateDialog && availableGitHubUpdate != null) {
        val release = availableGitHubUpdate!!
        UpdateAvailableDialog(
            release = release,
            currentVersion = GitHubUpdateChecker.currentVersionName,
            onDownloadUpdate = {
                showUpdateDialog = false
                GitHubUpdateChecker.openReleaseUrl(
                    context = context,
                    preferredUrl = release.preferredOpenUrl,
                    fallbackUrl = release.htmlUrl
                )
            },
            onOpenReleasePage = {
                showUpdateDialog = false
                GitHubUpdateChecker.openReleaseUrl(
                    context = context,
                    preferredUrl = release.htmlUrl
                )
            },
            onDismissLater = {
                GitHubUpdateChecker.dismissTag(context, release.tagName)
                showUpdateDialog = false
            }
        )
    }

    if (showBlockedSongsSheet) {
        BlockedSongsSheet(
            blockedTracks = blockedTracks,
            onUnblockTrack = { id ->
                val title = blockedTracks.firstOrNull { it.id == id }?.title.orEmpty()
                blockedTracks = blockedTracksStore.unblock(id)
                playerStatusNote = if (title.isNotBlank()) "Unblocked \"$title\"" else "Song unblocked"
            },
            onUnblockAll = {
                blockedTracks = blockedTracksStore.unblockAll()
                playerStatusNote = "All blocked songs restored"
            },
            onDismiss = { showBlockedSongsSheet = false }
        )
    }

    if (showFullPlayerSheet && activePlayerTrack != null) {
        val current = activePlayerTrack!!
        MusicFullPlayerSheet(
            track = current,
            isPlaying = isAudioPlaying,
            isBuffering = isAudioBuffering,
            isFavorite = current.id in favoriteIds,
            isDownloaded = isDownloaded(current.id),
            isDownloading = isDownloading(current.id),
            statusNote = playerStatusNote,
            progressFraction = playbackProgress,
            currentPositionMs = currentPositionMs,
            totalDurationMs = totalDurationMs,
            onDismiss = { showFullPlayerSheet = false },
            onSeekToFraction = seekToFraction,
            onTogglePlayPause = { playTrack(current) },
            onPreviousTrack = playPreviousTrack,
            onNextTrack = playNextTrack,
            onToggleFavorite = { toggleFavorite(current) },
            onToggleOfflineDownload = { toggleOfflineDownload(current) },
            isShuffleEnabled = isShuffleEnabled,
            repeatMode = repeatMode,
            sleepTimerRemainingSec = sleepTimerRemainingSec,
            stopAfterCurrentTrack = stopAfterCurrentTrack,
            autoGroupRadioEnabled = autoGroupRadioEnabled,
            activeGroupMood = activeGroupMood,
            playbackSpeed = playbackSpeed,
            crossfadeSeconds = audioFxState.crossfadeSeconds,
            onToggleShuffle = toggleShuffle,
            onCycleRepeatMode = cycleRepeatMode,
            onOpenSleepTimer = { showSleepTimerDialog = true },
            onToggleAutoGroupRadio = toggleAutoGroupRadio,
            onCyclePlaybackSpeed = cyclePlaybackSpeed,
            onOpenQueue = {
                showFullPlayerSheet = false
                showQueueSheet = true
            },
            onOpenLyrics = {
                showFullPlayerSheet = false
                loadLyricsForTrack(current)
            },
            onOpenEqualizer = {
                showFullPlayerSheet = false
                showEqualizerSheet = true
            },
            onShareTrack = { shareTrackExternally(current) },
            onOpenTrackOptions = { trackForOptionsMenu = current },
            onAddToPlaylist = { trackForPlaylistPicker = current },
            onOpenArtist = { artist ->
                showFullPlayerSheet = false
                openArtistSheet(artist)
            },
            onOpenAlbum = { albumTitle, artistName ->
                showFullPlayerSheet = false
                openAlbumSheetFromTrack(albumTitle, artistName)
            }
        )
    }

    if (showQueueSheet) {
        val controller = mediaController
        val queueTracks = if (controller != null && controller.mediaItemCount > 0) {
            (0 until controller.mediaItemCount).mapNotNull { idx ->
                MusicMediaMapper.fromMediaItem(controller.getMediaItemAt(idx))
            }
        } else {
            activePlayerTrack?.let(::listOf).orEmpty()
        }
        val currentIdx = controller?.currentMediaItemIndex?.coerceAtLeast(0) ?: 0
        SpotifyQueueBottomSheet(
            queueTracks = queueTracks,
            currentIndex = currentIdx,
            onJumpToIndex = { idx ->
                if (controller != null && idx in 0 until controller.mediaItemCount) {
                    controller.seekToDefaultPosition(idx)
                    controller.play()
                }
                showQueueSheet = false
            },
            onMoveUpIndex = { idx ->
                if (controller != null && idx > 0 && idx < controller.mediaItemCount) {
                    controller.moveMediaItem(idx, idx - 1)
                }
            },
            onRemoveIndex = { idx ->
                if (controller != null && idx in 0 until controller.mediaItemCount && idx != currentIdx) {
                    controller.removeMediaItem(idx)
                    playerStatusNote = "Removed track from queue"
                }
            },
            onClearUpcoming = {
                if (controller != null && controller.mediaItemCount > 1) {
                    for (i in controller.mediaItemCount - 1 downTo 0) {
                        if (i != controller.currentMediaItemIndex) {
                            controller.removeMediaItem(i)
                        }
                    }
                    playerStatusNote = "Cleared upcoming queue"
                }
            },
            onSaveQueueAsPlaylist = {
                if (queueTracks.isNotEmpty()) {
                    val created = localPlaylistStore.createPlaylist(
                        name = "Queue Mix (${queueTracks.first().title.take(18)})",
                        description = "Saved from Playing Queue (${queueTracks.size} songs)"
                    )
                    var latest: MusicPlaylist? = created
                    queueTracks.forEach { t ->
                        latest = localPlaylistStore.addTrack(created.id, t)
                    }
                    customPlaylists = localPlaylistStore.loadAll()
                    latest?.let { cloudVm?.syncLocalPlaylistToCloud(it) }
                    playerStatusNote = "Saved queue as playlist!"
                    showQueueSheet = false
                }
            },
            onDismiss = { showQueueSheet = false }
        )
    }

    if (showSleepTimerDialog) {
        MusicSleepTimerDialog(
            remainingSeconds = sleepTimerRemainingSec,
            stopAfterCurrentTrack = stopAfterCurrentTrack,
            configuredMinutes = sleepTimerConfiguredMinutes,
            onSelectMinutes = { mins ->
                MusicSleepTimerManager.startMinutesTimer(mins)
                playerStatusNote = "Timer set: $mins min"
            },
            onSelectEndOfTrack = {
                MusicSleepTimerManager.enableStopAfterCurrentTrack()
                playerStatusNote = "Timer: End of song"
            },
            onCancelTimer = {
                MusicSleepTimerManager.cancelTimer()
                playerStatusNote = "Timer off"
            },
            onDismiss = { showSleepTimerDialog = false }
        )
    }

    if (showCreatePlaylistDialog) {
        CreateOrEditPlaylistDialog(
            onConfirm = { name, desc ->
                val created = localPlaylistStore.createPlaylist(name, desc)
                customPlaylists = localPlaylistStore.loadAll()
                cloudVm?.syncLocalPlaylistToCloud(created)
                AnalyticsTracker.logPlaylistCreated(context)
                showCreatePlaylistDialog = false
                activeDetailPlaylistId = created.id
            },
            onDismiss = { showCreatePlaylistDialog = false }
        )
    }

    val activeDetailPlaylist = visibleCustomPlaylists.firstOrNull { it.id == activeDetailPlaylistId }
    if (activeDetailPlaylist != null) {
        PlaylistDetailSheet(
            playlist = activeDetailPlaylist,
            onDismiss = { activeDetailPlaylistId = null },
            onPlayTrack = playTrack,
            onPlayAll = { playTracksQueue(activeDetailPlaylist.tracks, false) },
            onShuffleAll = { playTracksQueue(activeDetailPlaylist.tracks, true) },
            onMoveTrack = { fromIdx, toIdx ->
                val updated = localPlaylistStore.moveTrack(activeDetailPlaylist.id, fromIdx, toIdx)
                customPlaylists = localPlaylistStore.loadAll()
                if (updated != null) cloudVm?.syncLocalPlaylistToCloud(updated)
            },
            onRemoveTrack = { trackId ->
                val updated = localPlaylistStore.removeTrack(activeDetailPlaylist.id, trackId)
                customPlaylists = localPlaylistStore.loadAll()
                if (updated != null) cloudVm?.syncLocalPlaylistToCloud(updated)
            },
            onRenamePlaylist = { newName, newDesc ->
                val updated = localPlaylistStore.renamePlaylist(activeDetailPlaylist.id, newName, newDesc)
                customPlaylists = localPlaylistStore.loadAll()
                if (updated != null) cloudVm?.syncLocalPlaylistToCloud(updated)
            },
            onDeletePlaylist = {
                val id = activeDetailPlaylist.id
                customPlaylists = localPlaylistStore.deletePlaylist(id)
                cloudVm?.deleteCloudPlaylist(id)
                activeDetailPlaylistId = null
            }
        )
    }

    trackForPlaylistPicker?.let { pickedTrack ->
        AddToPlaylistPickerSheet(
            track = pickedTrack,
            playlists = customPlaylists,
            onSelectPlaylist = { pl ->
                val updated = localPlaylistStore.addTrack(pl.id, pickedTrack)
                customPlaylists = localPlaylistStore.loadAll()
                if (updated != null) cloudVm?.syncLocalPlaylistToCloud(updated)
                playerStatusNote = "Saved \"${pickedTrack.title}\" to ${pl.name}"
                trackForPlaylistPicker = null
            },
            onCreateNewWithTrack = { name, desc ->
                val created = localPlaylistStore.createPlaylist(name, desc, initialTrack = pickedTrack)
                customPlaylists = localPlaylistStore.loadAll()
                cloudVm?.syncLocalPlaylistToCloud(created)
                playerStatusNote = "Created \"${created.name}\" with ${pickedTrack.title}"
                trackForPlaylistPicker = null
            },
            onDismiss = { trackForPlaylistPicker = null }
        )
    }

    if (showHistorySheet) {
        ListeningHistorySheet(
            history = listeningHistory,
            onPlayTrack = { track ->
                showHistorySheet = false
                playTrack(track)
            },
            onDismiss = { showHistorySheet = false }
        )
    }

    if (showAiDjSheet) {
        AiDjAndWeeklySheet(
            state = aiDjUiState,
            autoSpeakIntro = autoSpeakDjIntro,
            onToggleAutoSpeak = { enabled ->
                autoSpeakDjIntro = enabled
                prefs.edit().putBoolean("ai_dj_auto_speak", enabled).apply()
                if (!enabled) djVoiceSpeaker.stop()
            },
            onGenerateShow = triggerAiDjGeneration,
            onPlayTrack = { track -> playTrack(track) },
            onPlayAllTracks = { tracks ->
                showAiDjSheet = false
                playTracksQueue(tracks, false)
            },
            onSpeakLine = { line -> djVoiceSpeaker.speak(line) },
            onDismiss = {
                djVoiceSpeaker.stop()
                showAiDjSheet = false
            }
        )
    }

    if (showWrappedSheet) {
        NaxoraWrappedSheet(
            summary = wrappedSummary,
            onPlayTrack = { track ->
                showWrappedSheet = false
                playTrack(track)
            },
            onOpenArtist = { artist ->
                showWrappedSheet = false
                openArtistSheet(artist)
            },
            onShareCard = {
                WrappedCardExporter.shareWrappedCard(context, wrappedSummary)
                    .onFailure { err ->
                        playerStatusNote = "Share failed: ${err.localizedMessage}"
                    }
            },
            onDismiss = { showWrappedSheet = false }
        )
    }

    if (showSocialJamSheet) {
        val seedTracks = (visibleFavorites + recentTracks + viralReelTracks).distinctBy { it.id }.take(12)
        SocialJamBlendSheet(
            currentUser = currentFirebaseUser,
            cloudVm = cloudVm,
            tasteSummary = tasteProfileSummary,
            seedTracks = seedTracks,
            activePlayerTrack = activePlayerTrack,
            initialTab = socialJamInitialTab,
            onPlayTrack = { track -> playTrack(track) },
            onPlayTracksQueue = { tracks ->
                showSocialJamSheet = false
                playTracksQueue(tracks, false)
            },
            onDismiss = { showSocialJamSheet = false }
        )
    }

    if (showLyricsSheet && activePlayerTrack != null) {
        val lyricsTrack = activePlayerTrack!!
        MusicLyricsSheet(
            track = lyricsTrack,
            lyricsState = lyricsLookupState,
            currentPositionMs = currentPositionMs,
            onSeekToMs = { targetMs ->
                mediaController?.seekTo(targetMs)
                currentPositionMs = targetMs
            },
            onRetry = { loadLyricsForTrack(lyricsTrack) },
            onDismiss = { showLyricsSheet = false }
        )
    }

    if (showEqualizerSheet) {
        MusicEqualizerSheet(
            fxState = audioFxState,
            onSetEqEnabled = { MusicAudioFxController.setEqEnabled(it) },
            onSetStudioMasterEnabled = { MusicAudioFxController.setStudioMasterEnabled(it) },
            onSelectPreset = { MusicAudioFxController.selectPreset(it) },
            onSetBandPermille = { idx, perm -> MusicAudioFxController.setBandPermille(idx, perm) },
            onSetBassBoost = { MusicAudioFxController.setBassBoost(it) },
            onSetCrossfadeSeconds = { MusicAudioFxController.setCrossfadeSeconds(it) },
            onReset = { MusicAudioFxController.resetToFlat() },
            onDismiss = { showEqualizerSheet = false }
        )
    }

    trackForOptionsMenu?.let { optionTrack ->
        TrackOptionsBottomSheet(
            track = optionTrack,
            isDownloaded = isDownloaded(optionTrack.id),
            onPlayNext = {
                trackForOptionsMenu = null
                playNextInQueue(optionTrack)
            },
            onAddToQueue = {
                trackForOptionsMenu = null
                addToQueue(optionTrack)
            },
            onStartSongRadio = {
                trackForOptionsMenu = null
                startSongRadio(optionTrack)
            },
            onAddToPlaylist = {
                trackForOptionsMenu = null
                trackForPlaylistPicker = optionTrack
            },
            onToggleOffline = if (optionTrack.isLiveRadio) null else {
                {
                    trackForOptionsMenu = null
                    toggleOfflineDownload(optionTrack)
                }
            },
            onOpenLyrics = {
                trackForOptionsMenu = null
                loadLyricsForTrack(optionTrack)
            },
            onGoToArtist = {
                trackForOptionsMenu = null
                openArtistSheet(optionTrack.artist)
            },
            onViewAlbum = if (optionTrack.album.isNotBlank()) {
                {
                    trackForOptionsMenu = null
                    openAlbumSheetFromTrack(optionTrack.album, optionTrack.artist)
                }
            } else null,
            onShareSong = {
                trackForOptionsMenu = null
                shareTrackExternally(optionTrack)
            },
            isBlocked = TrackFilterLogic.isBlocked(optionTrack, blockedIds, blockedKeys),
            onToggleBlock = {
                trackForOptionsMenu = null
                toggleBlockTrack(optionTrack)
            },
            onDismiss = { trackForOptionsMenu = null }
        )
    }

    activeArtistSheetName?.let { artistName ->
        ArtistProfileSheet(
            artistName = artistName,
            bundle = artistProfileBundle,
            isLoading = isLoadingArtist,
            isFollowing = followedArtists.any { it.equals(artistName, ignoreCase = true) },
            onToggleFollow = {
                followedArtists = tasteEngine.toggleFollowArtist(artistName)
            },
            onPlayTrack = { track -> playTrack(track) },
            onPlayAll = { tracks ->
                activeArtistSheetName = null
                playTracksQueue(tracks, false)
            },
            onOpenAlbum = { album -> activeAlbumDetail = album },
            onOpenRelatedArtist = { related -> openArtistSheet(related) },
            onDismiss = { activeArtistSheetName = null }
        )
    }

    activeAlbumDetail?.let { album ->
        AlbumDetailSheet(
            album = album,
            onPlayTrack = { track -> playTrack(track) },
            onPlayAll = { tracks ->
                activeAlbumDetail = null
                playTracksQueue(tracks, false)
            },
            onSaveAsPlaylist = { alb ->
                val created = localPlaylistStore.createPlaylist(
                    name = alb.title,
                    description = "Album by ${alb.artist} (${alb.year})"
                )
                var latest: MusicPlaylist? = created
                alb.tracks.forEach { t ->
                    latest = localPlaylistStore.addTrack(created.id, t)
                }
                customPlaylists = localPlaylistStore.loadAll()
                latest?.let { cloudVm?.syncLocalPlaylistToCloud(it) }
                playerStatusNote = "Saved album \"${alb.title}\" as playlist"
                activeAlbumDetail = null
            },
            onDismiss = { activeAlbumDetail = null }
        )
    }

    if (showVoiceOverlay) {
        VoiceAssistantOverlay(
            uiState = voiceUiState,
            hasMicPermission = hasMicPermission,
            onToggleWakeWord = { enable -> handleToggleWakeWord(enable, false) },
            onSelectLanguage = { lang -> voiceManager.setLanguage(lang) },
            onTapOrb = handleOrbTap,
            onSubmitText = { text -> voiceManager.submitTextUtterance(text) },
            onPlayAttachedTrack = { track -> playTrack(track) },
            onClearConversation = { voiceManager.clearConversation() },
            onDismiss = { showVoiceOverlay = false }
        )
    }
}

private fun serializePodcastProgress(map: Map<String, Long>): String {
    val obj = JSONObject()
    map.entries.take(40).forEach { (k, v) -> obj.put(k, v) }
    return obj.toString()
}

private fun deserializePodcastProgress(raw: String?): Map<String, Long> {
    if (raw.isNullOrBlank()) return emptyMap()
    return try {
        val obj = JSONObject(raw)
        val out = mutableMapOf<String, Long>()
        obj.keys().forEach { k ->
            val v = obj.optLong(k, 0L)
            if (v > 0L) out[k] = v
        }
        out
    } catch (_: Exception) {
        emptyMap()
    }
}

private fun serializeRecentTracks(tracks: List<MusicTrack>): String {
    val array = JSONArray()
    tracks.take(10).forEach { track ->
        array.put(
            JSONObject().apply {
                put("id", track.id)
                put("title", track.title)
                put("artist", track.artist)
                put("album", track.album)
                put("mood", track.mood.name)
                put("language", track.language)
                put("durationLabel", track.durationLabel)
                put("durationMillis", track.durationMillis)
                put("bpm", track.bpm)
                put("artworkUrl", track.artworkUrl ?: "")
                put("previewAudioUrl", track.previewAudioUrl ?: "")
                put("externalListenUrl", track.externalListenUrl)
                put("accentHex", track.accentHex)
                put("isOnlineLive", track.isOnlineLive)
                put("isFullStream", track.isFullStream)
                put("sourceBadge", track.sourceBadge)
                put("releaseYear", track.releaseYear)
                put("isLiveRadio", track.isLiveRadio)
            }
        )
    }
    return array.toString()
}

private fun deserializeRecentTracks(rawJson: String?): List<MusicTrack> {
    if (rawJson.isNullOrBlank()) return emptyList()
    return try {
        val array = JSONArray(rawJson)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val title = obj.optString("title")
                if (id.isBlank() || title.isBlank()) continue
                val moodName = obj.optString("mood")
                val mood = MusicMood.entries.firstOrNull { it.name == moodName } ?: MusicMood.ALL
                add(
                    MusicTrack(
                        id = id,
                        title = title,
                        artist = obj.optString("artist", "Artist"),
                        album = obj.optString("album", "Single"),
                        mood = mood,
                        language = obj.optString("language", "Music"),
                        durationLabel = obj.optString("durationLabel", "Full"),
                        durationMillis = obj.optLong("durationMillis", 0L),
                        bpm = obj.optInt("bpm", 100),
                        artworkUrl = obj.optString("artworkUrl").takeIf { it.isNotBlank() },
                        previewAudioUrl = obj.optString("previewAudioUrl").takeIf { it.isNotBlank() },
                        externalListenUrl = obj.optString("externalListenUrl"),
                        accentHex = obj.optLong("accentHex", 0xFF1DB954),
                        isOnlineLive = obj.optBoolean("isOnlineLive", true),
                        isFullStream = obj.optBoolean("isFullStream", true),
                        sourceBadge = obj.optString("sourceBadge", "Full"),
                        releaseYear = obj.optString("releaseYear", "2026"),
                        isLiveRadio = obj.optBoolean("isLiveRadio", false)
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

