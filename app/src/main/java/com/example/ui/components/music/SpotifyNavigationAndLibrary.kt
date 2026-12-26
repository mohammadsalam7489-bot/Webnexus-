package com.example.ui.components.music

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.ui.components.WinterFrostSheetBox
import com.example.voice.AssistantPhase
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.components.LiveNaxoraLogo
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen

enum class SpotifyNavTab(val label: String) {
    HOME("Home"),
    SEARCH("Search"),
    LIBRARY("Your Library"),
    STUDIO("Studio")
}

enum class HomeFeedFilter(val label: String) {
    ALL("All"),
    MUSIC("Music"),
    PODCASTS("Podcasts"),
    RADIO("Radio")
}

enum class LibrarySectionFilter(val label: String) {
    ALL("All"),
    PLAYLISTS("Playlists"),
    LIKED("Liked"),
    PODCASTS("Podcasts"),
    OFFLINE("Downloaded"),
    ARTISTS("Artists")
}

enum class LibrarySortOrder(val label: String) {
    RECENTS("Recents"),
    ALPHABETICAL("Alphabetical"),
    MOST_SONGS("Most songs");

    fun next(): LibrarySortOrder = when (this) {
        RECENTS -> ALPHABETICAL
        ALPHABETICAL -> MOST_SONGS
        MOST_SONGS -> RECENTS
    }
}

/**
 * Authentic Spotify 3-bookshelf-bars "Your Library" icon.
 */
@Composable
fun SpotifyLibraryBarsIcon(
    filled: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val barWidth = if (filled) w * 0.16f else w * 0.10f
        val topY = h * 0.14f
        val bottomY = h * 0.88f
        val barH = bottomY - topY

        // Bar 1 (Vertical Left)
        if (filled) {
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.14f, topY),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(2f, 2f)
            )
            // Bar 2 (Vertical Middle)
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.38f, topY),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(2f, 2f)
            )
        } else {
            drawLine(
                color = tint,
                start = Offset(w * 0.20f, topY),
                end = Offset(w * 0.20f, bottomY),
                strokeWidth = 2.1.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(w * 0.43f, topY),
                end = Offset(w * 0.43f, bottomY),
                strokeWidth = 2.1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Bar 3 (Leaning Right Shelf)
        if (filled) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.62f, topY)
                lineTo(w * 0.77f, topY)
                lineTo(w * 0.90f, bottomY)
                lineTo(w * 0.74f, bottomY)
                close()
            }
            drawPath(path = path, color = tint)
        } else {
            drawLine(
                color = tint,
                start = Offset(w * 0.63f, topY),
                end = Offset(w * 0.83f, bottomY),
                strokeWidth = 2.1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Top-left Spotify Blue Circular Avatar button ('N' / User initial).
 */
@Composable
fun SpotifyAvatarCircle(
    initial: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("spotify_profile_avatar_btn"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xFF539DF3)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial.take(1).uppercase().ifBlank { "N" },
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF000000)
            )
        }
    }
}

@Composable
fun SpotifyBottomNavigationBar(
    activeTab: SpotifyNavTab,
    onSelectTab: (SpotifyNavTab) -> Unit,
    onOpenCreateMenu: () -> Unit,
    isCreateMenuOpen: Boolean = false,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = Color(0xF5101010),
        contentColor = Color.White,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .testTag("spotify_bottom_nav_bar")
    ) {
        SpotifyNavTab.entries.forEach { tab ->
            val selected = activeTab == tab && !isCreateMenuOpen
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    when (tab) {
                        SpotifyNavTab.HOME -> Icon(
                            imageVector = if (selected) Icons.Rounded.Home else Icons.Outlined.Home,
                            contentDescription = tab.label,
                            modifier = Modifier.size(25.dp)
                        )
                        SpotifyNavTab.SEARCH -> Icon(
                            imageVector = if (selected) Icons.Rounded.Search else Icons.Outlined.Search,
                            contentDescription = tab.label,
                            modifier = Modifier.size(25.dp)
                        )
                        SpotifyNavTab.LIBRARY -> SpotifyLibraryBarsIcon(
                            filled = selected,
                            tint = if (selected) Color.White else Color(0xFFB3B3B3)
                        )
                        SpotifyNavTab.STUDIO -> Icon(
                            imageVector = if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome,
                            contentDescription = tab.label,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = tab.label,
                        fontSize = 10.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = Color(0xFFB3B3B3),
                    unselectedTextColor = Color(0xFFB3B3B3)
                ),
                modifier = Modifier.testTag("spotify_nav_${tab.name.lowercase()}")
            )
        }

        // 5th Spotify Tab: "+ Create"
        NavigationBarItem(
            selected = isCreateMenuOpen,
            onClick = onOpenCreateMenu,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create",
                    modifier = Modifier.size(26.dp)
                )
            },
            label = {
                Text(
                    text = "Create",
                    fontSize = 10.5.sp,
                    fontWeight = if (isCreateMenuOpen) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1
                )
            },
            alwaysShowLabel = true,
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color.White,
                selectedTextColor = Color.White,
                indicatorColor = Color.Transparent,
                unselectedIconColor = Color(0xFFB3B3B3),
                unselectedTextColor = Color(0xFFB3B3B3)
            ),
            modifier = Modifier.testTag("spotify_nav_create")
        )
    }
}

@Composable
fun SpotifyNavigationRail(
    activeTab: SpotifyNavTab,
    onSelectTab: (SpotifyNavTab) -> Unit,
    onOpenCreateMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        containerColor = Color(0xFF121212),
        contentColor = Color.White,
        windowInsets = WindowInsets(0, 0, 0, 0),
        header = {
            Box(modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)) {
                LiveNaxoraLogo(
                    size = 34.dp,
                    cornerRadius = 10.dp,
                    primaryAccent = VerifiedGreen,
                    secondaryAccent = ElectricCyan,
                    contentDescription = "Naxora Music"
                )
            }
        },
        modifier = modifier.testTag("spotify_navigation_rail")
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        SpotifyNavTab.entries.forEach { tab ->
            val selected = activeTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    when (tab) {
                        SpotifyNavTab.HOME -> Icon(
                            imageVector = if (selected) Icons.Rounded.Home else Icons.Outlined.Home,
                            contentDescription = tab.label,
                            modifier = Modifier.size(24.dp)
                        )
                        SpotifyNavTab.SEARCH -> Icon(
                            imageVector = if (selected) Icons.Rounded.Search else Icons.Outlined.Search,
                            contentDescription = tab.label,
                            modifier = Modifier.size(24.dp)
                        )
                        SpotifyNavTab.LIBRARY -> SpotifyLibraryBarsIcon(
                            filled = selected,
                            tint = if (selected) Color.White else Color(0xFFB3B3B3)
                        )
                        SpotifyNavTab.STUDIO -> Icon(
                            imageVector = if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome,
                            contentDescription = tab.label,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = tab.label,
                        fontSize = 10.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = Color(0xFFB3B3B3),
                    unselectedTextColor = Color(0xFFB3B3B3)
                ),
                modifier = Modifier.testTag("spotify_rail_${tab.name.lowercase()}")
            )
        }
        NavigationRailItem(
            selected = false,
            onClick = onOpenCreateMenu,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("Create", fontSize = 10.5.sp, maxLines = 1) },
            colors = NavigationRailItemDefaults.colors(
                indicatorColor = Color.Transparent,
                unselectedIconColor = Color(0xFFB3B3B3),
                unselectedTextColor = Color(0xFFB3B3B3)
            ),
            modifier = Modifier.testTag("spotify_rail_create")
        )
    }
}

/**
 * Screenshot 4: Floating Spotify "+ Create" Sheet Overlay with Playlist, Collaborative playlist, Blend & white X button.
 */
@Composable
fun SpotifyCreateMenuOverlay(
    visible: Boolean,
    onCreatePlaylist: () -> Unit,
    onCreateCollaborative: () -> Unit,
    onOpenBlend: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .testTag("spotify_create_overlay"),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.End
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF242424),
                    tonalElevation = 12.dp,
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CreateOptionRow(
                            title = "Playlist",
                            subtitle = "Create a playlist with songs or episodes",
                            icon = Icons.Rounded.MusicNote,
                            onClick = {
                                onDismiss()
                                onCreatePlaylist()
                            },
                            testTag = "create_menu_playlist_btn"
                        )
                        CreateOptionRow(
                            title = "Collaborative playlist",
                            subtitle = "Create a Live Jam playlist together with friends",
                            icon = Icons.Rounded.Groups,
                            onClick = {
                                onDismiss()
                                onCreateCollaborative()
                            },
                            testTag = "create_menu_collab_btn"
                        )
                        CreateOptionRow(
                            title = "Blend",
                            subtitle = "Combine your friends' tastes into a playlist",
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = {
                                onDismiss()
                                onOpenBlend()
                            },
                            testTag = "create_menu_blend_btn"
                        )
                    }
                }

                // White circular X close pill matching Screenshot 4
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("create_menu_close_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Create Menu",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color(0xFF3E3E3E)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 12.5.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SpotifyPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (selected) VerifiedGreen else Color(0xFF282828)
        ) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) TextOnAccent else Color.White,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }
    }
}

/**
 * Spotify Home Top Row: [Blue Avatar]  [All]  [Music]  [Podcasts]  [Radio]   [Rotating Naxora Orb]
 */
@Composable
fun SpotifyHomeTopBarAndPills(
    userInitial: String,
    selectedFilter: HomeFeedFilter,
    onOpenProfileTools: () -> Unit,
    onSelectFilter: (HomeFeedFilter) -> Unit,
    isVoiceWakeActive: Boolean = false,
    voicePhase: AssistantPhase = AssistantPhase.IDLE,
    voiceRmsLevel: Float = 0f,
    onOpenVoiceAssistant: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                SpotifyAvatarCircle(
                    initial = userInitial,
                    onClick = onOpenProfileTools
                )
            }
            items(HomeFeedFilter.entries) { filter ->
                SpotifyPillChip(
                    label = filter.label,
                    selected = selectedFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    modifier = Modifier.testTag("home_filter_${filter.name.lowercase()}")
                )
            }
        }

        // Single rotating Naxora Assistant Orb logo in the top-right corner
        val orbContentDesc = if (isVoiceWakeActive || voicePhase != AssistantPhase.IDLE) {
            "Naxora Assistant active — tap to talk or stop"
        } else {
            "Tap Naxora Assistant orb to speak and play music"
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .semantics { contentDescription = orbContentDesc }
                .clickable(
                    role = Role.Button,
                    onClick = onOpenVoiceAssistant
                )
                .testTag("home_naxora_voice_btn")
        ) {
            NaxoraVoiceVisualizerOrb(
                phase = voicePhase,
                rmsLevel = voiceRmsLevel,
                size = 44.dp
            )
        }
    }
}

/**
 * Screenshot 3 Search Header + Iconic Solid White Spotify Search Bar.
 */
@Composable
fun SpotifySearchTopAndWhiteBar(
    userInitial: String,
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onClearQuery: () -> Unit,
    onOpenVoiceSearch: () -> Unit,
    onOpenProfileTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SpotifyAvatarCircle(
                initial = userInitial,
                onClick = onOpenProfileTools
            )
            Text(
                text = "Search",
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onOpenVoiceSearch,
                modifier = Modifier.testTag("music_search_voice_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice Search",
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }
        }

        // Solid White Spotify Search Bar (Screenshot 3)
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = Color(0xFF121212),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Song, artist, or any lyric line...",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF535353),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF121212),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(Color(0xFF1ED760)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("music_search_input")
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = onClearQuery,
                        modifier = Modifier.testTag("music_search_clear_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = Color(0xFF121212),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (query.trim().length >= 2) {
                    Button(
                        onClick = onSubmitSearch,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF121212),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("music_online_go_btn")
                    ) {
                        Text("Go", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Screenshot 5 Top Library Section: [Avatar] Your Library [Search] [+] + Filter Pills + Recents Sort + Import Card.
 */
@Composable
fun SpotifyLibraryHeaderAndPills(
    userInitial: String,
    selectedFilter: LibrarySectionFilter,
    playlistsCount: Int,
    likedCount: Int,
    offlineCount: Int,
    artistsCount: Int,
    isGridView: Boolean,
    sortOrder: LibrarySortOrder = LibrarySortOrder.RECENTS,
    onOpenProfileTools: () -> Unit,
    onJumpToSearch: () -> Unit,
    onSelectFilter: (LibrarySectionFilter) -> Unit,
    onCreatePlaylist: () -> Unit,
    onToggleGridView: () -> Unit,
    onCycleSortOrder: () -> Unit = {},
    onImportLocalMp3: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpotifyAvatarCircle(
                initial = userInitial,
                onClick = onOpenProfileTools
            )
            Text(
                text = "Your Library",
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onJumpToSearch,
                modifier = Modifier.testTag("library_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search library",
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }
            IconButton(
                onClick = onCreatePlaylist,
                modifier = Modifier.testTag("library_create_playlist_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create playlist",
                    tint = Color.White,
                    modifier = Modifier.size(27.dp)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(LibrarySectionFilter.entries) { filter ->
                val countSuffix = when (filter) {
                    LibrarySectionFilter.PLAYLISTS -> if (playlistsCount > 0) " ($playlistsCount)" else ""
                    LibrarySectionFilter.LIKED -> if (likedCount > 0) " ($likedCount)" else ""
                    LibrarySectionFilter.OFFLINE -> if (offlineCount > 0) " ($offlineCount)" else ""
                    LibrarySectionFilter.ARTISTS -> if (artistsCount > 0) " ($artistsCount)" else ""
                    else -> ""
                }
                SpotifyPillChip(
                    label = "${filter.label}$countSuffix",
                    selected = selectedFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    modifier = Modifier.testTag("library_filter_${filter.name.lowercase()}")
                )
            }
        }

        // Interactive Sort selector ("Recents" / "Alphabetical" / "Most songs") + Grid toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onCycleSortOrder)
                    .padding(horizontal = 4.dp, vertical = 6.dp)
                    .testTag("library_sort_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapVert,
                    contentDescription = "Sort library",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = sortOrder.label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            IconButton(
                onClick = onToggleGridView,
                modifier = Modifier.testTag("library_grid_toggle_btn")
            ) {
                Icon(
                    imageVector = if (isGridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                    contentDescription = "Toggle grid view",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // "Import your music from other apps" card (Screenshot 5)
        Surface(
            onClick = onImportLocalMp3,
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF1F1F1F),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("library_import_mp3_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Import your music & device MP3s",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun SpotifyLibraryPinnedTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    pinned: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (pinned) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = VerifiedGreen,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SpotifyLibraryGridCard(
    title: String,
    subtitle: String,
    artworkUrl: String? = null,
    icon: ImageVector = Icons.Rounded.MusicNote,
    gradient: List<Color> = listOf(Color(0xFF282828), Color(0xFF1A1A1A)),
    isCircular: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = if (isCircular) Alignment.CenterHorizontally else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
                .clip(if (isCircular) CircleShape else RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(gradient)),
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
                    modifier = Modifier.size(44.dp)
                )
            }
        }
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Screenshot 1-inspired Hero Banner for Studio Tab: Tilted album collage fading to #121212,
 * bold 25sp white headline, full-width white pill button, and dark "Included in Naxora Studio" card.
 * Zero fake pricing or demo paywalls — every item launches a real working Naxora feature.
 */
@Composable
fun SpotifyStudioCollageHero(
    artworkUrls: List<String>,
    onLaunchAiDj: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenOfflineVault: () -> Unit,
    onOpenSocialJam: () -> Unit,
    onOpenWrapped: () -> Unit,
    onOpenCarRgb: () -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF181818))
        ) {
            // Angled collage of album tiles matching Screenshot 1
            val collagePalette = listOf(
                Color(0xFF8400E7), Color(0xFF1DB954), Color(0xFFE13300), Color(0xFF1E3264),
                Color(0xFFDC148C), Color(0xFFBA5D07), Color(0xFF006450), Color(0xFF450AF5)
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationZ = -18f
                        scaleX = 1.28f
                        scaleY = 1.28f
                        translationY = -20f
                    },
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0 until 4) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (row in 0 until 2) {
                            val idx = col * 2 + row
                            val url = artworkUrls.getOrNull(idx)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(collagePalette[idx % collagePalette.size])
                            ) {
                                if (!url.isNullOrBlank()) {
                                    AsyncImage(
                                        model = url,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Smooth fade gradient down into #121212
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x33121212),
                            0.55f to Color(0xBB121212),
                            1.0f to Color(0xFF121212)
                        )
                    )
            )

            // Foreground Title Overlay at Bottom-Left
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = VerifiedGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Naxora Studio",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = "Ad-free Audio, AI DJ & Live Jam — ready.",
                    fontSize = 24.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }

        // Solid White Spotify CTA Button (Screenshot 1)
        Button(
            onClick = onLaunchAiDj,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("studio_ai_dj_hero_btn")
        ) {
            Text(
                text = "Start Personalized AI DJ",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Text(
            text = "All studio audio features are active right away: AI DJ host, 5-band Equalizer, Offline Vault, Cloud Blend, Live Jam & \"Hello Naxora\" voice.",
            fontSize = 11.5.sp,
            color = TextSecondary,
            lineHeight = 16.sp
        )

        // Screenshot 1 dark "#1F1F1F" interactive feature card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF1F1F1F),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Included in Naxora Studio",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                HorizontalDivider(color = Color(0x18FFFFFF))
                StudioFeatureRow(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "AI DJ & Discover Weekly mixes",
                    accent = VerifiedGreen,
                    onClick = onLaunchAiDj
                )
                StudioFeatureRow(
                    icon = Icons.Rounded.Equalizer,
                    label = "5-Band Equalizer, Bass Boost & Crossfade",
                    accent = Color.White,
                    onClick = onOpenEqualizer
                )
                StudioFeatureRow(
                    icon = Icons.Rounded.DownloadDone,
                    label = "Download tracks offline & play local MP3s",
                    accent = Color.White,
                    onClick = onOpenOfflineVault
                )
                StudioFeatureRow(
                    icon = Icons.Rounded.Groups,
                    label = "Live Jam, Friend Blend & Collab Playlists",
                    accent = Color.White,
                    onClick = onOpenSocialJam
                )
                StudioFeatureRow(
                    icon = Icons.Rounded.Celebration,
                    label = "Your Naxora Wrapped listening stats",
                    accent = Color.White,
                    onClick = onOpenWrapped
                )
                StudioFeatureRow(
                    icon = Icons.Rounded.GraphicEq,
                    label = "Supercar Ambient RGB Light Show",
                    accent = ElectricCyan,
                    onClick = onOpenCarRgb
                )
                StudioFeatureRow(
                    icon = Icons.Rounded.Mic,
                    label = "Hands-free \"Hello Naxora\" voice assistant",
                    accent = VerifiedGreen,
                    onClick = onOpenVoiceAssistant
                )
            }
        }
    }
}

@Composable
private fun StudioFeatureRow(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            fontSize = 13.5.sp,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * Clean Spotify Profile & Studio Tools Drawer Sheet (accessed via top-left Blue Avatar circle).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifyProfileToolsSheet(
    userDisplayName: String,
    userEmail: String,
    userInitial: String,
    isGuestMode: Boolean = false,
    isWakeWordActive: Boolean,
    sleepTimerRemainingSec: Long?,
    onOpenVoiceAssistant: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenAiDj: () -> Unit,
    onOpenWrapped: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenCarRgb: () -> Unit,
    blockedCount: Int = 0,
    onOpenBlockedSongs: () -> Unit = {},
    currentVersionName: String = "1.0.0",
    availableUpdateVersion: String? = null,
    isCheckingUpdate: Boolean = false,
    onCheckForUpdates: () -> Unit = {},
    onSignInWithGoogle: () -> Unit = {},
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1F1F1F),
        contentColor = Color.White
    ) {
        WinterFrostSheetBox(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF539DF3)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userInitial.take(1).uppercase().ifBlank { "N" },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userDisplayName.ifBlank { "Naxora Listener" },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (userEmail.isNotBlank()) {
                            userEmail
                        } else if (isGuestMode) {
                            "Guest Mode • Local library only"
                        } else if (isWakeWordActive) {
                            "\"Hello Naxora\" listening"
                        } else {
                            "Google Account Connected"
                        },
                        fontSize = 12.5.sp,
                        color = if (isWakeWordActive && userEmail.isBlank() && !isGuestMode) VerifiedGreen else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            HorizontalDivider(color = Color(0x18FFFFFF))
            ProfileToolRow("Naxora Voice Assistant", Icons.Rounded.Mic, VerifiedGreen) { onDismiss(); onOpenVoiceAssistant() }
            ProfileToolRow("Playback Queue", Icons.AutoMirrored.Rounded.QueueMusic, Color.White) { onDismiss(); onOpenQueue() }
            ProfileToolRow("Equalizer & Crossfade", Icons.Rounded.Equalizer, Color.White) { onDismiss(); onOpenEqualizer() }
            ProfileToolRow(
                title = if (sleepTimerRemainingSec != null) "Sleep Timer (${sleepTimerRemainingSec}s)" else "Sleep Timer",
                icon = Icons.Rounded.Timer,
                tint = Color.White
            ) { onDismiss(); onOpenSleepTimer() }
            ProfileToolRow("AI DJ & Weekly Mix", Icons.Rounded.AutoAwesome, Color.White) { onDismiss(); onOpenAiDj() }
            ProfileToolRow("Naxora Wrapped", Icons.Rounded.Celebration, Color.White) { onDismiss(); onOpenWrapped() }
            ProfileToolRow("Listening History", Icons.Rounded.History, Color.White) { onDismiss(); onOpenHistory() }
            ProfileToolRow("Car RGB Show", Icons.Rounded.GraphicEq, Color.White) { onDismiss(); onOpenCarRgb() }
            ProfileToolRow(
                title = if (blockedCount > 0) "Blocked Songs ($blockedCount)" else "Blocked Songs",
                icon = Icons.Rounded.Block,
                tint = Color(0xFFFF6B6B),
                testTag = "profile_blocked_songs_btn"
            ) { onDismiss(); onOpenBlockedSongs() }
            val currentLabel = com.example.data.update.GitHubUpdateLogic.formatDisplayVersion(currentVersionName)
            ProfileToolRow(
                title = when {
                    isCheckingUpdate -> "Checking for updates..."
                    !availableUpdateVersion.isNullOrBlank() -> "Update Available ($availableUpdateVersion)"
                    else -> "Check for Updates ($currentLabel)"
                },
                icon = Icons.Rounded.SystemUpdate,
                tint = if (!availableUpdateVersion.isNullOrBlank()) VerifiedGreen else Color.White,
                testTag = "profile_check_updates_btn"
            ) { onDismiss(); onCheckForUpdates() }
            HorizontalDivider(color = Color(0x18FFFFFF), modifier = Modifier.padding(vertical = 4.dp))
            if (isGuestMode) {
                ProfileToolRow(
                    title = "Sign in with Google",
                    icon = Icons.Rounded.AccountCircle,
                    tint = VerifiedGreen,
                    testTag = "profile_guest_signin_btn"
                ) {
                    onDismiss()
                    onSignInWithGoogle()
                }
            }
            ProfileToolRow(
                title = if (isGuestMode) "Exit Guest Mode" else "Log out",
                icon = Icons.AutoMirrored.Rounded.Logout,
                tint = Color(0xFFFF6B6B),
                testTag = "profile_logout_btn"
            ) {
                onDismiss()
                onSignOut()
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        }
    }
}

@Composable
private fun ProfileToolRow(
    title: String,
    icon: ImageVector,
    tint: Color,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextMuted, modifier = Modifier.size(20.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockedSongsSheet(
    blockedTracks: List<com.example.data.music.BlockedTrackEntry>,
    onUnblockTrack: (String) -> Unit,
    onUnblockAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1F1F1F),
        contentColor = Color.White
    ) {
        WinterFrostSheetBox(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("blocked_songs_sheet"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = "Blocked Songs",
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "Blocked Songs",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Won't play or appear in playlists until unblocked",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    if (blockedTracks.isNotEmpty()) {
                        TextButton(
                            onClick = onUnblockAll,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("unblock_all_songs_btn")
                        ) {
                            Text(
                                text = "Unblock All",
                                color = VerifiedGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color(0x18FFFFFF))

                if (blockedTracks.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = VerifiedGreen.copy(alpha = 0.85f),
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No blocked songs",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Tap the 3-dot menu on any song to block it.",
                            fontSize = 12.5.sp,
                            color = TextSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(blockedTracks, key = { "blk_${it.id}" }) { entry ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF282828),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF1B1B1B)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!entry.artworkUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = entry.artworkUrl,
                                                contentDescription = entry.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.MusicNote,
                                                contentDescription = null,
                                                tint = Color(0xFFFF6B6B)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.title,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                append(entry.artist.ifBlank { "Unknown Artist" })
                                                if (entry.language.isNotBlank()) {
                                                    append(" • ")
                                                    append(entry.language)
                                                }
                                            },
                                            fontSize = 12.sp,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onUnblockTrack(entry.id) },
                                        shape = RoundedCornerShape(50.dp),
                                        border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.7f)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("unblock_song_${entry.id}")
                                    ) {
                                        Text(
                                            text = "Unblock",
                                            color = VerifiedGreen,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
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
