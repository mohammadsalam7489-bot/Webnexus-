package com.example.ui.components.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.music.LrcLyricsParser
import com.example.data.music.LyricsLookupState
import com.example.model.MusicTrack
import com.example.service.AudioEqPreset
import com.example.service.AudioFxUiState
import com.example.service.MusicAudioFxLogic
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicLyricsSheet(
    track: MusicTrack,
    lyricsState: LyricsLookupState,
    currentPositionMs: Long,
    onSeekToMs: (Long) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = Color(track.accentHex)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.22f), MidnightBg)
                    )
                )
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .navigationBarsPadding()
                .testTag("music_lyrics_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Lyrics, contentDescription = null, tint = VerifiedGreen)
                    Column {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Close", color = VerifiedGreen)
                }
            }

            when (lyricsState) {
                is LyricsLookupState.Idle,
                is LyricsLookupState.Loading -> {
                    Row(
                        modifier = Modifier.padding(vertical = 28.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = VerifiedGreen, modifier = Modifier.size(22.dp))
                        Text("Fetching live synced lyrics...", color = TextPrimary)
                    }
                }

                is LyricsLookupState.Empty -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(lyricsState.message, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                            OutlinedButton(
                                onClick = onRetry,
                                border = BorderStroke(1.dp, VerifiedGreen),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retry Lyrics Lookup", color = VerifiedGreen)
                            }
                        }
                    }
                }

                is LyricsLookupState.Success -> {
                    if (lyricsState.isSynced && lyricsState.syncedLines.isNotEmpty()) {
                        val activeIdx = LrcLyricsParser.activeLineIndex(lyricsState.syncedLines, currentPositionMs)
                        val listState = rememberLazyListState()
                        LaunchedEffect(activeIdx) {
                            if (activeIdx >= 0) {
                                runCatching {
                                    listState.animateScrollToItem((activeIdx - 2).coerceAtLeast(0))
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = VerifiedGreenBg
                        ) {
                            Text(
                                text = "SYNCED LYRICS • Tap any line to jump",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = VerifiedGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.heightIn(min = 240.dp, max = 420.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(lyricsState.syncedLines) { idx, line ->
                                val isActive = idx == activeIdx
                                Surface(
                                    onClick = { onSeekToMs(line.timestampMs) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isActive) VerifiedGreenBg else Color.Transparent,
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = line.text,
                                        style = if (isActive) {
                                            MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                        } else {
                                            MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                                        },
                                        color = if (isActive) TextPrimary else TextSecondary.copy(alpha = 0.72f),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        val scrollState = rememberScrollState()
                        Column(
                            modifier = Modifier
                                .heightIn(min = 220.dp, max = 420.dp)
                                .verticalScroll(scrollState)
                        ) {
                            Text(
                                text = lyricsState.plainLyrics,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = TextPrimary,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MusicEqualizerSheet(
    fxState: AudioFxUiState,
    onSetEqEnabled: (Boolean) -> Unit,
    onSelectPreset: (AudioEqPreset) -> Unit,
    onSetBandPermille: (Int, Int) -> Unit,
    onSetBassBoost: (Int) -> Unit,
    onSetCrossfadeSeconds: (Int) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .testTag("music_equalizer_sheet"),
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
                    Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = VerifiedGreen)
                    Column {
                        Text(
                            text = "Equalizer & Crossfade",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary
                        )
                        Text(
                            text = if (fxState.hardwareAttached) "Audio DSP Active" else "Settings synced to player",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (fxState.hardwareAttached) VerifiedGreen else TextSecondary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onReset) {
                        Text("Reset", color = ElectricCyan)
                    }
                    Switch(
                        checked = fxState.eqEnabled,
                        onCheckedChange = onSetEqEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MidnightBg,
                            checkedTrackColor = VerifiedGreen
                        )
                    )
                }
            }

            // Presets Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MusicAudioFxLogic.presets, key = { it.id }) { preset ->
                    val selected = fxState.selectedPresetId == preset.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPreset(preset) },
                        label = { Text(preset.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VerifiedGreenBg,
                            selectedLabelColor = VerifiedGreen,
                            containerColor = MidnightSurfaceElevated,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MidnightBorder,
                            selectedBorderColor = VerifiedGreen.copy(alpha = 0.7f)
                        )
                    )
                }
            }

            // 5-Band EQ Sliders
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "5-Band Equalizer",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    fxState.bandPermille.forEachIndexed { idx, permille ->
                        val label = fxState.bandLabelsHz.getOrElse(idx) { "Band ${idx + 1}" }
                        val dbApprox = (permille / 1000f * 12f).toInt()
                        val dbText = if (dbApprox > 0) "+${dbApprox}dB" else "${dbApprox}dB"
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ElectricCyan,
                                modifier = Modifier.width(52.dp)
                            )
                            Slider(
                                value = permille.toFloat(),
                                onValueChange = { onSetBandPermille(idx, it.toInt()) },
                                valueRange = -1000f..1000f,
                                enabled = fxState.eqEnabled,
                                colors = SliderDefaults.colors(
                                    thumbColor = VerifiedGreen,
                                    activeTrackColor = VerifiedGreen,
                                    inactiveTrackColor = MidnightSurfaceHigh
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = dbText,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.width(44.dp)
                            )
                        }
                    }
                }
            }

            // Bass Boost Slider
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Bass Boost", color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text("${fxState.bassBoostStrength / 10}%", color = OfficialGold, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = fxState.bassBoostStrength.toFloat(),
                        onValueChange = { onSetBassBoost(it.toInt()) },
                        valueRange = 0f..1000f,
                        enabled = fxState.eqEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = OfficialGold,
                            activeTrackColor = OfficialGold,
                            inactiveTrackColor = MidnightSurfaceHigh
                        )
                    )
                }
            }

            // Smooth Crossfade Selector
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Crossfade Between Songs", color = TextPrimary, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MusicAudioFxLogic.allowedCrossfades.forEach { secs ->
                            val selected = fxState.crossfadeSeconds == secs
                            FilterChip(
                                selected = selected,
                                onClick = { onSetCrossfadeSeconds(secs) },
                                label = { Text(if (secs == 0) "Off" else "${secs}s Fade") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyanContainer,
                                    selectedLabelColor = ElectricCyan,
                                    containerColor = MidnightSurface,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackOptionsBottomSheet(
    track: MusicTrack,
    isDownloaded: Boolean,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onStartSongRadio: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleOffline: (() -> Unit)?,
    onOpenLyrics: () -> Unit,
    onGoToArtist: () -> Unit,
    onViewAlbum: (() -> Unit)?,
    onShareSong: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .testTag("track_options_sheet"),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MidnightSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    if (!track.artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = track.artworkUrl,
                            contentDescription = track.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = VerifiedGreen)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${track.artist} • ${track.album}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = MidnightBorder.copy(alpha = 0.6f))

            if (!track.isLiveRadio) {
                TrackOptionRow(Icons.AutoMirrored.Rounded.PlaylistPlay, "Play Next", VerifiedGreen, onPlayNext)
                TrackOptionRow(Icons.AutoMirrored.Rounded.QueueMusic, "Add to Queue", TextPrimary, onAddToQueue)
                TrackOptionRow(Icons.Rounded.Radio, "Start Song Radio", ElectricCyan, onStartSongRadio)
                TrackOptionRow(Icons.AutoMirrored.Rounded.PlaylistAdd, "Add to Playlist", TextPrimary, onAddToPlaylist)
                if (onToggleOffline != null) {
                    TrackOptionRow(
                        icon = if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                        label = if (isDownloaded) "Remove from Offline Vault" else "Download for Offline",
                        tint = if (isDownloaded) VerifiedGreen else TextPrimary,
                        onClick = onToggleOffline
                    )
                }
                TrackOptionRow(Icons.Rounded.Lyrics, "View Live Lyrics", OfficialGold, onOpenLyrics)
                TrackOptionRow(Icons.Rounded.Person, "Go to Artist (${track.artist})", TextPrimary, onGoToArtist)
                if (onViewAlbum != null && track.album.isNotBlank()) {
                    TrackOptionRow(Icons.Rounded.Album, "View Album (${track.album})", TextPrimary, onViewAlbum)
                }
            }
            TrackOptionRow(Icons.Rounded.Share, "Share Song", TextSecondary, onShareSong)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TrackOptionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
