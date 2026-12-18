package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.service.MusicSleepTimerManager
import com.example.ui.components.ChristmasSnowCapRim
import com.example.ui.components.HolidayFairyLightsStrip
import com.example.ui.components.HollyMistletoeSticker
import com.example.ui.components.SantaHatSticker
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasPine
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
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MusicFullPlayerSheet(
    track: MusicTrack,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isFavorite: Boolean,
    isDownloaded: Boolean = false,
    isDownloading: Boolean = false,
    statusNote: String?,
    progressFraction: Float,
    currentPositionMs: Long,
    totalDurationMs: Long,
    onDismiss: () -> Unit,
    onSeekToFraction: (Float) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPreviousTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleOfflineDownload: (() -> Unit)? = null,
    isShuffleEnabled: Boolean = false,
    repeatMode: Int = Player.REPEAT_MODE_ALL,
    sleepTimerRemainingSec: Long? = null,
    stopAfterCurrentTrack: Boolean = false,
    autoGroupRadioEnabled: Boolean = true,
    activeGroupMood: MusicMood? = null,
    playbackSpeed: Float = 1.0f,
    crossfadeSeconds: Int = 0,
    onToggleShuffle: () -> Unit = {},
    onCycleRepeatMode: () -> Unit = {},
    onOpenSleepTimer: () -> Unit = {},
    onToggleAutoGroupRadio: () -> Unit = {},
    onCyclePlaybackSpeed: () -> Unit = {},
    onOpenQueue: () -> Unit = {},
    onOpenLyrics: (() -> Unit)? = null,
    onOpenEqualizer: (() -> Unit)? = null,
    onShareTrack: (() -> Unit)? = null,
    onOpenTrackOptions: (() -> Unit)? = null,
    onAddToPlaylist: (() -> Unit)? = null,
    onOpenArtist: ((String) -> Unit)? = null,
    onOpenAlbum: ((String, String) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accentColor by animateColorAsState(
        targetValue = Color(track.accentHex),
        animationSpec = tween(500),
        label = "full_player_accent"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightBg,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.28f),
                            MidnightSurface,
                            MidnightBg
                        )
                    )
                )
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .navigationBarsPadding()
                .testTag("music_full_player_sheet"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HolidayFairyLightsStrip(
                bulbCount = 18,
                stripHeight = 13.dp
            )

            // Top Sheet Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimize Player",
                        tint = TextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HollyMistletoeSticker(size = 16.dp)
                    Text(
                        text = activeGroupMood?.label?.uppercase() ?: "NOW PLAYING",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ChristmasGold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenQueue,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("full_player_queue_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = "Open Queue",
                            tint = TextPrimary
                        )
                    }
                    if (onOpenTrackOptions != null) {
                        IconButton(
                            onClick = onOpenTrackOptions,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("full_player_more_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More Song Options",
                                tint = TextPrimary
                            )
                        }
                    }
                }
            }

            // Large HD Studio Artwork with Christmas frame & stickers
            Surface(
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(
                    1.6.dp,
                    Brush.linearGradient(
                        listOf(
                            ChristmasCrimson.copy(alpha = 0.85f),
                            ChristmasGold.copy(alpha = 0.85f),
                            ChristmasPine.copy(alpha = 0.85f)
                        )
                    )
                ),
                shadowElevation = 20.dp,
                modifier = Modifier.size(256.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!track.artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = track.artworkUrl,
                            contentDescription = "${track.title} Cover",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        listOf(accentColor.copy(alpha = 0.5f), MidnightSurface)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(84.dp)
                            )
                        }
                    }

                    ChristmasSnowCapRim(
                        height = 6.dp,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                    SantaHatSticker(
                        size = 28.dp,
                        tiltDegrees = -14f,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    )
                    HollyMistletoeSticker(
                        size = 24.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    )
                }
            }

            // Title, Artist, Favorite Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${track.artist} • ${track.album}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (onOpenArtist != null && !track.isLiveRadio) ElectricCyan else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (onOpenArtist != null && !track.isLiveRadio) {
                            Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onOpenArtist(track.artist) }
                                .padding(vertical = 2.dp)
                        } else {
                            Modifier
                        }
                    )
                }

                if (onAddToPlaylist != null && !track.isLiveRadio) {
                    IconButton(
                        onClick = onAddToPlaylist,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            contentDescription = "Add to Playlist",
                            tint = ElectricCyan,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                if (onToggleOfflineDownload != null && !track.isLiveRadio) {
                    IconButton(
                        onClick = onToggleOfflineDownload,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        if (isDownloading) {
                            CircularProgressIndicator(
                                color = VerifiedGreen,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                                contentDescription = if (isDownloaded) "Downloaded Offline" else "Save to Offline Vault",
                                tint = if (isDownloaded) VerifiedGreen else TextSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove Favorite" else "Save Favorite",
                        tint = if (isFavorite) ErrorCoral else TextSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Seek Slider & Clocks (or Continuous Live Radio badge)
            if (track.isLiveRadio) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VerifiedGreenBg,
                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "LIVE 24/7 RADIO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = VerifiedGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = progressFraction.coerceIn(0f, 1f),
                        onValueChange = onSeekToFraction,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor,
                            inactiveTrackColor = MidnightSurfaceHigh
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatFullPlayerClock(currentPositionMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = formatFullPlayerClock(totalDurationMs.takeIf { it > 0L } ?: track.durationMillis),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // Studio Transport Controls (Spotify-style: Shuffle, Prev, Play/Pause, Next, Repeat/Loop)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_shuffle_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = if (isShuffleEnabled) "Shuffle Enabled" else "Shuffle Off",
                        tint = if (isShuffleEnabled) VerifiedGreen else TextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onPreviousTrack,
                    modifier = Modifier
                        .size(52.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_prev_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous Track",
                        tint = TextPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Surface(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    color = if (track.isFullStream) VerifiedGreen else ElectricCyan,
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .size(70.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_play_pause_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                color = TextOnAccent,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = TextOnAccent,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onNextTrack,
                    modifier = Modifier
                        .size(52.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_next_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next Track",
                        tint = TextPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                val repeatIsOne = repeatMode == Player.REPEAT_MODE_ONE
                val repeatActive = repeatMode != Player.REPEAT_MODE_OFF
                IconButton(
                    onClick = onCycleRepeatMode,
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_repeat_btn")
                ) {
                    Icon(
                        imageVector = if (repeatIsOne) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = when (repeatMode) {
                            Player.REPEAT_MODE_ONE -> "Repeat Current Song"
                            Player.REPEAT_MODE_ALL -> "Repeat Queue"
                            else -> "Repeat Off"
                        },
                        tint = when {
                            repeatIsOne -> OfficialGold
                            repeatActive -> VerifiedGreen
                            else -> TextMuted
                        },
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Spotify Mode Strip: Loop Mode badge + Sleep Timer + Auto-Group Continuous Radio
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onCycleRepeatMode,
                    shape = RoundedCornerShape(999.dp),
                    color = when (repeatMode) {
                        Player.REPEAT_MODE_ONE -> OfficialGoldBg
                        Player.REPEAT_MODE_ALL -> VerifiedGreenBg
                        else -> MidnightSurfaceElevated
                    },
                    border = BorderStroke(
                        1.dp,
                        when (repeatMode) {
                            Player.REPEAT_MODE_ONE -> OfficialGold.copy(alpha = 0.65f)
                            Player.REPEAT_MODE_ALL -> VerifiedGreen.copy(alpha = 0.55f)
                            else -> MidnightBorder
                        }
                    ),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = when (repeatMode) {
                            Player.REPEAT_MODE_ONE -> "Repeat: 1 Song 🔁"
                            Player.REPEAT_MODE_ALL -> "Repeat: Loop Queue"
                            else -> "Repeat: Off"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when (repeatMode) {
                            Player.REPEAT_MODE_ONE -> OfficialGold
                            Player.REPEAT_MODE_ALL -> VerifiedGreen
                            else -> TextSecondary
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }

                val timerActive = sleepTimerRemainingSec != null || stopAfterCurrentTrack
                Surface(
                    onClick = onOpenSleepTimer,
                    shape = RoundedCornerShape(999.dp),
                    color = if (timerActive) SoftVioletContainer else MidnightSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (timerActive) SoftViolet.copy(alpha = 0.7f) else MidnightBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_sleep_timer_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Open Sleep Timer",
                            tint = if (timerActive) SoftViolet else TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = when {
                                sleepTimerRemainingSec != null ->
                                    "Sleep ${MusicSleepTimerManager.formatCountdown(sleepTimerRemainingSec)}"
                                stopAfterCurrentTrack -> "Stop After Song"
                                else -> "Sleep Timer"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (timerActive) SoftViolet else TextPrimary
                        )
                    }
                }

                Surface(
                    onClick = onToggleAutoGroupRadio,
                    shape = RoundedCornerShape(999.dp),
                    color = if (autoGroupRadioEnabled) ElectricCyanContainer else MidnightSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (autoGroupRadioEnabled) ElectricCyan.copy(alpha = 0.65f) else MidnightBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_group_radio_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Toggle Auto-Group Continuous Radio",
                            tint = if (autoGroupRadioEnabled) ElectricCyan else TextMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (autoGroupRadioEnabled) {
                                "Group: ${activeGroupMood?.label ?: "Auto"}"
                            } else {
                                "Group Off"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (autoGroupRadioEnabled) ElectricCyan else TextSecondary
                        )
                    }
                }

                val speedActive = playbackSpeed != 1.0f
                Surface(
                    onClick = onCyclePlaybackSpeed,
                    shape = RoundedCornerShape(999.dp),
                    color = if (speedActive) VerifiedGreenBg else MidnightSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (speedActive) VerifiedGreen.copy(alpha = 0.65f) else MidnightBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_speed_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = "Playback Speed",
                            tint = if (speedActive) VerifiedGreen else TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${playbackSpeed}x",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (speedActive) VerifiedGreen else TextPrimary
                        )
                    }
                }

                Surface(
                    onClick = onOpenQueue,
                    shape = RoundedCornerShape(999.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = "Queue",
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Queue",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }

                if (onOpenLyrics != null && !track.isLiveRadio) {
                    Surface(
                        onClick = onOpenLyrics,
                        shape = RoundedCornerShape(999.dp),
                        color = OfficialGoldBg,
                        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("full_player_lyrics_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lyrics,
                                contentDescription = "Lyrics",
                                tint = OfficialGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Lyrics",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = OfficialGold
                            )
                        }
                    }
                }

                if (onOpenEqualizer != null) {
                    val eqActive = crossfadeSeconds > 0
                    Surface(
                        onClick = onOpenEqualizer,
                        shape = RoundedCornerShape(999.dp),
                        color = if (eqActive) VerifiedGreenBg else MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, if (eqActive) VerifiedGreen.copy(alpha = 0.65f) else MidnightBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("full_player_eq_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Equalizer,
                                contentDescription = "Equalizer & Crossfade",
                                tint = VerifiedGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (crossfadeSeconds > 0) "EQ • ${crossfadeSeconds}s" else "Equalizer",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (eqActive) VerifiedGreen else TextPrimary
                            )
                        }
                    }
                }

                if (onShareTrack != null) {
                    Surface(
                        onClick = onShareTrack,
                        shape = RoundedCornerShape(999.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share Song",
                                tint = ElectricCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Share",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                    }
                }

                if (onOpenAlbum != null && !track.isLiveRadio && track.album.isNotBlank()) {
                    Surface(
                        onClick = { onOpenAlbum(track.album, track.artist) },
                        shape = RoundedCornerShape(999.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Album,
                                contentDescription = "View Album",
                                tint = ElectricCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Album",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            if (!statusNote.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MidnightSurfaceHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = OfficialGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

private fun formatFullPlayerClock(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(totalSec / 60L, totalSec % 60L)
}
