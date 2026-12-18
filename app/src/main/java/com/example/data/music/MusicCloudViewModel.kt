package com.example.data.music

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.MusicTrack
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudListState<out T> {
    data object Loading : CloudListState<Nothing>
    data class Success<T>(val data: List<T>) : CloudListState<T>
    data class Error(val message: String) : CloudListState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class MusicCloudViewModel(
    private val repository: MusicFirestoreRepository,
    val userId: String
) : ViewModel() {

    private fun extractUserErrorMessage(error: Throwable, fallback: String): String {
        val fsEx = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return fsEx?.localizedMessage ?: error.localizedMessage ?: fallback
    }

    val cloudPlaylistsState: StateFlow<CloudListState<MusicPlaylist>> = repository
        .observeUserPlaylists(userId)
        .map<List<MusicPlaylist>, CloudListState<MusicPlaylist>> { CloudListState.Success(it) }
        .catch { e ->
            if (e is CancellationException) {
                val fsEx = generateSequence<Throwable>(e) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsEx == null) throw e
                emit(CloudListState.Error(fsEx.localizedMessage ?: "Cloud playlist sync error"))
            } else {
                emit(CloudListState.Error(extractUserErrorMessage(e, "Failed to sync playlists")))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CloudListState.Loading
        )

    val collabPlaylistsState: StateFlow<CloudListState<CollabPlaylistDoc>> = repository
        .observeMyCollabPlaylists(userId)
        .map<List<CollabPlaylistDoc>, CloudListState<CollabPlaylistDoc>> { CloudListState.Success(it) }
        .catch { e ->
            if (e is CancellationException) {
                val fsEx = generateSequence<Throwable>(e) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsEx == null) throw e
                emit(CloudListState.Error(fsEx.localizedMessage ?: "Collab sync failed"))
            } else {
                emit(CloudListState.Error(extractUserErrorMessage(e, "Failed to load Collab playlists")))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CloudListState.Loading
        )

    val myJamRoomsState: StateFlow<CloudListState<JamRoomDoc>> = repository
        .observeMyJamRooms(userId)
        .map<List<JamRoomDoc>, CloudListState<JamRoomDoc>> { CloudListState.Success(it) }
        .catch { e ->
            if (e is CancellationException) {
                val fsEx = generateSequence<Throwable>(e) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsEx == null) throw e
                emit(CloudListState.Error(fsEx.localizedMessage ?: "Jam sync failed"))
            } else {
                emit(CloudListState.Error(extractUserErrorMessage(e, "Failed to load Jam rooms")))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CloudListState.Loading
        )

    private val _activeJamCode = MutableStateFlow<String?>(null)
    val activeJamCode: StateFlow<String?> = _activeJamCode.asStateFlow()

    val activeJamRoom: StateFlow<JamRoomDoc?> = _activeJamCode
        .flatMapLatest { code ->
            if (code.isNullOrBlank()) {
                flowOf(null)
            } else {
                repository.observeJamRoom(code).catch { e ->
                    if (e is CancellationException) {
                        val fsEx = generateSequence<Throwable>(e) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsEx == null) throw e
                    }
                    _socialStatus.value = extractUserErrorMessage(e, "Jam room listener disconnected")
                    emit(null)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null
        )

    private val _myBlendProfile = MutableStateFlow<BlendProfileDoc?>(null)
    val myBlendProfile: StateFlow<BlendProfileDoc?> = _myBlendProfile.asStateFlow()

    private val _friendBlendResult = MutableStateFlow<BlendMatchResult?>(null)
    val friendBlendResult: StateFlow<BlendMatchResult?> = _friendBlendResult.asStateFlow()

    private val _socialStatus = MutableStateFlow<String?>(null)
    val socialStatus: StateFlow<String?> = _socialStatus.asStateFlow()

    private val _isSocialBusy = MutableStateFlow(false)
    val isSocialBusy: StateFlow<Boolean> = _isSocialBusy.asStateFlow()

    init {
        val defaultCode = "NX${userId.take(4).uppercase()}"
        if (defaultCode.length >= 4) {
            viewModelScope.launch {
                repository.fetchBlendProfileByCode(defaultCode).onSuccess { existing ->
                    if (existing != null && existing.ownerId == userId) {
                        _myBlendProfile.value = existing
                    }
                }
            }
        }
    }

    fun clearStatus() {
        _socialStatus.value = null
    }

    fun selectJamRoom(roomCode: String?) {
        _activeJamCode.value = roomCode?.trim()?.uppercase()?.takeIf { it.isNotBlank() }
    }

    fun syncLocalPlaylistToCloud(playlist: MusicPlaylist) {
        viewModelScope.launch {
            repository.upsertPlaylist(playlist)
                .onFailure { err ->
                    _socialStatus.value = "Playlist cloud sync issue: ${err.message}"
                }
        }
    }

    fun deleteCloudPlaylist(playlistId: String) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
        }
    }

    fun pushListenEvent(track: MusicTrack, type: TasteSignalType, listenedMs: Long) {
        viewModelScope.launch {
            repository.logListenEvent(track, type, listenedMs)
        }
    }

    fun publishMyBlend(
        displayName: String,
        summary: TasteProfileSummary,
        seedTracks: List<MusicTrack>
    ) {
        viewModelScope.launch {
            _isSocialBusy.value = true
            _socialStatus.value = null
            val defaultCode = "NX${userId.take(4).uppercase()}"
            repository.publishBlendProfile(
                shareCode = _myBlendProfile.value?.shareCode ?: defaultCode,
                displayName = displayName,
                summary = summary,
                seedTracks = seedTracks
            ).onSuccess { profile ->
                _myBlendProfile.value = profile
                _socialStatus.value = "Blend Code ready: ${profile.shareCode}"
            }.onFailure { err ->
                _socialStatus.value = "Could not publish Blend: ${err.localizedMessage}"
            }
            _isSocialBusy.value = false
        }
    }

    fun matchWithFriendBlend(
        friendCode: String,
        mySummary: TasteProfileSummary,
        mySeedTracks: List<MusicTrack>
    ) {
        viewModelScope.launch {
            _isSocialBusy.value = true
            _socialStatus.value = null
            repository.fetchBlendProfileByCode(friendCode).onSuccess { friendDoc ->
                if (friendDoc == null) {
                    _socialStatus.value = "No listener found for Blend code \"${friendCode.trim().uppercase()}\"."
                } else {
                    _friendBlendResult.value = MusicTasteLogic.computeFriendBlend(
                        mySummary = mySummary,
                        mySeedTracks = mySeedTracks,
                        friendProfile = friendDoc
                    )
                    _socialStatus.value = "Blended with ${friendDoc.displayName}!"
                }
            }.onFailure { err ->
                _socialStatus.value = err.localizedMessage ?: "Blend lookup failed"
            }
            _isSocialBusy.value = false
        }
    }

    fun createCollabPlaylist(ownerName: String, title: String, initialTracks: List<MusicTrack>) {
        viewModelScope.launch {
            _isSocialBusy.value = true
            repository.createCollabPlaylist(ownerName, title, initialTracks)
                .onSuccess { created ->
                    _socialStatus.value = "Collab created! Invite Code: ${created.inviteCode}"
                }
                .onFailure { err ->
                    _socialStatus.value = err.localizedMessage ?: "Failed to create collab playlist"
                }
            _isSocialBusy.value = false
        }
    }

    fun joinCollabPlaylist(memberName: String, inviteCode: String) {
        viewModelScope.launch {
            _isSocialBusy.value = true
            repository.joinCollabPlaylist(memberName, inviteCode)
                .onSuccess { joined ->
                    _socialStatus.value = "Joined \"${joined.title}\"!"
                }
                .onFailure { err ->
                    _socialStatus.value = err.localizedMessage ?: "Could not join collab playlist"
                }
            _isSocialBusy.value = false
        }
    }

    fun addTrackToCollab(doc: CollabPlaylistDoc, track: MusicTrack) {
        viewModelScope.launch {
            val existing = doc.tracks.mapNotNull { trackFromFirestoreMap(it) }
            if (existing.any { it.id == track.id }) {
                _socialStatus.value = "\"${track.title}\" is already in ${doc.title}"
                return@launch
            }
            repository.updateCollabTracks(doc.inviteCode, existing + track)
                .onSuccess { _socialStatus.value = "Added \"${track.title}\" to ${doc.title}" }
                .onFailure { err -> _socialStatus.value = err.localizedMessage ?: "Could not add song" }
        }
    }

    fun removeTrackFromCollab(doc: CollabPlaylistDoc, trackId: String) {
        viewModelScope.launch {
            val updated = doc.tracks.mapNotNull { trackFromFirestoreMap(it) }.filterNot { it.id == trackId }
            repository.updateCollabTracks(doc.inviteCode, updated)
                .onFailure { err -> _socialStatus.value = err.localizedMessage ?: "Could not remove song" }
        }
    }

    fun createJamRoom(hostName: String, currentTrack: MusicTrack?, queueTracks: List<MusicTrack>) {
        viewModelScope.launch {
            _isSocialBusy.value = true
            repository.createJamRoom(hostName, currentTrack, queueTracks)
                .onSuccess { room ->
                    _activeJamCode.value = room.roomCode
                    _socialStatus.value = "Live Jam started! Share Room Code: ${room.roomCode}"
                }
                .onFailure { err ->
                    _socialStatus.value = err.localizedMessage ?: "Could not start Jam"
                }
            _isSocialBusy.value = false
        }
    }

    fun joinJamRoom(userName: String, roomCode: String) {
        viewModelScope.launch {
            _isSocialBusy.value = true
            repository.joinJamRoom(userName, roomCode)
                .onSuccess { room ->
                    _activeJamCode.value = room.roomCode
                    _socialStatus.value = "Joined ${room.hostName}'s Jam (${room.roomCode})"
                }
                .onFailure { err ->
                    _socialStatus.value = err.localizedMessage ?: "Could not join Jam room"
                }
            _isSocialBusy.value = false
        }
    }

    fun syncHostPlayback(track: MusicTrack?, playingState: Boolean, positionMs: Long) {
        val room = activeJamRoom.value ?: return
        if (room.hostId != userId || room.status != "ACTIVE") return
        viewModelScope.launch {
            repository.updateJamPlayback(room.roomCode, track, playingState, positionMs)
        }
    }

    fun addTrackToActiveJamQueue(track: MusicTrack) {
        val room = activeJamRoom.value ?: return
        viewModelScope.launch {
            repository.addTrackToJamQueue(room.roomCode, room.queueTracks, track)
                .onSuccess { _socialStatus.value = "Queued \"${track.title}\" in Jam" }
                .onFailure { err -> _socialStatus.value = err.localizedMessage ?: "Could not queue in Jam" }
        }
    }

    fun sendJamReaction(senderName: String, emojiLabel: String) {
        val room = activeJamRoom.value ?: return
        viewModelScope.launch {
            repository.sendJamReaction(room.roomCode, senderName, emojiLabel)
        }
    }

    fun endActiveJamRoom() {
        val room = activeJamRoom.value ?: return
        if (room.hostId != userId) {
            _activeJamCode.value = null
            return
        }
        viewModelScope.launch {
            repository.endJamRoom(room.roomCode)
                .onSuccess {
                    _activeJamCode.value = null
                    _socialStatus.value = "Jam session ended"
                }
                .onFailure { err ->
                    _socialStatus.value = err.localizedMessage ?: "Could not end Jam"
                }
        }
    }
}
