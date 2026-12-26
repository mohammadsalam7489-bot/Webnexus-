package com.example.ui.components.music

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.music.LrcLyricsParser
import com.example.data.music.LyricsLookupState
import com.example.model.MusicTrack
import com.example.service.AudioEqPreset
import com.example.service.AudioFxUiState
import com.example.service.MusicAudioFxLogic
import com.example.ui.components.WinterFrostIdleOverlay
import com.example.ui.components.WinterFrostSheetBox
import com.example.ui.components.trackFrostTouch
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ErrorCoral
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
    var syncOffsetMs by remember(track.id) { mutableLongStateOf(0L) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0A0D12),
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .trackFrostTouch()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            accent.copy(alpha = 0.42f),
                            accent.copy(alpha = 0.16f),
                            Color(0xFF0A0D12)
                        )
                    )
                )
                .navigationBarsPadding()
                .testTag("music_lyrics_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sheet Handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                )

                // Rich Album Art + Title Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MidnightSurfaceElevated,
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        if (!track.artworkUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = track.artworkUrl,
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = accent
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .testTag("lyrics_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Lyrics",
                            tint = Color.White
                        )
                    }
                }

                when (lyricsState) {
                    is LyricsLookupState.Idle,
                    is LyricsLookupState.Loading -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = VerifiedGreen,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "Syncing live lyrics...",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    is LyricsLookupState.Empty -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Lyrics, contentDescription = null, tint = accent)
                                    Text(
                                        text = "Lyrics Unavailable",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = lyricsState.message,
                                    color = Color.White.copy(alpha = 0.72f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                OutlinedButton(
                                    onClick = onRetry,
                                    border = BorderStroke(1.dp, VerifiedGreen),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = VerifiedGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Retry Lyrics", color = VerifiedGreen)
                                }
                            }
                        }
                    }

                    is LyricsLookupState.Success -> {
                        if (lyricsState.isSynced && lyricsState.syncedLines.isNotEmpty()) {
                            val activeIdx = LrcLyricsParser.activeLineIndex(
                                lines = lyricsState.syncedLines,
                                positionMs = currentPositionMs,
                                offsetMs = syncOffsetMs
                            )
                            val listState = rememberLazyListState()
                            LaunchedEffect(activeIdx) {
                                if (activeIdx >= 0) {
                                    runCatching {
                                        listState.animateScrollToItem((activeIdx - 2).coerceAtLeast(0))
                                    }
                                }
                            }

                            // Live Status + Sub-Second Sync Calibration Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = VerifiedGreen.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(VerifiedGreen)
                                        )
                                        Text(
                                            text = "LIVE SYNCED",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.6.sp
                                            ),
                                            color = VerifiedGreen
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        onClick = { syncOffsetMs = (syncOffsetMs - 500L).coerceAtLeast(-5000L) },
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.10f),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("lyrics_offset_minus")
                                    ) {
                                        Text(
                                            text = "-0.5s",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = { syncOffsetMs = 0L },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (syncOffsetMs == 0L) Color.White.copy(alpha = 0.08f) else ElectricCyanContainer,
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        val label = if (syncOffsetMs == 0L) {
                                            "On Beat"
                                        } else {
                                            val secs = syncOffsetMs / 1000f
                                            if (secs > 0f) "+${secs}s" else "${secs}s"
                                        }
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (syncOffsetMs == 0L) Color.White.copy(alpha = 0.78f) else ElectricCyan,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = { syncOffsetMs = (syncOffsetMs + 500L).coerceAtMost(5000L) },
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.10f),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("lyrics_offset_plus")
                                    ) {
                                        Text(
                                            text = "+0.5s",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentPadding = PaddingValues(top = 12.dp, bottom = 72.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                itemsIndexed(lyricsState.syncedLines) { idx, line ->
                                    val isActive = idx == activeIdx
                                    val isPast = idx < activeIdx
                                    val lineScale by animateFloatAsState(
                                        targetValue = if (isActive) 1.03f else 0.97f,
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        label = "lyricScale"
                                    )
                                    val lineColor by animateColorAsState(
                                        targetValue = when {
                                            isActive -> Color.White
                                            isPast -> Color.White.copy(alpha = 0.36f)
                                            else -> Color.White.copy(alpha = 0.66f)
                                        },
                                        label = "lyricColor"
                                    )
                                    val containerColor by animateColorAsState(
                                        targetValue = if (isActive) Color.White.copy(alpha = 0.13f) else Color.Transparent,
                                        label = "lyricBg"
                                    )

                                    Surface(
                                        onClick = { onSeekToMs((line.timestampMs - syncOffsetMs).coerceAtLeast(0L)) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = containerColor,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .graphicsLayer {
                                                scaleX = lineScale
                                                scaleY = lineScale
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.5.dp)
                                                    .height(if (isActive) 26.dp else 14.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isActive) VerifiedGreen else Color.Transparent
                                                    )
                                            )
                                            Text(
                                                text = line.text,
                                                style = if (isActive) {
                                                    MaterialTheme.typography.headlineSmall.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 22.sp,
                                                        lineHeight = 29.sp
                                                    )
                                                } else {
                                                    MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 18.sp,
                                                        lineHeight = 24.sp
                                                    )
                                                },
                                                color = lineColor,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.10f)
                            ) {
                                Text(
                                    text = "FULL LYRICS • Sing Along",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            val stanzas = remember(lyricsState.plainLyrics) {
                                lyricsState.plainLyrics
                                    .split(Regex("\\n\\s*\\n"))
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }
                                    .ifEmpty { listOf(lyricsState.plainLyrics) }
                            }
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentPadding = PaddingValues(top = 8.dp, bottom = 56.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(stanzas) { stanza ->
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = Color.White.copy(alpha = 0.08f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = stanza,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 19.sp,
                                                lineHeight = 28.sp
                                            ),
                                            color = Color.White.copy(alpha = 0.94f),
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            WinterFrostIdleOverlay(
                enabled = true,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MusicEqualizerSheet(
    fxState: AudioFxUiState,
    onSetEqEnabled: (Boolean) -> Unit,
    onSetStudioMasterEnabled: (Boolean) -> Unit = {},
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
        WinterFrostSheetBox(modifier = Modifier.fillMaxWidth()) {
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
                            text = "Equalizer & A1 Sound",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary
                        )
                        Text(
                            text = if (fxState.hardwareAttached && fxState.studioMasterEnabled) {
                                "A1 Studio Master DSP Active"
                            } else if (fxState.hardwareAttached) {
                                "Hardware EQ DSP Active"
                            } else {
                                "Play a track to attach A1 Studio DSP"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (fxState.hardwareAttached) VerifiedGreen else TextSecondary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onReset) {
                        Text("Flat", color = ElectricCyan)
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

            // A1 Studio Mastering Toggle Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (fxState.studioMasterEnabled) VerifiedGreenBg else MidnightSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (fxState.studioMasterEnabled) VerifiedGreen.copy(alpha = 0.55f) else MidnightBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (fxState.studioMasterEnabled) VerifiedGreen else TextSecondary
                        )
                        Column {
                            Text(
                                text = "A1 Studio Mastering",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Sub-bass warmth, vocal clarity, zero-clip limiter",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = fxState.studioMasterEnabled,
                        onCheckedChange = onSetStudioMasterEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MidnightBg,
                            checkedTrackColor = VerifiedGreen
                        ),
                        modifier = Modifier.testTag("a1_studio_master_switch")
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
    isBlocked: Boolean = false,
    onToggleBlock: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface
    ) {
        WinterFrostSheetBox(modifier = Modifier.fillMaxWidth()) {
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
            if (onToggleBlock != null && !track.isLiveRadio) {
                HorizontalDivider(color = MidnightBorder.copy(alpha = 0.4f), modifier = Modifier.padding(vertical = 2.dp))
                TrackOptionRow(
                    icon = if (isBlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                    label = if (isBlocked) "Unblock Song" else "Block Song (Never Play)",
                    tint = if (isBlocked) VerifiedGreen else ErrorCoral,
                    onClick = onToggleBlock
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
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
