package com.example.ui.components.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Podcasts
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.music.ArtistAlbumSummary
import com.example.data.music.ArtistProfileBundle
import com.example.data.music.PodcastShow
import com.example.model.MusicTrack
import com.example.ui.components.WinterFrostSheetBox
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistProfileSheet(
    artistName: String,
    bundle: ArtistProfileBundle?,
    isLoading: Boolean,
    isFollowing: Boolean,
    onToggleFollow: () -> Unit,
    onPlayTrack: (MusicTrack) -> Unit,
    onPlayAll: (List<MusicTrack>) -> Unit,
    onOpenAlbum: (ArtistAlbumSummary) -> Unit,
    onOpenRelatedArtist: (String) -> Unit,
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
                .testTag("artist_profile_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!bundle?.artworkUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = bundle?.artworkUrl,
                        contentDescription = "$artistName portrait",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = artistName,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = bundle?.bioTagline ?: "Loading artist catalog...",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onToggleFollow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFollowing) VerifiedGreenBg else VerifiedGreen,
                        contentColor = if (isFollowing) VerifiedGreen else TextOnAccent
                    ),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("artist_follow_btn")
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isFollowing) "Following" else "Follow", fontWeight = FontWeight.Bold)
                }
            }

            if (isLoading) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = VerifiedGreen, modifier = Modifier.size(20.dp))
                    Text("Loading ${artistName}'s tracks & bio...", color = TextSecondary)
                }
            } else if (bundle != null) {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!bundle.biography.isNullOrBlank()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightSurfaceElevated,
                                border = BorderStroke(1.dp, MidnightBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = bundle.biography,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    if (bundle.topTracks.isNotEmpty()) {
                        item {
                            Button(
                                onClick = { onPlayAll(bundle.topTracks) },
                                colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Play Top Songs (${bundle.topTracks.size})", fontWeight = FontWeight.Bold)
                            }
                        }
                        item {
                            Text("Popular Tracks", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                        }
                        itemsIndexed(bundle.topTracks.take(8)) { idx, track ->
                            Surface(
                                onClick = { onPlayTrack(track) },
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightSurfaceElevated,
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("${idx + 1}", color = TextSecondary, fontWeight = FontWeight.Bold)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(track.title, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(track.album, color = TextSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${track.title}", tint = VerifiedGreen)
                                }
                            }
                        }
                    }

                    if (bundle.albums.isNotEmpty()) {
                        item {
                            Text("Albums & Singles", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(bundle.albums, key = { it.id }) { album ->
                                    Surface(
                                        onClick = { onOpenAlbum(album) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = MidnightSurfaceElevated,
                                        border = BorderStroke(1.dp, MidnightBorder),
                                        modifier = Modifier.width(134.dp).minimumInteractiveComponentSize()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(118.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MidnightSurface),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (!album.artworkUrl.isNullOrBlank()) {
                                                    AsyncImage(
                                                        model = album.artworkUrl,
                                                        contentDescription = album.title,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Icon(Icons.Rounded.Album, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(36.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(album.title, color = TextPrimary, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${album.tracks.size} tracks", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (bundle.relatedArtists.isNotEmpty()) {
                        item {
                            Text("Related Artists", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(bundle.relatedArtists) { rel ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onOpenRelatedArtist(rel) },
                                        label = { Text(rel) }
                                    )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumDetailSheet(
    album: ArtistAlbumSummary,
    onPlayTrack: (MusicTrack) -> Unit,
    onPlayAll: (List<MusicTrack>) -> Unit,
    onSaveAsPlaylist: (ArtistAlbumSummary) -> Unit,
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
                .testTag("album_detail_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MidnightSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    if (!album.artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = album.artworkUrl,
                            contentDescription = album.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Rounded.Album, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(34.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(album.title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${album.artist} • ${album.year} • ${album.tracks.size} songs", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onPlayAll(album.tracks) },
                    enabled = album.tracks.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Play Album", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onSaveAsPlaylist(album) },
                    enabled = album.tracks.isNotEmpty(),
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null, tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Playlist", color = TextPrimary)
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(album.tracks) { idx, track ->
                    Surface(
                        onClick = { onPlayTrack(track) },
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightSurfaceElevated,
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("${idx + 1}", color = TextSecondary, fontWeight = FontWeight.Bold)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${track.artist} • ${track.durationLabel}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${track.title}", tint = VerifiedGreen)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
        }
    }
}

@Composable
fun PodcastsHeaderAndShowsCard(
    categories: List<String>,
    selectedCategory: String,
    shows: List<PodcastShow>,
    selectedShow: PodcastShow?,
    episodes: List<MusicTrack>,
    episodeProgressMsMap: Map<String, Long> = emptyMap(),
    isLoadingShows: Boolean,
    isLoadingEpisodes: Boolean,
    onSelectCategory: (String) -> Unit,
    onSelectShow: (PodcastShow) -> Unit,
    onPlayEpisode: (MusicTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                val isSel = selectedCategory == cat
                FilterChip(
                    selected = isSel,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricCyanContainer,
                        selectedLabelColor = ElectricCyan,
                        containerColor = MidnightSurfaceElevated,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        if (isLoadingShows) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(20.dp))
                Text("Loading Podcasts & Audio Shows...", color = TextSecondary)
            }
        } else if (shows.isNotEmpty()) {
            Text("Featured Audio Shows", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(shows, key = { it.showId }) { show ->
                    val isSel = selectedShow?.showId == show.showId
                    Surface(
                        onClick = { onSelectShow(show) },
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, if (isSel) ElectricCyan else MidnightBorder),
                        modifier = Modifier.width(148.dp).minimumInteractiveComponentSize()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(132.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(listOf(ElectricCyanContainer, MidnightSurface))),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!show.artworkUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = show.artworkUrl,
                                        contentDescription = show.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(Icons.Rounded.Podcasts, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(40.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(show.title, color = TextPrimary, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(show.author, color = TextSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        if (selectedShow != null) {
            Text(
                text = "Episodes • ${selectedShow.title}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = ElectricCyan
            )
            if (isLoadingEpisodes) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = VerifiedGreen, modifier = Modifier.size(18.dp))
                    Text("Fetching episodes...", color = TextSecondary)
                }
            } else if (episodes.isEmpty()) {
                Text("No streamable episodes found for this RSS feed. Pick another show above.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
            } else {
                episodes.forEach { ep ->
                    val resumeMs = episodeProgressMsMap[ep.id] ?: 0L
                    Surface(
                        onClick = { onPlayEpisode(ep) },
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Podcasts, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ep.title, color = TextPrimary, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                val resumeSuffix = if (resumeMs >= 10_000L) {
                                    val sec = resumeMs / 1000L
                                    " • Resume %d:%02d".format(sec / 60L, sec % 60L)
                                } else {
                                    ""
                                }
                                Text(
                                    text = "${ep.artist} • ${ep.durationLabel}$resumeSuffix",
                                    color = if (resumeSuffix.isNotEmpty()) VerifiedGreen else TextSecondary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${ep.title}", tint = VerifiedGreen)
                        }
                    }
                }
            }
        }
    }
}
