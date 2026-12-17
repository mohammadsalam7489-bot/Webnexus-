package com.example.data.music

import android.content.Context
import com.example.model.MusicTrack
import com.example.util.SimpleJson

/**
 * Pure JVM-testable serializer & operations for Custom Playlists,
 * paired with SharedPreferences persistence so playlists work immediately
 * offline/local and sync seamlessly with Firestore on Google Sign-In.
 */
object MusicPlaylistLogic {

    val coverPaletteHexes: List<Long> = listOf(
        0xFF24E38BL, // Emerald Green
        0xFF2CE6FFL, // Electric Cyan
        0xFFA77BFFL, // Soft Violet
        0xFFFF5C7AL, // Neon Coral
        0xFFEFC66DL, // Champagne Gold
        0xFFFF9F43L  // Sunset Amber
    )

    fun serializePlaylists(playlists: List<MusicPlaylist>): String {
        return buildString {
            append('[')
            playlists.forEachIndexed { index, playlist ->
                if (index > 0) append(',')
                append('{')
                append("\"id\":").append(SimpleJson.escape(playlist.id)).append(',')
                append("\"name\":").append(SimpleJson.escape(playlist.name)).append(',')
                append("\"description\":").append(SimpleJson.escape(playlist.description)).append(',')
                append("\"coverColorHex\":").append(playlist.coverColorHex).append(',')
                append("\"updatedAtMs\":").append(playlist.updatedAtMs).append(',')
                append("\"tracks\":[")
                playlist.tracks.forEachIndexed { tIdx, track ->
                    if (tIdx > 0) append(',')
                    append(MusicTasteEngine.serializeTrackJson(track))
                }
                append(']')
                append('}')
            }
            append(']')
        }
    }

    fun deserializePlaylists(raw: String): List<MusicPlaylist> {
        val parsed = try {
            SimpleJson.parse(raw) as? List<*>
        } catch (_: Exception) {
            null
        } ?: return emptyList()

        return parsed.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            val id = (map["id"] as? String)?.trim().orEmpty()
            val name = (map["name"] as? String)?.trim().orEmpty()
            if (id.isBlank() || name.isBlank()) return@mapNotNull null
            val description = (map["description"] as? String).orEmpty()
            val coverHex = (map["coverColorHex"] as? Number)?.toLong() ?: 0xFF24E38BL
            val updatedAtMs = (map["updatedAtMs"] as? Number)?.toLong() ?: System.currentTimeMillis()
            val rawTracks = (map["tracks"] as? List<*>).orEmpty()
            val tracks = rawTracks.mapNotNull { rawTrack ->
                @Suppress("UNCHECKED_CAST")
                val trackMap = rawTrack as? Map<String, Any?> ?: return@mapNotNull null
                MusicTasteEngine.trackFromSimpleMap(trackMap)
            }
            MusicPlaylist(
                id = id,
                name = name,
                description = description,
                coverColorHex = coverHex,
                tracks = tracks,
                updatedAtMs = updatedAtMs
            )
        }
    }

    fun reorderTrack(tracks: List<MusicTrack>, fromIndex: Int, toIndex: Int): List<MusicTrack> {
        if (fromIndex !in tracks.indices || toIndex !in tracks.indices || fromIndex == toIndex) {
            return tracks
        }
        val mutable = tracks.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        return mutable
    }

    fun mergeLocalAndCloud(
        local: List<MusicPlaylist>,
        cloud: List<MusicPlaylist>
    ): List<MusicPlaylist> {
        val merged = linkedMapOf<String, MusicPlaylist>()
        cloud.forEach { merged[it.id] = it }
        local.forEach { loc ->
            val existing = merged[loc.id]
            if (existing == null || loc.updatedAtMs > existing.updatedAtMs) {
                merged[loc.id] = loc
            }
        }
        return merged.values.sortedByDescending { it.updatedAtMs }
    }
}

class MusicLocalPlaylistStore(context: Context) {

    private val prefs = context.getSharedPreferences("naxora_playlists_store", Context.MODE_PRIVATE)

    fun loadAll(): List<MusicPlaylist> {
        val raw = prefs.getString(KEY_PLAYLISTS_JSON, null) ?: return emptyList()
        return MusicPlaylistLogic.deserializePlaylists(raw)
    }

    fun saveAll(playlists: List<MusicPlaylist>) {
        prefs.edit().putString(KEY_PLAYLISTS_JSON, MusicPlaylistLogic.serializePlaylists(playlists)).apply()
    }

    fun createPlaylist(
        name: String,
        description: String = "",
        coverColorHex: Long = MusicPlaylistLogic.coverPaletteHexes.random(),
        initialTrack: MusicTrack? = null
    ): MusicPlaylist {
        val cleanName = name.trim().take(60).ifBlank { "My Playlist" }
        val cleanDesc = description.trim().take(200)
        val newPlaylist = MusicPlaylist(
            id = "pl_${System.currentTimeMillis()}_${(100..999).random()}",
            name = cleanName,
            description = cleanDesc,
            coverColorHex = coverColorHex,
            tracks = listOfNotNull(initialTrack),
            updatedAtMs = System.currentTimeMillis()
        )
        val updated = listOf(newPlaylist) + loadAll()
        saveAll(updated)
        return newPlaylist
    }

    fun renamePlaylist(playlistId: String, newName: String, newDescription: String): MusicPlaylist? {
        val cleanName = newName.trim().take(60)
        if (cleanName.isBlank()) return null
        val cleanDesc = newDescription.trim().take(200)
        var target: MusicPlaylist? = null
        val updated = loadAll().map { pl ->
            if (pl.id == playlistId) {
                pl.copy(
                    name = cleanName,
                    description = cleanDesc,
                    updatedAtMs = System.currentTimeMillis()
                ).also { target = it }
            } else {
                pl
            }
        }
        saveAll(updated)
        return target
    }

    fun deletePlaylist(playlistId: String): List<MusicPlaylist> {
        val updated = loadAll().filterNot { it.id == playlistId }
        saveAll(updated)
        return updated
    }

    fun addTrack(playlistId: String, track: MusicTrack): MusicPlaylist? {
        var target: MusicPlaylist? = null
        val updated = loadAll().map { pl ->
            if (pl.id == playlistId) {
                val combined = (pl.tracks.filterNot { it.id == track.id } + track).take(100)
                pl.copy(tracks = combined, updatedAtMs = System.currentTimeMillis()).also { target = it }
            } else {
                pl
            }
        }
        saveAll(updated)
        return target
    }

    fun removeTrack(playlistId: String, trackId: String): MusicPlaylist? {
        var target: MusicPlaylist? = null
        val updated = loadAll().map { pl ->
            if (pl.id == playlistId) {
                val filtered = pl.tracks.filterNot { it.id == trackId }
                pl.copy(tracks = filtered, updatedAtMs = System.currentTimeMillis()).also { target = it }
            } else {
                pl
            }
        }
        saveAll(updated)
        return target
    }

    fun moveTrack(playlistId: String, fromIndex: Int, toIndex: Int): MusicPlaylist? {
        var target: MusicPlaylist? = null
        val updated = loadAll().map { pl ->
            if (pl.id == playlistId) {
                val reordered = MusicPlaylistLogic.reorderTrack(pl.tracks, fromIndex, toIndex)
                pl.copy(tracks = reordered, updatedAtMs = System.currentTimeMillis()).also { target = it }
            } else {
                pl
            }
        }
        saveAll(updated)
        return target
    }

    companion object {
        private const val KEY_PLAYLISTS_JSON = "custom_playlists_v1"
    }
}
