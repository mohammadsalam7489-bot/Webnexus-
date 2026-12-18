package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.data.network.OnlineMovieSearchState
import com.example.model.OnlineMovieSearchResult
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OnlineMovieSearchPanel(
    searchState: OnlineMovieSearchState,
    myListIds: Set<String> = emptySet(),
    onToggleMyList: (OnlineMovieSearchResult) -> Unit = {},
    onDismissSearch: () -> Unit,
    onWatchOnline: (OnlineMovieSearchResult) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (searchState) {
        OnlineMovieSearchState.Idle -> Unit

        is OnlineMovieSearchState.Loading -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CinemaCardSurface,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = NetflixRed,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Finding HD streams for \"${searchState.query}\"…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismissSearch,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_online_movie_search")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close online search", tint = TextSecondary)
                    }
                }
            }
        }

        is OnlineMovieSearchState.Empty -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CinemaCardSurface,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = searchState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismissSearch,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_online_movie_search")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextSecondary)
                    }
                }
            }
        }

        is OnlineMovieSearchState.Results -> {
            Column(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Online Streams (${searchState.items.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )

                searchState.items.forEach { item ->
                    NetflixOnlineResultRowCard(
                        item = item,
                        isSaved = item.id in myListIds,
                        onToggleSave = { onToggleMyList(item) },
                        onWatchOnline = { onWatchOnline(item) },
                        onOpenUrl = onOpenUrl
                    )
                }
            }
        }
    }
}

@Composable
private fun NetflixOnlineResultRowCard(
    item: OnlineMovieSearchResult,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onWatchOnline: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val context = LocalContext.current
    val painter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(context)
            .data(item.posterUrl)
            .crossfade(true)
            .build()
    )
    val imageLoaded = painter.state is AsyncImagePainter.State.Success

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CinemaCardSurface,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    ChristmasCrimson.copy(alpha = 0.45f),
                    ChristmasGold.copy(alpha = 0.4f),
                    ChristmasPine.copy(alpha = 0.4f)
                )
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onWatchOnline)
            .testTag("online_movie_card_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 2:3 Poster Thumbnail
            Box(
                modifier = Modifier
                    .width(74.dp)
                    .height(106.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A202E)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painter,
                    contentDescription = "${item.title} poster",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (painter.state is AsyncImagePainter.State.Loading) {
                    CircularProgressIndicator(
                        color = NetflixRed,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else if (!imageLoaded) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(28.dp)
                    )
                }

                ChristmasSnowCapRim(
                    height = 4.dp,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
                ChristmasCornerSticker(
                    seedKey = item.id,
                    size = 16.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                )

                // Clean quality badge in top corner
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (item.qualityLabel.contains("HD", ignoreCase = true)) NetflixRed else Color(0xCC111622),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    Text(
                        text = item.qualityLabel.substringBefore(" "),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = listOfNotNull(
                        item.year.takeIf { it.isNotBlank() },
                        item.languageTag.takeIf { it.isNotBlank() },
                        item.durationLabel,
                        item.fileSizeLabel
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onWatchOnline,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("online_movie_watch_${item.id}")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Play",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    if (!item.directMp4DownloadUrl.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onOpenUrl(item.directMp4DownloadUrl) },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("online_movie_download_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = "Download ${item.title}",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onOpenUrl(item.archiveDetailsUrl) },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("online_movie_archive_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open source",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("online_movie_save_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Save to My List",
                            tint = if (isSaved) NetflixRed else Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
            }
        }
    }
}
