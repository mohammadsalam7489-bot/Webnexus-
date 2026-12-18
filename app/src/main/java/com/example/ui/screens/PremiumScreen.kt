package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Movie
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CinemaUserPrefsStore
import com.example.data.local.ContinueWatchingEntry
import com.example.data.network.OnlineMovieSearchService
import com.example.data.network.OnlineMovieSearchState
import com.example.data.network.StreamResolveResult
import com.example.model.CinemaPlayerLaunchData
import com.example.model.OnlineMovieSearchResult
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.ui.components.AddCustomMovieLinkDialog
import com.example.ui.components.ChristmasFestiveBadgePill
import com.example.ui.components.ChristmasSnowCapRim
import com.example.ui.components.HolidayFairyLightsStrip
import com.example.ui.components.MovieShowcaseCarousel
import com.example.ui.components.NetflixContinueWatchingShelf
import com.example.ui.components.NetflixMovieDetailSheet
import com.example.ui.components.NetflixShelfSection
import com.example.ui.components.NetflixUnifiedCatalogRowCard
import com.example.ui.components.OnlineMovieSearchPanel
import com.example.ui.components.SnowflakeCrestSticker
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.NetflixRedBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PremiumScreen(
    movies: List<PremiumMovieEntry>,
    resolvedPosterUrls: Map<String, String> = emptyMap(),
    isFetchingPosters: Boolean = false,
    onRefreshPosters: () -> Unit = {},
    onOpenMovieUrl: (String) -> Unit,
    onLaunchInAppPlayer: (CinemaPlayerLaunchData) -> Unit = {},
    onShowCinemaMessage: (String) -> Unit = {},
    onUpcomingMovieClick: (PremiumMovieEntry) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefsStore = remember(context) { CinemaUserPrefsStore(context) }

    var myListIds by remember { mutableStateOf(prefsStore.loadMyListIds()) }
    var continueWatching by remember { mutableStateOf(prefsStore.loadContinueWatching()) }
    var customLinks by remember { mutableStateOf(prefsStore.loadCustomMovies()) }

    val combinedCatalog = remember(movies, customLinks) {
        customLinks + movies
    }

    var selectedCategory by rememberSaveable { mutableStateOf(PremiumMediaCategory.ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }
    var showAddLinkDialog by rememberSaveable { mutableStateOf(false) }
    var selectedDetailMovie by remember { mutableStateOf<PremiumMovieEntry?>(null) }

    val searchFocusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    var onlineSearchJob by remember { mutableStateOf<Job?>(null) }
    var streamResolveJob by remember { mutableStateOf<Job?>(null) }
    var onlineSearchState by remember { mutableStateOf<OnlineMovieSearchState>(OnlineMovieSearchState.Idle) }
    var resolvingStreamTitle by remember { mutableStateOf<String?>(null) }

    // Unified automatic online search when typing >= 2 characters
    LaunchedEffect(searchQuery) {
        val clean = searchQuery.trim()
        if (clean.length < 2) {
            onlineSearchJob?.cancel()
            onlineSearchState = OnlineMovieSearchState.Idle
        } else {
            delay(420L)
            onlineSearchJob?.cancel()
            onlineSearchState = OnlineMovieSearchState.Loading(clean)
            onlineSearchJob = coroutineScope.launch {
                onlineSearchState = OnlineMovieSearchService.searchLegalMoviesOnline(clean)
            }
        }
    }

    val recordAndPlayMovie: (PremiumMovieEntry) -> Unit = { movie ->
        when {
            movie.isUpcoming || movie.directRedirectUrl.isBlank() -> onUpcomingMovieClick(movie)
            movie.isClassicPublicDomain -> {
                continueWatching = prefsStore.recordWatched(
                    ContinueWatchingEntry(
                        id = movie.id,
                        title = movie.title,
                        subtitle = "${movie.releaseYear} • ${movie.genre}",
                        targetUrl = movie.directRedirectUrl,
                        posterUrl = resolvedPosterUrls[movie.id],
                        isPlayableInApp = true,
                        lastWatchedAtMs = System.currentTimeMillis()
                    )
                )
                streamResolveJob?.cancel()
                resolvingStreamTitle = movie.title
                streamResolveJob = coroutineScope.launch {
                    val res = OnlineMovieSearchService.resolveStreamForInAppPlayer(
                        title = movie.title,
                        subtitleMeta = "${movie.releaseYear} • ${movie.genre}",
                        targetUrl = movie.directRedirectUrl,
                        searchFallbackQuery = "${movie.title} ${movie.releaseYear}"
                    )
                    resolvingStreamTitle = null
                    when (res) {
                        is StreamResolveResult.Ready -> onLaunchInAppPlayer(res.launchData)
                        is StreamResolveResult.Unavailable -> {
                            onShowCinemaMessage(res.message)
                            onOpenMovieUrl(res.fallbackUrl)
                        }
                    }
                }
            }
            else -> {
                continueWatching = prefsStore.recordWatched(
                    ContinueWatchingEntry(
                        id = movie.id,
                        title = movie.title,
                        subtitle = "${movie.releaseYear} • ${movie.category.label}",
                        targetUrl = movie.directRedirectUrl,
                        posterUrl = resolvedPosterUrls[movie.id],
                        isPlayableInApp = false,
                        lastWatchedAtMs = System.currentTimeMillis()
                    )
                )
                onOpenMovieUrl(movie.directRedirectUrl)
            }
        }
    }

    val launchOnlinePlayerForSearchResult: (OnlineMovieSearchResult) -> Unit = { item ->
        continueWatching = prefsStore.recordWatched(
            ContinueWatchingEntry(
                id = "online_${item.id}",
                title = item.title,
                subtitle = "${item.year} • ${item.qualityLabel}",
                targetUrl = item.directMp4DownloadUrl ?: item.archiveDetailsUrl,
                posterUrl = item.posterUrl,
                isPlayableInApp = true,
                lastWatchedAtMs = System.currentTimeMillis()
            )
        )
        streamResolveJob?.cancel()
        resolvingStreamTitle = item.title
        streamResolveJob = coroutineScope.launch {
            val preferredUrl = item.directMp4DownloadUrl ?: item.archiveDetailsUrl
            val res = OnlineMovieSearchService.resolveStreamForInAppPlayer(
                title = item.title,
                subtitleMeta = "${item.year} • ${item.creatorOrDirector}",
                targetUrl = preferredUrl,
                searchFallbackQuery = item.title
            )
            resolvingStreamTitle = null
            when (res) {
                is StreamResolveResult.Ready -> onLaunchInAppPlayer(res.launchData)
                is StreamResolveResult.Unavailable -> {
                    onShowCinemaMessage(res.message)
                    onOpenMovieUrl(res.fallbackUrl)
                }
            }
        }
    }

    val resumeContinueWatching: (ContinueWatchingEntry) -> Unit = { entry ->
        if (entry.isPlayableInApp) {
            streamResolveJob?.cancel()
            resolvingStreamTitle = entry.title
            streamResolveJob = coroutineScope.launch {
                val res = OnlineMovieSearchService.resolveStreamForInAppPlayer(
                    title = entry.title,
                    subtitleMeta = entry.subtitle,
                    targetUrl = entry.targetUrl,
                    searchFallbackQuery = entry.title
                )
                resolvingStreamTitle = null
                when (res) {
                    is StreamResolveResult.Ready -> onLaunchInAppPlayer(res.launchData)
                    is StreamResolveResult.Unavailable -> {
                        onShowCinemaMessage(res.message)
                        onOpenMovieUrl(res.fallbackUrl)
                    }
                }
            }
        } else {
            onOpenMovieUrl(entry.targetUrl)
        }
    }

    // Unified catalog match ignores narrow category filter when actively searching so ALL saved + curated links appear!
    val searchMatchedCatalogMovies = remember(combinedCatalog, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) {
            emptyList()
        } else {
            combinedCatalog.filter { item ->
                item.title.lowercase().contains(q) ||
                    item.category.label.lowercase().contains(q) ||
                    item.genre.lowercase().contains(q) ||
                    item.releaseYear.lowercase().contains(q) ||
                    item.languages.any { it.lowercase().contains(q) }
            }
        }
    }

    val categoryFilteredMovies = remember(combinedCatalog, selectedCategory) {
        when (selectedCategory) {
            PremiumMediaCategory.ALL -> combinedCatalog
            PremiumMediaCategory.CLASSICS -> combinedCatalog.filter {
                it.isClassicPublicDomain || it.category == PremiumMediaCategory.CLASSICS
            }
            PremiumMediaCategory.UPCOMING -> combinedCatalog.filter { it.isUpcoming }
            else -> combinedCatalog.filter { it.category == selectedCategory }
        }
    }

    val isSearching = searchQuery.trim().isNotEmpty()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Minimal Netflix-style Top Header Bar
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            com.example.ui.components.LiveNaxoraLogo(
                                size = 36.dp,
                                cornerRadius = 10.dp,
                                primaryAccent = ChampagneGold,
                                secondaryAccent = NetflixRed,
                                contentDescription = "Naxora Movies"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Naxora Movies",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = TextPrimary
                                )
                                ChristmasFestiveBadgePill(label = "XMAS CINEMA")
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { showAddLinkDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("cinema_add_link_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddLink,
                                    contentDescription = "Save custom movie link",
                                    tint = ChristmasGold
                                )
                            }

                            IconButton(
                                onClick = onRefreshPosters,
                                enabled = !isFetchingPosters,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("premium_refresh_posters_icon")
                            ) {
                                if (isFetchingPosters) {
                                    CircularProgressIndicator(
                                        color = NetflixRed,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Refresh posters",
                                        tint = Color.White
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    isSearchExpanded = true
                                    searchFocusRequester.requestFocus()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("premium_header_search_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search movies",
                                    tint = if (isSearchExpanded) NetflixRed else Color.White
                                )
                            }
                        }
                    }

                    // Always-accessible sleek Netflix search bar with Christmas frost & border
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CinemaCardSurface,
                        border = BorderStroke(
                            1.1.dp,
                            Brush.linearGradient(
                                listOf(
                                    if (searchQuery.isNotBlank()) ChristmasCrimson else ChristmasCrimson.copy(alpha = 0.55f),
                                    ChristmasGold.copy(alpha = if (searchQuery.isNotBlank()) 0.9f else 0.5f),
                                    ChristmasPine.copy(alpha = 0.6f)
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = ChristmasGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search any movie, link or Hindi title…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                        cursorBrush = SolidColor(NetflixRed),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(
                                            onSearch = {
                                                val clean = searchQuery.trim()
                                                if (clean.length >= 2) {
                                                    onlineSearchJob?.cancel()
                                                    onlineSearchState = OnlineMovieSearchState.Loading(clean)
                                                    onlineSearchJob = coroutineScope.launch {
                                                        onlineSearchState = OnlineMovieSearchService.searchLegalMoviesOnline(clean)
                                                    }
                                                }
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(searchFocusRequester)
                                            .testTag("premium_search_input")
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            searchQuery = ""
                                            onlineSearchJob?.cancel()
                                            onlineSearchState = OnlineMovieSearchState.Idle
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("clear_movie_search_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear search",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    SnowflakeCrestSticker(size = 16.dp)
                                }
                            }
                        }
                    }

                    // Minimal Netflix Category Pills
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PremiumMediaCategory.entries) { cat ->
                            val isSelected = selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = cat },
                                leadingIcon = if (isSelected) {
                                    { SnowflakeCrestSticker(size = 14.dp, tint = ChristmasCrimson) }
                                } else {
                                    null
                                },
                                label = {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color.White,
                                    selectedLabelColor = Color.Black,
                                    containerColor = CinemaCardSurface,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = ChristmasGold.copy(alpha = 0.25f),
                                    selectedBorderColor = ChristmasGold
                                ),
                                modifier = Modifier.testTag("premium_filter_${cat.id}")
                            )
                        }
                    }
                }
            }

            if (isSearching) {
                // === UNIFIED SEARCH VIEW (Saved/Curated Links + Live Online Search Results) ===
                if (searchMatchedCatalogMovies.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Catalog & Saved Links (${searchMatchedCatalogMovies.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            searchMatchedCatalogMovies.forEach { movie ->
                                NetflixUnifiedCatalogRowCard(
                                    movie = movie,
                                    onlinePosterUrl = resolvedPosterUrls[movie.id],
                                    isInMyList = movie.id in myListIds,
                                    onPlayClick = { recordAndPlayMovie(movie) },
                                    onToggleMyList = { myListIds = prefsStore.toggleMyList(movie.id) },
                                    onOpenDetails = { selectedDetailMovie = movie }
                                )
                            }
                        }
                    }
                }

                if (onlineSearchState !is OnlineMovieSearchState.Idle) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                            OnlineMovieSearchPanel(
                                searchState = onlineSearchState,
                                myListIds = myListIds,
                                onToggleMyList = { item -> myListIds = prefsStore.toggleMyList("online_${item.id}") },
                                onDismissSearch = {
                                    onlineSearchJob?.cancel()
                                    onlineSearchState = OnlineMovieSearchState.Idle
                                },
                                onWatchOnline = launchOnlinePlayerForSearchResult,
                                onOpenUrl = onOpenMovieUrl
                            )
                        }
                    }
                }

                if (searchMatchedCatalogMovies.isEmpty() &&
                    onlineSearchState is OnlineMovieSearchState.Empty
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Movie,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No exact match for \"$searchQuery\"",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            TextButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Browse All Titles", color = NetflixRed)
                            }
                        }
                    }
                }
            } else {
                // === NETFLIX BROWSE MODE: Hero Spotlight + Continue Watching + Horizontal Poster Shelves ===
                item {
                    Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                        MovieShowcaseCarousel(
                            movies = categoryFilteredMovies,
                            resolvedPosterUrls = resolvedPosterUrls,
                            myListIds = myListIds,
                            onOpenMovie = recordAndPlayMovie,
                            onUpcomingClick = onUpcomingMovieClick,
                            onToggleMyList = { movie ->
                                myListIds = prefsStore.toggleMyList(movie.id)
                            },
                            onShowDetails = { movie -> selectedDetailMovie = movie }
                        )
                    }
                }

                if (selectedCategory == PremiumMediaCategory.ALL && continueWatching.isNotEmpty()) {
                    item {
                        NetflixContinueWatchingShelf(
                            items = continueWatching,
                            onItemClick = resumeContinueWatching
                        )
                    }
                }

                if (selectedCategory == PremiumMediaCategory.ALL && myListIds.isNotEmpty()) {
                    val savedCatalog = combinedCatalog.filter { it.id in myListIds }
                    if (savedCatalog.isNotEmpty()) {
                        item {
                            NetflixShelfSection(
                                title = "My List",
                                movies = savedCatalog,
                                resolvedPosterUrls = resolvedPosterUrls,
                                onMovieClick = { selectedDetailMovie = it }
                            )
                        }
                    }
                }

                if (selectedCategory == PremiumMediaCategory.ALL && customLinks.isNotEmpty()) {
                    item {
                        NetflixShelfSection(
                            title = "My Added Links",
                            movies = customLinks,
                            resolvedPosterUrls = resolvedPosterUrls,
                            onMovieClick = { selectedDetailMovie = it }
                        )
                    }
                }

                if (selectedCategory == PremiumMediaCategory.ALL) {
                    val trending = combinedCatalog.filter { it.isTrending && !it.isUpcoming }
                    val bollywood = combinedCatalog.filter {
                        it.category == PremiumMediaCategory.BOLLYWOOD && !it.isUpcoming
                    }
                    val south = combinedCatalog.filter {
                        it.category == PremiumMediaCategory.SOUTH && !it.isUpcoming
                    }
                    val hollywood = combinedCatalog.filter {
                        it.category == PremiumMediaCategory.HOLLYWOOD && !it.isUpcoming
                    }
                    val series = combinedCatalog.filter {
                        it.category == PremiumMediaCategory.SERIES && !it.isUpcoming
                    }
                    val classics = combinedCatalog.filter { it.isClassicPublicDomain }
                    val upcoming = combinedCatalog.filter { it.isUpcoming }

                    if (trending.isNotEmpty()) {
                        item {
                            NetflixShelfSection(
                                title = "Trending Now",
                                movies = trending,
                                resolvedPosterUrls = resolvedPosterUrls,
                                onMovieClick = { selectedDetailMovie = it }
                            )
                        }
                    }
                    if (bollywood.isNotEmpty()) {
                        item {
                            NetflixShelfSection(
                                title = "Bollywood",
                                movies = bollywood,
                                resolvedPosterUrls = resolvedPosterUrls,
                                onMovieClick = { selectedDetailMovie = it }
                            )
                        }
                    }
                    if (south.isNotEmpty()) {
                        item {
                            NetflixShelfSection(
                                title = "South Indian Cinema",
                                movies = south,
                                resolvedPosterUrls = resolvedPosterUrls,
                                onMovieClick = { selectedDetailMovie = it }
                            )
                        }
                    }
                    if (hollywood.isNotEmpty()) {
                        item {
                            NetflixShelfSection(
                                title = "Hollywood",
                                movies = hollywood,
                                resolvedPosterUrls = resolvedPosterUrls,
                                onMovieClick = { selectedDetailMovie = it }
                            )
                        }
                    }
                    if (series.isNotEmpty()) {
                        item {
                            NetflixShelfSection(
                                title = "Series",
                                movies = series,
                                resolvedPosterUrls = resolvedPosterUrls,
                                onMovieClick = { selectedDetailMovie = it }
                            )
                        }
                    }
                    if (classics.isNotEmpty()) {
                        item {
                            NetflixShelfSection(
                                title = "Playable Online Stream Library",
                                movies = classics,
                                resolvedPosterUrls = resolvedPosterUrls,
                                onMovieClick = { selectedDetailMovie = it }
                            )
                        }
                    }
                    if (upcoming.isNotEmpty()) {
                        item {
                            NetflixShelfSection(
                                title = "Coming Soon",
                                movies = upcoming,
                                resolvedPosterUrls = resolvedPosterUrls,
                                onMovieClick = { selectedDetailMovie = it }
                            )
                        }
                    }
                } else {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${selectedCategory.label} (${categoryFilteredMovies.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            categoryFilteredMovies.forEach { movie ->
                                NetflixUnifiedCatalogRowCard(
                                    movie = movie,
                                    onlinePosterUrl = resolvedPosterUrls[movie.id],
                                    isInMyList = movie.id in myListIds,
                                    onPlayClick = { recordAndPlayMovie(movie) },
                                    onToggleMyList = { myListIds = prefsStore.toggleMyList(movie.id) },
                                    onOpenDetails = { selectedDetailMovie = movie }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Loading overlay while resolving direct HD stream for in-app player
        resolvingStreamTitle?.let { title ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBA04060B))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CinemaCardSurface,
                    border = BorderStroke(1.dp, NetflixRed.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = NetflixRed, strokeWidth = 3.dp)
                        Text(
                            text = "Loading \"$title\"…",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        TextButton(
                            onClick = {
                                streamResolveJob?.cancel()
                                resolvingStreamTitle = null
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Cancel", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    selectedDetailMovie?.let { detailMovie ->
        val isCustom = detailMovie.id.startsWith("custom_")
        NetflixMovieDetailSheet(
            movie = detailMovie,
            onlinePosterUrl = resolvedPosterUrls[detailMovie.id],
            isInMyList = detailMovie.id in myListIds,
            isCustomLink = isCustom,
            onDismiss = { selectedDetailMovie = null },
            onPlay = { recordAndPlayMovie(detailMovie) },
            onOpenInBrowser = { onOpenMovieUrl(detailMovie.directRedirectUrl) },
            onToggleMyList = { myListIds = prefsStore.toggleMyList(detailMovie.id) },
            onDeleteCustomLink = if (isCustom) {
                {
                    customLinks = prefsStore.removeCustomMovieLink(detailMovie.id)
                    onShowCinemaMessage("Removed saved link")
                }
            } else {
                null
            }
        )
    }

    if (showAddLinkDialog) {
        AddCustomMovieLinkDialog(
            onDismiss = { showAddLinkDialog = false },
            onSave = { title, url, lang, cat ->
                customLinks = prefsStore.addCustomMovieLink(
                    title = title,
                    url = url,
                    language = lang,
                    category = cat
                )
                showAddLinkDialog = false
                onShowCinemaMessage("Saved \"$title\" to Cinema")
            }
        )
    }
}
