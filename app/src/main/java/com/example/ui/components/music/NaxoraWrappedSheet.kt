package com.example.ui.components.music

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.music.WrappedSummary
import com.example.model.MusicTrack
import com.example.ui.components.WinterFrostSheetBox
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NaxoraWrappedSheet(
    summary: WrappedSummary,
    onPlayTrack: (MusicTrack) -> Unit,
    onOpenArtist: (String) -> Unit,
    onShareCard: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var slideIndex by remember { mutableIntStateOf(0) }
    val totalSlides = 5
    val accent = Color(summary.accentHex)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightBg
    ) {
        WinterFrostSheetBox(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.22f), MidnightSurface, MidnightBg)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .navigationBarsPadding()
                .testTag("naxora_wrapped_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Story Progress Bar Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (i in 0 until totalSlides) {
                    LinearProgressIndicator(
                        progress = { if (i <= slideIndex) 1f else 0f },
                        color = accent,
                        trackColor = MidnightBorder,
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Celebration, contentDescription = null, tint = accent)
                Text(
                    text = "NAXORA WRAPPED",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent
                )
            }

            AnimatedContent(
                targetState = slideIndex,
                label = "wrapped_slide_anim"
            ) { page ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (page) {
                            0 -> {
                                Text("Your Sonic Footprint", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                                Text(
                                    text = "${summary.totalMinutes}",
                                    fontSize = 52.sp,
                                    fontWeight = FontWeight.Black,
                                    color = accent
                                )
                                Text("minutes of music streamed", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                                Text(
                                    text = "Across ${summary.totalPlays} plays • ${summary.uniqueArtistsCount} artists • ${summary.uniqueTracksCount} songs",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }

                            1 -> {
                                Text("Your Top Artists", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                                if (summary.topArtists.isEmpty()) {
                                    Text("Play more tracks to reveal your top artists.", color = TextSecondary)
                                } else {
                                    summary.topArtists.forEachIndexed { idx, (artist, count) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onOpenArtist(artist) }
                                                .padding(vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "#${idx + 1}  $artist",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (idx == 0) accent else TextPrimary
                                            )
                                            Text("$count plays", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }

                            2 -> {
                                Text("On Heavy Rotation", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                                if (summary.topTracks.isEmpty()) {
                                    Text("Stream songs you love to unlock your Top 5!", color = TextSecondary)
                                } else {
                                    summary.topTracks.forEachIndexed { idx, (track, count) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onPlayTrack(track) }
                                                .padding(vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "#${idx + 1}  ${track.title}",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = if (idx == 0) accent else TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text("${track.artist} • $count plays", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            }
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${track.title}", tint = VerifiedGreen)
                                        }
                                    }
                                }
                            }

                            3 -> {
                                Text("Mood Aura & Tempo", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                                Text(
                                    text = summary.topMood.label,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                    color = accent
                                )
                                Text("Sweet Spot Tempo: ${summary.avgBpm} BPM", color = TextPrimary, fontWeight = FontWeight.Bold)
                                summary.moodBreakdown.take(4).forEach { (mood, score) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(mood.label, color = TextSecondary)
                                        Text("Score $score", color = accent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            else -> {
                                Text("Your Listening Persona", style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
                                Text(
                                    text = summary.personaTitle,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                    color = TextPrimary
                                )
                                Text(
                                    text = summary.personaTagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = onShareCard,
                                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("wrapped_share_card_btn")
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Share Wrapped PNG Card", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Story Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { if (slideIndex > 0) slideIndex-- },
                    enabled = slideIndex > 0,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous Slide")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Prev")
                }

                if (slideIndex < totalSlides - 1) {
                    Button(
                        onClick = { slideIndex++ },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = TextOnAccent),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("wrapped_next_slide_btn")
                    ) {
                        Text("Next", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next Slide")
                    }
                } else {
                    Button(
                        onClick = onShareCard,
                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
        }
    }
}
