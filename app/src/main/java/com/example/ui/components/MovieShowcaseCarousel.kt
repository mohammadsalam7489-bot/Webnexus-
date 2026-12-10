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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

@Composable
fun MovieShowcaseCarousel(
    movies: List<PremiumMovieEntry>,
    resolvedPosterUrls: Map<String, String> = emptyMap(),
    onOpenMovie: (PremiumMovieEntry) -> Unit,
    onUpcomingClick: (PremiumMovieEntry) -> Unit,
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
                pauseUntilMs = System.currentTimeMillis() + 5000L
            }
        }

        // Auto-slide loop: glides smoothly forward, pauses cleanly when user swipes back/forward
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
                if (elapsedSinceSlide >= 2400L) {
                    elapsedSinceSlide = 0L
                    val nextPage = pagerState.currentPage + 1
                    if (nextPage >= virtualPageCount - 2) {
                        val realIdx = pagerState.currentPage.mod(totalSlides)
                        pagerState.scrollToPage(startPage + realIdx)
                    } else {
                        pagerState.animateScrollToPage(
                            page = nextPage,
                            animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
                        )
                    }
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            userScrollEnabled = totalSlides > 1,
            beyondViewportPageCount = 1,
            pageSpacing = 12.dp,
            modifier = modifier
                .fillMaxWidth()
                .testTag("movie_showcase_carousel")
        ) { page ->
            val movie = showcaseSlides[page.mod(totalSlides)]
            val pageOffset = (
                (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                ).absoluteValue.coerceIn(0f, 1f)
            val cardScale = 1f - (0.04f * pageOffset)
            val cardAlpha = 1f - (0.25f * pageOffset)

            MoviePosterSlideCard(
                movie = movie,
                onlinePosterUrl = resolvedPosterUrls[movie.id],
                onClick = {
                    if (movie.isUpcoming || movie.directRedirectUrl.isBlank()) {
                        onUpcomingClick(movie)
                    } else {
                        onOpenMovie(movie)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        alpha = cardAlpha
                    }
            )
        }
    }
}

@Composable
private fun MoviePosterSlideCard(
    movie: PremiumMovieEntry,
    onlinePosterUrl: String?,
    onClick: () -> Unit,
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
                .crossfade(350)
                .build()
        )
    } else {
        null
    }
    val hasLoadedOnlinePoster = remotePainter?.state is AsyncImagePainter.State.Success
    val accentBorder = if (movie.isUpcoming) ElectricCyan else OfficialGold

    Surface(
        modifier = modifier
            .height(194.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("movie_slide_card_${movie.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, accentBorder.copy(alpha = 0.55f))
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
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 4.dp)
                )
            }

            // Crisp cinema gradient scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (movie.hasOriginalPosterArtwork || hasLoadedOnlinePoster) {
                                listOf(
                                    Color(0x38050914),
                                    Color.Transparent,
                                    Color(0xE8050914)
                                )
                            } else {
                                listOf(
                                    Color(0x66050914),
                                    Color(0x99050914),
                                    Color(0xEC050914)
                                )
                            }
                        )
                    )
            )

            // Top-left status badge: UPCOMING (with date) vs TRENDING
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (movie.isUpcoming) ElectricCyan else OfficialGold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (movie.isUpcoming) Icons.Rounded.Schedule else Icons.Rounded.Whatshot,
                        contentDescription = null,
                        tint = TextOnAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (movie.isUpcoming) {
                            "UPCOMING • ${movie.upcomingReleaseDate.uppercase()}"
                        } else {
                            "TRENDING • ${movie.category.label.uppercase()}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextOnAccent
                    )
                }
            }

            // Top-right action / lock indicator
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xCC050914),
                border = BorderStroke(
                    1.dp,
                    if (movie.isUpcoming) ElectricCyan.copy(alpha = 0.65f) else VerifiedGreen.copy(alpha = 0.65f)
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (movie.isUpcoming) Icons.Rounded.Lock else Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = if (movie.isUpcoming) ElectricCyan else VerifiedGreen,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (movie.isUpcoming) "Locked" else "Watch / DL",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (movie.isUpcoming) ElectricCyan else VerifiedGreen
                    )
                }
            }

            // Center title fallback while internet poster resolves
            if (!movie.hasOriginalPosterArtwork && !hasLoadedOnlinePoster) {
                Text(
                    text = movie.title.uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        shadow = Shadow(
                            color = Color(0xEE000000),
                            offset = Offset(0f, 3f),
                            blurRadius = 12f
                        )
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp)
                )
            }

            // Bottom overlay bar inside the card
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (movie.isUpcoming) {
                            "Releasing ${movie.upcomingReleaseDate} • ${movie.genre}"
                        } else {
                            "${movie.category.label} • ${movie.genre}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (movie.isUpcoming) ElectricCyan else OfficialGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (movie.isUpcoming) {
                        Icons.Rounded.Lock
                    } else {
                        Icons.AutoMirrored.Rounded.OpenInNew
                    },
                    contentDescription = if (movie.isUpcoming) {
                        "${movie.title} download locked until ${movie.upcomingReleaseDate}"
                    } else {
                        "Open ${movie.title}"
                    },
                    tint = if (movie.isUpcoming) ElectricCyan else OfficialGold,
                    modifier = Modifier.size(18.dp)
                )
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
