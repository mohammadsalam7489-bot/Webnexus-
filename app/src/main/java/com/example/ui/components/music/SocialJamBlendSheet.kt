package com.example.ui.components.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.music.CloudListState
import com.example.data.music.GoogleSignInMusicCard
import com.example.data.music.MusicCloudViewModel
import com.example.data.music.TasteProfileSummary
import com.example.data.music.signOutFromMusicCloud
import com.example.data.music.trackFromFirestoreMap
import com.example.model.MusicTrack
import com.example.ui.components.WinterFrostSheetBox
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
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
import com.google.firebase.auth.FirebaseUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialJamBlendSheet(
    currentUser: FirebaseUser?,
    cloudVm: MusicCloudViewModel?,
    tasteSummary: TasteProfileSummary,
    seedTracks: List<MusicTrack>,
    activePlayerTrack: MusicTrack?,
    initialTab: Int = 0,
    onPlayTrack: (MusicTrack) -> Unit,
    onPlayTracksQueue: (List<MusicTrack>) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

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
                .testTag("social_jam_blend_sheet"),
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
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = SoftViolet)
                    Text(
                        text = "Social Jam & Blend",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                }
                if (currentUser != null) {
                    IconButton(
                        onClick = { signOutFromMusicCloud(credentialManager, scope) },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("music_google_signout_btn")
                    ) {
                        Icon(Icons.Rounded.Logout, contentDescription = "Sign Out", tint = TextSecondary)
                    }
                }
            }

            if (currentUser == null || cloudVm == null) {
                GoogleSignInMusicCard(
                    title = "Sign in to Jam, Blend & Sync Playlists",
                    subtitle = "Connect with Google to listen live with friends, compare Blend % matches, and sync custom playlists across devices."
                )
            } else {
                SocialSignedInContent(
                    currentUser = currentUser,
                    cloudVm = cloudVm,
                    tasteSummary = tasteSummary,
                    seedTracks = seedTracks,
                    activePlayerTrack = activePlayerTrack,
                    initialTab = initialTab,
                    onPlayTrack = onPlayTrack,
                    onPlayTracksQueue = onPlayTracksQueue
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
        }
    }
}

@Composable
private fun SocialSignedInContent(
    currentUser: FirebaseUser,
    cloudVm: MusicCloudViewModel,
    tasteSummary: TasteProfileSummary,
    seedTracks: List<MusicTrack>,
    activePlayerTrack: MusicTrack?,
    initialTab: Int = 0,
    onPlayTrack: (MusicTrack) -> Unit,
    onPlayTracksQueue: (List<MusicTrack>) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) } // 0 = Jam, 1 = Blend, 2 = Collab
    val displayName = currentUser.displayName?.takeIf { it.isNotBlank() }
        ?: currentUser.email?.substringBefore("@")
        ?: "Listener"

    val socialStatus by cloudVm.socialStatus.collectAsStateWithLifecycle()
    val isBusy by cloudVm.isSocialBusy.collectAsStateWithLifecycle()
    val activeJam by cloudVm.activeJamRoom.collectAsStateWithLifecycle()
    val myJamRoomsState by cloudVm.myJamRoomsState.collectAsStateWithLifecycle()
    val myBlendProfile by cloudVm.myBlendProfile.collectAsStateWithLifecycle()
    val friendBlend by cloudVm.friendBlendResult.collectAsStateWithLifecycle()
    val collabState by cloudVm.collabPlaylistsState.collectAsStateWithLifecycle()

    var joinRoomInput by remember { mutableStateOf("") }
    var friendBlendInput by remember { mutableStateOf("") }
    var newCollabTitle by remember { mutableStateOf("") }
    var joinCollabInput by remember { mutableStateOf("") }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("Live Jam", "Blend Match", "Collab").forEachIndexed { idx, label ->
            val sel = selectedTab == idx
            FilterChip(
                selected = sel,
                onClick = { selectedTab = idx },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SoftVioletContainer,
                    selectedLabelColor = SoftViolet,
                    containerColor = MidnightSurfaceElevated,
                    labelColor = TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = sel,
                    borderColor = MidnightBorder,
                    selectedBorderColor = SoftViolet.copy(alpha = 0.7f)
                )
            )
        }
    }

    if (!socialStatus.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = OfficialGoldBg,
            border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = socialStatus!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = OfficialGold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { cloudVm.clearStatus() }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = OfficialGold, modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.heightIn(max = 460.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (selectedTab) {
            0 -> {
                // LIVE JAM TAB
                if (activeJam != null) {
                    val room = activeJam!!
                    val syncedTrack = trackFromFirestoreMap(room.currentTrack)
                    val isHost = room.hostId == cloudVm.userId
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MidnightSurfaceElevated,
                            border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "LIVE JAM • ${room.roomCode}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                            color = VerifiedGreen
                                        )
                                        Text(
                                            text = "Listeners (${room.participantNames.size}): ${room.participantNames.joinToString(", ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { cloudVm.endActiveJamRoom() },
                                        border = BorderStroke(1.dp, ErrorCoral),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(if (isHost) "End" else "Leave", color = ErrorCoral)
                                    }
                                }

                                if (syncedTrack != null) {
                                    Surface(
                                        onClick = { onPlayTrack(syncedTrack) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = VerifiedGreenBg,
                                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(syncedTrack.title, color = TextPrimary, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = "${syncedTrack.artist} • ${if (room.playingState) "Playing" else "Paused"}",
                                                    color = VerifiedGreen,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Sync Play", tint = VerifiedGreen)
                                        }
                                    }
                                }

                                if (!room.lastReaction.isNullOrBlank()) {
                                    Text(
                                        text = "${room.lastReactionBy ?: "Friend"} reacted: ${room.lastReaction}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricCyan
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("🔥", "❤️", "⚡", "🎉").forEach { emoji ->
                                        OutlinedButton(
                                            onClick = { cloudVm.sendJamReaction(displayName, emoji) },
                                            border = BorderStroke(1.dp, MidnightBorder),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(emoji)
                                        }
                                    }
                                }

                                if (activePlayerTrack != null) {
                                    Button(
                                        onClick = {
                                            if (isHost) {
                                                cloudVm.syncHostPlayback(activePlayerTrack, true, 0L)
                                            } else {
                                                cloudVm.addTrackToActiveJamQueue(activePlayerTrack)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isHost) "Broadcast Now Playing (${activePlayerTrack.title})" else "Add Now Playing to Jam Queue",
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                val jamQueue = remember(room.queueTracks) {
                                    room.queueTracks.mapNotNull { trackFromFirestoreMap(it) }
                                }
                                if (jamQueue.isNotEmpty()) {
                                    Text(
                                        text = "Up Next in Jam (${jamQueue.size})",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextSecondary
                                    )
                                    jamQueue.take(12).forEach { qTrack ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    if (isHost) {
                                                        onPlayTrack(qTrack)
                                                    } else {
                                                        onPlayTrack(qTrack)
                                                    }
                                                }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${qTrack.title} • ${qTrack.artist}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${qTrack.title}", tint = VerifiedGreen, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MidnightSurfaceElevated,
                            border = BorderStroke(1.dp, MidnightBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Listen Together in Real Time", color = TextPrimary, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = {
                                        cloudVm.createJamRoom(
                                            hostName = displayName,
                                            currentTrack = activePlayerTrack ?: seedTracks.firstOrNull(),
                                            queueTracks = seedTracks.take(8)
                                        )
                                    },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("jam_create_btn")
                                ) {
                                    Icon(Icons.Rounded.Radio, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Start Live Jam Room", fontWeight = FontWeight.Bold)
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = joinRoomInput,
                                        onValueChange = { joinRoomInput = it.uppercase().take(16) },
                                        label = { Text("Enter Room Code") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = { cloudVm.joinJamRoom(displayName, joinRoomInput) },
                                        enabled = !isBusy && joinRoomInput.trim().length >= 4,
                                        colors = ButtonDefaults.buttonColors(containerColor = SoftViolet, contentColor = TextPrimary),
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("jam_join_btn")
                                    ) {
                                        Text("Join")
                                    }
                                }
                            }
                        }
                    }

                    if (myJamRoomsState is CloudListState.Success) {
                        val activeList = (myJamRoomsState as CloudListState.Success).data
                        items(activeList, key = { it.roomCode }) { room ->
                            Surface(
                                onClick = { cloudVm.selectJamRoom(room.roomCode) },
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightSurfaceElevated,
                                border = BorderStroke(1.dp, MidnightBorder),
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${room.hostName}'s Jam • ${room.roomCode}", color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text("${room.participantNames.size} active listeners", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text("Open", color = VerifiedGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // FRIEND BLEND TAB
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.MergeType, contentDescription = null, tint = ElectricCyan)
                                Text("Your Blend Taste Code", color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = myBlendProfile?.let { "Share Code: ${it.shareCode}" }
                                    ?: "Publish your non-PII taste snapshot so friends can compute a Blend match % with you.",
                                color = if (myBlendProfile != null) VerifiedGreen else TextSecondary,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (myBlendProfile != null) FontWeight.Bold else FontWeight.Normal
                            )
                            Button(
                                onClick = { cloudVm.publishMyBlend(displayName, tasteSummary, seedTracks) },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = TextOnAccent),
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("blend_publish_btn")
                            ) {
                                Text(if (myBlendProfile == null) "Generate My Blend Code" else "Update My Blend Snapshot", fontWeight = FontWeight.Bold)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = friendBlendInput,
                                    onValueChange = { friendBlendInput = it.uppercase().take(24) },
                                    label = { Text("Friend's Blend Code") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { cloudVm.matchWithFriendBlend(friendBlendInput, tasteSummary, seedTracks) },
                                    enabled = !isBusy && friendBlendInput.trim().length >= 4,
                                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("blend_match_btn")
                                ) {
                                    Text("Blend")
                                }
                            }
                        }
                    }
                }

                friendBlend?.let { res ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftVioletContainer,
                            border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${res.matchPercent}% Taste Match with ${res.friendName}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = SoftViolet
                                )
                                Text(res.vibeHeadline, color = TextPrimary, fontWeight = FontWeight.Bold)
                                if (res.sharedArtists.isNotEmpty()) {
                                    Text("Shared Artists: ${res.sharedArtists.joinToString(", ")}", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                                }
                                if (res.sharedMoods.isNotEmpty()) {
                                    Text("Shared Vibes: ${res.sharedMoods.joinToString(", ") { it.label }}", color = ElectricCyan, style = MaterialTheme.typography.bodySmall)
                                }
                                if (res.blendedTracks.isNotEmpty()) {
                                    Button(
                                        onClick = { onPlayTracksQueue(res.blendedTracks) },
                                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Play Blend Mix (${res.blendedTracks.size} songs)", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                // COLLAB PLAYLISTS TAB
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Collaborative Playlists", color = TextPrimary, fontWeight = FontWeight.Bold)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newCollabTitle,
                                    onValueChange = { if (it.length <= 60) newCollabTitle = it },
                                    label = { Text("New Collab Name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        cloudVm.createCollabPlaylist(
                                            ownerName = displayName,
                                            title = newCollabTitle.ifBlank { "$displayName's Collab" },
                                            initialTracks = listOfNotNull(activePlayerTrack) + seedTracks.take(2)
                                        )
                                        newCollabTitle = ""
                                    },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedGreen, contentColor = TextOnAccent),
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("collab_create_btn")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Create")
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = joinCollabInput,
                                    onValueChange = { joinCollabInput = it.uppercase().take(24) },
                                    label = { Text("Invite Code") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        cloudVm.joinCollabPlaylist(displayName, joinCollabInput)
                                        joinCollabInput = ""
                                    },
                                    enabled = !isBusy && joinCollabInput.trim().length >= 4,
                                    colors = ButtonDefaults.buttonColors(containerColor = SoftViolet, contentColor = TextPrimary),
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("collab_join_btn")
                                ) {
                                    Text("Join")
                                }
                            }
                        }
                    }
                }

                when (val st = collabState) {
                    is CloudListState.Error -> {
                        item {
                            Text(st.message, color = ErrorCoral, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is CloudListState.Success -> {
                        items(st.data, key = { it.inviteCode }) { doc ->
                            val parsedTracks = remember(doc.tracks) {
                                doc.tracks.mapNotNull { trackFromFirestoreMap(it) }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MidnightSurfaceElevated,
                                border = BorderStroke(1.dp, MidnightBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${doc.title} (${doc.inviteCode})", color = TextPrimary, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "Members: ${doc.memberNames.joinToString(", ")} • ${parsedTracks.size} songs",
                                                color = TextSecondary,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                        if (parsedTracks.isNotEmpty()) {
                                            IconButton(
                                                onClick = { onPlayTracksQueue(parsedTracks) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play Collab", tint = VerifiedGreen)
                                            }
                                        }
                                    }

                                    if (activePlayerTrack != null) {
                                        OutlinedButton(
                                            onClick = { cloudVm.addTrackToCollab(doc, activePlayerTrack) },
                                            border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.6f)),
                                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Add \"${activePlayerTrack.title}\"", color = VerifiedGreen, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }

                                    parsedTracks.forEach { track ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onPlayTrack(track) }
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${track.title} • ${track.artist}", color = TextPrimary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                            IconButton(
                                                onClick = { cloudVm.removeTrackFromCollab(doc, track.id) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = TextMuted, modifier = Modifier.size(15.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}
