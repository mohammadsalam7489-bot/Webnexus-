package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Whatshot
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.MusicTrack
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

@Composable
fun TrendingReelsCarousel(
    tracks: List<MusicTrack>,
    isLoading: Boolean,
    activeTrackId: String?,
    isPlayingNow: Boolean,
    isBufferingTrackId: String?,
    onPlayTrack: (MusicTrack) -> Unit,
    onOpenExternal: (MusicTrack) -> Unit,
    onRetryLoad: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("music_viral_reels_carousel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Title Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Whatshot,
                    contentDescription = null,
                    tint = OfficialGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Trending Reels & Viral Hits",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = OfficialGoldBg,
                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.45f))
            ) {
                Text(
                    text = if (tracks.isNotEmpty()) "${tracks.size} LIVE" else "LIVE CHARTS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = OfficialGold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        if (isLoading && tracks.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = ElectricCyan,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Fetching Viral Reel Cover Art & Live Audio...",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }
            return@Column
        }

        if (tracks.isEmpty()) {
            Surface(
                onClick = onRetryLoad,
                shape = RoundedCornerShape(20.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = OfficialGold
                    )
                    Text(
                        text = "Trending reel charts load nahi ho paaye. Internet check karke tap karo retry karne ke liye.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            return@Column
        }

        val total = tracks.size
        val virtualCount = if (total > 1) total * 200 else 1
        val startIdx = if (total > 1) (virtualCount / 2) - ((virtualCount / 2) % total) else 0
        val pagerState = rememberPagerState(
            initialPage = startIdx,
            pageCount = { virtualCount }
        )
        val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

        LaunchedEffect(pagerState.currentPage, isDragged, total) {
            if (!isDragged && total > 1) {
                delay(4200L)
                val next = pagerState.currentPage + 1
                if (next < virtualCount) {
                    pagerState.animateScrollToPage(
                        page = next,
                        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 18.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val realIdx = page % total
            val track = tracks[realIdx]
            val isThisActive = activeTrackId == track.id
            val isThisPlaying = isThisActive && isPlayingNow
            val isThisBuffering = isBufferingTrackId == track.id

            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
            val scale = (1f - (pageOffset * 0.06f)).coerceIn(0.92f, 1f)
            val accentColor = Color(track.accentHex)

            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = if (isThisActive) 2.dp else 1.dp,
                    color = if (isThisActive) ElectricCyan else accentColor.copy(alpha = 0.45f)
                ),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(226.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clickable { onPlayTrack(track) }
                    .testTag("viral_reel_slide_${track.id}")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Full-Bleed Real Album Artwork
                    if (!track.artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = track.artworkUrl,
                            contentDescription = "${track.title} Cover Art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(accentColor.copy(alpha = 0.55f), MidnightSurface)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = TextPrimary.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }

                    // Rich Cinematic Dark Scrim for Perfect Text Readability
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0xAA05070E),
                                        0.35f to Color(0x2805070E),
                                        0.70f to Color(0xC805070E),
                                        1.0f to Color(0xF505070E)
                                    )
                                )
                            )
                    )

                    // Top Floating Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xCC0A0F1F),
                            border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                LiveEqualizerMiniPulse(active = isThisPlaying)
                                Text(
                                    text = track.viralBadge ?: "VIRAL REEL",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = OfficialGold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (track.isFullStream) VerifiedGreenBg else ElectricCyanContainer
                        ) {
                            Text(
                                text = "${track.sourceBadge} • ${track.durationLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (track.isFullStream) VerifiedGreen else ElectricCyan,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Bottom Metadata & Direct Play Control
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${track.artist} • ${track.album}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { onOpenExternal(track) },
                            modifier = Modifier
                                .size(44.dp)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(Color(0x990A0F1F))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open Full Video/Song",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Button(
                            onClick = { onPlayTrack(track) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (track.isFullStream) VerifiedGreen else ElectricCyan,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("viral_reel_play_btn_${track.id}")
                        ) {
                            if (isThisBuffering) {
                                CircularProgressIndicator(
                                    color = TextOnAccent,
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isThisPlaying) "Pause" else "Play",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when {
                                    isThisBuffering -> "Loading"
                                    isThisPlaying -> "Pause"
                                    else -> "Play"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                }
            }
        }

        // Animated Capsule Dot Indicators
        if (total > 1) {
            val activeSlide = pagerState.currentPage % total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(total) { idx ->
                    val isSelected = idx == activeSlide
                    val dotWidth by animateDpAsState(
                        targetValue = if (isSelected) 22.dp else 6.dp,
                        animationSpec = tween(250),
                        label = "dot_w"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (isSelected) ElectricCyan else TextMuted.copy(alpha = 0.45f),
                        animationSpec = tween(250),
                        label = "dot_c"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .width(dotWidth)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveEqualizerMiniPulse(active: Boolean) {
    if (!active) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(OfficialGold)
        )
        return
    }
    val inf = rememberInfiniteTransition(label = "viral_eq")
    val barA by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(380), RepeatMode.Reverse),
        label = "a"
    )
    val barB by inf.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(460), RepeatMode.Reverse),
        label = "b"
    )
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.height(11.dp)
    ) {
        listOf(barA, barB, barA * 0.85f).forEach { h ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((11f * h).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(VerifiedGreen)
            )
        }
    }
}
