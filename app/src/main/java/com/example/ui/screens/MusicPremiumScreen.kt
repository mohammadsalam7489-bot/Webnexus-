package com.example.ui.screens

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LocalPhoneAudioHelper
import com.example.data.local.MusicCatalogRepository
import com.example.data.local.OfflineMusicManager
import com.example.data.network.MusicOnlineSearchService
import com.example.data.network.MusicOnlineSearchState
import com.example.model.MusicMood
import com.example.analytics.AnalyticsTracker
import com.example.model.MusicTrack
import com.example.service.MusicMediaMapper
import com.example.service.MusicPlaybackService
import com.example.service.MusicRgbStateHolder
import com.example.service.MusicSleepTimerManager
import com.example.ui.components.BmwRgbAmbientOverlay
import com.example.ui.components.CarEdition
import com.example.ui.components.CarRgbCustomSheet
import com.example.ui.components.CarRgbPrefsStore
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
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
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

enum class MusicSubTab(val label: String) {
    DISCOVER("Home"),
    ONLINE_SEARCH("Search"),
    MY_PHONE_SONGS("Offline"),
    FAVORITES("Liked")
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun MusicPremiumScreen(
    initialOpenRgbShowNonce: Int = 0,
    showBackButton: Boolean = true,
    onOpenUrl: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRgbShowActive by MusicRgbStateHolder.isRgbShowActive.collectAsStateWithLifecycle()
    BackHandler(enabled = !isRgbShowActive, onBack = onBack)

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val prefs = remember(context) {
        context.getSharedPreferences("webnexus_music_prefs", Context.MODE_PRIVATE)
    }

    var activeTab by rememberSaveable { mutableStateOf(MusicSubTab.DISCOVER) }
    var selectedMood by rememberSaveable { mutableStateOf(MusicMood.ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showFullPlayerSheet by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showCarRgbCustomSheet by remember { mutableStateOf(false) }
    LaunchedEffect(isRgbShowActive) {
        if (isRgbShowActive) {
            showFullPlayerSheet = false
            showQueueSheet = false
            showSleepTimerDialog = false
            showCarRgbCustomSheet = false
        }
    }

    var bmwAutoAmbientEnabled by remember {
        mutableStateOf(prefs.getBoolean("bmw_auto_ambient_enabled", true))
    }
    var rgbCustomization by remember {
        mutableStateOf(CarRgbPrefsStore.load(context))
    }
    var bmwEdgeStyle by remember {
        mutableStateOf(rgbCustomization.edition)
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
        val updated = (listOf(track) + recentTracks.filterNot { it.id == track.id }).take(10)
        recentTracks = updated
        prefs.edit().putString("recent_tracks_json", serializeRecentTracks(updated)).apply()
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

    val triggerOnlineSearch: (String) -> Unit = { queryToRun ->
        val cleaned = queryToRun.trim()
        if (cleaned.length >= 2) {
            activeTab = MusicSubTab.ONLINE_SEARCH
            onlineSearchState = MusicOnlineSearchState.Loading(cleaned)
            scope.launch {
                val res = MusicOnlineSearchService.searchOnlineSongs(query = cleaned)
                if (res is MusicOnlineSearchState.Results) {
                    res.tracks.forEach { if (it.id in favoriteIds) favoriteTracksMap[it.id] = it }
                }
                onlineSearchState = res
            }
        }
    }

    // Instant Spotify-style debounced search while typing in Search tab
    LaunchedEffect(searchQuery, activeTab) {
        val cleaned = searchQuery.trim()
        if (activeTab == MusicSubTab.ONLINE_SEARCH && cleaned.length >= 3) {
            val currentLoadedQuery = when (val st = onlineSearchState) {
                is MusicOnlineSearchState.Results -> st.query
                is MusicOnlineSearchState.Loading -> st.query
                else -> null
            }
            if (!cleaned.equals(currentLoadedQuery, ignoreCase = true)) {
                delay(260L)
                triggerOnlineSearch(cleaned)
            }
        }
    }

    val activeMoodTracks = moodTracksCache[selectedMood].orEmpty()

    val visibleDiscoverTracks by remember(activeMoodTracks, searchQuery) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            if (q.isBlank()) {
                activeMoodTracks
            } else {
                activeMoodTracks.filter { t ->
                    t.title.lowercase().contains(q) ||
                        t.artist.lowercase().contains(q) ||
                        t.album.lowercase().contains(q)
                }
            }
        }
    }

    val visibleOfflineTracks by remember(searchQuery, savedPhoneTracks.size, downloadedTracks, offlineFilterMode) {
        derivedStateOf {
            val base = when (offlineFilterMode) {
                "DOWNLOADED" -> downloadedTracks
                "DEVICE" -> savedPhoneTracks.toList()
                else -> (downloadedTracks + savedPhoneTracks).distinctBy { it.id }
            }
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

    val visibleFavorites by remember(favoriteIds, activeMoodTracks, viralReelTracks, trendingAdFreeTracks, downloadedTracks) {
        derivedStateOf {
            val allKnown = (
                viralReelTracks +
                    activeMoodTracks +
                    trendingAdFreeTracks +
                    savedPhoneTracks +
                    downloadedTracks +
                    favoriteTracksMap.values
                ).associateBy { it.id }
            favoriteIds.mapNotNull { allKnown[it] }
        }
    }

    // Runtime POST_NOTIFICATIONS permission (Android 13+) for Spotify-style notification bar controls
    var askedNotificationPermission by rememberSaveable { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Playback continues either way; notification appears automatically when permitted.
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
            playerStatusNote = "Downloading \"${track.title}\" (320kbps)..."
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
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            isAudioBuffering = playbackState == Player.STATE_BUFFERING
                            if (playbackState == Player.STATE_READY) {
                                val dur = controller.duration.takeIf { it > 0L }
                                if (dur != null && activePlayerTrack?.isLiveRadio != true) {
                                    totalDurationMs = dur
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
                } catch (_: Exception) {
                }
            }
            delay(300L)
        }
    }

    val activePlaybackPool: () -> List<MusicTrack> = {
        when (activeTab) {
            MusicSubTab.ONLINE_SEARCH -> (onlineSearchState as? MusicOnlineSearchState.Results)?.tracks
                ?: trendingAdFreeTracks
            MusicSubTab.MY_PHONE_SONGS -> visiblePhoneTracks
            MusicSubTab.FAVORITES -> visibleFavorites
            MusicSubTab.DISCOVER -> visibleDiscoverTracks.ifEmpty { viralReelTracks }
        }
    }

    lateinit var playTrack: (MusicTrack) -> Unit
    val playNextTrack: () -> Unit = {
        val controller = mediaController
        if (controller != null && controller.mediaItemCount > 1) {
            controller.seekToNextMediaItem()
            controller.play()
        } else {
            val pool = activePlaybackPool()
            val currIdx = pool.indexOfFirst { it.id == activePlayerTrack?.id }
            if (pool.isNotEmpty()) {
                val next = pool[(currIdx + 1).coerceAtLeast(0) % pool.size]
                playTrack(next)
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
                for (i in 0 until controller.mediaItemCount) {
                    val item = controller.getMediaItemAt(i)
                    existingIds += item.mediaId
                    MusicMediaMapper.fromMediaItem(item)?.let { mapped ->
                        existingKeys += MusicOnlineSearchService.canonicalTrackKey(mapped)
                    }
                }
                val fetched = MusicOnlineSearchService.fetchSmartUpNextTracks(
                    seedTrack = track,
                    detectedMood = groupMood,
                    excludeCanonicalKeys = existingKeys,
                    page = nextPage
                )
                if (fetched.isNotEmpty()) {
                    groupAutoPageMap[groupMood] = nextPage
                    val merged = (moodTracksCache[groupMood].orEmpty() + fetched).distinctBy { it.id }
                    moodTracksCache[groupMood] = merged
                    val freshTracks = fetched.filter {
                        it.id !in existingIds &&
                            MusicOnlineSearchService.canonicalTrackKey(it) !in existingKeys &&
                            !it.previewAudioUrl.isNullOrBlank() &&
                            !it.isLiveRadio
                    }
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
        activePlayerTrack = track
        recordRecentTrack(track)
        isAudioBuffering = true
        playerStatusNote = note
        playbackProgress = if (track.isLiveRadio) 1f else 0f
        currentPositionMs = 0L
        totalDurationMs = if (track.isLiveRadio) 0L else track.durationMillis
        val targetId = track.id
        val isLocalContent = rawStreamUrl.startsWith("content://") || rawStreamUrl.startsWith("file://")
        val startedFromSearch = activeTab == MusicSubTab.ONLINE_SEARCH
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
                    isAudioBuffering = false
                    isAudioPlaying = false
                    playerStatusNote = "Stream busy right now. Try Next or another song."
                } else {
                    val updatedTrack = track.copy(previewAudioUrl = resolvedUrl)
                    val seedKey = MusicOnlineSearchService.canonicalTrackKey(updatedTrack)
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

                    val seenKeys = mutableSetOf(seedKey)
                    val combinedQueue = buildList {
                        add(updatedTrack)
                        if (autoGroupRadioEnabled && detectedGroup != null && !isLocalContent && !track.isLiveRadio) {
                            // 1) Mood-matched songs first (from mood cache, avoiding duplicate search hits of same song!)
                            val moodMatched = (cachedGroupPool + relatedMoodPool).filter { cand ->
                                val key = MusicOnlineSearchService.canonicalTrackKey(cand)
                                cand.id != updatedTrack.id &&
                                    !cand.previewAudioUrl.isNullOrBlank() &&
                                    !cand.isLiveRadio &&
                                    seenKeys.add(key)
                            }
                            addAll(moodMatched.take(10))

                            // 2) If NOT from search (e.g., Discover/Liked/Local), also include distinct songs from current list
                            if (!startedFromSearch) {
                                poolSnapshot.forEach { cand ->
                                    val key = MusicOnlineSearchService.canonicalTrackKey(cand)
                                    if (cand.id != updatedTrack.id &&
                                        !cand.previewAudioUrl.isNullOrBlank() &&
                                        !cand.isLiveRadio &&
                                        seenKeys.add(key)
                                    ) {
                                        add(cand)
                                    }
                                }
                            }
                        } else {
                            poolSnapshot.forEach { cand ->
                                val key = MusicOnlineSearchService.canonicalTrackKey(cand)
                                if (cand.id != updatedTrack.id && !cand.previewAudioUrl.isNullOrBlank() && seenKeys.add(key)) {
                                    add(cand)
                                }
                            }
                        }
                    }.distinctBy { it.id }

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
                            controller.setMediaItems(mediaItems, startIndex, 0L)
                            controller.prepare()
                            controller.play()

                            val upcomingTracks = combinedQueue.drop(1)
                            if (upcomingTracks.isNotEmpty()) {
                                scope.launch { MusicOnlineSearchService.prewarmTrackStreams(upcomingTracks) }
                            }

                            // Immediately enrich Smart Spotify Up-Next Radio when queue has < 10 fresh tracks
                            if (autoGroupRadioEnabled && detectedGroup != null && !isLocalContent && !track.isLiveRadio && mediaItems.size < 10) {
                                scope.launch {
                                    val smartNext = MusicOnlineSearchService.fetchSmartUpNextTracks(
                                        seedTrack = updatedTrack,
                                        detectedMood = detectedGroup,
                                        excludeCanonicalKeys = seenKeys,
                                        page = 0
                                    )
                                    if (activePlayerTrack?.id != targetId) return@launch
                                    if (smartNext.isNotEmpty()) {
                                        val existingMerged = (moodTracksCache[detectedGroup].orEmpty() + smartNext).distinctBy { it.id }
                                        moodTracksCache[detectedGroup] = existingMerged
                                        val queuedIds = mediaItems.map { it.mediaId }.toSet()
                                        val freshAdditions = smartNext.filter { cand ->
                                            cand.id !in queuedIds &&
                                                !cand.previewAudioUrl.isNullOrBlank() &&
                                                !cand.isLiveRadio &&
                                                seenKeys.add(MusicOnlineSearchService.canonicalTrackKey(cand))
                                        }
                                        val extraItems = freshAdditions.mapNotNull { MusicMediaMapper.toMediaItem(it) }
                                        if (extraItems.isNotEmpty()) {
                                            controller.addMediaItems(extraItems)
                                            MusicOnlineSearchService.prewarmTrackStreams(freshAdditions)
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
        if (activePlayerTrack?.id == track.id && controller != null && controller.mediaItemCount > 0 && !isAudioBuffering) {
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
        if (controller == null || controller.mediaItemCount == 0) {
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
                activeTab = MusicSubTab.MY_PHONE_SONGS
                playTrack(imported.first())
            }
        }
    }

    val toggleFavorite: (MusicTrack) -> Unit = { track ->
        val updated = if (track.id in favoriteIds) {
            favoriteIds - track.id
        } else {
            favoriteTracksMap[track.id] = track
            favoriteIds + track.id
        }
        favoriteIds = updated
        prefs.edit().putStringSet("favorite_track_ids", updated).apply()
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

    // Dynamic Studio Ambient Glow synced to currently playing song's vibe color
    val ambientGlowColor by animateColorAsState(
        targetValue = activePlayerTrack?.let { Color(it.accentHex) } ?: ElectricCyan,
        animationSpec = tween(700),
        label = "ambient_glow"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ambientGlowColor.copy(alpha = 0.16f),
                        Color.Transparent,
                        Color.Transparent
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize()
        ) {
            // Spotify Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MidnightSurfaceElevated)
                            .testTag("music_premium_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                }

                com.example.ui.components.LiveNaxoraLogo(
                    size = 34.dp,
                    cornerRadius = 10.dp,
                    primaryAccent = VerifiedGreen,
                    secondaryAccent = ElectricCyan,
                    contentDescription = "Naxora Song"
                )

                Text(
                    text = "Naxora Song",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    onClick = { showCarRgbCustomSheet = true },
                    shape = RoundedCornerShape(999.dp),
                    color = ElectricCyanContainer,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("music_header_rgb_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Car RGB Studio",
                            tint = ElectricCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "RGB",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = ElectricCyan
                        )
                    }
                }

                IconButton(
                    onClick = { showQueueSheet = true },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MidnightSurfaceElevated)
                        .testTag("music_header_queue_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Open Queue",
                        tint = TextPrimary
                    )
                }

                val headerTimerActive = sleepTimerRemainingSec != null || stopAfterCurrentTrack
                Surface(
                    onClick = { showSleepTimerDialog = true },
                    shape = RoundedCornerShape(999.dp),
                    color = if (headerTimerActive) SoftVioletContainer else MidnightSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (headerTimerActive) SoftViolet.copy(alpha = 0.7f) else MidnightBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("music_header_timer_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Sleep Timer",
                            tint = if (headerTimerActive) SoftViolet else VerifiedGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when {
                                sleepTimerRemainingSec != null ->
                                    MusicSleepTimerManager.formatCountdown(sleepTimerRemainingSec!!)
                                stopAfterCurrentTrack -> "End Song"
                                else -> "Timer"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (headerTimerActive) SoftViolet else TextPrimary
                        )
                    }
                }
            }

            // Main Scrollable Studio Content
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Spotify Search Bar
                item {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "What do you want to listen to?",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                    cursorBrush = SolidColor(VerifiedGreen),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = {
                                        focusManager.clearFocus()
                                        if (searchQuery.trim().length >= 2) {
                                            triggerOnlineSearch(searchQuery)
                                        }
                                    }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("music_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    if (searchQuery.trim().length >= 2) {
                                        triggerOnlineSearch(searchQuery)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VerifiedGreen,
                                    contentColor = TextOnAccent
                                ),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("music_online_go_btn")
                            ) {
                                Text("Search", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }

                // 2. Spotify Filter Tabs (Home, Search, Radio, Local MP3, Liked)
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MusicSubTab.entries) { tab ->
                            val selected = activeTab == tab
                            FilterChip(
                                selected = selected,
                                onClick = { activeTab = tab },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when (tab) {
                                            MusicSubTab.DISCOVER -> Icons.Rounded.Home
                                            MusicSubTab.ONLINE_SEARCH -> Icons.Rounded.Search
                                            MusicSubTab.MY_PHONE_SONGS -> Icons.Rounded.DownloadDone
                                            MusicSubTab.FAVORITES -> Icons.Rounded.Favorite
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    val countSuffix = when (tab) {
                                        MusicSubTab.FAVORITES -> if (favoriteIds.isNotEmpty()) " (${favoriteIds.size})" else ""
                                        MusicSubTab.MY_PHONE_SONGS -> {
                                            val total = (downloadedTracks + savedPhoneTracks).distinctBy { it.id }.size
                                            if (total > 0) " ($total)" else ""
                                        }
                                        else -> ""
                                    }
                                    Text("${tab.label}$countSuffix")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VerifiedGreenBg,
                                    selectedLabelColor = VerifiedGreen,
                                    selectedLeadingIconColor = VerifiedGreen,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MidnightBorder,
                                    selectedBorderColor = VerifiedGreen.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier.testTag("music_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                if (activeTab == MusicSubTab.DISCOVER) {
                    // 3. Spotify 2-Column Quick-Access Tiles
                    item {
                        MusicHeroVinylBanner(
                            loadedLibraryCount = activeMoodTracks.size + viralReelTracks.size,
                            favoritesCount = favoriteIds.size,
                            phoneSongsCount = savedPhoneTracks.size,
                            offlineVaultCount = (downloadedTracks + savedPhoneTracks).distinctBy { it.id }.size,
                            onJumpToOnlineSearch = {
                                activeTab = MusicSubTab.ONLINE_SEARCH
                                if (onlineSearchState is MusicOnlineSearchState.Idle && searchQuery.trim().length >= 2) {
                                    triggerOnlineSearch(searchQuery)
                                }
                            },
                            onOpenOfflineVault = { activeTab = MusicSubTab.MY_PHONE_SONGS },
                            onPickPhoneSongs = { pickPhoneAudioLauncher.launch(arrayOf("audio/*")) },
                            onSelectMoodGroup = { mood ->
                                selectedMood = mood
                                activeTab = MusicSubTab.DISCOVER
                            },
                            onOpenFavorites = { activeTab = MusicSubTab.FAVORITES }
                        )
                    }

                    // 4. Recently Played Carousel
                    if (recentTracks.isNotEmpty()) {
                        item {
                            SpotifyRecentlyPlayedRow(
                                tracks = recentTracks,
                                activeTrackId = activePlayerTrack?.id,
                                onPlayTrack = playTrack
                            )
                        }
                    }

                    // 5. Trending Now Carousel
                    item {
                        TrendingReelsCarousel(
                            tracks = viralReelTracks,
                            isLoading = isLoadingViralReels,
                            activeTrackId = activePlayerTrack?.id,
                            isPlayingNow = isAudioPlaying,
                            isBufferingTrackId = if (isAudioBuffering) activePlayerTrack?.id else null,
                            onPlayTrack = playTrack,
                            onRetryLoad = loadViralReels
                        )
                    }
                }

                // 5. Content Router
                when (activeTab) {
                    MusicSubTab.DISCOVER -> {
                        // Mood / Group Filter Chips (Spotify Green)
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(MusicMood.entries) { mood ->
                                    val isSel = selectedMood == mood
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { selectedMood = mood },
                                        label = { Text(mood.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = VerifiedGreenBg,
                                            selectedLabelColor = VerifiedGreen,
                                            containerColor = MidnightSurfaceElevated,
                                            labelColor = TextSecondary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSel,
                                            borderColor = MidnightBorder,
                                            selectedBorderColor = VerifiedGreen.copy(alpha = 0.6f)
                                        )
                                    )
                                }
                            }
                        }

                        if (searchQuery.trim().length >= 2) {
                            item {
                                OutlinedButton(
                                    onClick = {
                                        focusManager.clearFocus()
                                        triggerOnlineSearch(searchQuery)
                                    },
                                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.65f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Search \"${searchQuery.trim()}\" Online",
                                        color = VerifiedGreen,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }

                        if (isLoadingMoodFeed && visibleDiscoverTracks.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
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
                                    shape = RoundedCornerShape(14.dp),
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
                                    onAddToQueue = { addToQueue(track) }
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

                    MusicSubTab.ONLINE_SEARCH -> {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(MusicCatalogRepository.trendingArtistPills) { artistQuery ->
                                    val isSel = searchQuery.equals(artistQuery, ignoreCase = true)
                                    FilterChip(
                                        selected = isSel,
                                        onClick = {
                                            searchQuery = artistQuery
                                            triggerOnlineSearch(artistQuery)
                                        },
                                        label = { Text(artistQuery) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = VerifiedGreenBg,
                                            selectedLabelColor = VerifiedGreen,
                                            containerColor = MidnightSurfaceElevated,
                                            labelColor = TextPrimary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSel,
                                            borderColor = MidnightBorder,
                                            selectedBorderColor = VerifiedGreen.copy(alpha = 0.6f)
                                        )
                                    )
                                }
                            }
                        }

                        when (val st = onlineSearchState) {
                            is MusicOnlineSearchState.Idle -> {
                                if (isLoadingTrending && trendingAdFreeTracks.isEmpty()) {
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
                                } else if (trendingAdFreeTracks.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = "Trending Songs",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = TextPrimary
                                        )
                                    }
                                    items(trendingAdFreeTracks, key = { "trend_${it.id}" }) { track ->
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
                                            onAddToQueue = { addToQueue(track) }
                                        )
                                    }
                                }
                            }

                            is MusicOnlineSearchState.Loading -> {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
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
                                        shape = RoundedCornerShape(14.dp),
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
                                                onClick = { activeTab = MusicSubTab.DISCOVER },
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
                                item {
                                    Text(
                                        text = "Results (${st.tracks.size})",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = VerifiedGreen
                                    )
                                }
                                items(st.tracks, key = { it.id }) { track ->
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
                                        onAddToQueue = { addToQueue(track) }
                                    )
                                }
                            }
                        }
                    }

                    MusicSubTab.MY_PHONE_SONGS -> {
                        item {
                            val totalBytes = remember(downloadedTracks.size) {
                                OfflineMusicManager.getOfflineTotalSizeBytes(context)
                            }
                            val allOfflineCount = (downloadedTracks + savedPhoneTracks).distinctBy { it.id }.size
                            Surface(
                                shape = RoundedCornerShape(16.dp),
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
                                                text = "$allOfflineCount Songs • ${OfflineMusicManager.formatBytes(totalBytes)} • 100% Free Forever",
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

                                    // Filter Chips: All, Downloaded, Phone MP3s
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

                        if (visibleOfflineTracks.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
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
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Text(
                                            text = if (searchQuery.isNotBlank()) {
                                                "No offline songs match \"$searchQuery\"."
                                            } else when (offlineFilterMode) {
                                                "DOWNLOADED" -> "No downloaded songs yet. Tap the Download icon on any song to save it offline!"
                                                "DEVICE" -> "No device MP3s added yet. Tap 'Import MP3' to add phone audio."
                                                else -> "Offline Vault is empty. Download any song from Search or import your phone's MP3s to play offline with 0 internet!"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        } else {
                            items(visibleOfflineTracks, key = { "offline_${it.id}" }) { track ->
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

                    MusicSubTab.FAVORITES -> {
                        if (visibleFavorites.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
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
                            items(visibleFavorites, key = { "fav_${it.id}" }) { track ->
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
                                    onAddToQueue = { addToQueue(track) }
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // Persistent Floating Spotify Mini Player Bar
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
                    isShuffleEnabled = isShuffleEnabled,
                    repeatMode = repeatMode,
                    sleepTimerRemainingSec = sleepTimerRemainingSec,
                    stopAfterCurrentTrack = stopAfterCurrentTrack,
                    activeGroupLabel = if (autoGroupRadioEnabled) activeGroupMood?.label else null,
                    onToggleShuffle = toggleShuffle,
                    onCycleRepeatMode = cycleRepeatMode,
                    onOpenSleepTimer = { showSleepTimerDialog = true },
                    onOpenQueue = { showQueueSheet = true }
                )
            }
        }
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
            onToggleShuffle = toggleShuffle,
            onCycleRepeatMode = cycleRepeatMode,
            onOpenSleepTimer = { showSleepTimerDialog = true },
            onToggleAutoGroupRadio = toggleAutoGroupRadio,
            onCyclePlaybackSpeed = cyclePlaybackSpeed,
            onOpenQueue = {
                showFullPlayerSheet = false
                showQueueSheet = true
            },
            onOpenCarRgbStudio = {
                showFullPlayerSheet = false
                showCarRgbCustomSheet = true
            }
        )
    }

    if (showCarRgbCustomSheet) {
        CarRgbCustomSheet(
            config = rgbCustomization,
            openedFromActiveShow = false,
            onUpdateConfig = { next ->
                rgbCustomization = next
                bmwEdgeStyle = next.edition
                CarRgbPrefsStore.save(context, next)
            },
            onLaunchRgbShow = {
                showCarRgbCustomSheet = false
                MusicRgbStateHolder.setActive(true)
                AnalyticsTracker.logRgbShowToggle(context, true, rgbCustomization.edition.id)
            },
            onDismiss = { showCarRgbCustomSheet = false }
        )
    }

    if (isRgbShowActive) {
        BmwRgbAmbientOverlay(
            track = activePlayerTrack,
            isPlaying = isAudioPlaying,
            style = bmwEdgeStyle,
            autoIdleEnabled = bmwAutoAmbientEnabled,
            activeMood = activePlayerTrack?.mood?.takeIf { it != MusicMood.ALL } ?: activeGroupMood,
            customization = rgbCustomization,
            onCustomizationChanged = { next ->
                rgbCustomization = next
                bmwEdgeStyle = next.edition
            },
            onSelectStyle = { nextStyle ->
                bmwEdgeStyle = nextStyle
                rgbCustomization = rgbCustomization.copy(
                    edition = nextStyle,
                    useGalleryLogo = false
                )
                CarRgbPrefsStore.save(context, rgbCustomization)
            },
            onToggleAutoIdle = {
                val next = !bmwAutoAmbientEnabled
                bmwAutoAmbientEnabled = next
                prefs.edit().putBoolean("bmw_auto_ambient_enabled", next).apply()
            },
            onTogglePlayPause = {
                activePlayerTrack?.let { playTrack(it) }
            },
            onPreviousTrack = playPreviousTrack,
            onNextTrack = playNextTrack,
            onClose = {
                MusicRgbStateHolder.setActive(false)
                AnalyticsTracker.logRgbShowToggle(context, false, bmwEdgeStyle.id)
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
