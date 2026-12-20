package com.example.data.music

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.MusicTrack
import com.example.security.ensureFirebaseInitialized
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Cloud persistence & Social Music repository for Naxora Song.
 * Every operation uses the provisioned named Firestore database instance (`firestore_database_id`),
 * requires an authenticated Google Sign-In user, strips nulls / omits top-level "id", and stays
 * 1:1 aligned with `firestore.rules`.
 */
class MusicFirestoreRepository(
    private val firestore: FirebaseFirestore
) {

    private fun requireUid(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required before accessing Music Cloud.")

    private fun sanitizeDocId(raw: String, fallbackPrefix: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return if (cleaned.length >= 4) cleaned.take(120)
        else "${fallbackPrefix}_${System.currentTimeMillis()}"
    }

    // --- 1. Custom User Playlists (/users/{userId}/playlists/{playlistId}) ---

    fun observeUserPlaylists(userId: String): Flow<List<MusicPlaylist>> = callbackFlow {
        val ref = firestore.collection("users")
            .document(userId)
            .collection("playlists")
            .orderBy("updatedAt", Query.Direction.DESCENDING)

        val registration = ref.addSnapshotListener { snapshot, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.LIST, "users/$userId/playlists")
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val obj = doc.toObject(CloudPlaylistDoc::class.java) ?: return@mapNotNull null
                val tracks = obj.tracks.mapNotNull { trackFromFirestoreMap(it) }
                MusicPlaylist(
                    id = doc.id,
                    name = obj.name.ifBlank { "Playlist" },
                    description = obj.description,
                    coverColorHex = obj.coverColorHex,
                    tracks = tracks,
                    updatedAtMs = obj.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                )
            }.orEmpty()
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    suspend fun upsertPlaylist(playlist: MusicPlaylist): Result<Unit> {
        val uid = try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docId = sanitizeDocId(playlist.id, "pl")
        val path = "users/$uid/playlists/$docId"
        return try {
            val docRef = firestore.collection("users")
                .document(uid)
                .collection("playlists")
                .document(docId)
            val tracksList = playlist.tracks.take(100).map { it.toFirestoreMap() }
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updateData = hashMapOf<String, Any>(
                    "name" to playlist.name.trim().take(60).ifBlank { "Playlist" },
                    "description" to playlist.description.trim().take(200),
                    "coverColorHex" to playlist.coverColorHex,
                    "tracks" to tracksList,
                    "trackCount" to tracksList.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateData).await()
            } else {
                val createData = hashMapOf<String, Any>(
                    "userId" to uid,
                    "name" to playlist.name.trim().take(60).ifBlank { "Playlist" },
                    "description" to playlist.description.trim().take(200),
                    "coverColorHex" to playlist.coverColorHex,
                    "tracks" to tracksList,
                    "trackCount" to tracksList.size.toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createData).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    suspend fun deletePlaylist(playlistId: String): Result<Unit> {
        val uid = try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docId = sanitizeDocId(playlistId, "pl")
        val path = "users/$uid/playlists/$docId"
        return try {
            firestore.collection("users")
                .document(uid)
                .collection("playlists")
                .document(docId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    // --- 2. Persistent Listening Telemetry (/users/{userId}/listen_events/{eventId}) ---

    suspend fun logListenEvent(
        track: MusicTrack,
        eventType: TasteSignalType,
        listenedMs: Long
    ): Result<Unit> {
        val uid = try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val eventId = "evt_${System.currentTimeMillis()}_${(1000..9999).random()}"
        val path = "users/$uid/listen_events/$eventId"
        return try {
            val payload = hashMapOf<String, Any?>(
                "userId" to uid,
                "trackId" to track.id.take(120),
                "title" to track.title.trim().take(190).ifBlank { "Track" },
                "artist" to track.artist.trim().take(150).ifBlank { "Artist" },
                "album" to track.album.trim().take(150).takeIf { it.isNotBlank() },
                "moodName" to track.mood.name,
                "language" to track.language.trim().take(55).takeIf { it.isNotBlank() },
                "bpm" to track.bpm.coerceIn(40, 260),
                "artworkUrl" to track.artworkUrl?.take(550)?.takeIf { it.isNotBlank() },
                "previewUrl" to track.previewAudioUrl?.take(1100)?.takeIf { it.isNotBlank() },
                "eventType" to eventType.name,
                "listenedMs" to listenedMs.coerceIn(0L, 7_200_000L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            firestore.collection("users")
                .document(uid)
                .collection("listen_events")
                .document(eventId)
                .set(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    // --- 3. Public Non-PII Blend Profiles (/blend_profiles/{shareCode}) ---

    suspend fun publishBlendProfile(
        shareCode: String,
        displayName: String,
        summary: TasteProfileSummary,
        seedTracks: List<MusicTrack>
    ): Result<BlendProfileDoc> {
        val uid = try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanCode = shareCode.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")
            .ifBlank { "NX${uid.take(6).uppercase()}" }
            .take(16)
        val path = "blend_profiles/$cleanCode"
        return try {
            val docRef = firestore.collection("blend_profiles").document(cleanCode)
            val existing = docRef.get().await()
            val cleanName = displayName.trim().take(40).ifBlank { "Naxora Listener" }
            val topMoodStrings = summary.topMoods.take(5).map { it.name }
            val topArtistStrings = summary.topArtists.take(10)
            val topTitleStrings = summary.topTracks.take(10).map { it.first.title.take(80) }
            val serializedSeeds = seedTracks.take(12).map { it.toFirestoreMap() }
            val totalMins = summary.totalMinutes.toLong().coerceIn(0L, 1_000_000L)

            if (existing.exists()) {
                val existingOwner = existing.getString("ownerId")
                if (!existingOwner.isNullOrBlank() && existingOwner != uid) {
                    return Result.failure(IllegalStateException("Blend code \"$cleanCode\" is already claimed. Try a custom code."))
                }
                val updateData = hashMapOf<String, Any>(
                    "displayName" to cleanName,
                    "topMoods" to topMoodStrings,
                    "topArtists" to topArtistStrings,
                    "topTrackTitles" to topTitleStrings,
                    "seedTracks" to serializedSeeds,
                    "totalMinutes" to totalMins,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updateData).await()
            } else {
                val createData = hashMapOf<String, Any>(
                    "ownerId" to uid,
                    "shareCode" to cleanCode,
                    "displayName" to cleanName,
                    "topMoods" to topMoodStrings,
                    "topArtists" to topArtistStrings,
                    "topTrackTitles" to topTitleStrings,
                    "seedTracks" to serializedSeeds,
                    "totalMinutes" to totalMins,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createData).await()
            }
            Result.success(
                BlendProfileDoc(
                    docId = cleanCode,
                    ownerId = uid,
                    shareCode = cleanCode,
                    displayName = cleanName,
                    topMoods = topMoodStrings,
                    topArtists = topArtistStrings,
                    topTrackTitles = topTitleStrings,
                    seedTracks = serializedSeeds,
                    totalMinutes = totalMins
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    suspend fun fetchBlendProfileByCode(shareCode: String): Result<BlendProfileDoc?> {
        try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanCode = shareCode.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")
        if (cleanCode.length < 4 || cleanCode.length > 24) {
            return Result.failure(IllegalArgumentException("Enter a valid 4-24 character Blend code."))
        }
        val path = "blend_profiles/$cleanCode"
        return try {
            val snap = firestore.collection("blend_profiles").document(cleanCode).get().await()
            if (!snap.exists()) {
                Result.success(null)
            } else {
                Result.success(snap.toObject(BlendProfileDoc::class.java))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.GET, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    // --- 4. Collaborative Playlists (/collab_playlists/{playlistCode}) ---

    fun observeMyCollabPlaylists(userId: String): Flow<List<CollabPlaylistDoc>> = callbackFlow {
        val ref = firestore.collection("collab_playlists")
            .whereArrayContains("memberUids", userId)

        val registration = ref.addSnapshotListener { snapshot, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.LIST, "collab_playlists")
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents
                ?.mapNotNull { it.toObject(CollabPlaylistDoc::class.java) }
                ?.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                .orEmpty()
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    suspend fun createCollabPlaylist(
        ownerName: String,
        title: String,
        initialTracks: List<MusicTrack>
    ): Result<CollabPlaylistDoc> {
        val uid = try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val code = generateRoomCode("CL")
        val path = "collab_playlists/$code"
        val cleanOwnerName = ownerName.trim().take(36).ifBlank { "Creator" }
        val cleanTitle = title.trim().take(60).ifBlank { "Shared Mix" }
        val trackMaps = initialTracks.take(100).map { it.toFirestoreMap() }
        return try {
            val createData = hashMapOf<String, Any>(
                "ownerId" to uid,
                "inviteCode" to code,
                "title" to cleanTitle,
                "memberUids" to listOf(uid),
                "memberNames" to listOf(cleanOwnerName),
                "tracks" to trackMaps,
                "joinOpen" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            firestore.collection("collab_playlists").document(code).set(createData).await()
            Result.success(
                CollabPlaylistDoc(
                    docId = code,
                    ownerId = uid,
                    inviteCode = code,
                    title = cleanTitle,
                    memberUids = listOf(uid),
                    memberNames = listOf(cleanOwnerName),
                    tracks = trackMaps,
                    joinOpen = true
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    suspend fun joinCollabPlaylist(memberName: String, inviteCode: String): Result<CollabPlaylistDoc> {
        val uid = try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val code = inviteCode.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")
        if (code.length < 4 || code.length > 24) {
            return Result.failure(IllegalArgumentException("Invalid playlist invite code."))
        }
        val path = "collab_playlists/$code"
        return try {
            val docRef = firestore.collection("collab_playlists").document(code)
            val snap = docRef.get().await()
            val existing = snap.toObject(CollabPlaylistDoc::class.java)
                ?: return Result.failure(IllegalStateException("Collaborative playlist \"$code\" not found."))
            if (uid in existing.memberUids) {
                return Result.success(existing)
            }
            if (!existing.joinOpen) {
                return Result.failure(IllegalStateException("This collaborative playlist is locked by its owner."))
            }
            if (existing.memberUids.size >= 20) {
                return Result.failure(IllegalStateException("Playlist member limit reached (20)."))
            }
            val cleanName = memberName.trim().take(36).ifBlank { "Friend" }
            val nextUids = existing.memberUids + uid
            val nextNames = existing.memberNames + cleanName
            docRef.update(
                mapOf(
                    "memberUids" to nextUids,
                    "memberNames" to nextNames,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(existing.copy(memberUids = nextUids, memberNames = nextNames))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    suspend fun updateCollabTracks(playlistCode: String, tracks: List<MusicTrack>): Result<Unit> {
        try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val code = playlistCode.trim().uppercase()
        val path = "collab_playlists/$code"
        return try {
            val trackMaps = tracks.take(100).map { it.toFirestoreMap() }
            firestore.collection("collab_playlists")
                .document(code)
                .update(
                    mapOf(
                        "tracks" to trackMaps,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    // --- 5. Live Group Jam Rooms (/jam_rooms/{roomCode}) ---

    fun observeMyJamRooms(userId: String): Flow<List<JamRoomDoc>> = callbackFlow {
        val ref = firestore.collection("jam_rooms")
            .whereArrayContains("participantUids", userId)

        val registration = ref.addSnapshotListener { snapshot, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.LIST, "jam_rooms")
                close(error)
                return@addSnapshotListener
            }
            val rooms = snapshot?.documents
                ?.mapNotNull { it.toObject(JamRoomDoc::class.java) }
                ?.filter { it.status == "ACTIVE" }
                ?.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                .orEmpty()
            trySend(rooms)
        }
        awaitClose { registration.remove() }
    }

    fun observeJamRoom(roomCode: String): Flow<JamRoomDoc?> = callbackFlow {
        val cleanCode = roomCode.trim().uppercase()
        val ref = firestore.collection("jam_rooms").document(cleanCode)
        val registration = ref.addSnapshotListener { snapshot, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, "jam_rooms/$cleanCode")
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObject(JamRoomDoc::class.java))
        }
        awaitClose { registration.remove() }
    }

    suspend fun createJamRoom(
        hostName: String,
        currentTrack: MusicTrack?,
        queueTracks: List<MusicTrack>
    ): Result<JamRoomDoc> {
        val uid = try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val code = generateRoomCode("JM")
        val path = "jam_rooms/$code"
        val cleanHostName = hostName.trim().take(40).ifBlank { "Host" }
        val trackMap = currentTrack?.toFirestoreMap()
        val queueMaps = queueTracks.take(40).map { it.toFirestoreMap() }
        return try {
            val createData = hashMapOf<String, Any?>(
                "hostId" to uid,
                "hostName" to cleanHostName,
                "roomCode" to code,
                "status" to "ACTIVE",
                "participantUids" to listOf(uid),
                "participantNames" to listOf(cleanHostName),
                "currentTrack" to trackMap,
                "playingState" to (currentTrack != null),
                "positionMs" to 0L,
                "queueTracks" to queueMaps,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            firestore.collection("jam_rooms").document(code).set(createData).await()
            Result.success(
                JamRoomDoc(
                    docId = code,
                    hostId = uid,
                    hostName = cleanHostName,
                    roomCode = code,
                    status = "ACTIVE",
                    participantUids = listOf(uid),
                    participantNames = listOf(cleanHostName),
                    currentTrack = trackMap,
                    playingState = currentTrack != null,
                    positionMs = 0L,
                    queueTracks = queueMaps
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    suspend fun joinJamRoom(userName: String, roomCode: String): Result<JamRoomDoc> {
        val uid = try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val code = roomCode.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "")
        if (code.length < 4 || code.length > 24) {
            return Result.failure(IllegalArgumentException("Enter a valid Jam room code."))
        }
        val path = "jam_rooms/$code"
        return try {
            val docRef = firestore.collection("jam_rooms").document(code)
            val snap = docRef.get().await()
            val room = snap.toObject(JamRoomDoc::class.java)
                ?: return Result.failure(IllegalStateException("Jam room \"$code\" not found."))
            if (room.status != "ACTIVE") {
                return Result.failure(IllegalStateException("This Jam session has already ended."))
            }
            if (uid in room.participantUids) {
                return Result.success(room)
            }
            if (room.participantUids.size >= 20) {
                return Result.failure(IllegalStateException("Jam room is full (20 listeners)."))
            }
            val cleanName = userName.trim().take(36).ifBlank { "Guest" }
            val nextUids = room.participantUids + uid
            val nextNames = room.participantNames + cleanName
            docRef.update(
                mapOf(
                    "participantUids" to nextUids,
                    "participantNames" to nextNames,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(room.copy(participantUids = nextUids, participantNames = nextNames))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    suspend fun updateJamPlayback(
        roomCode: String,
        currentTrack: MusicTrack?,
        playingState: Boolean,
        positionMs: Long
    ): Result<Unit> {
        try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val code = roomCode.trim().uppercase()
        val path = "jam_rooms/$code"
        return try {
            val updateMap = hashMapOf<String, Any?>(
                "playingState" to playingState,
                "positionMs" to positionMs.coerceIn(0L, 7_200_000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (currentTrack != null) {
                updateMap["currentTrack"] = currentTrack.toFirestoreMap()
            }
            firestore.collection("jam_rooms").document(code).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    suspend fun addTrackToJamQueue(
        roomCode: String,
        existingQueue: List<Map<String, Any?>>,
        track: MusicTrack
    ): Result<Unit> {
        try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val code = roomCode.trim().uppercase()
        val path = "jam_rooms/$code"
        return try {
            val nextQueue = (existingQueue + track.toFirestoreMap()).take(40)
            firestore.collection("jam_rooms")
                .document(code)
                .update(
                    mapOf(
                        "queueTracks" to nextQueue,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    suspend fun sendJamReaction(
        roomCode: String,
        senderName: String,
        reaction: String
    ): Result<Unit> {
        try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val code = roomCode.trim().uppercase()
        val path = "jam_rooms/$code"
        return try {
            firestore.collection("jam_rooms")
                .document(code)
                .update(
                    mapOf(
                        "lastReaction" to reaction.trim().take(40),
                        "lastReactionBy" to senderName.trim().take(40).ifBlank { "Friend" },
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    suspend fun endJamRoom(roomCode: String): Result<Unit> {
        try {
            requireUid()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val code = roomCode.trim().uppercase()
        val path = "jam_rooms/$code"
        return try {
            firestore.collection("jam_rooms")
                .document(code)
                .update(
                    mapOf(
                        "status" to "ENDED",
                        "playingState" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val formatted = handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(IllegalStateException(formatted, e))
        }
    }

    private fun generateRoomCode(prefix: String): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = (1..4).map { chars.random() }.joinToString("")
        return "$prefix$suffix"
    }

    companion object {
        fun create(context: Context): MusicFirestoreRepository? {
            return try {
                ensureFirebaseInitialized(context)
                if (FirebaseApp.getApps(context).isEmpty()) {
                    Log.w("FirestoreRepo", "FirebaseApp not initialized, Firestore repository unavailable")
                    return null
                }
                val dbId = context.getString(R.string.firestore_database_id)
                MusicFirestoreRepository(FirebaseFirestore.getInstance(dbId))
            } catch (e: Exception) {
                Log.w("FirestoreRepo", "Failed to create MusicFirestoreRepository: ${e.message}")
                null
            }
        }
    }
}
