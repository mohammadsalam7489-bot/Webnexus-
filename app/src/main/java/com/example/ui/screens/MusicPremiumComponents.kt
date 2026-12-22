package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.service.MusicSleepTimerManager
import com.example.ui.components.WinterFrostSheetBox
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@Composable
fun MusicHeroVinylBanner(
    loadedLibraryCount: Int,
    favoritesCount: Int,
    phoneSongsCount: Int = 0,
    offlineVaultCount: Int = 0,
    previewArtworks: List<String> = emptyList(),
    onJumpToOnlineSearch: () -> Unit,
    onOpenOfflineVault: (() -> Unit)? = null,
    onPickPhoneSongs: (() -> Unit)? = null,
    onSelectMoodGroup: ((MusicMood) -> Unit)? = null,
    onOpenFavorites: (() -> Unit)? = null,
    onOpenAiDj: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Authentic Spotify Home 8-Tile (4x2) Borderless 56dp Shortcut Grid
    val tileSpecs = listOf(
        Triple(
            if (favoritesCount > 0) "Liked Songs ($favoritesCount)" else "Liked Songs",
            Icons.Rounded.Favorite,
            listOf(Color(0xFF450AF5), Color(0xFFC4EFD9))
        ) to { onOpenFavorites?.invoke() ?: onJumpToOnlineSearch() },
        Triple(
            "AI DJ Mix",
            Icons.Rounded.AutoAwesome,
            listOf(Color(0xFF1DB954), Color(0xFF006450))
        ) to { onOpenAiDj?.invoke() ?: onJumpToOnlineSearch() },
        Triple(
            "Shaadi & DJ",
            Icons.Rounded.AutoAwesome,
            listOf(Color(0xFFBA5D07), Color(0xFFE8115B))
        ) to { onSelectMoodGroup?.invoke(MusicMood.WEDDING_SHAADI) ?: onJumpToOnlineSearch() },
        Triple(
            "Punjabi Fire",
            Icons.Rounded.GraphicEq,
            listOf(Color(0xFF1E3264), Color(0xFF539DF3))
        ) to { onSelectMoodGroup?.invoke(MusicMood.PUNJABI) ?: onJumpToOnlineSearch() },
        Triple(
            "Bhojpuri Hits",
            Icons.Rounded.Album,
            listOf(Color(0xFFE13300), Color(0xFFFF9F43))
        ) to { onSelectMoodGroup?.invoke(MusicMood.BHOJPURI) ?: onJumpToOnlineSearch() },
        Triple(
            if (offlineVaultCount > 0) "Offline ($offlineVaultCount)" else "Offline Vault",
            Icons.Rounded.DownloadDone,
            listOf(Color(0xFF006450), Color(0xFF1ED760))
        ) to { onOpenOfflineVault?.invoke() ?: onJumpToOnlineSearch() },
        Triple(
            "90s Retro Gold",
            Icons.Rounded.Radio,
            listOf(Color(0xFF8400E7), Color(0xFFC77DFF))
        ) to { onSelectMoodGroup?.invoke(MusicMood.RETRO_90S) ?: onJumpToOnlineSearch() },
        Triple(
            if (phoneSongsCount > 0) "Local MP3 ($phoneSongsCount)" else "Phone MP3",
            Icons.Rounded.FolderOpen,
            listOf(Color(0xFF282828), Color(0xFF4A4A4A))
        ) to { onPickPhoneSongs?.invoke() ?: onJumpToOnlineSearch() }
    )

    val testTags = listOf(
        "music_tile_liked",
        "music_tile_ai_dj",
        "music_tile_shaadi",
        "music_tile_punjabi",
        "music_tile_bhojpuri",
        "music_banner_offline_vault_btn",
        "music_tile_retro",
        "music_banner_pick_phone_btn"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tileSpecs.indices.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { idx ->
                    val (triple, action) = tileSpecs[idx]
                    val (label, icon, grad) = triple
                    // Tile 0 (Liked Songs) always keeps iconic Spotify purple-lavender gradient + heart
                    val artUrl = if (idx == 0) null else previewArtworks.getOrNull(idx - 1)
                    SpotifyQuickTile(
                        title = label,
                        icon = icon,
                        gradientColors = grad,
                        artworkUrl = artUrl,
                        onClick = action,
                        testTag = testTags[idx],
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotifyQuickTile(
    title: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    artworkUrl: String?,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(4.dp),
        color = Color(0xFF282828),
        modifier = modifier
            .height(56.dp)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Brush.linearGradient(gradientColors)),
                contentAlignment = Alignment.Center
            ) {
                if (!artworkUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = artworkUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    lineHeight = 15.sp
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 9.dp)
            )
        }
    }
}

@Composable
fun SpotifyRecentlyPlayedRow(
    tracks: List<MusicTrack>,
    activeTrackId: String?,
    onPlayTrack: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tracks.isEmpty()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Jump back in",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp
            ),
            color = Color.White
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(tracks, key = { "recent_${it.id}" }) { track ->
                val isCurrent = track.id == activeTrackId
                Column(
                    modifier = Modifier
                        .width(146.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onPlayTrack(track) }
                        .testTag("recent_track_${track.id}"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(146.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF282828)),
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
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = track.title,
                                tint = Color.White,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        ),
                        color = if (isCurrent) VerifiedGreen else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun MusicTrackRowCard(
    track: MusicTrack,
    isActiveTrack: Boolean,
    isPlayingNow: Boolean,
    isBufferingThisTrack: Boolean,
    isFavorite: Boolean,
    isDownloaded: Boolean = false,
    isDownloading: Boolean = false,
    onPlayClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleOfflineDownload: (() -> Unit)? = null,
    onRemoveTrack: (() -> Unit)? = null,
    onAddToQueue: (() -> Unit)? = null,
    onAddToPlaylist: (() -> Unit)? = null,
    onMoreOptionsClick: (() -> Unit)? = null,
    onArtistClick: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = Color(track.accentHex)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isActiveTrack) MidnightSurfaceHigh.copy(alpha = 0.78f) else Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onPlayClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Standard Spotify 48dp Square Album Art (4dp radius)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accent.copy(alpha = 0.42f), MidnightSurface)
                        )
                    ),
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
                    Icon(
                        imageVector = if (isActiveTrack && isPlayingNow) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                        contentDescription = track.title,
                        tint = if (isActiveTrack) VerifiedGreen else accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Clean 2-Line Spotify Track Metadata (Title + Artist)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = if (isActiveTrack) VerifiedGreen else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isActiveTrack && isPlayingNow) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Playing",
                            tint = VerifiedGreen,
                            modifier = Modifier.size(13.dp)
                        )
                    } else if (track.isLiveRadio) {
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = VerifiedGreenBg
                        ) {
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp
                                ),
                                color = VerifiedGreen,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    } else if (isDownloaded) {
                        Icon(
                            imageVector = Icons.Rounded.DownloadDone,
                            contentDescription = "Downloaded offline",
                            tint = VerifiedGreen,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = if (track.isLiveRadio) track.artist else "${track.artist} • ${track.durationLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = if (onArtistClick != null && !track.isLiveRadio) TextSecondary else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (onArtistClick != null && !track.isLiveRadio) {
                            Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onArtistClick(track.artist) }
                        } else {
                            Modifier
                        }
                    )
                }
            }

            // Crisp Spotify Right Controls (Zero Crowding, 48dp Touch Targets)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isDownloading || isBufferingThisTrack) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = VerifiedGreen,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    }
                } else if (onMoreOptionsClick == null) {
                    if (onAddToPlaylist != null && !track.isLiveRadio) {
                        IconButton(onClick = onAddToPlaylist) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                                contentDescription = "Save to Playlist",
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else if (onAddToQueue != null && !track.isLiveRadio) {
                        IconButton(onClick = onAddToQueue) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                                contentDescription = "Add to Queue",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (onToggleOfflineDownload != null && !track.isLiveRadio) {
                        IconButton(onClick = onToggleOfflineDownload) {
                            Icon(
                                imageVector = if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                                contentDescription = if (isDownloaded) "Downloaded Offline" else "Save Offline",
                                tint = if (isDownloaded) VerifiedGreen else TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove Liked" else "Like Song",
                        tint = if (isFavorite) VerifiedGreen else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (onRemoveTrack != null) {
                    IconButton(onClick = onRemoveTrack) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove from Offline Vault",
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else if (onMoreOptionsClick != null) {
                    IconButton(onClick = onMoreOptionsClick) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "More Options for ${track.title}",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    IconButton(onClick = onPlayClick) {
                        Icon(
                            imageVector = if (isActiveTrack && isPlayingNow) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isActiveTrack && isPlayingNow) "Pause" else "Play",
                            tint = if (isActiveTrack) VerifiedGreen else TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MusicMiniPlayerDock(
    track: MusicTrack,
    isPlaying: Boolean,
    isBuffering: Boolean,
    statusNote: String?,
    progressFraction: Float,
    currentPositionMs: Long,
    totalDurationMs: Long,
    onSeekToFraction: (Float) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onClosePlayer: () -> Unit,
    onExpandPlayer: () -> Unit = {},
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    isShuffleEnabled: Boolean = false,
    repeatMode: Int = Player.REPEAT_MODE_ALL,
    sleepTimerRemainingSec: Long? = null,
    stopAfterCurrentTrack: Boolean = false,
    activeGroupLabel: String? = null,
    onToggleShuffle: () -> Unit = {},
    onCycleRepeatMode: () -> Unit = {},
    onOpenSleepTimer: () -> Unit = {},
    onOpenQueue: () -> Unit = {},
    onOpenLyrics: (() -> Unit)? = null,
    onOpenEqualizer: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accentColor = Color(track.accentHex)
    // Authentic Spotify 56dp borderless dark floating mini-player bar sitting above Bottom Nav
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFF282828),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("music_mini_player_dock")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(start = 8.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onExpandPlayer)
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF3E3E3E)),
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
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = VerifiedGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                !statusNote.isNullOrBlank() -> "${track.artist} • $statusNote"
                                !activeGroupLabel.isNullOrBlank() && !track.isLiveRadio -> "${track.artist} • $activeGroupLabel"
                                track.isLiveRadio -> "${track.artist} • Live Radio"
                                else -> track.artist
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                            color = if (!statusNote.isNullOrBlank()) OfficialGold else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (onToggleFavorite != null) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove Liked" else "Like Song",
                            tint = if (isFavorite) VerifiedGreen else Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                IconButton(onClick = onTogglePlayPause) {
                    if (isBuffering) {
                        CircularProgressIndicator(
                            color = VerifiedGreen,
                            modifier = Modifier.size(19.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                IconButton(onClick = onNextTrack) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next Song",
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            if (!track.isLiveRadio) {
                LinearProgressIndicator(
                    progress = { progressFraction.coerceIn(0f, 1f) },
                    color = Color.White,
                    trackColor = Color(0x3DFFFFFF),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .height(2.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifyQueueBottomSheet(
    queueTracks: List<MusicTrack>,
    currentIndex: Int,
    onJumpToIndex: (Int) -> Unit,
    onMoveUpIndex: ((Int) -> Unit)? = null,
    onRemoveIndex: ((Int) -> Unit)? = null,
    onClearUpcoming: (() -> Unit)? = null,
    onSaveQueueAsPlaylist: (() -> Unit)? = null,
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
                .testTag("spotify_queue_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = VerifiedGreen
                    )
                    Text(
                        text = "Queue (${queueTracks.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onSaveQueueAsPlaylist != null && queueTracks.isNotEmpty()) {
                        TextButton(onClick = onSaveQueueAsPlaylist) {
                            Text("Save Mix", color = ElectricCyan)
                        }
                    }
                    if (onClearUpcoming != null && queueTracks.size > 1) {
                        TextButton(onClick = onClearUpcoming) {
                            Text("Clear Next", color = ErrorCoral)
                        }
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = VerifiedGreen)
                    }
                }
            }

            if (queueTracks.isEmpty()) {
                Text(
                    text = "Play any song to build your queue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(queueTracks, key = { idx, t -> "q_${idx}_${t.id}" }) { idx, item ->
                        val isNow = idx == currentIndex
                        Surface(
                            onClick = { onJumpToIndex(idx) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isNow) MidnightSurfaceHigh else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isNow) "▶" else "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isNow) VerifiedGreen else TextMuted,
                                    modifier = Modifier.width(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isNow) VerifiedGreen else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.artist,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (onMoveUpIndex != null && idx > 0 && idx != currentIndex) {
                                    IconButton(
                                        onClick = { onMoveUpIndex(idx) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowUpward,
                                            contentDescription = "Move Up",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                if (onRemoveIndex != null && !isNow) {
                                    IconButton(
                                        onClick = { onRemoveIndex(idx) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove from Queue",
                                            tint = ErrorCoral,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = item.durationLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MusicSleepTimerDialog(
    remainingSeconds: Long?,
    stopAfterCurrentTrack: Boolean,
    configuredMinutes: Int?,
    onSelectMinutes: (Int) -> Unit,
    onSelectEndOfTrack: () -> Unit,
    onCancelTimer: () -> Unit,
    onDismiss: () -> Unit
) {
    var customMinutesInput by remember(configuredMinutes) {
        mutableStateOf(configuredMinutes?.toString() ?: "30")
    }
    var customError by remember { mutableStateOf<String?>(null) }

    val presets = listOf(10, 15, 30, 45, 60, 90)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = SoftViolet
                )
                Text(
                    text = "Sleep Timer",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (remainingSeconds != null || stopAfterCurrentTrack) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftVioletContainer,
                        border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = when {
                                    remainingSeconds != null ->
                                        "Auto-stop in ${MusicSleepTimerManager.formatCountdown(remainingSeconds)}"
                                    else -> "Music will stop after the current song finishes"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = SoftViolet
                            )
                            Text(
                                text = "Background playback & screen-off timer active.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Choose how long music plays before automatically pausing:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { mins ->
                        val selected = configuredMinutes == mins && remainingSeconds != null
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onSelectMinutes(mins)
                                onDismiss()
                            },
                            label = { Text("$mins min") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftVioletContainer,
                                selectedLabelColor = SoftViolet,
                                containerColor = MidnightSurfaceElevated,
                                labelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MidnightBorder,
                                selectedBorderColor = SoftViolet
                            ),
                            modifier = Modifier.testTag("sleep_preset_$mins")
                        )
                    }

                    FilterChip(
                        selected = stopAfterCurrentTrack,
                        onClick = {
                            onSelectEndOfTrack()
                            onDismiss()
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("End of song") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OfficialGoldBg,
                            selectedLabelColor = OfficialGold,
                            selectedLeadingIconColor = OfficialGold,
                            containerColor = MidnightSurfaceElevated,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = stopAfterCurrentTrack,
                            borderColor = MidnightBorder,
                            selectedBorderColor = OfficialGold
                        ),
                        modifier = Modifier.testTag("sleep_preset_end_song")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customMinutesInput,
                        onValueChange = { raw ->
                            customMinutesInput = raw.filter { it.isDigit() }.take(3)
                            customError = null
                        },
                        singleLine = true,
                        label = { Text("Custom minutes") },
                        placeholder = { Text("e.g. 30") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = customError != null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = ElectricCyan,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sleep_custom_minutes_input")
                    )
                    Button(
                        onClick = {
                            val parsed = customMinutesInput.trim().toIntOrNull()
                            if (parsed == null || parsed !in 1..720) {
                                customError = "Enter 1–720 min"
                            } else {
                                onSelectMinutes(parsed)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = TextOnAccent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("sleep_custom_set_btn")
                    ) {
                        Text("Set", fontWeight = FontWeight.Bold)
                    }
                }

                if (customError != null) {
                    Text(
                        text = customError!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorCoral
                    )
                }
            }
        },
        dismissButton = {
            if (remainingSeconds != null || stopAfterCurrentTrack) {
                OutlinedButton(
                    onClick = {
                        onCancelTimer()
                        onDismiss()
                    },
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("sleep_turn_off_btn")
                ) {
                    Text("Turn Off Timer", color = ErrorCoral)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = ElectricCyan)
            }
        }
    )
}

private fun formatTrackClock(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(totalSec / 60L, totalSec % 60L)
}

@Composable
fun RecentSearchesRow(
    recentQueries: List<String>,
    onSelectQuery: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (recentQueries.isEmpty()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Recent Searches",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = TextPrimary
            )
            TextButton(onClick = onClearHistory) {
                Text("Clear", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(recentQueries) { q ->
                FilterChip(
                    selected = false,
                    onClick = { onSelectQuery(q) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    label = { Text(q, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MidnightSurfaceElevated,
                        labelColor = TextPrimary,
                        iconColor = ElectricCyan
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = false,
                        borderColor = MidnightBorder
                    )
                )
            }
        }
    }
}

private data class BrowseGenreTile(
    val title: String,
    val query: String,
    val solidColor: Color,
    val accentTileColor: Color
)

@Composable
fun BrowseGenresGrid(
    onSelectGenreQuery: (String) -> Unit,
    previewArtworks: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    // Authentic Screenshot 3 solid saturated Spotify Search genre cards + tilted album art bottom-right
    val genres = remember {
        listOf(
            BrowseGenreTile("Music", "Bollywood Top Hindi Hits", Color(0xFFDC148C), Color(0xFFFF7EB6)),
            BrowseGenreTile("Podcasts", "Hindi Podcast Trending India", Color(0xFF006450), Color(0xFF1ED760)),
            BrowseGenreTile("Punjabi Fire", "Karan Aujla Diljit Dosanjh", Color(0xFF273A7D), Color(0xFF539DF3)),
            BrowseGenreTile("Live & DJ", "Bollywood Wedding DJ Dance", Color(0xFF8400E7), Color(0xFFC77DFF)),
            BrowseGenreTile("Home of I-Pop", "Trending Instagram Reels Songs", Color(0xFF1E3264), Color(0xFF38EF7D)),
            BrowseGenreTile("Made For You", "Hindi Lofi Slowed Reverb", Color(0xFFA56752), Color(0xFFE0B4A4)),
            BrowseGenreTile("Bhojpuri Hits", "Pawan Singh Khesari Lal", Color(0xFFE8115B), Color(0xFFFF80AB)),
            BrowseGenreTile("90s & Phonk", "90s Bollywood Kumar Sanu", Color(0xFFE13300), Color(0xFFFFA726))
        )
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Browse all",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            ),
            color = Color.White
        )
        genres.chunked(2).forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEachIndexed { colIdx, tile ->
                    val artUrl = previewArtworks.getOrNull(rowIdx * 2 + colIdx)
                    Surface(
                        onClick = { onSelectGenreQuery(tile.query) },
                        shape = RoundedCornerShape(6.dp),
                        color = tile.solidColor,
                        modifier = Modifier
                            .weight(1f)
                            .height(96.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("browse_genre_${tile.title.lowercase().replace(" ", "_")}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = tile.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.5.sp,
                                    lineHeight = 19.sp
                                ),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(end = 42.dp)
                            )
                            // Rotated bottom-right square cover tile matching Screenshot 3
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(56.dp)
                                    .graphicsLayer {
                                        rotationZ = 24f
                                        translationX = 16f
                                        translationY = 18f
                                    }
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(tile.accentTileColor.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!artUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = artUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.9f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

