package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.model.PremiumMovieEntry
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

@Composable
fun MovieShowcaseCarousel(
    movies: List<PremiumMovieEntry>,
    resolvedPosterUrls: Map<String, String> = emptyMap(),
    myListIds: Set<String> = emptySet(),
    onOpenMovie: (PremiumMovieEntry) -> Unit,
    onUpcomingClick: (PremiumMovieEntry) -> Unit,
    onToggleMyList: (PremiumMovieEntry) -> Unit = {},
    onShowDetails: (PremiumMovieEntry) -> Unit = onOpenMovie,
    modifier: Modifier = Modifier
) {
    val showcaseSlides = remember(movies) {
        buildShowcaseSlides(movies)
    }

    if (showcaseSlides.isEmpty()) return

    val totalSlides = showcaseSlides.size

    key(totalSlides) {
        val virtualPageCount = if (totalSlides <= 1) totalSlides else totalSlides * 400
        val startPage = if (totalSlides <= 1) 0 else (virtualPageCount / 2) - ((virtualPageCount / 2) % totalSlides)
        val pagerState = rememberPagerState(
            initialPage = startPage,
            pageCount = { virtualPageCount }
        )
        val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
        var pauseUntilMs by remember { mutableLongStateOf(0L) }

        LaunchedEffect(isDragged) {
            if (isDragged) {
                pauseUntilMs = System.currentTimeMillis() + 5500L
            }
        }

        LaunchedEffect(totalSlides) {
            if (totalSlides <= 1) return@LaunchedEffect
            var elapsedSinceSlide = 0L
            while (true) {
                delay(250L)
                val now = System.currentTimeMillis()
                if (isDragged || pagerState.isScrollInProgress || now < pauseUntilMs) {
                    elapsedSinceSlide = if (now < pauseUntilMs) 1600L else 0L
                    continue
                }
                elapsedSinceSlide += 250L
                if (elapsedSinceSlide >= 3800L) {
                    elapsedSinceSlide = 0L
                    val nextPage = pagerState.currentPage + 1
                    if (nextPage >= virtualPageCount - 2) {
                        val realIdx = pagerState.currentPage.mod(totalSlides)
                        pagerState.scrollToPage(startPage + realIdx)
                    } else {
                        pagerState.animateScrollToPage(
                            page = nextPage,
                            animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
                        )
                    }
                }
            }
        }

        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = totalSlides > 1,
                beyondViewportPageCount = 1,
                pageSpacing = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("movie_showcase_carousel")
            ) { page ->
                val movie = showcaseSlides[page.mod(totalSlides)]
                val pageOffset = (
                    (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    ).absoluteValue.coerceIn(0f, 1f)
                val cardScale = 1f - (0.03f * pageOffset)
                val cardAlpha = 1f - (0.2f * pageOffset)

                NetflixHeroSpotlightCard(
                    movie = movie,
                    onlinePosterUrl = resolvedPosterUrls[movie.id],
                    isInMyList = movie.id in myListIds,
                    onPlayClick = {
                        if (movie.isUpcoming || movie.directRedirectUrl.isBlank()) {
                            onUpcomingClick(movie)
                        } else {
                            onOpenMovie(movie)
                        }
                    },
                    onToggleMyList = { onToggleMyList(movie) },
                    onDetailsClick = { onShowDetails(movie) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            alpha = cardAlpha
                        }
                )
            }

            if (totalSlides > 1) {
                val activeDot = pagerState.currentPage.mod(totalSlides)
                val visibleDots = totalSlides.coerceAtMost(8)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(visibleDots) { idx ->
                        val active = idx == (activeDot % visibleDots)
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(4.dp)
                                .width(if (active) 16.dp else 5.dp)
                                .clip(CircleShape)
                                .background(if (active) NetflixRed else Color.White.copy(alpha = 0.28f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NetflixHeroSpotlightCard(
    movie: PremiumMovieEntry,
    onlinePosterUrl: String?,
    isInMyList: Boolean,
    onPlayClick: () -> Unit,
    onToggleMyList: () -> Unit,
    onDetailsClick: () -> Unit,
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
                .crossfade(320)
                .build()
        )
    } else {
        null
    }
    val hasLoadedOnlinePoster = remotePainter?.state is AsyncImagePainter.State.Success

    Surface(
        modifier = modifier
            .height(276.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onDetailsClick)
            .testTag("movie_slide_card_${movie.id}"),
        shape = RoundedCornerShape(18.dp),
        color = CinemaCardSurface,
        border = BorderStroke(
            1.25.dp,
            Brush.linearGradient(
                listOf(
                    ChristmasCrimson.copy(alpha = 0.8f),
                    ChristmasGold.copy(alpha = 0.75f),
                    ChristmasPine.copy(alpha = 0.75f)
                )
            )
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!hasLoadedOnlinePoster) {
                Image(
                    painter = painterResource(id = movie.posterResId),
                    contentDescription = movie.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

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
                    contentDescription = "${movie.title} poster",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x44000000),
                                Color(0x28000000),
                                Color(0xD805070C),
                                Color(0xFA05070C)
                            )
                        )
                    )
            )

            ChristmasSnowCapRim(
                height = 6.dp,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            HolidayFairyLightsStrip(
                bulbCount = 16,
                stripHeight = 14.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            )

            // Minimal Netflix-style TOP 10 / Release tag at top-start with Santa hat sticker
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp, top = 16.dp)
            ) {
                SantaHatSticker(size = 22.dp, tiltDegrees = -14f)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (movie.isUpcoming) Color(0xCC121928) else NetflixRed
                ) {
                    Text(
                        text = if (movie.isUpcoming) {
                            "COMING ${movie.upcomingReleaseDate.uppercase()}"
                        } else if (movie.isTrending) {
                            "TOP FEATURED"
                        } else {
                            movie.category.label.uppercase()
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 4.dp)
            ) {
                ChristmasCornerSticker(
                    seedKey = movie.id,
                    size = 20.dp
                )
                IconButton(
                    onClick = onDetailsClick,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Details for ${movie.title}",
                        tint = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Bottom Netflix Title + Metadata + Play & My List actions
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        shadow = Shadow(
                            color = Color.Black,
                            offset = Offset(0f, 3f),
                            blurRadius = 12f
                        )
                    ),
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = listOfNotNull(
                        movie.releaseYear.takeIf { it.isNotBlank() },
                        movie.genre.split("•").firstOrNull()?.trim(),
                        movie.languages.firstOrNull()
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onPlayClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_play_${movie.id}")
                    ) {
                        Icon(
                            imageVector = if (movie.isUpcoming) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (movie.isUpcoming) "Coming Soon" else "Play",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleMyList,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0x66121722),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_mylist_${movie.id}")
                    ) {
                        Icon(
                            imageVector = if (isInMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isInMyList) "My List" else "My List",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }
}

internal fun buildShowcaseSlides(movies: List<PremiumMovieEntry>): List<PremiumMovieEntry> {
    if (movies.isEmpty()) return emptyList()
    val trendingQueue = ArrayDeque(
        movies.filter { it.isTrending && !it.isUpcoming }.ifEmpty {
            movies.filter { !it.isUpcoming }.take(8)
        }
    )
    val upcomingQueue = ArrayDeque(movies.filter { it.isUpcoming })

    val result = ArrayList<PremiumMovieEntry>(trendingQueue.size + upcomingQueue.size)
    while (trendingQueue.isNotEmpty() || upcomingQueue.isNotEmpty()) {
        if (trendingQueue.isNotEmpty()) result.add(trendingQueue.removeFirst())
        if (trendingQueue.isNotEmpty()) result.add(trendingQueue.removeFirst())
        if (upcomingQueue.isNotEmpty()) result.add(upcomingQueue.removeFirst())
    }
    return result
}
