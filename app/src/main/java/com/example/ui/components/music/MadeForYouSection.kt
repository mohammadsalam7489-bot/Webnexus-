package com.example.ui.components.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.music.MadeForYouMix
import com.example.data.music.TasteProfileSummary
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

/**
 * Pure helper ensuring every Recommended Station card displays a distinct cover image
 * instead of repeating the same song's artwork across every station.
 */
fun assignUniqueMixArtworks(
    mixes: List<MadeForYouMix>,
    reservedArtworks: Set<String> = emptySet(),
    fallbackArtworks: List<String> = emptyList()
): Map<String, String?> {
    val usedUrls = reservedArtworks
        .map { it.trim().lowercase() }
        .filter { it.isNotEmpty() }
        .toMutableSet()
    val result = linkedMapOf<String, String?>()

    mixes.forEach { mix ->
        val freshFromMix = mix.tracks
            .mapNotNull { it.artworkUrl?.trim()?.takeIf(String::isNotEmpty) }
            .firstOrNull { it.lowercase() !in usedUrls }
        val chosen = freshFromMix ?: fallbackArtworks
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .firstOrNull { it.lowercase() !in usedUrls }

        if (chosen != null) {
            usedUrls.add(chosen.lowercase())
            result[mix.id] = chosen
        } else {
            // Leave null so the card renders its unique accent gradient + icon instead of duplicating another song's art
            result[mix.id] = null
        }
    }
    return result
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun MadeForYouSection(
    summary: TasteProfileSummary,
    mixes: List<MadeForYouMix>,
    onPlayMix: (MadeForYouMix) -> Unit,
    onOpenAiDj: () -> Unit,
    onOpenWrapped: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenSocialJam: () -> Unit,
    reservedArtworks: Set<String> = emptySet(),
    fallbackArtworks: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    if (mixes.isEmpty()) return
    val coverArtByMixId = assignUniqueMixArtworks(
        mixes = mixes,
        reservedArtworks = reservedArtworks,
        fallbackArtworks = fallbackArtworks
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Recommended Stations",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp
            ),
            color = Color.White
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(mixes, key = { it.id }) { mix ->
                val accent = Color(mix.accentHex)
                val coverArt = coverArtByMixId[mix.id]
                Column(
                    modifier = Modifier
                        .width(152.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onPlayMix(mix) }
                        .testTag("made_for_you_card_${mix.id}"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(152.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(accent.copy(alpha = 0.72f), Color(0xFF1F1F1F))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!coverArt.isNullOrBlank()) {
                            AsyncImage(
                                model = coverArt,
                                contentDescription = mix.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = mix.title,
                                tint = Color.White,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                    Text(
                        text = mix.title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = mix.subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 15.sp
                        ),
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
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
        border = BorderStroke(0.9.dp, accentColor.copy(alpha = 0.55f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}
