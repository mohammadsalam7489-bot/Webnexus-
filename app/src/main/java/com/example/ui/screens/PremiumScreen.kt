package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.R
import com.example.data.network.OnlineMovieSearchService
import com.example.data.network.OnlineMovieSearchState
import com.example.data.network.StreamResolveResult
import com.example.model.CinemaPlayerLaunchData
import com.example.model.OnlineMovieSearchResult
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.ui.components.GlassCard
import com.example.ui.components.MovieShowcaseCarousel
import com.example.ui.components.OnlineMovieSearchPanel
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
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
    var selectedCategory by rememberSaveable { mutableStateOf(PremiumMediaCategory.ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val searchFocusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    var onlineSearchJob by remember { mutableStateOf<Job?>(null) }
    var streamResolveJob by remember { mutableStateOf<Job?>(null) }
    var onlineSearchState by remember { mutableStateOf<OnlineMovieSearchState>(OnlineMovieSearchState.Idle) }
    var resolvingStreamTitle by remember { mutableStateOf<String?>(null) }

    val classicCount = remember(movies) { movies.count { it.isClassicPublicDomain } }
    val triggerOnlineMovieSearch: (String) -> Unit = { rawQuery ->
        val clean = rawQuery.trim()
        if (clean.length < 2) {
            onlineSearchJob?.cancel()
            onlineSearchState = OnlineMovieSearchState.Empty(
                query = clean,
                message = "Kam se kam 2 letters likh kar Online Search dabayein (e.g., Charade, Mayabazar, Awaara, Sherlock Holmes)."
            )
        } else {
            onlineSearchJob?.cancel()
            onlineSearchState = OnlineMovieSearchState.Loading(clean)
            onlineSearchJob = coroutineScope.launch {
                onlineSearchState = OnlineMovieSearchService.searchLegalMoviesOnline(clean)
            }
        }
    }

    val launchOnlinePlayerForClassic: (PremiumMovieEntry) -> Unit = { movie ->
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

    val launchOnlinePlayerForSearchResult: (OnlineMovieSearchResult) -> Unit = { item ->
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

    val filteredMovies = remember(movies, selectedCategory, searchQuery) {
        val catFiltered = when (selectedCategory) {
            PremiumMediaCategory.ALL -> movies
            PremiumMediaCategory.CLASSICS -> movies.filter { it.isClassicPublicDomain || it.category == PremiumMediaCategory.CLASSICS }
            PremiumMediaCategory.UPCOMING -> movies.filter { it.isUpcoming }
            else -> movies.filter { it.category == selectedCategory }
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            catFiltered
        } else {
            catFiltered.filter { item ->
                item.title.lowercase().contains(q) ||
                    item.category.label.lowercase().contains(q) ||
                    item.genre.lowercase().contains(q) ||
                    item.languages.any { it.lowercase().contains(q) } ||
                    item.features.any { it.lowercase().contains(q) }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Free Cinema Hero Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, OfficialGold.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_banner_premium_1796808477884),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.32f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xBB050914),
                                        Color(0xEE0B1122)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(OfficialGoldBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = "Premium Cinema Hub",
                                        tint = OfficialGold,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "WebNexus Free Cinema",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${movies.size} Titles • $classicCount Legal Pre-2026 Classics",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = VerifiedGreen
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = onRefreshPosters,
                                    enabled = !isFetchingPosters,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MidnightSurfaceHigh.copy(alpha = 0.85f))
                                        .border(1.dp, ElectricCyan.copy(alpha = 0.35f), CircleShape)
                                        .testTag("premium_refresh_posters_icon")
                                ) {
                                    if (isFetchingPosters) {
                                        CircularProgressIndicator(
                                            color = ElectricCyan,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Fetch online movie posters",
                                            tint = ElectricCyan
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { searchFocusRequester.requestFocus() },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MidnightSurfaceHigh.copy(alpha = 0.85f))
                                        .border(1.dp, OfficialGold.copy(alpha = 0.35f), CircleShape)
                                        .testTag("premium_header_search_icon")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search movies",
                                        tint = OfficialGold
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = VerifiedGreenBg,
                            border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = VerifiedGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isFetchingPosters) {
                                        "Searching internet for real movie posters by title…"
                                    } else {
                                        "Pre-2026 Non-Pirated Classics + Live Online Legal Movie Search"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VerifiedGreen
                                )
                            }
                        }
                    }
                }
            }

            // 1b. Trending & Upcoming Auto-Slide Poster Carousel (Swipe back/forward enabled)
            item {
                MovieShowcaseCarousel(
                    movies = movies,
                    resolvedPosterUrls = resolvedPosterUrls,
                    onOpenMovie = { movie ->
                        if (movie.isClassicPublicDomain) {
                            launchOnlinePlayerForClassic(movie)
                        } else {
                            onOpenMovieUrl(movie.directRedirectUrl)
                        }
                    },
                    onUpcomingClick = onUpcomingMovieClick
                )
            }

            // 2. Movie Search Bar (Local Filter + Live Legal Online Search)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (searchQuery.isNotBlank()) OfficialGold.copy(alpha = 0.6f) else MidnightBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search movies icon",
                                tint = OfficialGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search Awaara, Mughal-e-Azam or search online…",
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
                                    cursorBrush = SolidColor(OfficialGold),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = { triggerOnlineMovieSearch(searchQuery) }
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
                                        .size(40.dp)
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear movie search",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Button(
                                onClick = { triggerOnlineMovieSearch(searchQuery) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OfficialGold,
                                    contentColor = TextOnAccent
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("premium_search_online_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Online",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    // Quick Legal Pre-2026 Classics & World Archive Search Pills (Bollywood, South, Hollywood, Series)
                    val quickClassicSearches = remember {
                        listOf(
                            "Charade 1963",
                            "Mayabazar 1957",
                            "Awaara 1951",
                            "Mughal-e-Azam",
                            "Sherlock Holmes 1954",
                            "Flash Gordon 1936",
                            "Pathala Bhairavi",
                            "House on Haunted Hill",
                            "Charlie Chaplin"
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickClassicSearches) { pill ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightSurfaceHigh,
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        searchQuery = pill
                                        triggerOnlineMovieSearch(pill)
                                    }
                                    .testTag("classic_search_pill_${pill.lowercase().replace(' ', '_')}")
                            ) {
                                Text(
                                    text = pill,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (onlineSearchState !is OnlineMovieSearchState.Idle) {
                item {
                    OnlineMovieSearchPanel(
                        searchState = onlineSearchState,
                        onDismissSearch = {
                            onlineSearchJob?.cancel()
                            onlineSearchState = OnlineMovieSearchState.Idle
                        },
                        onWatchOnline = launchOnlinePlayerForSearchResult,
                        onOpenUrl = onOpenMovieUrl
                    )
                }
            }

            // 3. Category Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PremiumMediaCategory.entries) { cat ->
                        val isSelected = selectedCategory == cat
                        val count = when (cat) {
                            PremiumMediaCategory.ALL -> movies.size
                            PremiumMediaCategory.CLASSICS -> movies.count { it.isClassicPublicDomain || it.category == PremiumMediaCategory.CLASSICS }
                            PremiumMediaCategory.UPCOMING -> movies.count { it.isUpcoming }
                            else -> movies.count { it.category == cat }
                        }
                        val activeColor = if (cat == PremiumMediaCategory.UPCOMING) ElectricCyan else OfficialGold
                        val activeBg = if (cat == PremiumMediaCategory.UPCOMING) ElectricCyanContainer else OfficialGoldBg
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    text = "${cat.label} ($count)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = activeBg,
                                selectedLabelColor = activeColor,
                                containerColor = MidnightSurfaceElevated,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MidnightBorder,
                                selectedBorderColor = activeColor.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("premium_filter_${cat.id}")
                        )
                    }
                }
            }

            // 4. Movie List Count Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategory == PremiumMediaCategory.ALL) {
                            "All Movies & Series (${filteredMovies.size})"
                        } else {
                            "${selectedCategory.label} (${filteredMovies.size})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = when (selectedCategory) {
                            PremiumMediaCategory.UPCOMING -> "Releasing Soon • Locked"
                            PremiumMediaCategory.CLASSICS -> "Non-Pirated Public Domain"
                            else -> "Tap Poster to Open"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = when (selectedCategory) {
                            PremiumMediaCategory.UPCOMING -> ElectricCyan
                            PremiumMediaCategory.CLASSICS -> VerifiedGreen
                            else -> OfficialGold
                        }
                    )
                }
            }

            // 5. Movie Poster Cards + Features below (Direct Redirect on Tap, Upcoming Locked)
            if (filteredMovies.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Movie,
                                contentDescription = null,
                                tint = OfficialGold,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No matching movies or series",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Use the Online button above to search free legal Archive.org movies, or clear your filter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (searchQuery.trim().length >= 2) {
                                    Button(
                                        onClick = { triggerOnlineMovieSearch(searchQuery) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = OfficialGold,
                                            contentColor = TextOnAccent
                                        ),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Public,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Search Online")
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        selectedCategory = PremiumMediaCategory.ALL
                                        searchQuery = ""
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Show All", color = ElectricCyan)
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredMovies, key = { it.id }) { movie ->
                    MovieFeaturePosterCard(
                        movie = movie,
                        onlinePosterUrl = resolvedPosterUrls[movie.id],
                        onImageOrCardClick = {
                            when {
                                movie.isUpcoming || movie.directRedirectUrl.isBlank() -> onUpcomingMovieClick(movie)
                                movie.isClassicPublicDomain -> launchOnlinePlayerForClassic(movie)
                                else -> onOpenMovieUrl(movie.directRedirectUrl)
                            }
                        },
                        onOpenArchiveOrExternal = {
                            if (movie.directRedirectUrl.isNotBlank()) {
                                onOpenMovieUrl(movie.directRedirectUrl)
                            }
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        resolvingStreamTitle?.let { title ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA040814))
                    .clickable(enabled = true) {},
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .widthIn(max = 340.dp)
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = OfficialGold, strokeWidth = 3.dp)
                        Text(
                            text = "Opening MX Cinema Player…",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Loading online stream & quality tracks for \"$title\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        TextButton(
                            onClick = {
                                streamResolveJob?.cancel()
                                resolvingStreamTitle = null
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Cancel", color = ElectricCyan)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovieFeaturePosterCard(
    movie: PremiumMovieEntry,
    onlinePosterUrl: String?,
    onImageOrCardClick: () -> Unit,
    onOpenArchiveOrExternal: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val remotePainter = if (!movie.hasOriginalPosterArtwork && !onlinePosterUrl.isNullOrBlank()) {
        rememberAsyncImagePainter(
            model = ImageRequest.Builder(context)
                .data(onlinePosterUrl)
                .addHeader(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .crossfade(true)
                .build()
        )
    } else {
        null
    }
    val hasLoadedOnlinePoster = remotePainter?.state is AsyncImagePainter.State.Success
    val isLockedUpcoming = movie.isUpcoming || movie.directRedirectUrl.isBlank()
    val cardAccent = if (isLockedUpcoming) ElectricCyan else OfficialGold

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MidnightSurfaceElevated,
        border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("premium_movie_card_${movie.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Clickable 16:9 Movie Poster Image (opens direct link for released; shows release lock notice for upcoming)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clickable(onClick = onImageOrCardClick)
                    .testTag("premium_movie_image_${movie.id}")
            ) {
                // Base cinema backdrop (shown while loading or if offline)
                if (!hasLoadedOnlinePoster) {
                    Image(
                        painter = painterResource(id = movie.posterResId),
                        contentDescription = if (isLockedUpcoming) {
                            "${movie.title} upcoming release ${movie.upcomingReleaseDate}"
                        } else {
                            "${movie.title} poster — tap to open link"
                        },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Loaded real internet poster: soft full-bleed ambience + crisp centered poster
                if (remotePainter != null) {
                    Image(
                        painter = remotePainter,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.32f)
                    )
                    Image(
                        painter = remotePainter,
                        contentDescription = "${movie.title} online movie poster",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 4.dp)
                    )
                }

                // Dark cinema vignette for legibility
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = if (movie.hasOriginalPosterArtwork || hasLoadedOnlinePoster) {
                                    listOf(
                                        Color(0x33050914),
                                        Color.Transparent,
                                        Color(0xDC050914)
                                    )
                                } else {
                                    listOf(
                                        Color(0x66050914),
                                        Color(0x99050914),
                                        Color(0xE6050914)
                                    )
                                }
                            )
                        )
                )

                // Top-left category/release badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = cardAccent,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = movie.releaseBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextOnAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Top-right Tap Image / Release Lock badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCC050914),
                    border = BorderStroke(
                        1.dp,
                        if (isLockedUpcoming) ElectricCyan.copy(alpha = 0.65f) else VerifiedGreen.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isLockedUpcoming) Icons.Rounded.Lock else Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = if (isLockedUpcoming) ElectricCyan else VerifiedGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isLockedUpcoming) "Releases Soon" else "Tap Image",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isLockedUpcoming) ElectricCyan else VerifiedGreen
                        )
                    }
                }

                if (!movie.hasOriginalPosterArtwork && !hasLoadedOnlinePoster) {
                    // Bold Cinematic Movie-Name Title Art right on the poster image while loading/fallback
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = movie.title.uppercase(),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.4.sp,
                                shadow = Shadow(
                                    color = Color(0xEE000000),
                                    offset = Offset(0f, 4f),
                                    blurRadius = 14f
                                )
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xB3050914),
                            border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = if (isLockedUpcoming) {
                                    "RELEASING ${movie.upcomingReleaseDate.uppercase()} • ${movie.genre}"
                                } else {
                                    "${movie.category.label.uppercase()} • ${movie.releaseYear} • ${movie.genre}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = cardAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                } else {
                    // Bottom title overlay when custom or live internet poster is displayed
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = movie.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isLockedUpcoming) {
                                "Releasing ${movie.upcomingReleaseDate} • ${movie.genre}"
                            } else {
                                "${movie.category.label} • ${movie.genre}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = cardAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Features section below the image
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${movie.title} • Features",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isLockedUpcoming) ElectricCyanContainer else VerifiedGreenBg
                    ) {
                        Text(
                            text = if (isLockedUpcoming) movie.upcomingReleaseDate else "100% Free",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isLockedUpcoming) ElectricCyan else VerifiedGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Audio & Quality pills
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ElectricCyanContainer,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = movie.languages.joinToString(" • "),
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = OfficialGoldBg,
                        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HighQuality,
                                contentDescription = null,
                                tint = OfficialGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = movie.qualityOptions.joinToString(" / "),
                                style = MaterialTheme.typography.labelSmall,
                                color = OfficialGold
                            )
                        }
                    }
                }

                HorizontalDivider(color = MidnightBorder)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    movie.features.forEach { feature ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = VerifiedGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = feature,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                if (isLockedUpcoming) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurfaceHigh,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onImageOrCardClick)
                            .testTag("upcoming_locked_movie_${movie.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Releasing ${movie.upcomingReleaseDate} • Download Locked",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = ElectricCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onImageOrCardClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (movie.isClassicPublicDomain) VerifiedGreen else OfficialGold,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_movie_link_${movie.id}")
                        ) {
                            Icon(
                                imageVector = if (movie.isClassicPublicDomain) {
                                    Icons.Rounded.PlayArrow
                                } else {
                                    Icons.AutoMirrored.Rounded.OpenInNew
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (movie.isClassicPublicDomain) {
                                    "Watch Online (MX Player)"
                                } else {
                                    "Open ${movie.title}"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (movie.isClassicPublicDomain) {
                            OutlinedButton(
                                onClick = onOpenArchiveOrExternal,
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("find_classic_mp4_${movie.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Open Archive / Download",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = ElectricCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
