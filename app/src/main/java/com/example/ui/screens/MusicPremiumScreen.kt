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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalPhoneAudioHelper
import com.example.data.local.MusicCatalogRepository
import com.example.data.network.MusicOnlineSearchService
import com.example.data.network.MusicOnlineSearchState
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.service.MusicMediaMapper
import com.example.service.MusicPlaybackService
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

enum class MusicSubTab(val label: String) {
    DISCOVER("For You • Full"),
    LIVE_RADIO("24/7 Radio"),
    ONLINE_SEARCH("Online Search"),
    MY_PHONE_SONGS("My Phone MP3"),
    FAVORITES("Favorites")
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun MusicPremiumScreen(
    onOpenUrl: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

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

    // Offline Local Phone MP3 / Audio tracks (Zero-permission SAF)
    val savedPhoneTracks = remember {
        mutableStateListOf<MusicTrack>().apply {
            addAll(LocalPhoneAudioHelper.loadSavedPhoneTracks(context))
        }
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

    // Live 24/7 Radio Stations Cache
    var selectedRadioPresetId by rememberSaveable {
        mutableStateOf(MusicCatalogRepository.radioPresets.first().id)
    }
    val radioStationsCache = remember { mutableStateMapOf<String, List<MusicTrack>>() }
    var isLoadingRadio by remember { mutableStateOf(false) }

    val loadRadioPreset: (String, String, Boolean) -> Unit = { cacheKey, queryOrTag, byTag ->
        scope.launch {
            isLoadingRadio = true
            val fetched = MusicOnlineSearchService.fetchLiveRadioStations(
                queryOrTag = queryOrTag,
                byTag = byTag,
                limit = 24
            )
            fetched.forEach { if (it.id in favoriteIds) favoriteTracksMap[it.id] = it }
            radioStationsCache[cacheKey] = fetched
            isLoadingRadio = false
        }
    }

    LaunchedEffect(activeTab, selectedRadioPresetId) {
        if (activeTab == MusicSubTab.LIVE_RADIO && radioStationsCache[selectedRadioPresetId].isNullOrEmpty()) {
            val preset = MusicCatalogRepository.radioPresets.firstOrNull { it.id == selectedRadioPresetId }
                ?: MusicCatalogRepository.radioPresets.first()
            loadRadioPreset(preset.id, preset.searchTag, true)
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

    val visiblePhoneTracks by remember(searchQuery, savedPhoneTracks.size) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            if (q.isBlank()) {
                savedPhoneTracks.toList()
            } else {
                savedPhoneTracks.filter { t ->
                    t.title.lowercase().contains(q) ||
                        t.artist.lowercase().contains(q) ||
                        t.album.lowercase().contains(q)
                }
            }
        }
    }

    val activeRadioTracks = radioStationsCache[selectedRadioPresetId].orEmpty()

    val visibleFavorites by remember(favoriteIds, activeMoodTracks, activeRadioTracks, viralReelTracks, trendingAdFreeTracks) {
        derivedStateOf {
            val allKnown = (
                viralReelTracks +
                    activeMoodTracks +
                    activeRadioTracks +
                    trendingAdFreeTracks +
                    savedPhoneTracks +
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

    val syncFromController: (MediaController) -> Unit = { controller ->
        val mapped = MusicMediaMapper.fromMediaItem(controller.currentMediaItem)
        if (mapped != null) {
            activePlayerTrack = mapped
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
                mapped.isLiveRadio -> "Streaming 24/7 Live Radio • Notification & Lock Screen Active"
                mapped.previewAudioUrl?.startsWith("content://") == true ->
                    "Playing Offline Phone Song • Notification Controls Active"
                else -> "Playing Full Song • Notification & Lock Screen Controls Active"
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
                                currentPositionMs = 0L
                                playbackProgress = if (mapped.isLiveRadio) 1f else 0f
                                totalDurationMs = if (mapped.isLiveRadio) 0L else mapped.durationMillis
                                playerStatusNote = when {
                                    mapped.isLiveRadio -> "Streaming 24/7 Live Radio • Notification & Lock Screen Active"
                                    mapped.previewAudioUrl?.startsWith("content://") == true ->
                                        "Playing Offline Phone Song • Notification Controls Active"
                                    else -> "Playing Full Song • Notification & Lock Screen Controls Active"
                                }
                            }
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
                                "Phone file moved or permission expired. Tap 'Add Phone MP3s' to re-select it."
                            } else {
                                "Stream unavailable on this server right now. Try Next track or 24/7 Radio."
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
            MusicSubTab.LIVE_RADIO -> activeRadioTracks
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

    val startStreamUrl: (MusicTrack, String, String?) -> Unit = { track, rawStreamUrl, note ->
        ensureNotificationPermissionRequested()
        activePlayerTrack = track
        isAudioBuffering = true
        playerStatusNote = note
        playbackProgress = if (track.isLiveRadio) 1f else 0f
        currentPositionMs = 0L
        totalDurationMs = if (track.isLiveRadio) 0L else track.durationMillis
        val targetId = track.id
        val isLocalContent = rawStreamUrl.startsWith("content://") || rawStreamUrl.startsWith("file://")
        val poolSnapshot = activePlaybackPool()

        scope.launch {
            val resolvedUrl = if (isLocalContent) {
                rawStreamUrl
            } else {
                val primary = MusicOnlineSearchService.resolveFinalStreamUrl(rawStreamUrl, track.isLiveRadio)
                if (primary.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                    MusicOnlineSearchService.findFirstPlayableFullStream(track.title, track.artist).orEmpty()
                } else {
                    primary
                }
            }
            if (activePlayerTrack?.id != targetId) return@launch
            if (resolvedUrl.isBlank()) {
                isAudioBuffering = false
                isAudioPlaying = false
                playerStatusNote = "Ye stream abhi server par busy hai. Dusra result ya Next song try karo."
                return@launch
            }

            val updatedTrack = track.copy(previewAudioUrl = resolvedUrl)
            val combinedQueue = buildList {
                var addedTarget = false
                poolSnapshot.forEach { candidate ->
                    if (candidate.id == updatedTrack.id) {
                        add(updatedTrack)
                        addedTarget = true
                    } else if (!candidate.previewAudioUrl.isNullOrBlank()) {
                        add(candidate)
                    }
                }
                if (!addedTarget) {
                    add(0, updatedTrack)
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
                    controller.setMediaItems(mediaItems, startIndex, 0L)
                    controller.prepare()
                    controller.play()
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
            if (!directPreview.isNullOrBlank()) {
                val streamNote = when {
                    directPreview.startsWith("content://") -> "Playing Offline Phone Song • Notification Controls Active"
                    track.isLiveRadio -> "Streaming 24/7 Live Radio • Notification & Lock Screen Active"
                    else -> "Playing Full Song • Notification & Lock Screen Controls Active"
                }
                startStreamUrl(track, directPreview, streamNote)
            } else {
                activePlayerTrack = track
                isAudioBuffering = true
                playerStatusNote = "Finding full-length live stream..."
                val targetId = track.id
                scope.launch {
                    val foundUrl = MusicOnlineSearchService.findFirstPlayableFullStream(track.title, track.artist)
                    if (activePlayerTrack?.id != targetId) return@launch
                    if (!foundUrl.isNullOrBlank()) {
                        startStreamUrl(
                            track.copy(previewAudioUrl = foundUrl, isFullStream = true),
                            foundUrl,
                            "Full Song Stream • Notification Controls Active"
                        )
                    } else {
                        isAudioBuffering = false
                        isAudioPlaying = false
                        playerStatusNote = "Full stream temporarily unavailable for this track. Try Next or 24/7 Radio."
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
                        MidnightBg,
                        MidnightBg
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
            // Top Studio Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                        contentDescription = "Back to Media Hub",
                        tint = TextPrimary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Music Studio",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                    Text(
                        text = "100% Full Songs • 24/7 Live Radio • Offline MP3 • Zero Ads",
                        style = MaterialTheme.typography.labelSmall,
                        color = OfficialGold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VerifiedGreenBg,
                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "FULL AUDIO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = VerifiedGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Main Scrollable Studio Content
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Trending Full Hits & Live Radio Carousel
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

                // 2. Studio Action Banner (Live Full Counts + 24/7 Radio + Quick Phone MP3 Picker)
                item {
                    MusicHeroVinylBanner(
                        loadedLibraryCount = activeMoodTracks.size + viralReelTracks.size + activeRadioTracks.size,
                        favoritesCount = favoriteIds.size,
                        phoneSongsCount = savedPhoneTracks.size,
                        onJumpToOnlineSearch = {
                            activeTab = MusicSubTab.ONLINE_SEARCH
                            if (onlineSearchState is MusicOnlineSearchState.Idle) {
                                val seed = searchQuery.trim().takeIf { it.length >= 2 } ?: "Arijit Singh"
                                searchQuery = seed
                                triggerOnlineSearch(seed)
                            }
                        },
                        onJumpToLiveRadio = {
                            activeTab = MusicSubTab.LIVE_RADIO
                        },
                        onPickPhoneSongs = {
                            pickPhoneAudioLauncher.launch(arrayOf("audio/*"))
                        }
                    )
                }

                // 3. Glass Search Bar
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search any song: Bhojpuri, Hindi, South, Meta Reels...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                    cursorBrush = SolidColor(ElectricCyan),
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
                                    modifier = Modifier.size(28.dp)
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
                                    containerColor = ElectricCyan,
                                    contentColor = TextOnAccent
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("music_online_go_btn")
                            ) {
                                Text("Go Live", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }

                // 4. Sub-Tab Switcher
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
                                            MusicSubTab.DISCOVER -> Icons.Rounded.AutoAwesome
                                            MusicSubTab.LIVE_RADIO -> Icons.Rounded.Radio
                                            MusicSubTab.ONLINE_SEARCH -> Icons.Rounded.Public
                                            MusicSubTab.MY_PHONE_SONGS -> Icons.Rounded.PhoneAndroid
                                            MusicSubTab.FAVORITES -> Icons.Rounded.Favorite
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    val countSuffix = when (tab) {
                                        MusicSubTab.DISCOVER -> if (activeMoodTracks.isNotEmpty()) " (${activeMoodTracks.size})" else ""
                                        MusicSubTab.LIVE_RADIO -> if (activeRadioTracks.isNotEmpty()) " (${activeRadioTracks.size})" else ""
                                        MusicSubTab.MY_PHONE_SONGS -> if (savedPhoneTracks.isNotEmpty()) " (${savedPhoneTracks.size})" else ""
                                        MusicSubTab.FAVORITES -> " (${favoriteIds.size})"
                                        MusicSubTab.ONLINE_SEARCH -> ""
                                    }
                                    Text("${tab.label}$countSuffix")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SoftVioletContainer,
                                    selectedLabelColor = SoftViolet,
                                    selectedLeadingIconColor = SoftViolet,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MidnightBorder,
                                    selectedBorderColor = SoftViolet.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("music_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                // 5. Content Router
                when (activeTab) {
                    MusicSubTab.DISCOVER -> {
                        // Mood Filter Chips (loads 100% live songs per vibe)
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(MusicMood.entries) { mood ->
                                    val isSel = selectedMood == mood
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { selectedMood = mood },
                                        label = { Text(mood.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = OfficialGoldBg,
                                            selectedLabelColor = OfficialGold,
                                            containerColor = MidnightSurfaceElevated,
                                            labelColor = TextSecondary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isSel,
                                            borderColor = MidnightBorder,
                                            selectedBorderColor = OfficialGold.copy(alpha = 0.6f)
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
                                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Public, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Search \"${searchQuery.trim()}\" Live Across All Servers",
                                        color = ElectricCyan,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }

                        if (isLoadingMoodFeed && visibleDiscoverTracks.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MidnightSurfaceElevated,
                                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(22.dp))
                                        Text(
                                            text = "Loading real ${selectedMood.label} songs from live servers...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        } else if (visibleDiscoverTracks.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MidnightSurfaceElevated,
                                    border = BorderStroke(1.dp, MidnightBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Live ${selectedMood.label} feed could not load right now.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OfficialGold
                                        )
                                        OutlinedButton(
                                            onClick = { loadMoodFeed(selectedMood, false) },
                                            border = BorderStroke(1.dp, ElectricCyan),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Retry Live Feed", color = ElectricCyan)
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
                                    onPlayClick = { playTrack(track) },
                                    onToggleFavorite = { toggleFavorite(track) }
                                )
                            }

                            item {
                                OutlinedButton(
                                    onClick = { loadMoodFeed(selectedMood, true) },
                                    enabled = !isLoadingMoodFeed,
                                    border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("load_more_live_music_btn")
                                ) {
                                    if (isLoadingMoodFeed) {
                                        CircularProgressIndicator(color = OfficialGold, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Fetching More Full Songs...", color = OfficialGold)
                                    } else {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = OfficialGold, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Load More Full ${selectedMood.label} Songs",
                                            color = OfficialGold,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }

                    MusicSubTab.LIVE_RADIO -> {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(MusicCatalogRepository.radioPresets) { preset ->
                                    val isSel = selectedRadioPresetId == preset.id
                                    FilterChip(
                                        selected = isSel,
                                        onClick = {
                                            selectedRadioPresetId = preset.id
                                            loadRadioPreset(preset.id, preset.searchTag, true)
                                        },
                                        label = { Text(preset.label) },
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
                                        val customKey = "custom_${searchQuery.trim().lowercase()}"
                                        selectedRadioPresetId = customKey
                                        loadRadioPreset(customKey, searchQuery.trim(), false)
                                    },
                                    border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Radio, contentDescription = null, tint = OfficialGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Find 24/7 Live Radio for \"${searchQuery.trim()}\"",
                                        color = OfficialGold,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }

                        if (isLoadingRadio && activeRadioTracks.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MidnightSurfaceElevated,
                                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(color = VerifiedGreen, modifier = Modifier.size(22.dp))
                                        Text(
                                            text = "Tuning 24/7 nonstop music radio stations...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        } else if (activeRadioTracks.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MidnightSurfaceElevated,
                                    border = BorderStroke(1.dp, MidnightBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Is category ka live radio station abhi load nahi hua. Dusri category try karo ya retry karo.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OfficialGold
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                val preset = MusicCatalogRepository.radioPresets.firstOrNull { it.id == selectedRadioPresetId }
                                                    ?: MusicCatalogRepository.radioPresets.first()
                                                loadRadioPreset(preset.id, preset.searchTag, true)
                                            },
                                            border = BorderStroke(1.dp, VerifiedGreen),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Retry Live Radio", color = VerifiedGreen)
                                        }
                                    }
                                }
                            }
                        } else {
                            items(activeRadioTracks, key = { "radio_${it.id}" }) { station ->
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

                    MusicSubTab.ONLINE_SEARCH -> {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(MusicCatalogRepository.trendingArtistPills) { artistQuery ->
                                    FilterChip(
                                        selected = searchQuery.equals(artistQuery, ignoreCase = true),
                                        onClick = {
                                            searchQuery = artistQuery
                                            triggerOnlineSearch(artistQuery)
                                        },
                                        label = { Text(artistQuery) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricCyanContainer,
                                            selectedLabelColor = ElectricCyan,
                                            containerColor = MidnightSurfaceElevated,
                                            labelColor = TextPrimary
                                        )
                                    )
                                }
                            }
                        }

                        when (val st = onlineSearchState) {
                            is MusicOnlineSearchState.Idle -> {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MidnightSurfaceElevated,
                                        border = BorderStroke(1.dp, MidnightBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "100% Native In-App Music Player • Zero External Apps",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ElectricCyan
                                            )
                                            Text(
                                                text = "Upar koi bhi Bhojpuri, Hindi, South, Punjabi ya Meta/Instagram Reels viral gaana search karo. Full-length songs aur 24/7 Radio seedha WebNexus me bajenge.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                                if (isLoadingTrending && trendingAdFreeTracks.isEmpty()) {
                                    item {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                            Text("Loading Trending Ad-Free Full Songs...", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
                                    }
                                } else if (trendingAdFreeTracks.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = "Trending Full Songs • Zero Ads (${trendingAdFreeTracks.size})",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = OfficialGold
                                        )
                                    }
                                    items(trendingAdFreeTracks, key = { "trend_${it.id}" }) { track ->
                                        MusicTrackRowCard(
                                            track = track,
                                            isActiveTrack = activePlayerTrack?.id == track.id,
                                            isPlayingNow = isAudioPlaying,
                                            isBufferingThisTrack = activePlayerTrack?.id == track.id && isAudioBuffering,
                                            isFavorite = track.id in favoriteIds,
                                            onPlayClick = { playTrack(track) },
                                            onToggleFavorite = { toggleFavorite(track) }
                                        )
                                    }
                                }
                            }

                            is MusicOnlineSearchState.Loading -> {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MidnightSurfaceElevated,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(18.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(22.dp))
                                            Text(
                                                text = "Searching full-length streams for \"${st.query}\"...",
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
                                        shape = RoundedCornerShape(18.dp),
                                        color = MidnightSurfaceElevated,
                                        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = st.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OfficialGold
                                            )
                                            Button(
                                                onClick = {
                                                    val tag = MusicCatalogRepository.inferSmartRadioTag(st.query)
                                                    val matchingPreset = MusicCatalogRepository.radioPresets.firstOrNull {
                                                        it.searchTag == tag
                                                    } ?: MusicCatalogRepository.radioPresets.first()
                                                    selectedRadioPresetId = matchingPreset.id
                                                    activeTab = MusicSubTab.LIVE_RADIO
                                                    loadRadioPreset(matchingPreset.id, matchingPreset.searchTag, true)
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = VerifiedGreen,
                                                    contentColor = TextOnAccent
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("music_empty_switch_radio_btn")
                                            ) {
                                                Icon(Icons.Rounded.Radio, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Switch to 24/7 Nonstop Radio", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            is MusicOnlineSearchState.Results -> {
                                item {
                                    Text(
                                        text = "Live In-App Streams for \"${st.query}\" (${st.tracks.size})",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = ElectricCyan
                                    )
                                }
                                items(st.tracks, key = { it.id }) { track ->
                                    MusicTrackRowCard(
                                        track = track,
                                        isActiveTrack = activePlayerTrack?.id == track.id,
                                        isPlayingNow = isAudioPlaying,
                                        isBufferingThisTrack = activePlayerTrack?.id == track.id && isAudioBuffering,
                                        isFavorite = track.id in favoriteIds,
                                        onPlayClick = { playTrack(track) },
                                        onToggleFavorite = { toggleFavorite(track) }
                                    )
                                }
                            }
                        }
                    }

                    MusicSubTab.MY_PHONE_SONGS -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MidnightSurfaceElevated,
                                border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "My Offline Phone MP3 & Audio (${savedPhoneTracks.size})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = VerifiedGreen
                                    )
                                    Text(
                                        text = "Apne phone ke Downloads / Music folder se koi bhi MP3, M4A ya WAV gaana select karo. Bina internet aur bina kisi ad ke full gaana seedha yahin bajega.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { pickPhoneAudioLauncher.launch(arrayOf("audio/*")) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = VerifiedGreen,
                                                contentColor = TextOnAccent
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("music_add_phone_mp3_btn")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Add Phone MP3s", fontWeight = FontWeight.Bold)
                                        }

                                        if (savedPhoneTracks.isNotEmpty()) {
                                            OutlinedButton(
                                                onClick = {
                                                    savedPhoneTracks.clear()
                                                    LocalPhoneAudioHelper.savePhoneTracks(context, emptyList())
                                                },
                                                border = BorderStroke(1.dp, MidnightBorder),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("music_clear_phone_mp3_btn")
                                            ) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear All", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Clear", color = TextSecondary)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (visiblePhoneTracks.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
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
                                            imageVector = Icons.Rounded.FolderOpen,
                                            contentDescription = null,
                                            tint = VerifiedGreen,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Text(
                                            text = if (savedPhoneTracks.isEmpty()) {
                                                "Abhi koi phone MP3 add nahi hua. Upar 'Add Phone MP3s' button dabao aur apni favourite playlist yahin chalao!"
                                            } else {
                                                "No saved phone songs match \"$searchQuery\"."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        } else {
                            items(visiblePhoneTracks, key = { "phone_${it.id}" }) { track ->
                                MusicTrackRowCard(
                                    track = track,
                                    isActiveTrack = activePlayerTrack?.id == track.id,
                                    isPlayingNow = isAudioPlaying,
                                    isBufferingThisTrack = activePlayerTrack?.id == track.id && isAudioBuffering,
                                    isFavorite = track.id in favoriteIds,
                                    onPlayClick = { playTrack(track) },
                                    onToggleFavorite = { toggleFavorite(track) },
                                    onRemoveTrack = {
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
                                    shape = RoundedCornerShape(18.dp),
                                    color = MidnightSurfaceElevated,
                                    border = BorderStroke(1.dp, MidnightBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "No Favorite Songs Saved Yet",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Tap the heart icon on any viral reel, live online song, or phone MP3 to save it here.",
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
                                    onPlayClick = { playTrack(track) },
                                    onToggleFavorite = { toggleFavorite(track) }
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // Persistent Mini Audio Player Dock (Tap track info for Spotify-beating Fullscreen Studio Modal)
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
                        playerStatusNote = null
                    },
                    onExpandPlayer = { showFullPlayerSheet = true }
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
            statusNote = playerStatusNote,
            progressFraction = playbackProgress,
            currentPositionMs = currentPositionMs,
            totalDurationMs = totalDurationMs,
            onDismiss = { showFullPlayerSheet = false },
            onSeekToFraction = seekToFraction,
            onTogglePlayPause = { playTrack(current) },
            onPreviousTrack = playPreviousTrack,
            onNextTrack = playNextTrack,
            onToggleFavorite = { toggleFavorite(current) }
        )
    }
}
