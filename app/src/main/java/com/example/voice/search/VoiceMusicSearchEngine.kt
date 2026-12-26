package com.example.voice.search

import com.example.data.local.MusicCatalogRepository
import com.example.data.music.MusicPlaylist
import com.example.data.music.TasteProfileSummary
import com.example.data.music.TrackFilterLogic
import com.example.data.network.MusicOnlineSearchService
import com.example.data.network.MusicOnlineSearchState
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.voice.nlu.NaxoraNluDecision
import com.example.voice.nlu.NaxoraVoiceIntent

data class VoiceSearchResolution(
    val tracks: List<MusicTrack>,
    val label: String,
    val shuffleByDefault: Boolean = false,
    val isSingleSongRadio: Boolean = false,
    val excludeTitleHints: Set<String> = emptySet()
)

/**
 * Module 5: Music Search and Recommendation Engine.
 * Resolves natural-language intents (song name, singer, album/movie, genre, mood,
 * playlist, favourites, discover new, Free Fire gaming mix) into real playable,
 * non-blocked, title-deduplicated tracks matching the lead song's language & mood.
 */
object VoiceMusicSearchEngine {

    suspend fun resolveMusicForDecision(
        decision: NaxoraNluDecision,
        customPlaylists: List<MusicPlaylist>,
        favoriteTracks: List<MusicTrack>,
        cachedMoodTracks: List<MusicTrack> = emptyList(),
        tasteProfile: TasteProfileSummary? = null,
        blockedIds: Set<String> = emptySet(),
        blockedKeys: Set<String> = emptySet()
    ): VoiceSearchResolution {
        return when (decision.intent) {
            NaxoraVoiceIntent.PLAY_FAVORITES -> {
                val allowed = TrackFilterLogic.filterOutBlocked(favoriteTracks, blockedIds, blockedKeys)
                VoiceSearchResolution(
                    tracks = TrackFilterLogic.deduplicateBySongTitle(allowed),
                    label = "Your Favourites",
                    shuffleByDefault = false
                )
            }

            NaxoraVoiceIntent.PLAY_PLAYLIST -> {
                val targetName = decision.playlistName.ifBlank { decision.searchQuery }.trim()
                val matchedPlaylist = findBestPlaylist(targetName, customPlaylists)
                if (matchedPlaylist != null && matchedPlaylist.tracks.isNotEmpty()) {
                    val allowed = TrackFilterLogic.filterOutBlocked(matchedPlaylist.tracks, blockedIds, blockedKeys)
                    VoiceSearchResolution(
                        tracks = allowed,
                        label = matchedPlaylist.name,
                        shuffleByDefault = false
                    )
                } else if (targetName.isNotBlank()) {
                    val online = TrackFilterLogic.deduplicateBySongTitle(
                        TrackFilterLogic.filterOutBlocked(searchOnlineTracks(targetName), blockedIds, blockedKeys)
                    )
                    VoiceSearchResolution(tracks = online, label = targetName)
                } else {
                    VoiceSearchResolution(tracks = emptyList(), label = "Playlist")
                }
            }

            NaxoraVoiceIntent.PLAY_FREE_FIRE_MODE -> {
                val queryHint = decision.searchQuery.trim()
                val ready = if (queryHint.isNotBlank() &&
                    !queryHint.contains("free fire", ignoreCase = true) &&
                    !queryHint.equals("gaming", ignoreCase = true)
                ) {
                    MusicOnlineSearchService.searchGamingTracks(queryHint, limit = 15)
                        .ifEmpty { FreeFireGamingCatalog.loadReadyFreeFireQueue(12) }
                } else {
                    FreeFireGamingCatalog.loadReadyFreeFireQueue(12)
                }
                val filtered = TrackFilterLogic.deduplicateBySongTitle(
                    TrackFilterLogic.filterOutBlocked(ready, blockedIds, blockedKeys)
                )
                VoiceSearchResolution(
                    tracks = filtered,
                    label = "Free Fire Gaming Mix",
                    shuffleByDefault = true
                )
            }

            NaxoraVoiceIntent.DISCOVER_NEW -> {
                val topArtist = tasteProfile?.topArtists?.firstOrNull().orEmpty()
                val personalArtistTracks = if (topArtist.isNotBlank()) {
                    searchOnlineTracks("$topArtist hits")
                } else {
                    emptyList()
                }
                val resolvedMood = decision.mood.takeIf { it != MusicMood.ALL }
                    ?: tasteProfile?.topMoods?.firstOrNull { it != MusicMood.ALL }
                    ?: MusicMood.ALL
                val moodTracks = if (resolvedMood != MusicMood.ALL) {
                    MusicOnlineSearchService.fetchLiveMoodFeed(resolvedMood, page = 0)
                } else {
                    emptyList()
                }
                val trending = MusicOnlineSearchService.fetchTrendingAdFreeTracks()
                val combined = TrackFilterLogic.deduplicateBySongTitle(
                    TrackFilterLogic.filterOutBlocked(
                        (personalArtistTracks + moodTracks + trending).distinctBy { it.id },
                        blockedIds,
                        blockedKeys
                    )
                ).shuffled()
                VoiceSearchResolution(
                    tracks = combined,
                    label = if (topArtist.isNotBlank()) "$topArtist & Personalized Mix" else "Fresh Discoveries",
                    shuffleByDefault = true
                )
            }

            NaxoraVoiceIntent.PLAY_MOOD,
            NaxoraVoiceIntent.PLAY_GENRE -> {
                val rawQ = buildCompositeSearchQuery(decision)
                val isPhonkOrGaming = "phonk" in rawQ.lowercase() || "gaming" in rawQ.lowercase()
                val online = if (isPhonkOrGaming) {
                    MusicOnlineSearchService.searchGamingTracks(rawQ, limit = 18)
                } else if (rawQ.isNotBlank()) {
                    searchOnlineTracks(rawQ)
                } else {
                    emptyList()
                }
                val moodFeed = if (online.size < 6 && decision.mood != MusicMood.ALL) {
                    MusicOnlineSearchService.fetchLiveMoodFeed(decision.mood, page = 0)
                } else {
                    emptyList()
                }
                val combined = TrackFilterLogic.deduplicateBySongTitle(
                    TrackFilterLogic.filterOutBlocked(
                        (online + moodFeed + cachedMoodTracks.filter { it.mood == decision.mood })
                            .distinctBy { it.id },
                        blockedIds,
                        blockedKeys
                    )
                )
                VoiceSearchResolution(
                    tracks = combined,
                    label = rawQ.ifBlank { decision.mood.label }
                )
            }

            NaxoraVoiceIntent.PLAY_SONG -> {
                val rawQ = buildCompositeSearchQuery(decision)
                val isPhonk = "phonk" in rawQ.lowercase()
                val primaryHits = if (isPhonk) {
                    MusicOnlineSearchService.searchGamingTracks(rawQ, limit = 12)
                } else {
                    searchOnlineTracks(rawQ)
                }
                val fallbackHits = if (primaryHits.isEmpty() && decision.artistName.isNotBlank()) {
                    searchOnlineTracks(decision.artistName)
                } else if (primaryHits.isEmpty() && decision.mood != MusicMood.ALL) {
                    MusicOnlineSearchService.fetchLiveMoodFeed(decision.mood, page = 0)
                } else {
                    emptyList()
                }
                val allowed = TrackFilterLogic.filterOutBlocked(
                    (primaryHits + fallbackHits).distinctBy { it.id },
                    blockedIds,
                    blockedKeys
                )
                val leadTrack = allowed.firstOrNull()
                if (leadTrack == null) {
                    VoiceSearchResolution(tracks = emptyList(), label = rawQ.ifBlank { "Music" })
                } else {
                    // Spotify-style: NEVER queue the other "Sahiba..." search results!
                    // Start playing ONLY the requested song instantly; VoicePlaybackController
                    // populates Up-Next Radio in the background with different-named songs
                    // matching the same language, artist vibe, and mood.
                    val hints = setOf(leadTrack.title, decision.songTitle, rawQ)
                        .map { it.trim() }
                        .filter { it.length >= 3 }
                        .toSet()
                    VoiceSearchResolution(
                        tracks = listOf(leadTrack),
                        label = leadTrack.title,
                        shuffleByDefault = false,
                        isSingleSongRadio = true,
                        excludeTitleHints = hints
                    )
                }
            }

            NaxoraVoiceIntent.PLAY_ARTIST,
            NaxoraVoiceIntent.PLAY_ALBUM_OR_MOVIE -> {
                val rawQ = buildCompositeSearchQuery(decision)
                val isPhonk = "phonk" in rawQ.lowercase()
                val primaryHits = if (isPhonk) {
                    MusicOnlineSearchService.searchGamingTracks(rawQ, limit = 18)
                } else {
                    searchOnlineTracks(rawQ)
                }
                val fallbackHits = if (primaryHits.isEmpty() && decision.artistName.isNotBlank()) {
                    searchOnlineTracks(decision.artistName)
                } else if (primaryHits.isEmpty() && decision.mood != MusicMood.ALL) {
                    MusicOnlineSearchService.fetchLiveMoodFeed(decision.mood, page = 0)
                } else {
                    emptyList()
                }
                val allowedDistinct = TrackFilterLogic.deduplicateBySimilarTitle(
                    TrackFilterLogic.filterOutBlocked(
                        (primaryHits + fallbackHits).distinctBy { it.id },
                        blockedIds,
                        blockedKeys
                    )
                )
                val finalQueue = if (allowedDistinct.isEmpty()) {
                    emptyList()
                } else {
                    val leadTrack = allowedDistinct.first()
                    TrackFilterLogic.buildSameLanguageMoodQueue(
                        leadTrack = leadTrack,
                        candidatePool = allowedDistinct.drop(1) + cachedMoodTracks,
                        blockedIds = blockedIds,
                        blockedKeys = blockedKeys,
                        extraBlockedTitleHints = setOf(leadTrack.title)
                    )
                }
                VoiceSearchResolution(
                    tracks = finalQueue,
                    label = rawQ.ifBlank { decision.artistName.ifBlank { "Music" } },
                    isSingleSongRadio = finalQueue.size < 6,
                    excludeTitleHints = finalQueue.firstOrNull()?.let { setOf(it.title) }.orEmpty()
                )
            }

            else -> VoiceSearchResolution(tracks = emptyList(), label = "")
        }
    }

    internal fun buildCompositeSearchQuery(decision: NaxoraNluDecision): String {
        val explicit = decision.searchQuery.trim()
        if (explicit.length >= 2) return explicit
        val parts = listOf(
            decision.songTitle,
            decision.artistName,
            decision.albumOrMovie,
            decision.genre,
            decision.mood.takeIf { it != MusicMood.ALL }?.let { MusicCatalogRepository.getSaavnMoodQuery(it, 0) }.orEmpty()
        ).map { it.trim() }.filter { it.isNotBlank() }.distinct()
        return parts.joinToString(" ")
    }

    internal fun findBestPlaylist(query: String, playlists: List<MusicPlaylist>): MusicPlaylist? {
        val q = query.trim().lowercase()
        if (q.isBlank() || playlists.isEmpty()) return null
        return playlists.firstOrNull { it.name.lowercase() == q }
            ?: playlists.firstOrNull { q in it.name.lowercase() || it.name.lowercase() in q }
    }

    private suspend fun searchOnlineTracks(query: String): List<MusicTrack> {
        if (query.trim().length < 2) return emptyList()
        return when (val res = MusicOnlineSearchService.searchOnlineSongs(query.trim())) {
            is MusicOnlineSearchState.Results -> res.tracks
            else -> emptyList()
        }
    }
}
