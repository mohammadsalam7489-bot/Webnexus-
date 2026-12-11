package com.example.ui.screens

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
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
    DISCOVER("For You • Live"),
    ONLINE_SEARCH("Online Search"),
    MY_PHONE_SONGS("My Phone MP3"),
    FAVORITES("Favorites")
}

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
                val res = MusicOnlineSearchService.searchOnlineSongs(cleaned)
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

    val visibleFavorites by remember(favoriteIds, activeMoodTracks, viralReelTracks, trendingAdFreeTracks) {
        derivedStateOf {
            val allKnown = (
                viralReelTracks +
                    activeMoodTracks +
                    trendingAdFreeTracks +
                    savedPhoneTracks +
                    favoriteTracksMap.values
                ).associateBy { it.id }
            favoriteIds.mapNotNull { allKnown[it] }
        }
    }

    // Real MediaPlayer Engine
    var activePlayerTrack by remember { mutableStateOf<MusicTrack?>(null) }
    var isAudioPlaying by remember { mutableStateOf(false) }
    var isAudioBuffering by remember { mutableStateOf(false) }
    var playerStatusNote by remember { mutableStateOf<String?>(null) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var totalDurationMs by remember { mutableLongStateOf(0L) }

    val mediaPlayerHolder = remember { mutableStateOf<MediaPlayer?>(null) }

    val stopAndReleasePlayer: () -> Unit = {
        try {
            mediaPlayerHolder.value?.apply {
                if (isPlaying) stop()
                reset()
                release()
            }
        } catch (_: Exception) {
        }
        mediaPlayerHolder.value = null
        isAudioPlaying = false
        isAudioBuffering = false
        playbackProgress = 0f
        currentPositionMs = 0L
        totalDurationMs = 0L
    }

    DisposableEffect(Unit) {
        onDispose {
            stopAndReleasePlayer()
        }
    }

    LaunchedEffect(isAudioPlaying, activePlayerTrack?.id) {
        while (isAudioPlaying) {
            val mp = mediaPlayerHolder.value
            if (mp != null) {
                try {
                    val dur = mp.duration.takeIf { it > 0 }?.toLong()
                        ?: activePlayerTrack?.durationMillis?.takeIf { it > 0L }
                        ?: 30_000L
                    val pos = mp.currentPosition.coerceAtLeast(0).toLong()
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
        val pool = activePlaybackPool()
        val currIdx = pool.indexOfFirst { it.id == activePlayerTrack?.id }
        if (pool.isNotEmpty()) {
            val next = pool[(currIdx + 1).coerceAtLeast(0) % pool.size]
            playTrack(next)
        }
    }

    val playPreviousTrack: () -> Unit = {
        val pool = activePlaybackPool()
        val currIdx = pool.indexOfFirst { it.id == activePlayerTrack?.id }
        if (pool.isNotEmpty()) {
            val prevIdx = if (currIdx <= 0) pool.lastIndex else currIdx - 1
            playTrack(pool[prevIdx])
        }
    }

    val startStreamUrl: (MusicTrack, String, String?) -> Unit = { track, rawStreamUrl, note ->
        stopAndReleasePlayer()
        activePlayerTrack = track
        isAudioBuffering = true
        playerStatusNote = note
        val targetId = track.id
        val isLocalContent = rawStreamUrl.startsWith("content://") || rawStreamUrl.startsWith("file://")
        scope.launch {
            val resolvedUrl = if (isLocalContent) {
                rawStreamUrl
            } else {
                MusicOnlineSearchService.resolveFinalStreamUrl(rawStreamUrl)
            }
            if (activePlayerTrack?.id != targetId) return@launch
            try {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    if (isLocalContent) {
                        setDataSource(context, Uri.parse(resolvedUrl))
                    } else {
                        setDataSource(resolvedUrl)
                    }
                    setOnPreparedListener { mp ->
                        isAudioBuffering = false
                        isAudioPlaying = true
                        totalDurationMs = mp.duration.takeIf { it > 0 }?.toLong() ?: track.durationMillis
                        mp.start()
                    }
                    setOnCompletionListener {
                        isAudioPlaying = false
                        playbackProgress = 1f
                        playNextTrack()
                    }
                    setOnErrorListener { _, _, _ ->
                        isAudioBuffering = false
                        isAudioPlaying = false
                        playerStatusNote = if (isLocalContent) {
                            "Phone file moved or permission expired. Tap 'Add Phone MP3s' to re-select it."
                        } else {
                            "Audio stream unavailable. Tap ↗ to open full track on YouTube Music."
                        }
                        true
                    }
                    prepareAsync()
                }
                mediaPlayerHolder.value = player
            } catch (_: Exception) {
                isAudioBuffering = false
                isAudioPlaying = false
                playerStatusNote = if (isLocalContent) {
                    "Could not open local MP3. Please re-select the audio file."
                } else {
                    "Could not start stream. Tap ↗ to open full song."
                }
            }
        }
    }

    playTrack = { track ->
        if (activePlayerTrack?.id == track.id && mediaPlayerHolder.value != null && !isAudioBuffering) {
            val mp = mediaPlayerHolder.value!!
            try {
                if (mp.isPlaying) {
                    mp.pause()
                    isAudioPlaying = false
                } else {
                    mp.start()
                    isAudioPlaying = true
                }
            } catch (_: Exception) {
            }
        } else {
            val directPreview = track.previewAudioUrl
            if (!directPreview.isNullOrBlank()) {
                val streamNote = when {
                    directPreview.startsWith("content://") -> "Playing Offline Phone Song • Zero Ads"
                    track.isFullStream -> "Playing Full Song • Zero Ads"
                    else -> "30s Official Preview (Tap ↗ for full track on YouTube Music)"
                }
                startStreamUrl(track, directPreview, streamNote)
            } else {
                stopAndReleasePlayer()
                activePlayerTrack = track
                isAudioBuffering = true
                playerStatusNote = "Finding live audio stream..."
                val targetId = track.id
                scope.launch {
                    val found = MusicOnlineSearchService.findFirstPlayablePreview(track.title, track.artist)
                    if (activePlayerTrack?.id != targetId) return@launch
                    if (found != null) {
                        val (url, isFull) = found
                        startStreamUrl(
                            track.copy(previewAudioUrl = url, isFullStream = isFull),
                            url,
                            if (isFull) "Full Song Stream • Zero Ads" else "30s Official Live Preview"
                        )
                    } else {
                        isAudioBuffering = false
                        isAudioPlaying = false
                        playerStatusNote = "Stream unavailable right now. Tap ↗ to listen externally."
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
        val mp = mediaPlayerHolder.value
        val dur = totalDurationMs
        if (mp != null && dur > 0L && !isAudioBuffering) {
            try {
                val targetMs = (frac.coerceIn(0f, 1f) * dur.toFloat()).toInt()
                mp.seekTo(targetMs)
                currentPositionMs = targetMs.toLong()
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
                        text = "100% Real Live Tracks • Viral Reels • Offline MP3",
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
                        text = "LIVE HI-FI",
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
                // 1. Trending Reels & Viral Hits Image Carousel
                item {
                    TrendingReelsCarousel(
                        tracks = viralReelTracks,
                        isLoading = isLoadingViralReels,
                        activeTrackId = activePlayerTrack?.id,
                        isPlayingNow = isAudioPlaying,
                        isBufferingTrackId = if (isAudioBuffering) activePlayerTrack?.id else null,
                        onPlayTrack = playTrack,
                        onOpenExternal = { onOpenUrl(it.externalListenUrl) },
                        onRetryLoad = loadViralReels
                    )
                }

                // 2. Studio Action Banner (Live Counts + Quick Phone MP3 Picker)
                item {
                    MusicHeroVinylBanner(
                        loadedLibraryCount = activeMoodTracks.size + viralReelTracks.size,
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
                                        text = "Search any real song or singer (Arijit, Karan Aujla, Lofi)...",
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
                                    onToggleFavorite = { toggleFavorite(track) },
                                    onOpenFullSong = { onOpenUrl(track.externalListenUrl) }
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
                                        Text("Fetching More Real Songs...", color = OfficialGold)
                                    } else {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = OfficialGold, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Load More Real ${selectedMood.label} Songs",
                                            color = OfficialGold,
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
                                                text = "Live Ad-Free Full Songs + Online Catalog",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ElectricCyan
                                            )
                                            Text(
                                                text = "Open-stream songs from Audius & Internet Archive play FULL length with ZERO ads inside WebNexus. Latest commercial Bollywood/film hits play 30s official ad-free previews.",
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
                                            onToggleFavorite = { toggleFavorite(track) },
                                            onOpenFullSong = { onOpenUrl(track.externalListenUrl) }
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
                                                text = "Searching internet music for \"${st.query}\"...",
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
                                                    onOpenUrl(MusicCatalogRepository.buildYoutubeMusicSearchUrl(st.query, ""))
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = ElectricCyan,
                                                    contentColor = TextOnAccent
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Search \"${st.query}\" on YouTube Music", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            is MusicOnlineSearchState.Results -> {
                                item {
                                    Text(
                                        text = "Live Internet Results for \"${st.query}\" (${st.tracks.size} songs)",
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
                                        onToggleFavorite = { toggleFavorite(track) },
                                        onOpenFullSong = { onOpenUrl(track.externalListenUrl) }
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
                                    onOpenFullSong = { onOpenUrl(track.externalListenUrl) },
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
                                    onToggleFavorite = { toggleFavorite(track) },
                                    onOpenFullSong = { onOpenUrl(track.externalListenUrl) }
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
                        stopAndReleasePlayer()
                        activePlayerTrack = null
                        playerStatusNote = null
                    },
                    onOpenFullSong = { onOpenUrl(currentTrack.externalListenUrl) },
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
            onToggleFavorite = { toggleFavorite(current) },
            onOpenFullSong = { onOpenUrl(current.externalListenUrl) }
        )
    }
}
