package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.MusicCatalogRepository
import com.example.data.network.MusicOnlineSearchService
import com.example.model.MusicTrack
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Compact in-RGB Song Search & Quick Switcher.
 * Allows users to search and change music seamlessly without ever exiting the Car RGB light show.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RgbSongSearchSheet(
    currentTrack: MusicTrack?,
    initialTracks: List<MusicTrack>,
    primaryAccent: Color,
    secondaryAccent: Color,
    onSelectTrack: (MusicTrack) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    val searchResults = remember { mutableStateListOf<MusicTrack>() }
    var searchError by remember { mutableStateOf<String?>(null) }

    val trendingPills = remember {
        listOf(
            "Trending Reels",
            "Bhojpuri DJ",
            "Shaadi Dance",
            "Arijit Singh",
            "Karan Aujla",
            "Pawan Singh",
            "Diljit Dosanjh",
            "Lo-Fi Chill",
            "90s Retro",
            "Gym Phonk",
            "South Mass"
        )
    }

    val performSearch: (String) -> Unit = { query ->
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            searchJob?.cancel()
            isSearching = true
            searchError = null
            searchJob = scope.launch {
                try {
                    val state = MusicOnlineSearchService.searchOnlineSongs(trimmed)
                    searchResults.clear()
                    when (state) {
                        is com.example.data.network.MusicOnlineSearchState.Results -> {
                            if (state.tracks.isNotEmpty()) {
                                searchResults.addAll(state.tracks)
                            } else {
                                searchError = "No songs found for \"$trimmed\". Try another name."
                            }
                        }
                        is com.example.data.network.MusicOnlineSearchState.Empty -> {
                            searchError = state.message.ifBlank { "No songs found for \"$trimmed\"." }
                        }
                        else -> {
                            searchError = "No songs found for \"$trimmed\"."
                        }
                    }
                } catch (e: Exception) {
                    searchError = "Could not reach online library. Check connection."
                } finally {
                    isSearching = false
                }
            }
        } else if (trimmed.isEmpty()) {
            searchJob?.cancel()
            isSearching = false
            searchResults.clear()
            searchError = null
        }
    }

    LaunchedEffect(searchQuery) {
        if (searchQuery.trim().length >= 2) {
            delay(400L) // Debounce typing
            performSearch(searchQuery)
        } else if (searchQuery.trim().isEmpty()) {
            searchResults.clear()
            isSearching = false
            searchError = null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF07090F),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 10.dp)
                .testTag("rgb_song_search_sheet")
        ) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = primaryAccent.copy(alpha = 0.18f),
                    border = BorderStroke(0.8.dp, primaryAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Search Songs • Car RGB",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                    Text(
                        text = "Play songs instantly without exiting RGB",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA0AEC0)
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("rgb_search_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Search",
                        tint = Color.White
                    )
                }
            }

            // Search Input Box
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = Color(0xFF131722),
                border = BorderStroke(1.dp, primaryAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = primaryAccent,
                        modifier = Modifier.size(20.dp)
                    )

                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        ),
                        cursorBrush = SolidColor(primaryAccent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                performSearch(searchQuery)
                            }
                        ),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search song, singer (Arijit, Karan Aujla, Pawan Singh...)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF718096),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("rgb_search_input_field")
                    )

                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                searchResults.clear()
                                isSearching = false
                            },
                            modifier = Modifier
                                .size(32.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = Color(0xFFA0AEC0),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Trending Pills Row (1-Tap search suggestions)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                items(trendingPills) { pill ->
                    val isSelected = searchQuery.equals(pill, ignoreCase = true)
                    Surface(
                        onClick = {
                            searchQuery = pill
                            focusManager.clearFocus()
                            performSearch(pill)
                        },
                        shape = RoundedCornerShape(99.dp),
                        color = if (isSelected) primaryAccent.copy(alpha = 0.25f) else Color(0xFF10141E),
                        border = BorderStroke(
                            0.8.dp,
                            if (isSelected) primaryAccent else Color(0xFF2D3748)
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = pill,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                            ),
                            color = if (isSelected) primaryAccent else Color(0xFFE2E8F0),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Results / Loading / Initial Showcase
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                if (isSearching) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = primaryAccent,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Searching \"$searchQuery\" in 320kbps full streams...",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA0AEC0)
                        )
                    }
                } else if (searchResults.isNotEmpty()) {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = "Search Results (${searchResults.size}) • Tap to Play in RGB",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = primaryAccent,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }

                        items(searchResults, key = { it.id }) { track ->
                            RgbSearchTrackCard(
                                track = track,
                                isCurrent = track.id == currentTrack?.id,
                                primaryAccent = primaryAccent,
                                secondaryAccent = secondaryAccent,
                                onSelect = {
                                    onSelectTrack(track)
                                    onDismiss()
                                }
                            )
                        }
                    }
                } else if (searchError != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = searchError!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFFC8181),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                } else {
                    // Search is blank -> Show curated & recent tracks
                    val displayList = initialTracks.take(16)
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = "Quick Switcher • Curated for You (Tap to Play)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = primaryAccent,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }

                        if (displayList.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Type any song name above to search online.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF718096)
                                    )
                                }
                            }
                        } else {
                            items(displayList, key = { it.id }) { track ->
                                RgbSearchTrackCard(
                                    track = track,
                                    isCurrent = track.id == currentTrack?.id,
                                    primaryAccent = primaryAccent,
                                    secondaryAccent = secondaryAccent,
                                    onSelect = {
                                        onSelectTrack(track)
                                        onDismiss()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RgbSearchTrackCard(
    track: MusicTrack,
    isCurrent: Boolean,
    primaryAccent: Color,
    secondaryAccent: Color,
    onSelect: () -> Unit
) {
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(14.dp),
        color = if (isCurrent) primaryAccent.copy(alpha = 0.16f) else Color(0xFF10141E),
        border = BorderStroke(
            0.9.dp,
            if (isCurrent) primaryAccent else Color(0xFF1F2937)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("rgb_track_item_${track.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1A202C)),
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
                        tint = primaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold
                    ),
                    color = if (isCurrent) primaryAccent else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.artist} • ${track.album}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFA0AEC0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isCurrent) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = primaryAccent.copy(alpha = 0.20f),
                    border = BorderStroke(0.6.dp, primaryAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Playing",
                            tint = primaryAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "PLAYING",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 9.sp
                            ),
                            color = primaryAccent
                        )
                    }
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1A202C),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play Track",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
