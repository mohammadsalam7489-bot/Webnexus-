package com.example.ui.components.music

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.music.MadeForYouMix
import com.example.data.music.TasteProfileSummary
import com.example.ui.components.ChristmasCornerSticker
import com.example.ui.components.ChristmasFestiveBadgePill
import com.example.ui.components.ChristmasJingleBellsSticker
import com.example.ui.components.ChristmasSnowCapRim
import com.example.ui.components.HollyMistletoeSticker
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@Composable
fun MadeForYouSection(
    summary: TasteProfileSummary,
    mixes: List<MadeForYouMix>,
    onPlayMix: (MadeForYouMix) -> Unit,
    onOpenAiDj: () -> Unit,
    onOpenWrapped: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenSocialJam: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 4 Spotify-experience quick launch pills (AI DJ, Wrapped, Playlists, Social Jam/Blend)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            item {
                ExperienceActionPill(
                    label = "AI DJ & Weekly",
                    icon = Icons.Rounded.AutoAwesome,
                    accentColor = ElectricCyan,
                    bgColor = ElectricCyanContainer,
                    onClick = onOpenAiDj,
                    testTag = "music_open_ai_dj_btn"
                )
            }
            item {
                ExperienceActionPill(
                    label = "Naxora Wrapped",
                    icon = Icons.Rounded.Celebration,
                    accentColor = OfficialGold,
                    bgColor = OfficialGoldBg,
                    onClick = onOpenWrapped,
                    testTag = "music_open_wrapped_btn"
                )
            }
            item {
                ExperienceActionPill(
                    label = "Jam & Blend",
                    icon = Icons.Rounded.Groups,
                    accentColor = SoftViolet,
                    bgColor = SoftVioletContainer,
                    onClick = onOpenSocialJam,
                    testTag = "music_open_social_jam_btn"
                )
            }
            item {
                ExperienceActionPill(
                    label = "Playlists",
                    icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    accentColor = VerifiedGreen,
                    bgColor = VerifiedGreenBg,
                    onClick = onOpenPlaylists,
                    testTag = "music_open_playlists_btn"
                )
            }
        }

        // Listener Taste Aura Strip
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MidnightSurfaceElevated,
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        ChristmasCrimson.copy(alpha = 0.55f),
                        ChristmasGold.copy(alpha = 0.55f),
                        ChristmasPine.copy(alpha = 0.55f)
                    )
                )
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = VerifiedGreenBg
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = VerifiedGreen,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.auraTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (summary.totalPlays > 0) {
                            "${summary.totalMinutes} mins • ${summary.preferredBpm} BPM sweet spot"
                        } else {
                            summary.auraSubtitle
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                HollyMistletoeSticker(size = 20.dp)
            }
        }

        // "Made For You" Mix Cards
        if (mixes.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChristmasJingleBellsSticker(size = 18.dp)
                Text(
                    text = "Made For You",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )
                ChristmasFestiveBadgePill(label = "XMAS")
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(mixes, key = { it.id }) { mix ->
                    val accent = Color(mix.accentHex)
                    val coverArt = mix.tracks.firstOrNull { !it.artworkUrl.isNullOrBlank() }?.artworkUrl
                    Surface(
                        onClick = { onPlayMix(mix) },
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    ChristmasGold.copy(alpha = 0.5f),
                                    accent.copy(alpha = 0.5f),
                                    ChristmasCrimson.copy(alpha = 0.45f)
                                )
                            )
                        ),
                        modifier = Modifier
                            .width(166.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("made_for_you_card_${mix.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(accent.copy(alpha = 0.45f), MidnightSurface)
                                        )
                                    )
                            ) {
                                if (!coverArt.isNullOrBlank()) {
                                    AsyncImage(
                                        model = coverArt,
                                        contentDescription = mix.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                            )
                                        )
                                )
                                ChristmasSnowCapRim(
                                    height = 4.dp,
                                    modifier = Modifier.align(Alignment.TopCenter)
                                )
                                ChristmasCornerSticker(
                                    seedKey = mix.id,
                                    size = 18.dp,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(5.dp)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = accent,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp)
                                        .size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Play ${mix.title}",
                                            tint = TextOnAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = mix.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = mix.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 2,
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
private fun ExperienceActionPill(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    bgColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}
