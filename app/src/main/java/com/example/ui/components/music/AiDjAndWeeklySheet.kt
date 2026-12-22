package com.example.ui.components.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.music.AiDjUiState
import com.example.model.MusicTrack
import com.example.ui.components.WinterFrostSheetBox
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiDjAndWeeklySheet(
    state: AiDjUiState,
    autoSpeakIntro: Boolean,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onGenerateShow: (String?) -> Unit,
    onPlayTrack: (MusicTrack) -> Unit,
    onPlayAllTracks: (List<MusicTrack>) -> Unit,
    onSpeakLine: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val vibePresets = remember {
        listOf(
            "My Taste Mix",
            "Late Night Drive",
            "Shaadi & DJ Turn Up",
            "Desi Workout Boost",
            "Acoustic Lo-Fi Chill"
        )
    }
    var selectedPreset by remember { mutableStateOf(vibePresets.first()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightBg
    ) {
        WinterFrostSheetBox(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .navigationBarsPadding()
                .testTag("ai_dj_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ElectricCyan)
                    Text(
                        text = "Naxora AI DJ & Weekly",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = autoSpeakIntro,
                        onClick = { onToggleAutoSpeak(!autoSpeakIntro) },
                        label = { Text(if (autoSpeakIntro) "DJ Voice ON" else "Voice Muted") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OfficialGoldBg,
                            selectedLabelColor = OfficialGold,
                            containerColor = MidnightSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = autoSpeakIntro,
                            borderColor = MidnightBorder,
                            selectedBorderColor = OfficialGold.copy(alpha = 0.7f)
                        )
                    )
                    IconButton(
                        onClick = {
                            onGenerateShow(if (selectedPreset == "My Taste Mix") null else selectedPreset)
                        },
                        enabled = state !is AiDjUiState.Loading,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("ai_dj_refresh_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh DJ Mix", tint = VerifiedGreen)
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(vibePresets) { preset ->
                    val selected = selectedPreset == preset
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedPreset = preset
                            onGenerateShow(if (preset == "My Taste Mix") null else preset)
                        },
                        label = { Text(preset) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyanContainer,
                            selectedLabelColor = ElectricCyan,
                            containerColor = MidnightSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MidnightBorder,
                            selectedBorderColor = ElectricCyan.copy(alpha = 0.7f)
                        )
                    )
                }
            }

            when (state) {
                is AiDjUiState.Idle -> {
                    Button(
                        onClick = { onGenerateShow(null) },
                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Launch My AI DJ Set", fontWeight = FontWeight.Bold)
                    }
                }

                is AiDjUiState.Loading -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Text(
                                text = state.statusLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }

                is AiDjUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorCoral
                            )
                            OutlinedButton(
                                onClick = { onGenerateShow(if (selectedPreset == "My Taste Mix") null else selectedPreset) },
                                border = BorderStroke(1.dp, VerifiedGreen),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Try Again", color = VerifiedGreen)
                            }
                        }
                    }
                }

                is AiDjUiState.Success -> {
                    val payload = state.payload
                    val allPlayable = remember(payload) {
                        (payload.segments.mapNotNull { it.matchedTrack } + payload.discoverWeeklyTracks)
                            .distinctBy { it.id }
                    }

                    LazyColumn(
                        modifier = Modifier.heightIn(max = 460.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SoftVioletContainer,
                                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = payload.mixHeadline,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = SoftViolet,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { onSpeakLine(payload.hostGreeting) },
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("ai_dj_speak_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "Speak DJ Intro",
                                                tint = OfficialGold
                                            )
                                        }
                                    }
                                    Text(
                                        text = payload.hostGreeting,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                    if (allPlayable.isNotEmpty()) {
                                        Button(
                                            onClick = { onPlayAllTracks(allPlayable) },
                                            colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Play Continuous DJ Set (${allPlayable.size})", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        items(payload.segments) { segment ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightSurfaceElevated,
                                border = BorderStroke(1.dp, MidnightBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = segment.vibeTitle.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = ElectricCyan
                                        )
                                        IconButton(
                                            onClick = { onSpeakLine(segment.introLine) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "Speak Comment",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = segment.introLine,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    segment.matchedTrack?.let { track ->
                                        Surface(
                                            onClick = {
                                                if (autoSpeakIntro) {
                                                    onSpeakLine(segment.introLine)
                                                }
                                                onPlayTrack(track)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = OfficialGoldBg,
                                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = track.title,
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = TextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = track.artist,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = OfficialGold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${track.title}", tint = VerifiedGreen)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (payload.discoverWeeklyTracks.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Discover Weekly Picks",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = TextPrimary
                                    )
                                }
                            }
                            items(payload.discoverWeeklyTracks, key = { "dw_${it.id}" }) { track ->
                                Surface(
                                    onClick = { onPlayTrack(track) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MidnightSurfaceElevated,
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(track.title, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(track.artist, color = TextSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${track.title}", tint = VerifiedGreen)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
        }
    }
}
