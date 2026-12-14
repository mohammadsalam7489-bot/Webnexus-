package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LiveSportsChannel
import com.example.model.MatchStatus
import com.example.model.SportsDiscipline
import com.example.model.SportsMatchEntry
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen

@Composable
fun LiveSportsChannelsShelf(
    title: String,
    channels: List<LiveSportsChannel>,
    onSelectChannel: (LiveSportsChannel) -> Unit,
    badgeRightLabel: String = "Official Apps",
    isInAppTvShelf: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (channels.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isInAppTvShelf) VerifiedGreen else Color(0xFFFF3B5C))
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = badgeRightLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                color = if (isInAppTvShelf) VerifiedGreen else ChampagneGold,
                maxLines = 1,
                softWrap = false
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(channels, key = { it.id }) { ch ->
                val accent = Color(ch.accentHex)
                Surface(
                    onClick = { onSelectChannel(ch) },
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF121622),
                    border = BorderStroke(
                        0.7.dp,
                        if (ch.streamM3u8Url != null) VerifiedGreen.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.09f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("sports_channel_${ch.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (ch.streamM3u8Url != null) Icons.Rounded.Fullscreen else Icons.Rounded.Tv,
                                contentDescription = ch.name,
                                tint = accent,
                                modifier = Modifier.size(15.dp)
                            )
                            if (ch.logoUrl.startsWith("https://")) {
                                coil.compose.AsyncImage(
                                    model = ch.logoUrl,
                                    contentDescription = ch.name,
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = ch.name,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (ch.streamM3u8Url != null) Color(0x28FF3B5C) else if (ch.isFree) VerifiedGreen.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.08f)
                                ) {
                                    Text(
                                        text = ch.badge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                        color = if (ch.streamM3u8Url != null) Color(0xFFFF5C7A) else if (ch.isFree) VerifiedGreen else TextSecondary,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                    )
                                }
                            }
                            Text(
                                text = ch.subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = TextMuted,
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

@Composable
fun BroadcasterDirectWatchGrid(
    match: SportsMatchEntry,
    isResolvingMxStream: Boolean,
    mxStatusMessage: String?,
    onPlayInMxLandscape: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onEnterLandscapeTheater: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val platform = com.example.data.network.LiveSportsNetworkService.resolveRealPlatformForMatch(match)
    val hasDirectStreamSource = !match.inAppStreamUrl.isNullOrBlank()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF121622),
        border = BorderStroke(0.65.dp, Color.White.copy(alpha = 0.08f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    Icon(Icons.Rounded.Tv, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (platform.isFree) {
                            "Free Live Broadcast • ${platform.name}"
                        } else {
                            "Official Broadcast • ${platform.name}"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = if (platform.isFree) VerifiedGreen.copy(alpha = 0.16f) else ChampagneGold.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = platform.badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                        color = if (platform.isFree) VerifiedGreen else ChampagneGold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            if (hasDirectStreamSource) {
                Button(
                    onClick = onPlayInMxLandscape,
                    enabled = !isResolvingMxStream,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (match.status == MatchStatus.LIVE) Color(0xFFFF3B5C) else ChampagneGold,
                        contentColor = if (match.status == MatchStatus.LIVE) Color.White else TextOnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("watch_mx_landscape_btn")
                ) {
                    if (isResolvingMxStream) {
                        CircularProgressIndicator(
                            color = if (match.status == MatchStatus.LIVE) Color.White else TextOnAccent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Preparing Landscape Stream…",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    } else {
                        Icon(Icons.Rounded.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (match.status == MatchStatus.LIVE) {
                                "Watch Live in Landscape Player"
                            } else {
                                "Play in Landscape Player"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            } else {
                Button(
                    onClick = { onOpenUrl(platform.primaryUrl) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (match.status == MatchStatus.LIVE) Color(0xFFFF3B5C) else ChampagneGold,
                        contentColor = if (match.status == MatchStatus.LIVE) Color.White else TextOnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("watch_official_primary_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (platform.isFree) {
                            "Stream Free Live on ${platform.name.substringBefore(" Free")}"
                        } else {
                            "Watch Live on ${platform.name}"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!mxStatusMessage.isNullOrBlank()) {
                Text(
                    text = mxStatusMessage,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = ChampagneGold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onEnterLandscapeTheater != null) {
                    OutlinedButton(
                        onClick = onEnterLandscapeTheater,
                        border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("watch_landscape_theater_btn")
                    ) {
                        Icon(Icons.Rounded.Fullscreen, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Landscape Mode",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ChampagneGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onOpenUrl(platform.secondaryUrl) },
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("watch_official_secondary_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = platform.secondaryLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
