package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.SportsCatalogRepository
import com.example.data.network.LiveSportsNetworkService
import com.example.model.SportsDiscipline
import com.example.model.SportsMatchEntry
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.TextSecondary

@Composable
fun UpcomingCompactSlideCard(
    match: SportsMatchEntry,
    resolvedBackdrop: String,
    nowMillis: Long,
    onOpenMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(match.accentHex)
    val secondary = Color(match.secondaryHex)
    val backdrop = match.bannerImageUrl.ifBlank { resolvedBackdrop }
    val countdown = SportsCatalogRepository.formatMatchCountdown(match.startEpochMillis, nowMillis)
    val platform = LiveSportsNetworkService.resolveRealPlatformForMatch(match)
    val isUfc = match.discipline == SportsDiscipline.UFC
    val leftIsHeadshot = match.teamALogoUrl.contains("/headshots/", ignoreCase = true)
    val rightIsHeadshot = match.teamBLogoUrl.contains("/headshots/", ignoreCase = true)

    Surface(
        onClick = onOpenMatch,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0E1016),
        border = BorderStroke(
            0.9.dp,
            Brush.linearGradient(
                listOf(
                    ChristmasCrimson.copy(alpha = 0.5f),
                    ChristmasGold.copy(alpha = 0.5f),
                    ChristmasPine.copy(alpha = 0.5f)
                )
            )
        ),
        modifier = modifier
            .width(236.dp)
            .minimumInteractiveComponentSize()
            .testTag("upcoming_slide_${match.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // DAZN-Style Visual 16:9 Thumbnail Poster Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .background(Color(0xFF06070A))
            ) {
                if (backdrop.startsWith("https://")) {
                    AsyncImage(
                        model = backdrop,
                        contentDescription = match.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.45f)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    if (isUfc) Color(0x55FF2E4C) else Color(0x442CE6FF),
                                    Color(0x22000000),
                                    if (isUfc) Color(0x552CE6FF) else Color(0x44E7C274)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (leftIsHeadshot) {
                        AsyncImage(
                            model = match.teamALogoUrl,
                            contentDescription = match.teamAShort,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .weight(1f)
                                .height(104.dp)
                        )
                    } else {
                        Box(modifier = Modifier.weight(1f).height(96.dp), contentAlignment = Alignment.Center) {
                            InternetTeamCrest(match.teamALogoUrl, match.teamAShort, accent, size = 48.dp)
                        }
                    }

                    if (rightIsHeadshot) {
                        AsyncImage(
                            model = match.teamBLogoUrl,
                            contentDescription = match.teamBShort,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .weight(1f)
                                .height(104.dp)
                        )
                    } else {
                        Box(modifier = Modifier.weight(1f).height(96.dp), contentAlignment = Alignment.Center) {
                            InternetTeamCrest(match.teamBLogoUrl, match.teamBShort, secondary, size = 48.dp)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x2206070A), Color(0xEE0A0C12))
                            )
                        )
                )

                ChristmasSnowCapRim(
                    height = 4.dp,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Top Row Badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xCC11131A)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color(0xFFF3D42C), modifier = Modifier.size(10.dp))
                            Text(
                                text = countdown,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = if (platform.isFree) Color(0xFFF3D42C) else Color(0xCC1B1F2B)
                    ) {
                        Text(
                            text = platform.badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 8.5.sp),
                            color = if (platform.isFree) Color(0xFF06070A) else Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                        )
                    }
                }

                // Bottom Overlay Ribbon & corner sticker
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFF3D42C),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = match.competition,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                        color = Color(0xFF06070A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                ChristmasCornerSticker(
                    seedKey = match.id,
                    size = 16.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                )
            }

            // Crisp Bottom Info Strip
            Column(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${match.teamAFull} vs ${match.teamBFull}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = match.startTimeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Medium),
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 6.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFFF3D42C), modifier = Modifier.size(12.dp))
                        Text(
                            text = "Watch",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitleRow(
    title: String,
    badgeText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.weight(1f).padding(end = 10.dp)
        ) {
            SnowflakeCrestSticker(size = 16.dp)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
            color = TextSecondary,
            maxLines = 1,
            softWrap = false
        )
    }
}
