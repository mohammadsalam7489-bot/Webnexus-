package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SportsCatalogRepository
import com.example.data.network.LiveSportsNetworkService
import com.example.data.network.SportsMxResolveResult
import com.example.model.CinemaPlayerLaunchData
import com.example.model.MatchStatus
import com.example.model.SportsCategory
import com.example.model.SportsDiscipline
import com.example.model.SportsMatchEntry
import com.example.ui.components.ChristmasSnowCapRim
import com.example.ui.components.CompactSportsMatchCard
import com.example.ui.components.HolidayFairyLightsStrip
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.LiveSportsChannelsShelf
import com.example.ui.components.SectionTitleRow
import com.example.ui.components.SnowflakeCrestSticker
import com.example.ui.components.SportsHeroCarousel
import com.example.ui.components.SportsMatchCenterOverlay
import com.example.ui.components.UpcomingCompactSlideCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SportsPremiumScreen(
    initialCategory: SportsCategory = SportsCategory.UFC,
    showBackButton: Boolean = true,
    onOpenUrl: (String) -> Unit,
    onLaunchMxPlayer: (CinemaPlayerLaunchData) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sportsNetwork = remember(context) { LiveSportsNetworkService(context) }

    var matches by remember { mutableStateOf<List<SportsMatchEntry>>(emptyList()) }
    var inAppLiveTvChannels by remember { mutableStateOf<List<com.example.model.LiveSportsChannel>>(emptyList()) }
    var resolvedImages by remember { mutableStateOf(sportsNetwork.loadCachedImages()) }
    var isSyncingLive by remember { mutableStateOf(true) }
    var isSyncedFromWeb by remember { mutableStateOf(false) }
    var syncFailed by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val allChannels = remember { LiveSportsNetworkService.getVerifiedLiveChannels() }
    var selectedCategory by rememberSaveable(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedMatchId by rememberSaveable { mutableStateOf<String?>(null) }
    var openMatchInLandscape by rememberSaveable { mutableStateOf(false) }
    var savedMatchIds by remember { mutableStateOf(setOf<String>()) }

    var isResolvingMxStream by remember { mutableStateOf(false) }
    var mxStatusMessage by remember { mutableStateOf<String?>(null) }

    BackHandler {
        when {
            selectedMatchId != null -> {
                selectedMatchId = null
                openMatchInLandscape = false
                mxStatusMessage = null
            }
            else -> onBack()
        }
    }

    val triggerRefresh: (Boolean) -> Unit = { showSpinner ->
        if (showSpinner || inAppLiveTvChannels.isEmpty()) {
            scope.launch {
                val tvChannels = sportsNetwork.fetchInAppLiveSportsTvChannels()
                if (tvChannels.isNotEmpty()) {
                    inAppLiveTvChannels = tvChannels
                }
            }
        }
        scope.launch {
            if (showSpinner) isSyncingLive = true
            syncFailed = false
            val result = sportsNetwork.fetchLiveAndUpcomingSports()
            if (result.syncedFromNetwork) {
                matches = result.matches
                isSyncedFromWeb = true
                val images = sportsNetwork.resolveSportsBackdropImages(result.matches)
                resolvedImages = images
            } else {
                syncFailed = matches.isEmpty()
            }
            isSyncingLive = false
        }
    }

    val launchMxForMatch: (SportsMatchEntry) -> Unit = { targetMatch ->
        scope.launch {
            isResolvingMxStream = true
            mxStatusMessage = null
            when (val resolved = sportsNetwork.resolveMatchForMxPlayer(targetMatch)) {
                is SportsMxResolveResult.Ready -> {
                    onLaunchMxPlayer(resolved.launchData)
                }
                is SportsMxResolveResult.OfficialAppRequired -> {
                    mxStatusMessage = resolved.message
                    if (selectedMatchId == null) {
                        selectedMatchId = targetMatch.id
                    }
                }
            }
            isResolvingMxStream = false
        }
    }

    // Initial sync + real-time 20-second background poll for live matches
    LaunchedEffect(Unit) {
        triggerRefresh(true)
        while (true) {
            delay(20_000L)
            triggerRefresh(false)
        }
    }

    // Real 1-second clock for accurate countdowns to upcoming matches
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val directFreeCricketM3u8 = remember(inAppLiveTvChannels) {
        inAppLiveTvChannels.firstOrNull { ch ->
            ch.discipline == SportsDiscipline.CRICKET &&
                !ch.streamM3u8Url.isNullOrBlank() &&
                ("dd sports" in ch.name.lowercase() || "cricket" in ch.name.lowercase())
        }?.streamM3u8Url
    }

    val effectiveMatches = remember(matches, nowMillis / 15_000L, directFreeCricketM3u8) {
        matches.map { entry ->
            val base = if (entry.id == "hype_fc_dubai_20261214") {
                LiveSportsNetworkService.buildHypeFcDubaiEvent(nowMillis)
            } else {
                entry
            }
            if (base.inAppStreamUrl.isNullOrBlank() &&
                base.status == MatchStatus.LIVE &&
                base.discipline == SportsDiscipline.CRICKET &&
                directFreeCricketM3u8 != null &&
                (base.teamAFull.contains("India", ignoreCase = true) ||
                    base.teamBFull.contains("India", ignoreCase = true))
            ) {
                base.copy(inAppStreamUrl = directFreeCricketM3u8)
            } else {
                base
            }
        }
    }

    val activeDiscipline = when (selectedCategory) {
        SportsCategory.CRICKET -> SportsDiscipline.CRICKET
        SportsCategory.UFC -> SportsDiscipline.UFC
    }

    val sportMatches = remember(effectiveMatches, activeDiscipline) {
        effectiveMatches.filter { it.discipline == activeDiscipline }
    }

    val filteredMatches = remember(sportMatches, searchQuery) {
        val q = searchQuery.trim().lowercase()
        sportMatches.filter { entry ->
            q.isBlank() ||
                entry.title.lowercase().contains(q) ||
                entry.competition.lowercase().contains(q) ||
                entry.teamAFull.lowercase().contains(q) ||
                entry.teamBFull.lowercase().contains(q) ||
                entry.venue.lowercase().contains(q)
        }
    }

    val liveList = remember(filteredMatches) { filteredMatches.filter { it.status == MatchStatus.LIVE } }
    val upcomingList = remember(filteredMatches) {
        filteredMatches.filter { it.status == MatchStatus.UPCOMING }
    }
    val finalList = remember(filteredMatches) {
        filteredMatches.filter { it.status == MatchStatus.FINAL }
    }

    val heroMatches = remember(sportMatches) {
        val livePart = sportMatches.filter { it.status == MatchStatus.LIVE }.take(4)
        val upcomingPart = sportMatches.filter { it.status == MatchStatus.UPCOMING }.take(5)
        (livePart + upcomingPart).distinctBy { it.id }
    }

    val sportChannels = remember(allChannels, activeDiscipline) {
        allChannels.filter { it.discipline == activeDiscipline }
    }

    val disciplineInAppTvChannels = remember(inAppLiveTvChannels, activeDiscipline) {
        val strict = inAppLiveTvChannels.filter { it.discipline == activeDiscipline }
        if (strict.isNotEmpty()) strict else inAppLiveTvChannels
    }

    val launchInAppTvChannel: (com.example.model.LiveSportsChannel) -> Unit = { selected ->
        val playlist = disciplineInAppTvChannels.ifEmpty { listOf(selected) }
        val startIndex = playlist.indexOfFirst { it.id == selected.id }.coerceAtLeast(0)
        val episodes = playlist.mapIndexed { idx, ch ->
            val stream = ch.streamM3u8Url ?: ch.launchUrl
            com.example.model.StreamEpisodeItem(
                index = idx,
                title = ch.name,
                variants = listOf(
                    com.example.model.StreamQualityVariant(
                        label = "Live Auto HD",
                        streamUrl = stream,
                        formatLabel = "HLS"
                    )
                )
            )
        }
        val firstStream = selected.streamM3u8Url ?: selected.launchUrl
        onLaunchMxPlayer(
            CinemaPlayerLaunchData(
                title = selected.name,
                subtitleMeta = "${selected.subtitle} • Swipe Next/Prev to switch TV",
                archiveDetailsUrl = firstStream,
                episodes = episodes,
                initialEpisodeIndex = startIndex,
                fallbackDirectUrl = firstStream,
                autoLandscape = true,
                isLiveStream = true
            )
        )
    }

    val watchMatchDirectly: (SportsMatchEntry) -> Unit = { match ->
        if (!match.inAppStreamUrl.isNullOrBlank()) {
            launchMxForMatch(match)
        } else {
            val directPlatformUrl = LiveSportsNetworkService.resolveRealPlatformForMatch(match).primaryUrl
            onOpenUrl(directPlatformUrl)
        }
    }

    val openMatchWithMode: (SportsMatchEntry, Boolean) -> Unit = { match, directWatch ->
        if (directWatch || match.status == MatchStatus.LIVE) {
            watchMatchDirectly(match)
        } else {
            mxStatusMessage = null
            openMatchInLandscape = false
            selectedMatchId = match.id
        }
    }

    val ambientColor = if (selectedCategory == SportsCategory.CRICKET) {
        ElectricCyan.copy(alpha = 0.09f)
    } else {
        Color(0xFFFF2E4C).copy(alpha = 0.11f)
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(ambientColor, Color.Transparent)
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Luxury Editorial Header
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HolidayFairyLightsStrip(
                        bulbCount = 20,
                        stripHeight = 14.dp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            if (showBackButton) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("sports_back_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                com.example.ui.components.LiveNaxoraLogo(
                                    size = 34.dp,
                                    cornerRadius = 9.dp,
                                    primaryAccent = Color(0xFFFF2E4C),
                                    secondaryAccent = ChampagneGold,
                                    contentDescription = "Naxora"
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (selectedCategory == SportsCategory.UFC) "UFC Fight Night" else "Sports Hub",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Black,
                                                fontSize = 18.sp,
                                                letterSpacing = (-0.3).sp
                                            ),
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (selectedCategory == SportsCategory.UFC) {
                                                Color(0x28FF2E4C)
                                            } else {
                                                ChampagneGold.copy(alpha = 0.14f)
                                            },
                                            border = BorderStroke(
                                                0.75.dp,
                                                if (selectedCategory == SportsCategory.UFC) {
                                                    Color(0x88FF2E4C)
                                                } else {
                                                    ChampagneGold.copy(alpha = 0.55f)
                                                }
                                            )
                                        ) {
                                            Text(
                                                text = if (selectedCategory == SportsCategory.UFC) "OCTAGON HD" else "CRICKET HD",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 8.5.sp,
                                                    letterSpacing = 0.8.sp
                                                ),
                                                color = if (selectedCategory == SportsCategory.UFC) {
                                                    Color(0xFFFF6B81)
                                                } else {
                                                    ChampagneGold
                                                },
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                            )
                                        }
                                        LivePulseBadge(
                                            label = if (liveList.isNotEmpty()) "${liveList.size} LIVE" else "${upcomingList.size} NEXT",
                                            isLive = liveList.isNotEmpty()
                                        )
                                    }
                                    Text(
                                        text = when {
                                            isSyncingLive -> "Syncing live fight card & HD streams…"
                                            syncFailed -> "Offline • Check connection and tap Sync"
                                            else -> "Merry Christmas • Live Card & HD Channels • ${sportMatches.size} events"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = if (isSyncedFromWeb && !syncFailed) VerifiedGreen else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { triggerRefresh(true) },
                            shape = RoundedCornerShape(99.dp),
                            color = Color(0xFF101218),
                            border = BorderStroke(0.85.dp, ChristmasGold.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sports_refresh_live_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (isSyncingLive) {
                                    CircularProgressIndicator(
                                        color = ChampagneGold,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(13.dp)
                                    )
                                } else {
                                    SnowflakeCrestSticker(size = 13.dp)
                                }
                                Text(
                                    text = "Sync",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ChampagneGold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Segmented Glass Switcher: Cricket vs UFC & MMA
            item {
                val cricCount = matches.count { it.discipline == SportsDiscipline.CRICKET }
                val ufcCount = matches.count { it.discipline == SportsDiscipline.UFC }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF101218),
                    border = BorderStroke(
                        0.95.dp,
                        Brush.linearGradient(
                            listOf(
                                ChristmasCrimson.copy(alpha = 0.55f),
                                ChristmasGold.copy(alpha = 0.5f),
                                ChristmasPine.copy(alpha = 0.55f)
                            )
                        )
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ChristmasSnowCapRim(
                            height = 4.dp,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SportSegmentedPill(
                                selected = selectedCategory == SportsCategory.CRICKET,
                                title = "Cricket",
                                countText = "$cricCount",
                                icon = Icons.Rounded.SportsCricket,
                                onClick = { selectedCategory = SportsCategory.CRICKET },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sports_category_cricket")
                            )
                            SportSegmentedPill(
                                selected = selectedCategory == SportsCategory.UFC,
                                title = SportsCategory.UFC.displayName,
                                countText = "$ufcCount",
                                icon = Icons.Rounded.SportsMma,
                                onClick = { selectedCategory = SportsCategory.UFC },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sports_category_ufc")
                            )
                        }
                    }
                }
            }

            // Minimal Search Bar
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF101218),
                    border = BorderStroke(
                        0.95.dp,
                        Brush.linearGradient(
                            listOf(
                                ChristmasCrimson.copy(alpha = 0.55f),
                                ChristmasGold.copy(alpha = 0.5f),
                                ChristmasPine.copy(alpha = 0.55f)
                            )
                        )
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ChristmasSnowCapRim(
                            height = 4.dp,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = ChristmasGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(9.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    val hint = if (selectedCategory == SportsCategory.CRICKET) {
                                        "Search teams, series or stadium…"
                                    } else {
                                        "Search UFC fighters, Hype FC or event…"
                                    }
                                    Text(
                                        text = hint,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontSize = 13.sp),
                                    cursorBrush = SolidColor(ChampagneGold),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("sports_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary, modifier = Modifier.size(14.dp))
                                }
                            } else {
                                SnowflakeCrestSticker(size = 15.dp)
                            }
                        }
                    }
                }
            }

            // DAZN-Style Hero Poster Carousel right at the top for immediate visual impact
            if (searchQuery.isBlank() && heroMatches.isNotEmpty()) {
                item {
                    SportsHeroCarousel(
                        heroMatches = heroMatches,
                        resolvedImages = resolvedImages,
                        nowMillis = nowMillis,
                        onWatchClick = { heroMatch ->
                            openMatchWithMode(heroMatch, true)
                        },
                        onOpenDetails = { heroMatch ->
                            openMatchWithMode(heroMatch, false)
                        }
                    )
                }
            }

            // Real In-App Live Sports TV (.m3u8) -> Plays inside app in Landscape (No Redirect)
            if (disciplineInAppTvChannels.isNotEmpty()) {
                item {
                    LiveSportsChannelsShelf(
                        title = if (selectedCategory == SportsCategory.CRICKET) {
                            "Live Cricket & Sports TV • Watch Inside App"
                        } else {
                            "Live MMA, Boxing & Fight TV • Watch Inside App"
                        },
                        channels = disciplineInAppTvChannels,
                        onSelectChannel = launchInAppTvChannel,
                        badgeRightLabel = "Plays Here (Landscape)",
                        isInAppTvShelf = true
                    )
                }
            }

            // Clean Official Match Broadcast Apps Strip (for DRM-protected events like DAZN / Hotstar / Sony LIV)
            item {
                LiveSportsChannelsShelf(
                    title = if (selectedCategory == SportsCategory.CRICKET) {
                        "Official Cricket Match Apps"
                    } else {
                        "Official Hype FC (W.tv) & UFC Apps"
                    },
                    channels = sportChannels,
                    onSelectChannel = { ch -> onOpenUrl(ch.launchUrl) },
                    badgeRightLabel = "Official Apps",
                    isInAppTvShelf = false
                )
            }

            // Loading / Error States
            if (isSyncingLive && matches.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF101218),
                        border = BorderStroke(0.65.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = ChampagneGold, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Loading Real ${selectedCategory.displayName} Schedule…", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("Fetching live scores & upcoming match timings.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            } else if (syncFailed && matches.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF101218),
                        border = BorderStroke(0.65.dp, Color(0x55FF2E4C)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Unable to Load Live Schedule", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFFFF2E4C))
                            Text("Check your internet connection and tap Retry.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Button(
                                onClick = { triggerRefresh(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF06070A)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Retry Sync", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Live Now Section (genuine live matches only)
                if (liveList.isNotEmpty()) {
                    item {
                        SectionTitleRow(
                            title = "Live ${selectedCategory.displayName} Now",
                            badgeText = "${liveList.size} Live"
                        )
                    }
                    items(liveList, key = { it.id }) { match ->
                        CompactSportsMatchCard(
                            match = match,
                            resolvedBackdropUrl = resolvedImages[match.id].orEmpty(),
                            nowMillis = nowMillis,
                            isSaved = match.id in savedMatchIds,
                            onToggleSaved = {
                                savedMatchIds = if (match.id in savedMatchIds) savedMatchIds - match.id else savedMatchIds + match.id
                            },
                            onOpenMatchCenter = {
                                openMatchWithMode(match, true)
                            },
                            onWatchInLandscape = {
                                openMatchWithMode(match, true)
                            }
                        )
                    }
                } else if (searchQuery.isBlank() && sportMatches.isNotEmpty()) {
                    item {
                        val nextMatch = upcomingList.firstOrNull()
                        val nextLabel = if (nextMatch != null) {
                            val platform = LiveSportsNetworkService.resolveRealPlatformForMatch(nextMatch)
                            "Next: ${nextMatch.title} • ${nextMatch.startTimeLabel} on ${platform.name} (${SportsCatalogRepository.formatMatchCountdown(nextMatch.startEpochMillis, nowMillis)})"
                        } else {
                            "Check upcoming fixtures & results below."
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF101218),
                            border = BorderStroke(0.65.dp, Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color(0xFFF3D42C), modifier = Modifier.size(17.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "No ${selectedCategory.displayName} match live right now",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = nextLabel,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Upcoming Horizontal Slide Shelf (DAZN editorial style)
                if (upcomingList.isNotEmpty() && searchQuery.isBlank()) {
                    item {
                        SectionTitleRow(
                            title = "Don't miss live • Upcoming",
                            badgeText = "${upcomingList.size} Scheduled"
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(upcomingList.take(10), key = { "up_slider_${it.id}" }) { match ->
                                UpcomingCompactSlideCard(
                                    match = match,
                                    resolvedBackdrop = resolvedImages[match.id].orEmpty(),
                                    nowMillis = nowMillis,
                                    onOpenMatch = {
                                        openMatchWithMode(match, false)
                                    }
                                )
                            }
                        }
                    }
                }

                // Upcoming Full Schedule List
                if (upcomingList.isNotEmpty()) {
                    item {
                        SectionTitleRow(
                            title = "${selectedCategory.displayName} Schedule",
                            badgeText = "${upcomingList.size} Fixtures"
                        )
                    }
                    items(upcomingList.take(24), key = { it.id }) { match ->
                        CompactSportsMatchCard(
                            match = match,
                            resolvedBackdropUrl = resolvedImages[match.id].orEmpty(),
                            nowMillis = nowMillis,
                            isSaved = match.id in savedMatchIds,
                            onToggleSaved = {
                                savedMatchIds = if (match.id in savedMatchIds) savedMatchIds - match.id else savedMatchIds + match.id
                            },
                            onOpenMatchCenter = {
                                openMatchWithMode(match, false)
                            },
                            onWatchInLandscape = {
                                openMatchWithMode(match, true)
                            }
                        )
                    }
                }

                // Recent Results (FINAL)
                if (finalList.isNotEmpty()) {
                    item {
                        SectionTitleRow(
                            title = "Recent Results",
                            badgeText = "${finalList.size} Completed"
                        )
                    }
                    items(finalList.take(12), key = { it.id }) { match ->
                        CompactSportsMatchCard(
                            match = match,
                            resolvedBackdropUrl = resolvedImages[match.id].orEmpty(),
                            nowMillis = nowMillis,
                            isSaved = match.id in savedMatchIds,
                            onToggleSaved = {
                                savedMatchIds = if (match.id in savedMatchIds) savedMatchIds - match.id else savedMatchIds + match.id
                            },
                            onOpenMatchCenter = {
                                openMatchWithMode(match, false)
                            },
                            onWatchInLandscape = {
                                openMatchWithMode(match, true)
                            }
                        )
                    }
                }

                if (filteredMatches.isEmpty() && searchQuery.isNotBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF101218),
                            border = BorderStroke(0.65.dp, Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("No matches found for \"$searchQuery\"", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("Try another team, fighter name or switch between Cricket and UFC & MMA.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }
        }

        // Full Match Center & Landscape Theater Overlay
        val activeMatch = effectiveMatches.firstOrNull { it.id == selectedMatchId }
        if (activeMatch != null) {
            SportsMatchCenterOverlay(
                match = activeMatch,
                resolvedBackdropUrl = resolvedImages[activeMatch.id].orEmpty(),
                nowMillis = nowMillis,
                isSaved = activeMatch.id in savedMatchIds,
                isResolvingMxStream = isResolvingMxStream,
                mxStatusMessage = mxStatusMessage,
                initialLandscape = openMatchInLandscape,
                onToggleSaved = {
                    savedMatchIds = if (activeMatch.id in savedMatchIds) savedMatchIds - activeMatch.id else savedMatchIds + activeMatch.id
                },
                onPlayInMxLandscape = { launchMxForMatch(activeMatch) },
                onOpenOfficialPortal = onOpenUrl,
                onClose = {
                    selectedMatchId = null
                    openMatchInLandscape = false
                    mxStatusMessage = null
                }
            )
        }
    }
}

@Composable
private fun SportSegmentedPill(
    selected: Boolean,
    title: String,
    countText: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Color.White else Color.Transparent,
        border = if (selected) BorderStroke(0.65.dp, Color.White) else null,
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) Color(0xFF06070A) else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 13.sp
                ),
                color = if (selected) Color(0xFF06070A) else TextSecondary,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) Color(0xFF06070A).copy(alpha = 0.12f) else Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = countText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = if (selected) Color(0xFF06070A) else TextMuted,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
