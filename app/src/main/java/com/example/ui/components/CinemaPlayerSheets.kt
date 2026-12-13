package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.ui.AspectRatioFrameLayout
import com.example.model.CinemaPlayerLaunchData
import com.example.model.OnlineMovieSearchResult
import com.example.model.StreamQualityVariant
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.NetflixRedBg
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import kotlin.math.abs

internal enum class MxAspectMode(val label: String, val resizeMode: Int) {
    FIT("Fit", AspectRatioFrameLayout.RESIZE_MODE_FIT),
    ZOOM("Zoom Crop", AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
    FILL("Stretch", AspectRatioFrameLayout.RESIZE_MODE_FILL),
    WIDE("Wide 16:9", AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH)
}

internal enum class MxGraphicsTone(val label: String, val tintColor: Color) {
    STANDARD("Original", Color.Transparent),
    CINEMA_CONTRAST("Cinema Dark", Color(0x18000818)),
    VIVID_WARM("Night Warm", Color(0x20FF8A00)),
    COOL_CRISP("Crisp Cool", Color(0x1400D4FF))
}

internal enum class MxAdaptiveQualityCap(val label: String, val maxHeight: Int) {
    MAX_HD("Auto (Max HD)", Int.MAX_VALUE),
    CAP_720P("720p HD", 720),
    CAP_480P("480p Saver", 480)
}

internal data class DetectedAudioTrackUi(
    val id: String,
    val label: String,
    val detail: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

internal data class DetectedVideoTrackUi(
    val id: String,
    val label: String,
    val detail: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

internal data class DetectedTextTrackUi(
    val id: String,
    val label: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QualityAndGraphicsSheetContent(
    variants: List<StreamQualityVariant>,
    activeVariantIndex: Int,
    embeddedVideoTracks: List<DetectedVideoTrackUi>,
    adaptiveCap: MxAdaptiveQualityCap,
    graphicsTone: MxGraphicsTone,
    aspectMode: MxAspectMode,
    hdAlternativeResults: List<OnlineMovieSearchResult>,
    isSearchingHdAlternatives: Boolean,
    onSelectVariant: (Int) -> Unit,
    onSelectEmbeddedVideoTrack: (DetectedVideoTrackUi) -> Unit,
    onSelectAdaptiveCap: (MxAdaptiveQualityCap) -> Unit,
    onSelectGraphicsTone: (MxGraphicsTone) -> Unit,
    onSelectAspect: (MxAspectMode) -> Unit,
    onSearchBetterHdPrint: () -> Unit,
    onSwitchToAlternativeResult: (OnlineMovieSearchResult) -> Unit,
    onDownloadActiveVariant: () -> Unit
) {
    Text(
        text = "Video Quality & Picture",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )

    if (variants.isNotEmpty()) {
        Text("Stream Resolution", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            variants.forEachIndexed { idx, variant ->
                val selected = idx == activeVariantIndex
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) NetflixRedBg else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (selected) NetflixRed else MidnightBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectVariant(idx) }
                        .testTag("quality_variant_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = NetflixRed, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = listOfNotNull(variant.label, variant.sizeLabel).joinToString(" • "),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (embeddedVideoTracks.size > 1) {
        Text("Embedded Video Tracks", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            embeddedVideoTracks.forEach { track ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (track.isSelected) NetflixRedBg else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (track.isSelected) NetflixRed else MidnightBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectEmbeddedVideoTrack(track) }
                ) {
                    Text(
                        text = "${track.label} (${track.detail})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (track.isSelected) Color.White else TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    } else {
        Text("Bitrate Preference", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MxAdaptiveQualityCap.entries.forEach { cap ->
                val selected = adaptiveCap == cap
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) NetflixRedBg else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (selected) NetflixRed else MidnightBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectAdaptiveCap(cap) }
                ) {
                    Text(
                        text = cap.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) Color.White else TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }

    // Find Higher HD Print fallback when source has limited resolution
    OutlinedButton(
        onClick = onSearchBetterHdPrint,
        enabled = !isSearchingHdAlternatives,
        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("find_better_hd_print_btn")
    ) {
        if (isSearchingHdAlternatives) {
            CircularProgressIndicator(color = OfficialGold, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Searching 720p/1080p Prints…", color = OfficialGold)
        } else {
            Icon(Icons.Rounded.HighQuality, contentDescription = null, tint = OfficialGold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Find Higher HD Print (720p / 1080p)", color = OfficialGold)
        }
    }

    if (hdAlternativeResults.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Available Online Prints", style = MaterialTheme.typography.labelMedium, color = VerifiedGreen)
            hdAlternativeResults.take(3).forEach { alt ->
                AlternativeStreamSwitchRow(alt = alt, onSelect = { onSwitchToAlternativeResult(alt) })
            }
        }
    }

    Text("Picture Tone", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MxGraphicsTone.entries.forEach { tone ->
            val selected = graphicsTone == tone
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) OfficialGoldBg else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) OfficialGold else MidnightBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectGraphicsTone(tone) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = if (selected) OfficialGold else TextSecondary, modifier = Modifier.size(14.dp))
                    Text(
                        text = tone.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) OfficialGold else TextPrimary
                    )
                }
            }
        }
    }

    Text("Aspect Ratio", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MxAspectMode.entries.forEach { mode ->
            val selected = aspectMode == mode
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) ElectricCyanContainer else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) ElectricCyan else MidnightBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectAspect(mode) }
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) ElectricCyan else TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                )
            }
        }
    }

    OutlinedButton(
        onClick = onDownloadActiveVariant,
        border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Icon(Icons.Rounded.Download, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Download Video File", color = VerifiedGreen)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AudioLanguageSheetContent(
    audioTracks: List<DetectedAudioTrackUi>,
    variantsWithLanguage: List<Pair<Int, StreamQualityVariant>>,
    activeVariantIndex: Int,
    isMuted: Boolean,
    hindiAlternativeResults: List<OnlineMovieSearchResult>,
    isSearchingHindi: Boolean,
    hindiSearchAttempted: Boolean,
    onToggleMute: () -> Unit,
    onSelectVariantIndex: (Int) -> Unit,
    onSelectAudioTrack: (DetectedAudioTrackUi) -> Unit,
    onSearchHindiAudioStream: () -> Unit,
    onSwitchToHindiResult: (OnlineMovieSearchResult) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Audio & Language",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
        OutlinedButton(onClick = onToggleMute, modifier = Modifier.height(44.dp)) {
            Text(if (isMuted) "Unmute" else "Mute", color = Color.White)
        }
    }

    if (variantsWithLanguage.size > 1) {
        Text(
            text = "Language Versions Available",
            style = MaterialTheme.typography.labelMedium,
            color = NetflixRed
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            variantsWithLanguage.forEach { (idx, variant) ->
                val selected = idx == activeVariantIndex
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) NetflixRedBg else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (selected) NetflixRed else MidnightBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectVariantIndex(idx) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = NetflixRed, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = variant.languageLabel ?: variant.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    if (audioTracks.isEmpty()) {
        Text(
            text = "Standard audio track active.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            audioTracks.forEach { track ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (track.isSelected) ElectricCyanContainer else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (track.isSelected) ElectricCyan else MidnightBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectAudioTrack(track) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (track.isSelected) ElectricCyan else TextPrimary
                            )
                            Text(
                                text = track.detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        if (track.isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = ElectricCyan)
                        }
                    }
                }
            }
        }
    }

    if (audioTracks.size <= 1 && variantsWithLanguage.size <= 1) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = CinemaCardSurface,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Only 1 audio track is embedded inside this video file.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Button(
                    onClick = onSearchHindiAudioStream,
                    enabled = !isSearchingHindi,
                    colors = ButtonDefaults.buttonColors(containerColor = NetflixRed, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("find_hindi_audio_btn")
                ) {
                    if (isSearchingHindi) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Searching Hindi Version…")
                    } else {
                        Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Find Hindi Audio Stream")
                    }
                }
            }
        }
    }

    if (hindiSearchAttempted && !isSearchingHindi && hindiAlternativeResults.isEmpty()) {
        Text(
            text = "No Hindi-dubbed online print found for this title. You can add Hindi subtitles under CC.",
            style = MaterialTheme.typography.bodySmall,
            color = OfficialGold
        )
    } else if (hindiAlternativeResults.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Hindi / Alternative Streams", style = MaterialTheme.typography.labelMedium, color = VerifiedGreen)
            hindiAlternativeResults.take(4).forEach { alt ->
                AlternativeStreamSwitchRow(alt = alt, onSelect = { onSwitchToHindiResult(alt) })
            }
        }
    }
}

@Composable
internal fun SubtitlesSheetContent(
    textTracks: List<DetectedTextTrackUi>,
    isSubtitlesDisabled: Boolean,
    onDisableSubtitles: () -> Unit,
    onSelectSubtitleTrack: (DetectedTextTrackUi) -> Unit,
    onPickSubtitleFile: () -> Unit,
    onAddSubtitleUrl: (String) -> Unit
) {
    var showUrlInput by remember { mutableStateOf(false) }
    var subtitleUrlInput by remember { mutableStateOf("") }

    Text(
        text = "Subtitles / CC",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onPickSubtitleFile,
            colors = ButtonDefaults.buttonColors(containerColor = NetflixRed, contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("add_local_subtitle_btn")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add .SRT / .VTT")
        }

        OutlinedButton(
            onClick = { showUrlInput = !showUrlInput },
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("toggle_subtitle_url_btn")
        ) {
            Icon(Icons.Rounded.Link, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Paste URL", color = Color.White)
        }
    }

    if (showUrlInput) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = subtitleUrlInput,
                onValueChange = { subtitleUrlInput = it },
                label = { Text("Subtitle .srt / .vtt URL") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NetflixRed,
                    unfocusedBorderColor = MidnightBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = NetflixRed,
                    unfocusedLabelColor = TextMuted
                ),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val clean = subtitleUrlInput.trim()
                    if (clean.startsWith("http://") || clean.startsWith("https://")) {
                        onAddSubtitleUrl(clean)
                        subtitleUrlInput = ""
                        showUrlInput = false
                    }
                },
                enabled = subtitleUrlInput.trim().startsWith("http"),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Load")
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSubtitlesDisabled) OfficialGoldBg else MidnightSurfaceHigh,
        border = BorderStroke(1.dp, if (isSubtitlesDisabled) OfficialGold else MidnightBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onDisableSubtitles)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Off", color = if (isSubtitlesDisabled) OfficialGold else TextPrimary)
            if (isSubtitlesDisabled) Icon(Icons.Rounded.Check, contentDescription = null, tint = OfficialGold)
        }
    }

    if (textTracks.isEmpty()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
            Text(
                text = "No embedded subtitle track yet — tap Add .SRT / .VTT above to load one from your phone.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    } else {
        textTracks.forEach { track ->
            val selected = !isSubtitlesDisabled && track.isSelected
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) ElectricCyanContainer else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) ElectricCyan else MidnightBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectSubtitleTrack(track) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(track.label, color = if (selected) ElectricCyan else TextPrimary)
                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = ElectricCyan)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SpeedSheetContent(
    currentSpeed: Float,
    onSelectSpeed: (Float) -> Unit
) {
    Text(
        text = "Playback Speed",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )
    val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        speeds.forEach { speed ->
            val selected = abs(currentSpeed - speed) < 0.01f
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) NetflixRedBg else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) NetflixRed else MidnightBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectSpeed(speed) }
            ) {
                Text(
                    text = if (speed == 1.0f) "1.0x (Normal)" else "${speed}x",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
internal fun EpisodesSheetContent(
    launchData: CinemaPlayerLaunchData,
    currentEpisodeIndex: Int,
    onSelectEpisode: (Int) -> Unit
) {
    Text(
        text = "${launchData.title} • Episodes (${launchData.episodes.size})",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )
    LazyColumn(
        modifier = Modifier.height(260.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(launchData.episodes) { idx, ep ->
            val selected = idx == currentEpisodeIndex
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) NetflixRedBg else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) NetflixRed else MidnightBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectEpisode(idx) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ep ${idx + 1}: ${ep.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        ep.durationLabel?.let { dur ->
                            Text(text = dur, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = "Playing", tint = NetflixRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AlternativeStreamSwitchRow(
    alt: OnlineMovieSearchResult,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CinemaCardSurface,
        border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alt.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(alt.qualityLabel, alt.languageTag.takeIf { it.isNotBlank() }, alt.fileSizeLabel).joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = VerifiedGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = VerifiedGreen)
        }
    }
}
