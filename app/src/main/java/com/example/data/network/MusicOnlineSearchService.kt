package com.example.data.network

import com.example.BuildConfig
import com.example.data.local.MusicCatalogRepository
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.util.SimpleJson
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

sealed interface MusicOnlineSearchState {
    data object Idle : MusicOnlineSearchState
    data class Loading(val query: String) : MusicOnlineSearchState
    data class Results(
        val query: String,
        val tracks: List<MusicTrack>,
        val matchedByLyrics: Boolean = false,
        val lyricMatchLabel: String? = null
    ) : MusicOnlineSearchState
    data class Empty(val query: String, val message: String) : MusicOnlineSearchState
}

internal data class ArchiveSearchDoc(
    val identifier: String,
    val title: String,
    val creator: String,
    val year: String
)

/**
 * Multi-source keyless full-length native audio engine (100% in-app playback, zero external hops):
 * 1) JioSaavn Open Community Mirrors -> Full 320kbps/160kbps Bollywood, Bhojpuri, South, Punjabi & Indian Indie songs.
 * 2) Piped / Invidious YT Audio Mirrors -> Full-length catalog for Meta Reels hits, remixes, slowed+reverb & DJ mixes.
 * 3) Audius Open Streaming API -> Full-length independent/remix tracks, ZERO ads.
 * 4) Internet Archive (archive.org) -> Full-length MP3/M4A/OGG recordings.
 * 5) Radio Browser Open API -> Continuous 24/7 HTTPS live music stations.
 */
object MusicOnlineSearchService {

    const val WEBYT_SCHEME = "webyt://"

    private const val FALLBACK_AUDIUS_HOST = "https://discoveryprovider.audius.co"
    private const val YT_CACHE_TTL_MS = 20 * 60 * 1000L
    private const val SEARCH_CACHE_TTL_MS = 5 * 60 * 1000L

    private val SAAVN_HOSTS = listOf(
        "https://saavn.sumit.co",
        "https://jiosaavn-api-privatecvc2.vercel.app",
        "https://jiosaavn-api.vercel.app",
        "https://jiosaavn-api-2-harshithashok.vercel.app"
    )
    private const val DIRECT_JIOSAAVN_API = "https://www.jiosaavn.com/api.php"
    private const val JIOSAAVN_DES_KEY = "38346591"
    private const val BROWSER_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

    private val PIPED_HOSTS = listOf(
        "https://pipedapi.kavin.rocks",
        "https://api.piped.private.coffee",
        "https://pipedapi.adminforge.de",
        "https://pipedapi.in.projectsegfau.lt"
    )

    private val INVIDIOUS_HOSTS = listOf(
        "https://inv.nadeko.net",
        "https://iv.datura.network",
        "https://invidious.nerdvpn.de",
        "https://yewtu.be"
    )

    private val RADIO_BROWSER_HOSTS = listOf(
        "https://de1.api.radio-browser.info",
        "https://fi1.api.radio-browser.info",
        "https://nl1.api.radio-browser.info"
    )

    @Volatile
    private var cachedAudiusHost: String? = null

    private val resolvedYtStreamCache = ConcurrentHashMap<String, Pair<String, Long>>()
    private val searchResultCache = ConcurrentHashMap<String, Pair<List<MusicTrack>, Long>>()
    private val searchLyricMetaCache = ConcurrentHashMap<String, Pair<String, Long>>()
    private val upgradedStreamCache = ConcurrentHashMap<String, Pair<String, Long>>()
    private val hostCooldownUntilMs = ConcurrentHashMap<String, Long>()
    private val hostSuccessBonus = ConcurrentHashMap<String, Long>()

    private fun orderedHealthyHosts(hosts: List<String>): List<String> {
        val now = System.currentTimeMillis()
        return hosts.sortedByDescending { host ->
            val cooldown = hostCooldownUntilMs[host] ?: 0L
            if (cooldown > now) -1_000_000L else (hostSuccessBonus[host] ?: 0L)
        }
    }

    private fun markHostSuccess(host: String) {
        hostCooldownUntilMs.remove(host)
        hostSuccessBonus[host] = System.currentTimeMillis()
    }

    private fun markHostFailure(host: String) {
        hostCooldownUntilMs[host] = System.currentTimeMillis() + 90_000L
    }

    fun registerStreamUpgrade(originalPreviewUrl: String, fullStreamUrl: String) {
        if (originalPreviewUrl.isBlank() || fullStreamUrl.isBlank() || originalPreviewUrl == fullStreamUrl) return
        upgradedStreamCache[originalPreviewUrl] = fullStreamUrl to System.currentTimeMillis()
    }

    fun lookupUpgradedStreamUrl(rawUrl: String): String? {
        val entry = upgradedStreamCache[rawUrl] ?: return null
        return if (System.currentTimeMillis() - entry.second < YT_CACHE_TTL_MS) entry.first else null
    }

    fun invalidateCachedStream(rawUrl: String?) {
        val raw = rawUrl?.trim().orEmpty()
        if (raw.isBlank()) return
        if (raw.startsWith(WEBYT_SCHEME)) {
            resolvedYtStreamCache.remove(raw.removePrefix(WEBYT_SCHEME))
        }
        upgradedStreamCache.remove(raw)
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .callTimeout(5, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val aiTrackPattern = Regex(
        "\\b(ai\\s+(cover|version|generated|song|music|voice|remix|mashup|duet|track)|made\\s+with\\s+ai|generated\\s+by\\s+ai|created\\s+by\\s+ai|suno\\s*ai|suno\\.ai|udio|voice\\s+clone|deepfake)\\b|\\((ai|ai\\s+cover|ai\\s+version)\\)|\\[(ai|ai\\s+cover|ai\\s+version)\\]",
        RegexOption.IGNORE_CASE
    )

    private val nonVocalOrInstrumentalPattern = Regex(
        "\\b(instrumental|no\\s+vocals?|no\\s+voice|without\\s+vocals?|without\\s+voice|vocal\\s*less|karaoke|minus\\s+one|bgm|background\\s+music|background\\s+score|theme\\s+music|type\\s+beat|beat\\s+only|only\\s+beat|beats\\s+only|only\\s+music|music\\s+only|tune\\s+only|only\\s+tune|dhun|ringtone|caller\\s*tune|hello\\s*tune|flute\\s+version|piano\\s+version|guitar\\s+version|violin\\s+version|saxophone\\s+version|orchestral\\s+version|lullaby|sleep\\s+music|meditation\\s+music|study\\s+music|focus\\s+music|brazilian\\s+phonk|sigma\\s+phonk|phonk\\s+beat|vibrate|vibration|bass\\s+test|subwoofer\\s+test|binaural|white\\s+noise|brown\\s+noise|pink\\s+noise|rain\\s+sound|thunder\\s+sound|asmr|432\\s*hz|528\\s*hz|8d\\s+audio|30s\\s+preview|30\\s+sec|teaser|fm\\s+radio|live\\s+radio|mirchi\\s+fm|radio\\s+city|red\\s+fm)\\b",
        RegexOption.IGNORE_CASE
    )

    private val alteredTempoOrEffectPattern = Regex(
        "\\b(sped\\s*up|speed\\s*up|slowed(\\s*\\+?\\s*reverb)?|slow\\s*\\+?\\s*reverb|reverb\\s+version|nightcore|daycore|chipmunk|pitch\\s+shifted|2x\\s+speed|1\\.25x|1\\.5x)\\b",
        RegexOption.IGNORE_CASE
    )

    internal fun isOriginalFullVocalSong(track: MusicTrack): Boolean =
        isOriginalFullVocalSong(track, allowTempoVariants = false)

    internal fun isOriginalFullVocalSong(track: MusicTrack, allowTempoVariants: Boolean): Boolean {
        if (track.isLiveRadio || !track.isFullStream) return false
        if (track.previewAudioUrl.isNullOrBlank()) return false
        if (track.id.startsWith("audius_") ||
            track.id.startsWith("archive_") ||
            track.id.startsWith("live_") ||
            track.id.startsWith("radio_")
        ) {
            return false
        }
        // Require full-length duration (>= 90s) when duration is known; never allow 30s previews or short clips
        if (track.durationMillis in 1L..89_999L) return false
        if ("preview" in track.sourceBadge.lowercase() || "radio" in track.sourceBadge.lowercase()) {
            return false
        }
        val combinedMeta = "${track.title} ${track.artist} ${track.album} ${track.language}"
        if (aiTrackPattern.containsMatchIn(combinedMeta)) return false
        if (nonVocalOrInstrumentalPattern.containsMatchIn(combinedMeta)) return false
        if (!allowTempoVariants && alteredTempoOrEffectPattern.containsMatchIn(combinedMeta)) return false
        return true
    }

    suspend fun fetchTrendingAdFreeTracks(): List<MusicTrack> = withContext(Dispatchers.IO) {
        coroutineScope {
            val saavnHindiDeferred = async { searchSaavnSongsConcurrently("hindi viral trending 2025", limit = 12) }
            val saavnRegionalDeferred = async { searchSaavnSongsConcurrently("pawan singh bhojpuri pushpa 2", limit = 8) }
            val saavnPunjabiDeferred = async { searchSaavnSongsConcurrently("karan aujla diljit dosanjh hits", limit = 8) }
            val ytReelsDeferred = async {
                withTimeoutOrNull(2200L) {
                    searchYoutubeAudioTracksConcurrently("hindi trending full song 2025", limit = 6)
                }.orEmpty()
            }

            val saavnAll = (saavnHindiDeferred.await() + saavnRegionalDeferred.await() + saavnPunjabiDeferred.await())
                .distinctBy { it.id }
                .filter(::isOriginalFullVocalSong)
            val ytAll = ytReelsDeferred.await().filter(::isOriginalFullVocalSong)

            deduplicateTracks(
                interleaveAllSources(
                    saavnSongs = saavnAll,
                    ytSongs = ytAll,
                    audiusSongs = emptyList(),
                    archiveSongs = emptyList()
                )
            ).take(24)
        }
    }

    /**
     * Fetches 100% FULL-LENGTH original vocal trending & viral showcase tracks
     * across Meta Reels, Bhojpuri, South Indian, Bollywood, and Punjabi with HD cover art.
     */
    suspend fun fetchViralReelShowcase(): List<MusicTrack> = withContext(Dispatchers.IO) {
        coroutineScope {
            val viralFullDeferred = MusicCatalogRepository.fullViralShowcaseQueries.map { (query, badge) ->
                async {
                    val saavnHit = searchSaavnSongsConcurrently(query, limit = 5)
                        .filter(::isOriginalFullVocalSong)
                        .firstOrNull { !it.artworkUrl.isNullOrBlank() }
                    val hit = saavnHit
                        ?: searchYoutubeAudioTracksConcurrently(query, limit = 4)
                            .filter(::isOriginalFullVocalSong)
                            .firstOrNull { !it.artworkUrl.isNullOrBlank() }
                    hit?.copy(viralBadge = badge)
                }
            }

            val trendingSaavnDeferred = async {
                searchSaavnSongsConcurrently("trending bollywood hindi 2025", limit = 10)
                    .filter { !it.artworkUrl.isNullOrBlank() && isOriginalFullVocalSong(it) }
                    .take(4)
                    .mapIndexed { idx, track ->
                        track.copy(viralBadge = if (idx == 0) "TRENDING #1" else "TRENDING")
                    }
            }

            val viralFull = viralFullDeferred.awaitAll().filterNotNull()
            val trendingFull = trendingSaavnDeferred.await()

            val combined = mutableListOf<MusicTrack>()
            val maxLen = maxOf(viralFull.size, trendingFull.size)
            for (i in 0 until maxLen) {
                if (i < viralFull.size) combined += viralFull[i]
                if (i < trendingFull.size) combined += trendingFull[i]
            }
            combined.distinctBy { it.id }
        }
    }

    /**
     * Fetches 100% full-length original vocal songs from JioSaavn Mirrors and YouTube Music Audio
     * for any MusicMood and page — excluding AI, instrumental/dhun, vibrate, preview, and FM feeds.
     */
    suspend fun fetchLiveMoodFeed(mood: MusicMood, page: Int = 0): List<MusicTrack> = withContext(Dispatchers.IO) {
        val saavnQuery = MusicCatalogRepository.getSaavnMoodQuery(mood, page)
        val ytQuery = MusicCatalogRepository.getYtMusicMoodQuery(mood, page)
        val fallbackQuery = MusicCatalogRepository.getSaavnMoodQuery(mood, page + 1)

        coroutineScope {
            val saavnDeferred = async {
                searchSaavnSongsConcurrently(saavnQuery, limit = 22)
                    .filter(::isOriginalFullVocalSong)
            }
            val saavnMoreDeferred = async {
                if (!fallbackQuery.equals(saavnQuery, ignoreCase = true)) {
                    searchSaavnSongsConcurrently(fallbackQuery, limit = 10)
                        .filter(::isOriginalFullVocalSong)
                } else {
                    emptyList()
                }
            }
            val ytDeferred = async {
                withTimeoutOrNull(2500L) {
                    searchYoutubeAudioTracksConcurrently(ytQuery, limit = 8)
                        .filter(::isOriginalFullVocalSong)
                }.orEmpty()
            }

            val saavnCombined = (saavnDeferred.await() + saavnMoreDeferred.await()).distinctBy { it.id }
            deduplicateTracks(
                interleaveAllSources(
                    saavnSongs = saavnCombined,
                    ytSongs = ytDeferred.await(),
                    audiusSongs = emptyList(),
                    archiveSongs = emptyList()
                )
            )
        }
    }

    /**
     * Fetches fresh, varied, Spotify-style Radio Up-Next recommendations tailored
     * to a seed track's artist style, language, and mood — strictly rejecting
     * identical OR similar-named variants (e.g., "Sahiba" never queues "O Sahiba" or "Sahiba Aye Ghar").
     */
    suspend fun fetchSmartUpNextTracks(
        seedTrack: MusicTrack,
        detectedMood: MusicMood,
        excludeCanonicalKeys: Set<String>,
        page: Int = 0,
        excludeTitleHints: Set<String> = emptySet()
    ): List<MusicTrack> = withContext(Dispatchers.IO) {
        val seedKey = canonicalTrackKey(seedTrack)
        val blockedKeys = excludeCanonicalKeys + seedKey
        val titleHints = (excludeTitleHints + seedTrack.title)
            .map { it.trim() }
            .filter { it.length >= 3 }
            .toSet()
        val relatedMoods = MusicCatalogRepository.relatedMoodsFor(detectedMood)
        val targetMood = if (page == 0) detectedMood else relatedMoods[(page - 1) % relatedMoods.size]
        val moodQuery = MusicCatalogRepository.getSaavnMoodQuery(targetMood, page)
        val leadLang = com.example.data.music.TrackFilterLogic.detectLanguageBucket(seedTrack)
        val moodWord = targetMood.label
            .replace(Regex("[^A-Za-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .takeIf { !it.equals("All Vibes", ignoreCase = true) }
            .orEmpty()
        val langMoodQuery = if (leadLang.isNotBlank()) {
            listOf(leadLang, moodWord, if (page % 2 == 0) "hit songs" else "trending songs")
                .filter { it.isNotBlank() }
                .joinToString(" ")
        } else {
            ""
        }
        val artistQuery = seedTrack.artist
            .split(",", "&", "feat.", "ft.")
            .firstOrNull()
            ?.trim()
            ?.takeIf { it.length >= 3 && !it.equals("Featured Artist", ignoreCase = true) }

        coroutineScope {
            val moodDeferred = async { searchSaavnSongsConcurrently(moodQuery, limit = 18) }
            val langMoodDeferred = async {
                if (langMoodQuery.isNotBlank() && !langMoodQuery.equals(moodQuery, ignoreCase = true)) {
                    searchSaavnSongsConcurrently(langMoodQuery, limit = 18)
                } else {
                    emptyList()
                }
            }
            val artistMixDeferred = async {
                if (!artistQuery.isNullOrBlank()) {
                    searchSaavnSongsConcurrently("$artistQuery top songs", limit = 12)
                } else {
                    emptyList()
                }
            }
            val relatedDeferred = async {
                val altMood = relatedMoods.firstOrNull() ?: MusicMood.BOLLYWOOD
                searchSaavnSongsConcurrently(MusicCatalogRepository.getSaavnMoodQuery(altMood, page), limit = 12)
            }

            val combined = (
                artistMixDeferred.await().take(6) +
                    langMoodDeferred.await() +
                    moodDeferred.await() +
                    relatedDeferred.await()
                ).filter(::isOriginalFullVocalSong)

            val filtered = combined.filter { candidate ->
                canonicalTrackKey(candidate) !in blockedKeys &&
                    com.example.data.music.TrackFilterLogic.canonicalTitleKey(candidate.title) !in blockedKeys &&
                    titleHints.none { hint ->
                        com.example.data.music.TrackFilterLogic.titlesAreTooSimilar(hint, candidate.title)
                    }
            }
            com.example.data.music.TrackFilterLogic.buildSameLanguageMoodQueue(
                leadTrack = seedTrack,
                candidatePool = filtered,
                extraBlockedTitleHints = titleHints
            ).drop(1)
        }
    }

    /**
     * Fast Spotify-scale in-app search (~0.5s–1.8s) using fastest-mirror racing,
     * 5-minute TTL caching, strict canonical song deduplication, and original vocal-only filtering.
     */
    suspend fun searchOnlineSongs(query: String): MusicOnlineSearchState = withContext(Dispatchers.IO) {
        val cleaned = cleanMusicQuery(query)
        if (cleaned.length < 2) {
            return@withContext MusicOnlineSearchState.Idle
        }

        val cacheKey = cleaned.lowercase()
        val now = System.currentTimeMillis()
        searchResultCache[cacheKey]?.let { (cached, ts) ->
            val filteredCached = cached.filter(::isOriginalFullVocalSong)
            if (now - ts < SEARCH_CACHE_TTL_MS && filteredCached.isNotEmpty()) {
                val cachedMeta = searchLyricMetaCache[cacheKey]
                    ?.takeIf { now - it.second < SEARCH_CACHE_TTL_MS }
                    ?.first
                return@withContext MusicOnlineSearchState.Results(
                    query = query.trim(),
                    tracks = filteredCached,
                    matchedByLyrics = cachedMeta != null,
                    lyricMatchLabel = cachedMeta
                )
            }
        }

        val simplified = simplifyMusicSearchQuery(cleaned)
        val preserveMixVariants = hasExplicitVariantModifier(cleaned)

        val combined = coroutineScope {
            val saavnPrimaryDeferred = async {
                searchSaavnSongsConcurrently(cleaned, limit = 24)
            }
            val saavnSimplifiedDeferred = async {
                if (simplified.isNotBlank() && !simplified.equals(cleaned, ignoreCase = true)) {
                    searchSaavnSongsConcurrently(simplified, limit = 14)
                } else {
                    emptyList()
                }
            }
            val ytPrimaryDeferred = async {
                withTimeoutOrNull(2200L) {
                    searchYoutubeAudioTracksConcurrently(cleaned, limit = 10)
                }.orEmpty()
            }

            val saavnHits = (saavnPrimaryDeferred.await() + saavnSimplifiedDeferred.await())
                .distinctBy { it.id }
                .filter { isOriginalFullVocalSong(it, allowTempoVariants = preserveMixVariants) }
            var ytHits = ytPrimaryDeferred.await()
                .filter { isOriginalFullVocalSong(it, allowTempoVariants = preserveMixVariants) }
            if (ytHits.isEmpty() && saavnHits.size < 6 && simplified.isNotBlank() && !simplified.equals(cleaned, ignoreCase = true)) {
                ytHits = withTimeoutOrNull(1800L) {
                    searchYoutubeAudioTracksConcurrently(simplified, limit = 8)
                }.orEmpty().filter { isOriginalFullVocalSong(it, allowTempoVariants = preserveMixVariants) }
            }

            val fullSongs = interleaveSearchResults(
                query = cleaned,
                saavnSongs = saavnHits,
                ytSongs = ytHits,
                audiusSongs = emptyList(),
                archiveSongs = emptyList()
            )

            deduplicateTracks(
                tracks = fullSongs,
                preserveVariantTags = preserveMixVariants
            )
        }

        var finalTracks = combined
        var matchedByLyrics = false
        var lyricMatchLabel: String? = null

        if (com.example.data.music.LyricMatchLogic.needsLyricResolution(cleaned, combined)) {
            val lyricHints = com.example.data.music.LyricSongResolver.resolveSongHints(cleaned)
            if (lyricHints.isNotEmpty()) {
                val resolvedPairs = coroutineScope {
                    lyricHints.take(3).map { hint ->
                        async {
                            val hintQuery = listOf(hint.title, hint.artist)
                                .filter { it.isNotBlank() }
                                .joinToString(" ")
                                .trim()
                            if (hintQuery.length < 2) return@async hint to emptyList<MusicTrack>()
                            var hits = searchSaavnSongsConcurrently(hintQuery, limit = 6)
                                .filter { isOriginalFullVocalSong(it, allowTempoVariants = preserveMixVariants) }
                            if (hits.isEmpty()) {
                                hits = withTimeoutOrNull(1800L) {
                                    searchYoutubeAudioTracksConcurrently(hintQuery, limit = 4)
                                }.orEmpty().filter { isOriginalFullVocalSong(it, allowTempoVariants = preserveMixVariants) }
                            }
                            val hintTitleKey = com.example.data.music.TrackFilterLogic.canonicalTitleKey(hint.title)
                            val hintArtistTokens = com.example.data.music.LyricMatchLogic.normalizeTokens(hint.artist)
                            val ranked = hits.sortedByDescending { track ->
                                val tKey = com.example.data.music.TrackFilterLogic.canonicalTitleKey(track.title)
                                val artistNorm = track.artist.lowercase()
                                var score = 0
                                if (hintTitleKey.isNotBlank() && tKey == hintTitleKey) score += 200
                                else if (hintTitleKey.isNotBlank() && (tKey.startsWith(hintTitleKey) || hintTitleKey in tKey)) score += 110
                                else if (hintTitleKey.isNotBlank() && com.example.data.music.TrackFilterLogic.titlesAreTooSimilar(hint.title, track.title)) score += 70
                                if (hintArtistTokens.isNotEmpty() && hintArtistTokens.any { it in artistNorm }) score += 80
                                if (track.isFullStream && !track.previewAudioUrl.isNullOrBlank()) score += 15
                                score
                            }
                            hint to ranked.take(3)
                        }
                    }.awaitAll()
                }

                val winningPair = resolvedPairs.firstOrNull { it.second.isNotEmpty() }
                if (winningPair != null) {
                    val lyricTracks = resolvedPairs.flatMap { it.second }
                    finalTracks = deduplicateTracks(
                        tracks = lyricTracks + combined,
                        preserveVariantTags = preserveMixVariants
                    )
                    matchedByLyrics = true
                    val topHint = winningPair.first
                    lyricMatchLabel = buildString {
                        append(topHint.title)
                        if (topHint.artist.isNotBlank()) {
                            append(" • ")
                            append(topHint.artist)
                        }
                    }
                }
            }
        }

        if (finalTracks.isNotEmpty()) {
            if (searchResultCache.size > 40) {
                searchResultCache.clear()
                searchLyricMetaCache.clear()
            }
            val savedAt = System.currentTimeMillis()
            searchResultCache[cacheKey] = finalTracks to savedAt
            if (matchedByLyrics && !lyricMatchLabel.isNullOrBlank()) {
                searchLyricMetaCache[cacheKey] = lyricMatchLabel to savedAt
            } else {
                searchLyricMetaCache.remove(cacheKey)
            }
            MusicOnlineSearchState.Results(
                query = query.trim(),
                tracks = finalTracks,
                matchedByLyrics = matchedByLyrics,
                lyricMatchLabel = lyricMatchLabel
            )
        } else {
            MusicOnlineSearchState.Empty(
                query = query.trim(),
                message = "No full original song found for \"${query.trim()}\". Try song, singer, or another lyric line."
            )
        }
    }

    /**
     * Gaming & Phonk search path used by Free Fire Music Mode and high-energy voice requests:
     * searches JioSaavn, YT Music Audio, and Audius full streams without blocking phonk/EDM beats,
     * while still excluding 30s previews, AI clones, and live radio.
     */
    suspend fun searchGamingTracks(query: String, limit: Int = 20): List<MusicTrack> = withContext(Dispatchers.IO) {
        val cleaned = cleanMusicQuery(query)
        if (cleaned.length < 2) return@withContext emptyList()
        val encoded = URLEncoder.encode(cleaned, "UTF-8")

        coroutineScope {
            val saavnDeferred = async {
                searchSaavnSongsConcurrently(cleaned, limit = limit)
                    .filter { !it.isLiveRadio && it.isFullStream && !it.previewAudioUrl.isNullOrBlank() }
            }
            val ytDeferred = async {
                withTimeoutOrNull(2500L) {
                    searchYoutubeAudioTracksConcurrently(cleaned, limit = limit)
                        .filter {
                            !it.isLiveRadio &&
                                it.isFullStream &&
                                !it.previewAudioUrl.isNullOrBlank() &&
                                (it.durationMillis == 0L || it.durationMillis >= 60_000L)
                        }
                }.orEmpty()
            }
            val audiusDeferred = async {
                withTimeoutOrNull(2400L) {
                    val host = resolveAudiusHost()
                    fetchAudiusEndpoint(
                        "$host/v1/tracks/search?query=$encoded&app_name=NaxoraMusic&limit=$limit",
                        host
                    ).filter { !it.isLiveRadio && it.isFullStream && !it.previewAudioUrl.isNullOrBlank() }
                }.orEmpty()
            }

            deduplicateTracks(
                tracks = interleaveSearchResults(
                    query = cleaned,
                    saavnSongs = saavnDeferred.await(),
                    ytSongs = ytDeferred.await(),
                    audiusSongs = audiusDeferred.await(),
                    archiveSongs = emptyList()
                ),
                preserveVariantTags = true
            ).take(limit)
        }
    }

    internal fun canonicalTrackKey(track: MusicTrack, preserveVariantTags: Boolean = false): String {
        if (track.isLiveRadio) return "radio_${track.id}"
        var cleanedTitle = track.title.lowercase()
            .replace(Regex("\\([^)]*\\)|\\[[^\\]]*\\]"), " ")
            .replace(Regex("\\b(official|video|audio|lyrics?|lyrical|full\\s*song|hd|4k|8d|mp3|feat\\.?|ft\\.?)\\b"), " ")
        if (!preserveVariantTags) {
            cleanedTitle = cleanedTitle.replace(
                Regex("\\b(lofi|lo-fi|slowed|reverb|remix|unplugged|acoustic|mashup|version|cover|live|instrumental)\\b"),
                " "
            )
        }
        cleanedTitle = cleanedTitle
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val primaryArtist = track.artist.lowercase()
            .split(",", "&", "feat.", "ft.", "|")
            .firstOrNull()
            .orEmpty()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val safeTitle = cleanedTitle.ifBlank { track.title.lowercase().trim() }
        return if (primaryArtist.isNotBlank() && primaryArtist != "featured artist" && primaryArtist != "youtube music audio") {
            "$safeTitle|$primaryArtist"
        } else {
            safeTitle
        }
    }

    internal fun deduplicateTracks(
        tracks: List<MusicTrack>,
        preserveVariantTags: Boolean = false
    ): List<MusicTrack> {
        if (tracks.size <= 1) return tracks
        val bestByKey = linkedMapOf<String, MusicTrack>()
        fun sourcePriority(track: MusicTrack): Int = when {
            track.isLiveRadio -> 30
            track.id.startsWith("saavn_") -> 100
            track.id.startsWith("audius_") -> 85
            track.id.startsWith("webyt_") -> 75
            track.id.startsWith("archive_") -> 70
            track.isFullStream -> 65
            else -> 25
        }
        tracks.forEach { track ->
            val key = canonicalTrackKey(track, preserveVariantTags)
            val existing = bestByKey[key]
            if (existing == null || sourcePriority(track) > sourcePriority(existing)) {
                bestByKey[key] = track
            }
        }
        return bestByKey.values.toList()
    }

    private fun hasExplicitVariantModifier(query: String): Boolean {
        val q = query.lowercase()
        return listOf("lofi", "lo-fi", "slowed", "sped up", "speed up", "reverb", "remix", "nightcore", "unplugged", "dj", "mashup")
            .any { it in q }
    }

    internal fun simplifyMusicSearchQuery(cleaned: String): String {
        val noise = setOf(
            "song", "songs", "gana", "gaana", "full", "mp3", "audio", "video",
            "official", "new", "latest", "hd", "ka", "ke", "ki", "wala", "wali", "remix"
        )
        val core = cleaned
            .split(" ")
            .filter { token -> token.isNotBlank() && token.lowercase() !in noise }
            .joinToString(" ")
            .trim()
        return if (core.length >= 2) core else cleaned
    }

    internal fun buildAudiusExpansionTerms(cleaned: String, tokens: List<String>): List<String> {
        if (tokens.size < 2) return emptyList()
        val candidates = mutableListOf<String>()
        candidates += tokens.take(2).joinToString(" ")
        if (tokens.size >= 3) {
            candidates += tokens.takeLast(2).joinToString(" ")
        }
        candidates += "${tokens.first()} lofi"
        return candidates
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals(cleaned, ignoreCase = true) }
            .distinct()
            .take(3)
    }

    private suspend fun <T> raceFirstNonEmpty(
        tasks: List<suspend () -> List<T>>,
        timeoutMs: Long = 3600L
    ): List<T> = coroutineScope {
        if (tasks.isEmpty()) return@coroutineScope emptyList()
        val winner = CompletableDeferred<List<T>>()
        val remaining = AtomicInteger(tasks.size)
        val jobs = tasks.map { block ->
            launch {
                val res = try {
                    block()
                } catch (_: Exception) {
                    emptyList()
                }
                if (res.isNotEmpty()) {
                    winner.complete(res)
                } else if (remaining.decrementAndGet() == 0) {
                    winner.complete(emptyList())
                }
            }
        }
        val result = withTimeoutOrNull(timeoutMs) { winner.await() }.orEmpty()
        jobs.forEach { it.cancel() }
        result
    }

    private suspend fun searchSaavnSongsConcurrently(query: String, limit: Int = 20): List<MusicTrack> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return emptyList()

        // Fast, zero-middleman primary engine: JioSaavn official web catalog + local DES decrypt -> aac.saavncdn.com
        val directHits = runCatching { searchDirectJioSaavnSongs(query, limit) }.getOrDefault(emptyList())
        if (directHits.isNotEmpty()) {
            return directHits
        }

        val privateBase = BuildConfig.NAXORA_RESOLVER_URL.trim().removeSuffix("/")
        val prioritizedHosts = buildList {
            if (privateBase.startsWith("https://")) add(privateBase)
            addAll(orderedHealthyHosts(SAAVN_HOSTS))
        }

        val tasks = prioritizedHosts.map { host ->
            suspend {
                val urls = if (host == privateBase) {
                    listOf("$host/saavn/search?query=$encoded&limit=$limit")
                } else {
                    listOf(
                        "$host/api/search/songs?query=$encoded&limit=$limit",
                        "$host/search/songs?query=$encoded&limit=$limit"
                    )
                }
                var found: List<MusicTrack> = emptyList()
                for (url in urls) {
                    try {
                        val req = Request.Builder()
                            .url(url)
                            .header("User-Agent", "NaxoraMusic/1.0")
                            .build()
                        val parsed = client.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) {
                                if (resp.code == 402 || resp.code == 403 || resp.code == 404 || resp.code == 429 || resp.code >= 500) {
                                    markHostFailure(host)
                                }
                                return@use emptyList()
                            }
                            val body = resp.body?.string().orEmpty()
                            if (body.isBlank()) return@use emptyList()
                            parseSaavnSongsJson(body)
                        }
                        if (parsed.isNotEmpty()) {
                            markHostSuccess(host)
                            found = parsed
                            break
                        }
                    } catch (_: Exception) {
                        markHostFailure(host)
                    }
                }
                found
            }
        }
        return raceFirstNonEmpty(tasks, timeoutMs = 3400L)
    }

    internal fun normalizeSaavnStreamUrl(rawUrl: String): String {
        val clean = rawUrl.trim().replace("http://", "https://")
        return if (clean.contains("web.saavncdn.com/", ignoreCase = true)) {
            clean.substringBefore("?")
                .replace("https://web.saavncdn.com/", "https://aac.saavncdn.com/", ignoreCase = true)
        } else {
            clean
        }
    }

    internal fun decryptJioSaavnMediaUrl(encryptedUrl: String, has320kbps: Boolean): Pair<String, String>? {
        val cleanEnc = encryptedUrl.trim()
        if (cleanEnc.isEmpty()) return null
        return runCatching {
            val cipherBytes = android.util.Base64.decode(cleanEnc, android.util.Base64.DEFAULT)
            val keySpec = javax.crypto.spec.SecretKeySpec(JIOSAAVN_DES_KEY.toByteArray(Charsets.UTF_8), "DES")
            val cipher = javax.crypto.Cipher.getInstance("DES/ECB/PKCS5Padding")
            cipher.init(javax.crypto.Cipher.DECRYPT_MODE, keySpec)
            val decrypted = String(cipher.doFinal(cipherBytes), Charsets.UTF_8).trim()
            if (!decrypted.startsWith("http", ignoreCase = true)) return null
            val normalized = normalizeSaavnStreamUrl(decrypted)
            val upgraded = when {
                has320kbps && normalized.contains("_96.mp4", ignoreCase = true) ->
                    normalized.replace("_96.mp4", "_320.mp4", ignoreCase = true) to "320kbps"
                normalized.contains("_96.mp4", ignoreCase = true) ->
                    normalized.replace("_96.mp4", "_160.mp4", ignoreCase = true) to "160kbps"
                normalized.contains("_320.mp4", ignoreCase = true) -> normalized to "320kbps"
                normalized.contains("_160.mp4", ignoreCase = true) -> normalized to "160kbps"
                else -> normalized to "HD"
            }
            upgraded.takeIf { it.first.startsWith("https://", ignoreCase = true) }
        }.getOrNull()
    }

    private fun searchDirectJioSaavnSongs(query: String, limit: Int = 20): List<MusicTrack> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return emptyList()
        val url = "$DIRECT_JIOSAAVN_API?__call=search.getResults&q=$encoded&_format=json&_marker=0&api_version=4&ctx=web6dot0&n=$limit&p=1"
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", BROWSER_USER_AGENT)
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()
                parseDirectJioSaavnJson(body)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseDirectJioSaavnJson(rawJson: String): List<MusicTrack> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val results = (root["results"] as? List<Any?>) ?: return emptyList()
            val seenIds = mutableSetOf<String>()

            results.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val type = (obj["type"] as? String)?.trim().orEmpty()
                if (type.isNotEmpty() && !type.equals("song", ignoreCase = true)) return@mapNotNull null

                val rawId = obj["id"]?.toString()?.trim().orEmpty()
                val title = decodeHtmlEntities((obj["title"] as? String).orEmpty()).trim()
                if (rawId.isBlank() || title.isBlank()) return@mapNotNull null

                val id = "saavn_$rawId"
                if (!seenIds.add(id)) return@mapNotNull null

                val moreInfo = obj["more_info"] as? Map<String, Any?> ?: return@mapNotNull null
                val encUrl = (moreInfo["encrypted_media_url"] as? String).orEmpty()
                val has320 = moreInfo["320kbps"]?.toString().equals("true", ignoreCase = true)
                val streamChoice = decryptJioSaavnMediaUrl(encUrl, has320) ?: return@mapNotNull null

                val album = decodeHtmlEntities((moreInfo["album"] as? String).orEmpty())
                    .trim()
                    .ifBlank { "Single Release" }
                val artistMap = moreInfo["artistMap"] as? Map<String, Any?>
                val primaryNames = (artistMap?.get("primary_artists") as? List<Any?>).orEmpty()
                    .mapNotNull { item ->
                        val m = item as? Map<String, Any?>
                        decodeHtmlEntities((m?.get("name") as? String).orEmpty()).trim().takeIf { it.isNotEmpty() }
                    }
                    .distinct()
                val fallbackArtist = decodeHtmlEntities(
                    (obj["subtitle"] as? String).orEmpty().substringBefore(" - ")
                ).trim()
                val artist = primaryNames.joinToString(", ").ifBlank { fallbackArtist }.ifBlank { "Indian Artist" }

                val language = (obj["language"] as? String)?.trim()?.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase() else it.toString()
                }.orEmpty().ifBlank { "Indian Music" }

                val durationSec = (moreInfo["duration"]?.toString()?.toLongOrNull() ?: 210L).coerceAtLeast(15L)
                val durationLabel = "%d:%02d".format(durationSec / 60L, durationSec % 60L)
                val rawImg = (obj["image"] as? String)?.trim()?.replace("http://", "https://").orEmpty()
                val artworkUrl = rawImg
                    .replace("-150x150.", "-500x500.")
                    .replace("-50x50.", "-500x500.")
                    .takeIf { it.startsWith("https://", ignoreCase = true) }
                val year = (obj["year"]?.toString())?.trim()
                    ?.take(4)
                    ?.takeIf { it.length == 4 && it.all(Char::isDigit) }
                    ?: "2026"

                val mood = inferMoodFromGenre("$language $album", title, artist)
                MusicTrack(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    mood = mood,
                    language = language,
                    durationLabel = durationLabel,
                    durationMillis = durationSec * 1000L,
                    bpm = MusicCatalogRepository.estimateBpmForMood(mood, title),
                    artworkUrl = artworkUrl,
                    previewAudioUrl = streamChoice.first,
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "Full • ${streamChoice.second}",
                    releaseYear = year
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun searchItunesSongs(query: String, country: String = "IN", limit: Int = 15): List<MusicTrack> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return emptyList()
        return try {
            val req = Request.Builder()
                .url("https://itunes.apple.com/search?term=$encoded&country=$country&media=music&entity=song&limit=$limit")
                .header("User-Agent", "NaxoraMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()
                parseItunesSearchJson(body)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun searchSaavnSongs(query: String, limit: Int = 20): List<MusicTrack> {
        val direct = searchDirectJioSaavnSongs(query, limit)
        if (direct.isNotEmpty()) return direct
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return emptyList()

        for (host in SAAVN_HOSTS) {
            val urls = listOf(
                "$host/api/search/songs?query=$encoded&limit=$limit",
                "$host/search/songs?query=$encoded&limit=$limit"
            )
            for (url in urls) {
                try {
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "NaxoraMusic/1.0")
                        .build()
                    val parsed = client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use emptyList()
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use emptyList()
                        parseSaavnSongsJson(body)
                    }
                    if (parsed.isNotEmpty()) return parsed
                } catch (_: Exception) {
                    // Try next endpoint / mirror
                }
            }
        }
        return emptyList()
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseSaavnSongsJson(rawJson: String): List<MusicTrack> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val dataObj = root["data"] as? Map<String, Any?>
            val results = (dataObj?.get("results") as? List<Any?>)
                ?: (root["results"] as? List<Any?>)
                ?: return emptyList()
            val seenIds = mutableSetOf<String>()

            results.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val rawId = obj["id"]?.toString()?.trim().orEmpty()
                val rawTitle = ((obj["name"] as? String) ?: (obj["title"] as? String)).orEmpty()
                val title = decodeHtmlEntities(rawTitle).trim()
                if (rawId.isBlank() || title.isBlank()) return@mapNotNull null

                val id = "saavn_$rawId"
                if (!seenIds.add(id)) return@mapNotNull null

                val downloadChoice = pickBestSaavnStream(obj["downloadUrl"] as? List<Any?>)
                    ?: return@mapNotNull null

                val albumObj = obj["album"] as? Map<String, Any?>
                val album = decodeHtmlEntities(
                    ((albumObj?.get("name") as? String) ?: (obj["album"] as? String)).orEmpty()
                ).trim().ifBlank { "Single Release" }

                val artist = extractSaavnArtists(obj)
                val language = (obj["language"] as? String)?.trim()?.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase() else it.toString()
                }.orEmpty().ifBlank { "Indian Music" }

                val durationSec = (obj["duration"]?.toString()?.toLongOrNull() ?: 210L).coerceAtLeast(15L)
                val durationLabel = "%d:%02d".format(durationSec / 60L, durationSec % 60L)
                val artworkUrl = pickBestSaavnArtwork(obj["image"] as? List<Any?>)
                val year = (obj["year"]?.toString())?.trim()
                    ?.take(4)
                    ?.takeIf { it.length == 4 && it.all(Char::isDigit) }
                    ?: "2026"

                val mood = inferMoodFromGenre("$language $album", title, artist)
                MusicTrack(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    mood = mood,
                    language = language,
                    durationLabel = durationLabel,
                    durationMillis = durationSec * 1000L,
                    bpm = MusicCatalogRepository.estimateBpmForMood(mood, title),
                    artworkUrl = artworkUrl,
                    previewAudioUrl = downloadChoice.first,
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "Full • ${downloadChoice.second}",
                    releaseYear = year
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun extractSaavnArtists(obj: Map<String, Any?>): String {
        val artistsMap = obj["artists"] as? Map<String, Any?>
        val primaryList = artistsMap?.get("primary") as? List<Any?>
        val primaryNames = primaryList.orEmpty().mapNotNull { item ->
            val map = item as? Map<String, Any?>
            decodeHtmlEntities((map?.get("name") as? String).orEmpty()).trim().takeIf { it.isNotBlank() }
        }.distinct()
        if (primaryNames.isNotEmpty()) return primaryNames.take(3).joinToString(", ")

        val flat = decodeHtmlEntities((obj["primaryArtists"] as? String).orEmpty()).trim()
        if (flat.isNotBlank()) return flat

        val moreInfo = obj["more_info"] as? Map<String, Any?>
        val music = decodeHtmlEntities((moreInfo?.get("music") as? String).orEmpty()).trim()
        return music.ifBlank { "Featured Artist" }
    }

    @Suppress("UNCHECKED_CAST")
    private fun pickBestSaavnArtwork(images: List<Any?>?): String? {
        if (images.isNullOrEmpty()) return null
        val mapped = images.mapNotNull { entry ->
            val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
            val quality = (obj["quality"] as? String)?.trim().orEmpty()
            val url = ((obj["url"] as? String) ?: (obj["link"] as? String))?.trim()
                ?.replace("http://", "https://")
                ?.takeIf { it.startsWith("https://", ignoreCase = true) }
                ?: return@mapNotNull null
            quality to url
        }
        return mapped.firstOrNull { "500" in it.first }?.second
            ?: mapped.firstOrNull { "150" in it.first }?.second
            ?: mapped.lastOrNull()?.second
    }

    @Suppress("UNCHECKED_CAST")
    private fun pickBestSaavnStream(downloads: List<Any?>?): Pair<String, String>? {
        if (downloads.isNullOrEmpty()) return null
        val mapped = downloads.mapNotNull { entry ->
            val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
            val quality = (obj["quality"] as? String)?.trim().orEmpty().ifBlank { "HD" }
            val rawUrl = ((obj["url"] as? String) ?: (obj["link"] as? String))?.trim()
                ?: return@mapNotNull null
            val url = normalizeSaavnStreamUrl(rawUrl)
                .takeIf { it.startsWith("https://", ignoreCase = true) }
                ?: return@mapNotNull null
            quality to url
        }
        val preferredOrder = listOf("320kbps", "160kbps", "96kbps", "48kbps")
        preferredOrder.forEach { target ->
            mapped.firstOrNull { it.first.equals(target, ignoreCase = true) }?.let {
                return it.second to target
            }
        }
        return mapped.lastOrNull()?.let { it.second to it.first }
    }

    private suspend fun searchYoutubeAudioTracksConcurrently(query: String, limit: Int = 12): List<MusicTrack> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return emptyList()

        val pipedTasks = orderedHealthyHosts(PIPED_HOSTS).map { host ->
            suspend {
                val urls = listOf(
                    "$host/search?q=$encoded&filter=music_songs",
                    "$host/search?q=$encoded&filter=videos"
                )
                var found: List<MusicTrack> = emptyList()
                for (url in urls) {
                    try {
                        val req = Request.Builder()
                            .url(url)
                            .header("User-Agent", "NaxoraMusic/1.0")
                            .build()
                        val parsed = client.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) {
                                if (resp.code == 403 || resp.code == 429 || resp.code >= 500) {
                                    markHostFailure(host)
                                }
                                return@use emptyList()
                            }
                            val body = resp.body?.string().orEmpty()
                            if (body.isBlank()) return@use emptyList()
                            parsePipedSearchJson(body).take(limit)
                        }
                        if (parsed.isNotEmpty()) {
                            markHostSuccess(host)
                            found = parsed
                            break
                        }
                    } catch (_: Exception) {
                        markHostFailure(host)
                    }
                }
                found
            }
        }

        val invTasks = orderedHealthyHosts(INVIDIOUS_HOSTS).map { host ->
            suspend {
                try {
                    val req = Request.Builder()
                        .url("$host/api/v1/search?q=$encoded&type=video")
                        .header("User-Agent", "NaxoraMusic/1.0")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            if (resp.code == 403 || resp.code == 429 || resp.code >= 500) {
                                markHostFailure(host)
                            }
                            return@use emptyList()
                        }
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use emptyList()
                        parseInvidiousSearchJson(body).take(limit).also {
                            if (it.isNotEmpty()) markHostSuccess(host)
                        }
                    }
                } catch (_: Exception) {
                    markHostFailure(host)
                    emptyList()
                }
            }
        }

        return raceFirstNonEmpty(pipedTasks + invTasks, timeoutMs = 2800L)
    }

    private fun searchYoutubeAudioTracks(query: String, limit: Int = 12): List<MusicTrack> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return emptyList()

        for (host in PIPED_HOSTS) {
            val urls = listOf(
                "$host/search?q=$encoded&filter=music_songs",
                "$host/search?q=$encoded&filter=videos"
            )
            for (url in urls) {
                try {
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "NaxoraMusic/1.0")
                        .build()
                    val parsed = client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use emptyList()
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use emptyList()
                        parsePipedSearchJson(body).take(limit)
                    }
                    if (parsed.isNotEmpty()) return parsed
                } catch (_: Exception) {
                    // Try next Piped filter / mirror
                }
            }
        }

        for (host in INVIDIOUS_HOSTS) {
            try {
                val req = Request.Builder()
                    .url("$host/api/v1/search?q=$encoded&type=video")
                    .header("User-Agent", "NaxoraMusic/1.0")
                    .build()
                val parsed = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use emptyList()
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use emptyList()
                    parseInvidiousSearchJson(body).take(limit)
                }
                if (parsed.isNotEmpty()) return parsed
            } catch (_: Exception) {
                // Try next Invidious mirror
            }
        }
        return emptyList()
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parsePipedSearchJson(rawJson: String): List<MusicTrack> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val items = root["items"] as? List<Any?> ?: return emptyList()
            val seen = mutableSetOf<String>()

            items.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val rawUrl = (obj["url"] as? String)?.trim().orEmpty()
                val videoId = extractYoutubeVideoId(rawUrl) ?: return@mapNotNull null
                val title = decodeHtmlEntities((obj["title"] as? String).orEmpty()).trim()
                if (title.isBlank() || !seen.add(videoId)) return@mapNotNull null

                val durationSec = (obj["duration"] as? Number)?.toLong() ?: 0L
                if (durationSec !in 45L..900L) return@mapNotNull null

                val artist = decodeHtmlEntities((obj["uploaderName"] as? String).orEmpty())
                    .trim()
                    .ifBlank { "YouTube Music Audio" }
                val artworkUrl = ((obj["thumbnail"] as? String)?.trim())
                    ?.replace("http://", "https://")
                    ?.takeIf { it.startsWith("https://", ignoreCase = true) }
                    ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
                val durationLabel = "%d:%02d".format(durationSec / 60L, durationSec % 60L)
                val mood = inferMoodFromGenre("yt music", title, artist)

                MusicTrack(
                    id = "webyt_$videoId",
                    title = title,
                    artist = artist,
                    album = "YT Music Full Audio",
                    mood = mood,
                    language = "Full Audio",
                    durationLabel = durationLabel,
                    durationMillis = durationSec * 1000L,
                    bpm = MusicCatalogRepository.estimateBpmForMood(mood, title),
                    artworkUrl = artworkUrl,
                    previewAudioUrl = "$WEBYT_SCHEME$videoId",
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "YT Audio • Full",
                    releaseYear = "2026"
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseInvidiousSearchJson(rawJson: String): List<MusicTrack> {
        return try {
            val items = SimpleJson.parse(rawJson) as? List<Any?> ?: return emptyList()
            val seen = mutableSetOf<String>()

            items.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val videoId = (obj["videoId"] as? String)?.trim().orEmpty()
                val title = decodeHtmlEntities((obj["title"] as? String).orEmpty()).trim()
                if (videoId.isBlank() || title.isBlank() || !seen.add(videoId)) return@mapNotNull null

                val durationSec = (obj["lengthSeconds"] as? Number)?.toLong() ?: 0L
                if (durationSec !in 45L..900L) return@mapNotNull null

                val artist = decodeHtmlEntities((obj["author"] as? String).orEmpty())
                    .trim()
                    .ifBlank { "YouTube Music Audio" }

                val thumbs = obj["videoThumbnails"] as? List<Any?>
                val thumbUrl = thumbs.orEmpty().mapNotNull { t ->
                    val tm = t as? Map<String, Any?> ?: return@mapNotNull null
                    val q = (tm["quality"] as? String)?.trim().orEmpty()
                    val raw = (tm["url"] as? String)?.trim().orEmpty()
                    val normalized = when {
                        raw.startsWith("//") -> "https:$raw"
                        raw.startsWith("http://", ignoreCase = true) -> raw.replace("http://", "https://")
                        else -> raw
                    }.takeIf { it.startsWith("https://", ignoreCase = true) } ?: return@mapNotNull null
                    q to normalized
                }.let { list ->
                    list.firstOrNull { it.first == "high" || it.first == "sddefault" }?.second
                        ?: list.firstOrNull { it.first == "medium" || it.first == "hqdefault" }?.second
                        ?: list.firstOrNull()?.second
                } ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

                val durationLabel = "%d:%02d".format(durationSec / 60L, durationSec % 60L)
                val mood = inferMoodFromGenre("yt music", title, artist)

                MusicTrack(
                    id = "webyt_$videoId",
                    title = title,
                    artist = artist,
                    album = "YT Music Full Audio",
                    mood = mood,
                    language = "Full Audio",
                    durationLabel = durationLabel,
                    durationMillis = durationSec * 1000L,
                    bpm = MusicCatalogRepository.estimateBpmForMood(mood, title),
                    artworkUrl = thumbUrl,
                    previewAudioUrl = "$WEBYT_SCHEME$videoId",
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "YT Audio • Full",
                    releaseYear = "2026"
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    internal fun extractYoutubeVideoId(rawUrl: String): String? {
        if (rawUrl.isBlank()) return null
        val vMatch = Regex("[?&]v=([A-Za-z0-9_-]{6,20})").find(rawUrl)?.groupValues?.getOrNull(1)
        if (!vMatch.isNullOrBlank()) return vMatch
        val shortMatch = Regex("youtu\\.be/([A-Za-z0-9_-]{6,20})").find(rawUrl)?.groupValues?.getOrNull(1)
        if (!shortMatch.isNullOrBlank()) return shortMatch
        return if (rawUrl.matches(Regex("^[A-Za-z0-9_-]{11}$"))) rawUrl else null
    }

    /**
     * Resolves a `webyt://{videoId}` URI synchronously on the calling background/IO thread
     * via Piped `/streams/{id}` and Invidious `/api/v1/videos/{id}` mirrors.
     * Used by both `resolveFinalStreamUrl` and [com.example.service.MusicPlaybackService].
     */
    private val fastBlockingClient: OkHttpClient by lazy {
        client.newBuilder()
            .connectTimeout(1800L, TimeUnit.MILLISECONDS)
            .readTimeout(2200L, TimeUnit.MILLISECONDS)
            .callTimeout(2800L, TimeUnit.MILLISECONDS)
            .build()
    }

    /**
     * Resolves a `webyt://{videoId}` URI synchronously on the calling background/IO thread
     * via healthy Piped `/streams/{id}` and Invidious `/api/v1/videos/{id}` mirrors.
     * Strictly bounded so ExoPlayer's loader thread never stalls indefinitely on dead mirrors.
     */
    fun resolveWebYtStreamUrlBlocking(videoId: String): String? {
        val cleanId = videoId.trim()
        if (cleanId.isBlank()) return null

        val now = System.currentTimeMillis()
        resolvedYtStreamCache[cleanId]?.let { (cachedUrl, ts) ->
            if (now - ts < YT_CACHE_TTL_MS) return cachedUrl
        }

        val privateBase = BuildConfig.NAXORA_RESOLVER_URL.trim().removeSuffix("/")
        if (privateBase.startsWith("https://")) {
            try {
                val req = Request.Builder()
                    .url("$privateBase/yt/streams/$cleanId")
                    .header("User-Agent", "NaxoraMusic/1.0")
                    .build()
                val streamUrl = fastBlockingClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    parsePipedAudioStreamsJson(body)
                }
                if (!streamUrl.isNullOrBlank()) {
                    resolvedYtStreamCache[cleanId] = streamUrl to now
                    return streamUrl
                }
            } catch (_: Exception) {
            }
        }

        val deadlineMs = now + 5_500L
        for (host in orderedHealthyHosts(PIPED_HOSTS).take(2)) {
            if (System.currentTimeMillis() >= deadlineMs) break
            if ((hostCooldownUntilMs[host] ?: 0L) > System.currentTimeMillis()) continue
            try {
                val req = Request.Builder()
                    .url("$host/streams/$cleanId")
                    .header("User-Agent", "NaxoraMusic/1.0")
                    .build()
                val streamUrl = fastBlockingClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        if (resp.code == 403 || resp.code == 429 || resp.code >= 500) {
                            markHostFailure(host)
                        }
                        return@use null
                    }
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    parsePipedAudioStreamsJson(body)
                }
                if (!streamUrl.isNullOrBlank()) {
                    markHostSuccess(host)
                    resolvedYtStreamCache[cleanId] = streamUrl to now
                    return streamUrl
                }
            } catch (_: Exception) {
                markHostFailure(host)
            }
        }

        for (host in orderedHealthyHosts(INVIDIOUS_HOSTS).take(2)) {
            if (System.currentTimeMillis() >= deadlineMs) break
            if ((hostCooldownUntilMs[host] ?: 0L) > System.currentTimeMillis()) continue
            try {
                val req = Request.Builder()
                    .url("$host/api/v1/videos/$cleanId")
                    .header("User-Agent", "NaxoraMusic/1.0")
                    .build()
                val streamUrl = fastBlockingClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        if (resp.code == 403 || resp.code == 429 || resp.code >= 500) {
                            markHostFailure(host)
                        }
                        return@use null
                    }
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    parseInvidiousAudioStreamsJson(body)
                }
                if (!streamUrl.isNullOrBlank()) {
                    markHostSuccess(host)
                    resolvedYtStreamCache[cleanId] = streamUrl to now
                    return streamUrl
                }
            } catch (_: Exception) {
                markHostFailure(host)
            }
        }

        return null
    }

    private fun selectHighestQualityStreamUrl(candidates: List<Triple<String, Int, Boolean>>): String? {
        if (candidates.isEmpty()) return null
        val studioGrade = candidates.filter { it.second >= 96_000 }
        val pool = if (studioGrade.isNotEmpty()) studioGrade else candidates
        return pool.sortedWith(
            compareByDescending<Triple<String, Int, Boolean>> { it.third }
                .thenByDescending { it.second }
        ).firstOrNull()?.first
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parsePipedAudioStreamsJson(rawJson: String): String? {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return null
            val streams = root["audioStreams"] as? List<Any?> ?: return null
            val candidates = streams.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val url = (obj["url"] as? String)?.trim()
                    ?.takeIf { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
                    ?: return@mapNotNull null
                val mime = (obj["mimeType"] as? String).orEmpty().lowercase()
                val bitrate = (obj["bitrate"] as? Number)?.toInt() ?: 0
                val isMp4 = "mp4" in mime || "m4a" in mime || "aac" in mime
                Triple(url, bitrate, isMp4)
            }
            selectHighestQualityStreamUrl(candidates)
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseInvidiousAudioStreamsJson(rawJson: String): String? {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return null
            val formats = root["adaptiveFormats"] as? List<Any?> ?: return null
            val candidates = formats.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val type = (obj["type"] as? String).orEmpty().lowercase()
                if (!type.startsWith("audio/")) return@mapNotNull null
                val url = (obj["url"] as? String)?.trim()
                    ?.takeIf { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
                    ?: return@mapNotNull null
                val bitrate = (obj["bitrate"]?.toString()?.toIntOrNull()) ?: 0
                val isMp4 = "mp4" in type || "m4a" in type
                Triple(url, bitrate, isMp4)
            }
            selectHighestQualityStreamUrl(candidates)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchLiveRadioStations(
        queryOrTag: String,
        byTag: Boolean = true,
        limit: Int = 20
    ): List<MusicTrack> = withContext(Dispatchers.IO) {
        val safeTerm = queryOrTag.trim().lowercase().take(50)
        if (safeTerm.length < 2) return@withContext emptyList()
        val encoded = URLEncoder.encode(safeTerm, "UTF-8").replace("+", "%20")

        val pathSuffix = if (byTag) {
            "/json/stations/bytag/$encoded?hidebroken=true&order=clickcount&reverse=true&limit=$limit"
        } else {
            "/json/stations/search?name=$encoded&hidebroken=true&order=clickcount&reverse=true&limit=$limit"
        }

        for (host in RADIO_BROWSER_HOSTS) {
            try {
                val req = Request.Builder()
                    .url("$host$pathSuffix")
                    .header("User-Agent", "NaxoraMusic/1.0")
                    .build()
                val parsed = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    parseRadioBrowserJson(body)
                }
                if (parsed != null) {
                    if (parsed.isNotEmpty() || byTag) return@withContext parsed
                    val tagPath = "/json/stations/bytag/$encoded?hidebroken=true&order=clickcount&reverse=true&limit=$limit"
                    val tagReq = Request.Builder()
                        .url("$host$tagPath")
                        .header("User-Agent", "NaxoraMusic/1.0")
                        .build()
                    val byTagFallback = client.newCall(tagReq).execute().use { resp ->
                        if (!resp.isSuccessful) emptyList()
                        else parseRadioBrowserJson(resp.body?.string().orEmpty())
                    }
                    return@withContext byTagFallback
                }
            } catch (_: Exception) {
                // Try next Radio Browser mirror
            }
        }
        emptyList()
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseRadioBrowserJson(rawJson: String): List<MusicTrack> {
        return try {
            val items = SimpleJson.parse(rawJson) as? List<Any?> ?: return emptyList()
            val seen = mutableSetOf<String>()

            items.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val uuid = (obj["stationuuid"] as? String)?.trim().orEmpty()
                val name = (obj["name"] as? String)?.trim().orEmpty()
                if (uuid.isBlank() || name.isBlank()) return@mapNotNull null

                val lastCheckOk = (obj["lastcheckok"] as? Number)?.toInt() ?: 1
                if (lastCheckOk != 1) return@mapNotNull null

                val rawResolved = (obj["url_resolved"] as? String)?.trim().orEmpty()
                val streamUrl = rawResolved.ifBlank { (obj["url"] as? String)?.trim().orEmpty() }
                if (!streamUrl.startsWith("https://", ignoreCase = true)) return@mapNotNull null
                val lowerUrl = streamUrl.lowercase()
                if (lowerUrl.endsWith(".m3u8") || lowerUrl.endsWith(".pls")) return@mapNotNull null

                val codec = (obj["codec"] as? String)?.trim().orEmpty().uppercase()
                if (codec.isNotBlank() && codec !in setOf("MP3", "AAC", "AAC+", "OGG", "OPUS", "FLAC")) {
                    return@mapNotNull null
                }

                val id = "radio_$uuid"
                if (!seen.add(id)) return@mapNotNull null

                val tags = (obj["tags"] as? String)?.trim().orEmpty()
                val country = (obj["country"] as? String)?.trim().orEmpty().ifBlank { "Global" }
                val bitrate = (obj["bitrate"] as? Number)?.toInt() ?: 128
                val favicon = (obj["favicon"] as? String)?.trim()?.takeIf {
                    it.startsWith("https://", ignoreCase = true)
                }

                val mood = inferMoodFromGenre(tags, name, country)
                val qualityText = if (bitrate > 0) "${bitrate}kbps" else "Live"
                MusicTrack(
                    id = id,
                    title = name,
                    artist = "24/7 Live Radio • $country",
                    album = tags.split(',').take(3).filter { it.isNotBlank() }.joinToString(" • ")
                        .ifBlank { "Nonstop Ad-Free Stream" },
                    mood = mood,
                    language = codec.ifBlank { "MP3" },
                    durationLabel = "LIVE 24/7",
                    durationMillis = 0L,
                    bpm = 110,
                    artworkUrl = favicon,
                    previewAudioUrl = streamUrl,
                    externalListenUrl = (obj["homepage"] as? String)?.trim()
                        ?.takeIf { it.startsWith("https://") }
                        ?: MusicCatalogRepository.buildYoutubeMusicSearchUrl(name, "live radio"),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "24/7 Radio • $qualityText",
                    releaseYear = "LIVE",
                    isLiveRadio = true
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun interleaveAllSources(
        saavnSongs: List<MusicTrack>,
        ytSongs: List<MusicTrack>,
        audiusSongs: List<MusicTrack>,
        archiveSongs: List<MusicTrack>
    ): List<MusicTrack> {
        val merged = mutableListOf<MusicTrack>()
        val maxLen = maxOf(saavnSongs.size, ytSongs.size, audiusSongs.size, archiveSongs.size)
        for (i in 0 until maxLen) {
            if (i < saavnSongs.size) merged += saavnSongs[i]
            if (i < ytSongs.size) merged += ytSongs[i]
            if (i < audiusSongs.size) merged += audiusSongs[i]
            if (i < archiveSongs.size) merged += archiveSongs[i]
        }
        return merged.distinctBy { it.id }
    }

    private fun interleaveSearchResults(
        query: String,
        saavnSongs: List<MusicTrack>,
        ytSongs: List<MusicTrack>,
        audiusSongs: List<MusicTrack>,
        archiveSongs: List<MusicTrack>
    ): List<MusicTrack> {
        val qLower = query.lowercase()
        val tokens = qLower.split(" ").filter { it.length >= 2 }

        fun relevanceScore(track: MusicTrack): Int {
            val hay = "${track.title} ${track.artist} ${track.album}".lowercase()
            var score = 0
            if (track.title.lowercase() == qLower) score += 120
            else if (qLower in hay) score += 70
            tokens.forEach { t ->
                if (t in track.title.lowercase()) score += 25
                else if (t in track.artist.lowercase()) score += 18
                else if (t in hay) score += 8
            }
            if (track.id.startsWith("saavn_")) score += 15
            else if (track.id.startsWith("webyt_")) score += 10
            return score
        }

        val rankedSaavn = saavnSongs.sortedByDescending(::relevanceScore)
        val rankedYt = ytSongs.sortedByDescending(::relevanceScore)
        val rankedAudius = audiusSongs.sortedByDescending(::relevanceScore)
        val rankedArchive = archiveSongs.sortedByDescending(::relevanceScore)

        return interleaveAllSources(
            saavnSongs = rankedSaavn,
            ytSongs = rankedYt,
            audiusSongs = rankedAudius,
            archiveSongs = rankedArchive
        )
    }

    internal fun buildFallbackStreamQueries(title: String, artist: String): List<String> {
        val bracketNoiseRegex = Regex(
            "\\s*[\\(\\[]\\s*(?:from\\s+[^\\)\\]]+|official[^\\)\\]]*|full[^\\)\\]]*|lyric[^\\)\\]]*|yt\\s*music[^\\)\\]]*|trending\\s*version[^\\)\\]]*)\\s*[\\)\\]]",
            RegexOption.IGNORE_CASE
        )
        val wordNoiseRegex = Regex(
            "\\b(?:official\\s*(?:music\\s*)?(?:video|audio)|full\\s*(?:song|video|audio)|lyric(?:al|\\s*video)|yt\\s*music(?:\\s*full\\s*audio)?|4k|hd|trending\\s*version)\\b",
            RegexOption.IGNORE_CASE
        )
        val rawTitle = title.substringBefore("|").substringBefore("—")
            .replace(bracketNoiseRegex, " ")
            .replace(wordNoiseRegex, " ")
        val cleanTitle = cleanMusicQuery(rawTitle)
        val cleanArtist = cleanMusicQuery(
            artist.substringBefore("•").substringBefore("|").substringBefore(",")
                .replace(bracketNoiseRegex, " ")
                .replace(wordNoiseRegex, " ")
        )
        val full = cleanMusicQuery("$cleanTitle $cleanArtist")
        val simplified = simplifyMusicSearchQuery(cleanTitle)
        return listOf(full, cleanTitle, simplified)
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinctBy { it.lowercase() }
    }

    suspend fun findFirstPlayableFullStream(
        title: String,
        artist: String,
        excludeUrl: String? = null
    ): String? = withContext(Dispatchers.IO) {
        val blockedUrl = excludeUrl?.trim()?.takeIf { it.isNotEmpty() }
        val queries = buildFallbackStreamQueries(title, artist)
        if (queries.isEmpty()) return@withContext null

        for (q in queries) {
            val saavnHit = searchSaavnSongsConcurrently(q, limit = 8)
                .filter(::isOriginalFullVocalSong)
                .firstOrNull { cand ->
                    val url = cand.previewAudioUrl?.trim().orEmpty()
                    url.startsWith("https://") && (blockedUrl == null || url != blockedUrl)
                }?.previewAudioUrl
            if (!saavnHit.isNullOrBlank()) return@withContext saavnHit
        }

        val ytQuery = queries.first()
        val ytHit = searchYoutubeAudioTracksConcurrently(ytQuery, limit = 4)
            .filter(::isOriginalFullVocalSong)
            .firstOrNull { !it.previewAudioUrl.isNullOrBlank() }?.previewAudioUrl
        if (!ytHit.isNullOrBlank()) {
            val resolvedYt = resolveFinalStreamUrl(ytHit, false)
            if ((resolvedYt.startsWith("https://") || resolvedYt.startsWith("http://")) &&
                (blockedUrl == null || resolvedYt != blockedUrl)
            ) {
                return@withContext resolvedYt
            }
        }
        null
    }

    /**
     * Resolves `webyt://` YouTube audio streams via fastest-mirror Piped/Invidious racing;
     * direct HTTPS CDN URLs (JioSaavn, Audius, Internet Archive, Radio) pass straight through in 0ms
     * so ExoPlayer starts buffering immediately without wasted preflight round-trips.
     */
    suspend fun resolveFinalStreamUrl(rawUrl: String, isLiveRadio: Boolean = false): String = withContext(Dispatchers.IO) {
        if (isLiveRadio || !rawUrl.startsWith(WEBYT_SCHEME)) {
            return@withContext if (!isLiveRadio) normalizeSaavnStreamUrl(rawUrl) else rawUrl
        }
        val videoId = rawUrl.removePrefix(WEBYT_SCHEME)
        val cached = resolvedYtStreamCache[videoId]
        val now = System.currentTimeMillis()
        if (cached != null && now - cached.second < YT_CACHE_TTL_MS) {
            return@withContext cached.first
        }

        val privateBase = BuildConfig.NAXORA_RESOLVER_URL.trim().removeSuffix("/")
        val privateTask = if (privateBase.startsWith("https://")) {
            listOf(suspend {
                try {
                    val req = Request.Builder()
                        .url("$privateBase/yt/streams/$videoId")
                        .header("User-Agent", "NaxoraMusic/1.0")
                        .build()
                    val url = client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) null
                        else parsePipedAudioStreamsJson(resp.body?.string().orEmpty())
                    }
                    if (!url.isNullOrBlank()) listOf(url) else emptyList()
                } catch (_: Exception) {
                    emptyList()
                }
            })
        } else {
            emptyList()
        }

        val tasks = privateTask + orderedHealthyHosts(PIPED_HOSTS).map { host ->
            suspend {
                try {
                    val req = Request.Builder()
                        .url("$host/streams/$videoId")
                        .header("User-Agent", "NaxoraMusic/1.0")
                        .build()
                    val url = client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            if (resp.code == 403 || resp.code == 429 || resp.code >= 500) {
                                markHostFailure(host)
                            }
                            null
                        } else parsePipedAudioStreamsJson(resp.body?.string().orEmpty())
                    }
                    if (!url.isNullOrBlank()) {
                        markHostSuccess(host)
                        listOf(url)
                    } else emptyList()
                } catch (_: Exception) {
                    markHostFailure(host)
                    emptyList()
                }
            }
        } + orderedHealthyHosts(INVIDIOUS_HOSTS).map { host ->
            suspend {
                try {
                    val req = Request.Builder()
                        .url("$host/api/v1/videos/$videoId")
                        .header("User-Agent", "NaxoraMusic/1.0")
                        .build()
                    val url = client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            if (resp.code == 403 || resp.code == 429 || resp.code >= 500) {
                                markHostFailure(host)
                            }
                            null
                        } else parseInvidiousAudioStreamsJson(resp.body?.string().orEmpty())
                    }
                    if (!url.isNullOrBlank()) {
                        markHostSuccess(host)
                        listOf(url)
                    } else emptyList()
                } catch (_: Exception) {
                    markHostFailure(host)
                    emptyList()
                }
            }
        }

        val winnerUrl = raceFirstNonEmpty(tasks, timeoutMs = 3000L).firstOrNull()
        if (!winnerUrl.isNullOrBlank()) {
            resolvedYtStreamCache[videoId] = winnerUrl to System.currentTimeMillis()
            winnerUrl
        } else {
            rawUrl
        }
    }

    /**
     * Gentle background pre-warmer for the next 1-2 upcoming tracks in the playback queue
     * so mobile bandwidth is never congested while the active track is buffering.
     */
    suspend fun prewarmTrackStreams(tracks: List<MusicTrack>) = withContext(Dispatchers.IO) {
        tracks.asSequence()
            .take(2)
            .forEach { track ->
                val raw = track.previewAudioUrl.orEmpty()
                if (raw.startsWith(WEBYT_SCHEME)) {
                    runCatching { resolveFinalStreamUrl(raw, false) }
                }
            }
    }

    private fun resolveAudiusHost(): String {
        cachedAudiusHost?.let { return it }
        return try {
            val req = Request.Builder()
                .url("https://api.audius.co")
                .header("User-Agent", "NaxoraMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return FALLBACK_AUDIUS_HOST
                val body = resp.body?.string().orEmpty()
                @Suppress("UNCHECKED_CAST")
                val root = SimpleJson.parse(body) as? Map<String, Any?>
                val nodes = (root?.get("data") as? List<Any?>)
                    ?.mapNotNull { (it as? String)?.trim()?.removeSuffix("/") }
                    ?.filter { it.startsWith("https://") }
                    .orEmpty()
                val picked = nodes.firstOrNull() ?: FALLBACK_AUDIUS_HOST
                cachedAudiusHost = picked
                picked
            }
        } catch (_: Exception) {
            FALLBACK_AUDIUS_HOST
        }
    }

    private fun fetchAudiusEndpoint(url: String, host: String): List<MusicTrack> {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "NaxoraMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()
                parseAudiusJson(body, host)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun fetchArchiveAudioTracks(query: String, maxDocs: Int = 6): List<MusicTrack> = coroutineScope {
        try {
            val safeTerm = query.replace(Regex("[^\\p{L}\\p{N}\\s]"), " ").trim()
            if (safeTerm.length < 2) return@coroutineScope emptyList()
            val luceneQuery = "(title:($safeTerm) OR creator:($safeTerm) OR subject:($safeTerm)) AND mediatype:(audio)"
            val encodedQuery = URLEncoder.encode(luceneQuery, "UTF-8")
            val searchUrl = "https://archive.org/advancedsearch.php?q=$encodedQuery" +
                "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=creator&fl%5B%5D=year&rows=${maxDocs + 3}&output=json"
            val req = Request.Builder()
                .url(searchUrl)
                .header("User-Agent", "NaxoraMusic/1.0")
                .build()
            val docs = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                parseArchiveSearchJson(resp.body?.string().orEmpty())
            }
            if (docs.isEmpty()) return@coroutineScope emptyList()

            docs.take(maxDocs).map { doc ->
                async {
                    fetchArchiveMetadataTrack(doc)
                }
            }.awaitAll().filterNotNull()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchArchiveMetadataTrack(doc: ArchiveSearchDoc): MusicTrack? {
        return try {
            val req = Request.Builder()
                .url("https://archive.org/metadata/${doc.identifier}/files")
                .header("User-Agent", "NaxoraMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return null
                pickBestArchiveAudioFile(body, doc)
            }
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseArchiveSearchJson(rawJson: String): List<ArchiveSearchDoc> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val response = root["response"] as? Map<String, Any?> ?: return emptyList()
            val docs = response["docs"] as? List<Any?> ?: return emptyList()
            val seen = mutableSetOf<String>()

            docs.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val identifier = (obj["identifier"] as? String)?.trim().orEmpty()
                val title = when (val t = obj["title"]) {
                    is String -> t.trim()
                    is List<*> -> t.firstOrNull()?.toString()?.trim().orEmpty()
                    else -> ""
                }
                if (identifier.isBlank() || title.isBlank() || !seen.add(identifier)) return@mapNotNull null
                val creator = when (val c = obj["creator"]) {
                    is String -> c.trim()
                    is List<*> -> c.firstOrNull()?.toString()?.trim().orEmpty()
                    else -> ""
                }.ifBlank { "Internet Archive Audio" }
                val year = (obj["year"]?.toString())?.trim()
                    ?.take(4)
                    ?.takeIf { it.length == 4 && it.all(Char::isDigit) }
                    ?: "Open"

                ArchiveSearchDoc(
                    identifier = identifier,
                    title = title,
                    creator = creator,
                    year = year
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun pickBestArchiveAudioFile(rawFilesJson: String, doc: ArchiveSearchDoc): MusicTrack? {
        return try {
            val root = SimpleJson.parse(rawFilesJson) as? Map<String, Any?> ?: return null
            val files = root["result"] as? List<Any?> ?: return null

            var bestName: String? = null
            var bestScore = -1
            var bestLengthSec = 0L

            files.forEach { entry ->
                val obj = entry as? Map<String, Any?> ?: return@forEach
                val name = (obj["name"] as? String)?.trim().orEmpty()
                if (name.isBlank()) return@forEach
                val lower = name.lowercase()
                val isPrivate = (obj["private"] as? String).equals("true", ignoreCase = true)
                if (isPrivate) return@forEach

                val extScore = when {
                    lower.endsWith(".mp3") -> 100
                    lower.endsWith(".m4a") -> 85
                    lower.endsWith(".ogg") -> 70
                    else -> -1
                }
                if (extScore < 0) return@forEach

                val format = (obj["format"] as? String).orEmpty().lowercase()
                val lenSec = parseArchiveLengthSeconds(obj["length"]?.toString())
                val isSampleOrPreview = "sample" in lower && "full" !in lower
                val isSongDuration = lenSec in 45L..900L
                val score = extScore +
                    (if ("mp3" in format) 20 else 0) +
                    (if ((obj["source"] as? String) == "original") 10 else 0) +
                    (if (isSongDuration) 15 else 0) -
                    (if (isSampleOrPreview) 30 else 0)

                if (score > bestScore) {
                    bestScore = score
                    bestName = name
                    bestLengthSec = lenSec
                }
            }

            val chosenName = bestName ?: return null
            val encodedPath = chosenName.split('/').joinToString("/") { segment ->
                URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
            }
            val safeSec = if (bestLengthSec > 0L) bestLengthSec else 180L
            val durationLabel = if (bestLengthSec > 0L) {
                "%d:%02d".format(bestLengthSec / 60L, bestLengthSec % 60L)
            } else {
                "Full"
            }
            val mood = inferMoodFromGenre("archive audio", doc.title, doc.creator)

            MusicTrack(
                id = "archive_${doc.identifier}",
                title = doc.title,
                artist = doc.creator,
                album = "Internet Archive (${doc.year})",
                mood = mood,
                language = "Open Audio",
                durationLabel = durationLabel,
                durationMillis = safeSec * 1000L,
                bpm = 100,
                artworkUrl = "https://archive.org/services/img/${doc.identifier}",
                previewAudioUrl = "https://archive.org/download/${doc.identifier}/$encodedPath",
                externalListenUrl = "https://archive.org/details/${doc.identifier}",
                accentHex = accentForMood(mood),
                isOnlineLive = true,
                isFullStream = true,
                sourceBadge = "Archive Full • Ad-Free",
                releaseYear = doc.year
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun parseArchiveLengthSeconds(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        val cleaned = raw.trim()
        if (":" in cleaned) {
            val parts = cleaned.split(":").mapNotNull { it.toDoubleOrNull()?.toLong() }
            return when (parts.size) {
                2 -> (parts[0] * 60L + parts[1]).coerceAtLeast(0L)
                3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]).coerceAtLeast(0L)
                else -> 0L
            }
        }
        return cleaned.toDoubleOrNull()?.toLong()?.coerceAtLeast(0L) ?: 0L
    }

    internal fun cleanMusicQuery(raw: String): String {
        return raw.trim()
            .replace(Regex("\\s+"), " ")
            .take(80)
    }

    private fun decodeHtmlEntities(raw: String): String {
        if ('&' !in raw) return raw
        return raw
            .replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseAudiusJson(rawJson: String, hostBaseUrl: String = FALLBACK_AUDIUS_HOST): List<MusicTrack> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val items = root["data"] as? List<Any?> ?: return emptyList()
            val cleanHost = hostBaseUrl.removeSuffix("/")
            val seen = mutableSetOf<String>()

            items.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val trackId = (obj["id"] as? String)?.trim().orEmpty()
                val title = (obj["title"] as? String)?.trim().orEmpty()
                if (trackId.isBlank() || title.isBlank()) return@mapNotNull null

                val isStreamable = (obj["is_streamable"] as? Boolean) ?: true
                if (!isStreamable) return@mapNotNull null

                val userObj = obj["user"] as? Map<String, Any?>
                val artist = (userObj?.get("name") as? String)?.trim().orEmpty()
                    .ifBlank { (userObj?.get("handle") as? String)?.trim().orEmpty() }
                    .ifBlank { "Independent Artist" }

                val id = "audius_$trackId"
                if (!seen.add(id)) return@mapNotNull null

                val genre = (obj["genre"] as? String)?.trim().orEmpty()
                val moodText = (obj["mood"] as? String)?.trim().orEmpty()
                val durationSec = ((obj["duration"] as? Number)?.toLong() ?: 180L).coerceAtLeast(10L)
                val durationLabel = "%d:%02d".format(durationSec / 60L, durationSec % 60L)

                val artworkMap = obj["artwork"] as? Map<String, Any?>
                val artworkUrl = listOf("480x480", "150x150", "1000x1000")
                    .firstNotNullOfOrNull { key -> (artworkMap?.get(key) as? String)?.trim()?.takeIf { it.startsWith("https://") } }

                val releaseDate = (obj["release_date"] as? String)?.trim().orEmpty()
                val year = releaseDate.take(4).takeIf { it.length == 4 && it.all(Char::isDigit) } ?: "2026"

                val mood = inferMoodFromGenre("$genre $moodText", title, artist)
                MusicTrack(
                    id = id,
                    title = title,
                    artist = artist,
                    album = genre.ifBlank { "Audius Open Stream" },
                    mood = mood,
                    language = genre.ifBlank { "Full Audio" },
                    durationLabel = durationLabel,
                    durationMillis = durationSec * 1000L,
                    bpm = MusicCatalogRepository.estimateBpmForMood(mood, title),
                    artworkUrl = artworkUrl,
                    previewAudioUrl = "$cleanHost/v1/tracks/$trackId/stream?app_name=WebNexus",
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "Full • Ad-Free",
                    releaseYear = year
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseItunesSearchJson(rawJson: String): List<MusicTrack> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val results = root["results"] as? List<Any?> ?: return emptyList()
            val seenIds = mutableSetOf<String>()

            results.mapNotNull { item ->
                val obj = item as? Map<String, Any?> ?: return@mapNotNull null
                val trackName = (obj["trackName"] as? String)?.trim().orEmpty()
                val artistName = (obj["artistName"] as? String)?.trim().orEmpty()
                if (trackName.isBlank() || artistName.isBlank()) return@mapNotNull null

                val rawId = (obj["trackId"] as? Number)?.toLong()?.toString()
                    ?: "${trackName.lowercase()}_${artistName.lowercase()}"
                val id = "live_$rawId"
                if (!seenIds.add(id)) return@mapNotNull null

                val album = (obj["collectionName"] as? String)?.trim().orEmpty()
                    .ifBlank { "Single Release" }
                val genre = (obj["primaryGenreName"] as? String)?.trim().orEmpty()
                val previewUrl = (obj["previewUrl"] as? String)?.trim()?.takeIf {
                    it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true)
                }?.replace("http://", "https://")

                val artwork100 = (obj["artworkUrl100"] as? String)?.trim().orEmpty()
                val artworkHd = if (artwork100.isNotBlank()) {
                    artwork100
                        .replace("http://", "https://")
                        .replace("100x100bb", "600x600bb")
                } else {
                    null
                }

                val durationMs = (obj["trackTimeMillis"] as? Number)?.toLong() ?: 180_000L
                val totalSec = (durationMs / 1000L).coerceAtLeast(1L)
                val mins = totalSec / 60L
                val secs = totalSec % 60L
                val durationLabel = "%d:%02d".format(mins, secs)

                val releaseDate = (obj["releaseDate"] as? String)?.trim().orEmpty()
                val year = releaseDate.take(4).takeIf { it.all(Char::isDigit) && it.length == 4 } ?: "2026"

                val mood = inferMoodFromGenre(genre, trackName, artistName)
                MusicTrack(
                    id = id,
                    title = trackName,
                    artist = artistName,
                    album = album,
                    mood = mood,
                    language = genre.ifBlank { "Online Music" },
                    durationLabel = durationLabel,
                    durationMillis = durationMs,
                    bpm = MusicCatalogRepository.estimateBpmForMood(mood, trackName),
                    artworkUrl = artworkHd,
                    previewAudioUrl = previewUrl,
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(trackName, artistName),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = false,
                    sourceBadge = "30s Preview",
                    releaseYear = year
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun accentForMood(mood: MusicMood): Long = when (mood) {
        MusicMood.META_REELS -> 0xFFFF5C7A
        MusicMood.BHOJPURI -> 0xFFFF9F43
        MusicMood.WEDDING_SHAADI -> 0xFFFFC857
        MusicMood.ROMANTIC_LOVE -> 0xFFFF5C7A
        MusicMood.PARTY_DJ -> 0xFF00E5FF
        MusicMood.SAD_HEARTBREAK -> 0xFF9D6BFF
        MusicMood.SOUTH -> 0xFF22E58A
        MusicMood.BOLLYWOOD -> 0xFF00E5FF
        MusicMood.PUNJABI -> 0xFFFFC857
        MusicMood.LOFI_CHILL -> 0xFF9D6BFF
        MusicMood.ENGLISH_POP -> 0xFF22E58A
        MusicMood.WORKOUT_PHONK -> 0xFFFF5C7A
        MusicMood.RETRO_90S -> 0xFFFF9F43
        MusicMood.SUFI_BHAKTI -> 0xFFFFC857
        MusicMood.ALL -> 0xFF00E5FF
    }

    private fun inferMoodFromGenre(genre: String, title: String, artist: String): MusicMood {
        val combined = "$genre $title $artist".lowercase()
        return when {
            "shaadi" in combined || "wedding" in combined || "vivah" in combined ||
                "mehndi" in combined || "haldi" in combined || "sangeet" in combined || "baraat" in combined ->
                MusicMood.WEDDING_SHAADI
            "bhojpuri" in combined || "pawan singh" in combined || "khesari" in combined ||
                "shilpi raj" in combined || "neelkamal" in combined || "ritesh pandey" in combined ->
                MusicMood.BHOJPURI
            "tamil" in combined || "telugu" in combined || "kannada" in combined || "malayalam" in combined ||
                "anirudh" in combined || "pushpa" in combined || "devara" in combined || "thaman" in combined ||
                "sid sriram" in combined || "devi sri prasad" in combined ->
                MusicMood.SOUTH
            "reel" in combined || "instagram" in combined || "meta" in combined || "viral" in combined ->
                MusicMood.META_REELS
            "punjabi" in combined || "bhangra" in combined || "diljit" in combined || "moose" in combined || "aujla" in combined ->
                MusicMood.PUNJABI
            "sufi" in combined || "devotional" in combined || "bhajan" in combined || "qawwali" in combined ->
                MusicMood.SUFI_BHAKTI
            "lofi" in combined || "lo-fi" in combined || "chill" in combined || "ambient" in combined ->
                MusicMood.LOFI_CHILL
            "sad" in combined || "bewafa" in combined || "dard" in combined || "heartbreak" in combined ->
                MusicMood.SAD_HEARTBREAK
            "party" in combined || "dj" in combined || "club" in combined || "honey singh" in combined ->
                MusicMood.PARTY_DJ
            "romantic" in combined || "ishq" in combined || "love" in combined ->
                MusicMood.ROMANTIC_LOVE
            "hip-hop" in combined || "rap" in combined || "workout" in combined || "phonk" in combined ->
                MusicMood.WORKOUT_PHONK
            "bollywood" in combined || "hindi" in combined || "indian" in combined || "soundtrack" in combined ->
                MusicMood.BOLLYWOOD
            else -> MusicMood.ENGLISH_POP
        }
    }
}
