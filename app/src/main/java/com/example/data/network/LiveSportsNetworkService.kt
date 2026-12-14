package com.example.data.network

import android.content.Context
import android.content.SharedPreferences
import com.example.data.local.SportsCatalogRepository
import com.example.model.CinemaPlayerLaunchData
import com.example.model.FighterProfile
import com.example.model.LiveSportsChannel
import com.example.model.MatchStatus
import com.example.model.SportsCommentaryItem
import com.example.model.SportsDiscipline
import com.example.model.SportsMatchEntry
import com.example.model.StreamEpisodeItem
import com.example.model.StreamQualityVariant
import com.example.model.UfcBoutDetail
import com.example.model.UfcFightCardRow
import com.example.util.SimpleJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class LiveSportsFetchResult(
    val matches: List<SportsMatchEntry>,
    val syncedFromNetwork: Boolean,
    val liveCount: Int,
    val upcomingCount: Int
)

data class OfficialSportsPlatform(
    val name: String,
    val badge: String,
    val primaryUrl: String,
    val isFree: Boolean,
    val secondaryLabel: String,
    val secondaryUrl: String
)

sealed interface SportsMxResolveResult {
    data class Ready(val launchData: CinemaPlayerLaunchData) : SportsMxResolveResult
    data class OfficialAppRequired(
        val message: String,
        val fallbackUrl: String
    ) : SportsMxResolveResult
}

class LiveSportsNetworkService(
    context: Context? = null
) {
    private val imagePrefs: SharedPreferences? = context?.getSharedPreferences(
        "webnexus_sports_image_cache_v2",
        Context.MODE_PRIVATE
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchLiveAndUpcomingSports(): LiveSportsFetchResult = withContext(Dispatchers.IO) {
        val dateStrings = buildUpcomingDateStrings(daysAhead = 4)

        val bbcDeferreds = dateStrings.map { dateStr ->
            async {
                fetchText("$BBC_CRICKET_FIXTURES_BASE/$dateStr")
                    ?.let { parseBbcCricketHtml(it) }
                    .orEmpty()
            }
        }
        val cricinfoRssDeferred = async {
            fetchText(CRICINFO_RSS_URL)?.let { parseCricinfoRssXml(it) }.orEmpty()
        }
        val ufcPrimaryDeferred = async {
            fetchText(ESPN_UFC_URL)
        }

        val ufcPrimaryRaw = ufcPrimaryDeferred.await()
        val ufcBaseMatches = ufcPrimaryRaw
            ?.let { parseEspnScoreboardJson(it, SportsDiscipline.UFC, "UFC / MMA") }
            .orEmpty()

        val ufcUpcomingRanges = ufcPrimaryRaw
            ?.let { extractEspnCalendarDateRanges(it, maxEvents = 5) }
            .orEmpty()

        val ufcUpcomingDeferreds = ufcUpcomingRanges.map { rangeStr ->
            async {
                fetchText("$ESPN_UFC_URL?dates=$rangeStr")
                    ?.let { parseEspnScoreboardJson(it, SportsDiscipline.UFC, "UFC / MMA") }
                    .orEmpty()
            }
        }

        val bbcCricketMatches = bbcDeferreds.awaitAll().flatten()
        val cricinfoLiveMatches = cricinfoRssDeferred.await()
        val nowMillis = System.currentTimeMillis()
        val hypeFcEvents = listOf(buildHypeFcDubaiEvent(nowMillis))
        val ufcCalendarMatches = ufcUpcomingDeferreds.awaitAll().flatten()

        val mergedCricket = mergeCricketMatches(bbcCricketMatches, cricinfoLiveMatches)
        val mergedUfc = (hypeFcEvents + ufcBaseMatches + ufcCalendarMatches)
            .distinctBy { it.id }

        val combined = (mergedCricket + mergedUfc)
            .distinctBy { it.id }
            .sortedWith(
                compareBy<SportsMatchEntry> {
                    when {
                        it.status == MatchStatus.LIVE -> 0
                        it.inAppStreamUrl != null && it.status != MatchStatus.UPCOMING -> 1
                        it.status == MatchStatus.UPCOMING -> 2
                        else -> 3
                    }
                }.thenBy { it.startEpochMillis ?: Long.MAX_VALUE }
            )
            .mapIndexed { idx, entry ->
                entry.copy(isHeroFeatured = idx < 10)
            }

        LiveSportsFetchResult(
            matches = combined,
            syncedFromNetwork = combined.isNotEmpty() || ufcPrimaryRaw != null,
            liveCount = combined.count { it.status == MatchStatus.LIVE },
            upcomingCount = combined.count { it.status == MatchStatus.UPCOMING }
        )
    }

    suspend fun resolveSportsBackdropImages(
        matches: List<SportsMatchEntry>
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val cachedMap = loadCachedImages().toMutableMap()
        val missing = matches.filter { m ->
            m.bannerImageUrl.isBlank() && cachedMap[m.id].isNullOrBlank()
        }
        if (missing.isEmpty()) return@withContext cachedMap

        val semaphore = Semaphore(4)
        val resolved = coroutineScope {
            missing.map { match ->
                async {
                    semaphore.withPermit {
                        val url = lookupSportsImageFromWeb(match)
                        if (!url.isNullOrBlank()) match.id to url else null
                    }
                }
            }.awaitAll().filterNotNull()
        }

        if (resolved.isNotEmpty()) {
            val editor = imagePrefs?.edit()
            resolved.forEach { (id, url) ->
                cachedMap[id] = url
                editor?.putString(id, url)
            }
            editor?.apply()
        }
        cachedMap
    }

    fun loadCachedImages(): Map<String, String> {
        val sp = imagePrefs ?: return emptyMap()
        return sp.all.mapNotNull { (k, v) ->
            val s = v as? String
            if (!s.isNullOrBlank() && s.startsWith("https://")) k to s else null
        }.toMap()
    }

    private fun lookupSportsImageFromWeb(match: SportsMatchEntry): String? {
        val queries = when (match.discipline) {
            SportsDiscipline.UFC -> listOf(
                match.teamAFull,
                match.teamBFull,
                "Ultimate Fighting Championship"
            )
            SportsDiscipline.CRICKET -> listOf(
                match.venue.substringBefore(",").trim(),
                match.teamAFull,
                match.teamBFull,
                "Cricket"
            )
        }
        for (q in queries) {
            if (q.length < 3 || q.equals("Official Arena", ignoreCase = true)) continue
            val wikiThumb = fetchWikipediaSummaryThumbnail(q)
            if (!wikiThumb.isNullOrBlank()) return wikiThumb
        }
        return null
    }

    private fun fetchWikipediaSummaryThumbnail(query: String): String? {
        return try {
            val encoded = URLEncoder.encode(query.replace(" ", "_"), "UTF-8")
            val api = "https://en.wikipedia.org/api/rest_v1/page/summary/$encoded"
            val body = fetchText(api, useWikiAgent = true) ?: return null
            val root = SimpleJson.parse(body).asObj() ?: return null
            val original = root.obj("originalimage")?.str("source").orEmpty()
            val thumb = root.obj("thumbnail")?.str("source").orEmpty()
            val chosen = if (original.startsWith("https://")) original else thumb
            chosen.takeIf { it.startsWith("https://") && !it.endsWith(".svg", ignoreCase = true) }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchText(
        url: String,
        useWikiAgent: Boolean = false
    ): String? {
        return try {
            val ua = if (useWikiAgent) {
                "WebNexusAndroidApp/1.0 (https://github.com/webnexus; sports-schedule)"
            } else {
                "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 Chrome/126.0.0.0 Mobile Safari/537.36"
            }
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", ua)
                .header("Accept", "*/*")
                .header("Accept-Language", "en-US,en;q=0.9")
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string() else null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun resolveMatchForMxPlayer(
        match: SportsMatchEntry,
        overrideStreamUrl: String? = null
    ): SportsMxResolveResult = withContext(Dispatchers.IO) {
        val rawTarget = (overrideStreamUrl ?: match.inAppStreamUrl).orEmpty().trim()
        val lower = rawTarget.lowercase()

        // Direct HLS / MP4 / WEBM stream plays natively in MX Player Landscape
        if (lower.endsWith(".m3u8") || lower.endsWith(".mp4") || lower.endsWith(".webm")) {
            val fmt = if (lower.endsWith(".m3u8")) "HLS" else "MP4"
            return@withContext SportsMxResolveResult.Ready(
                CinemaPlayerLaunchData(
                    title = match.title,
                    subtitleMeta = "${match.competition} • ${match.venue}",
                    archiveDetailsUrl = match.officialLegalUrl.ifBlank { rawTarget },
                    episodes = listOf(
                        StreamEpisodeItem(
                            index = 0,
                            title = match.competition,
                            variants = listOf(
                                StreamQualityVariant(
                                    label = "Live HD",
                                    streamUrl = rawTarget,
                                    formatLabel = fmt
                                )
                            )
                        )
                    ),
                    fallbackDirectUrl = rawTarget,
                    autoLandscape = true,
                    isLiveStream = match.status == MatchStatus.LIVE
                )
            )
        }

        val platform = resolveRealPlatformForMatch(match)
        SportsMxResolveResult.OfficialAppRequired(
            message = "Official broadcast ${platform.name} par live hota hai — ek tap mein real platform open karein.",
            fallbackUrl = platform.primaryUrl
        )
    }

    suspend fun fetchInAppLiveSportsTvChannels(): List<LiveSportsChannel> = withContext(Dispatchers.IO) {
        val sportsDeferred = async { fetchText(IPTV_SPORTS_M3U_URL) }
        val indiaDeferred = async { fetchText(IPTV_INDIA_M3U_URL) }

        val sportsParsed = sportsDeferred.await()
            ?.let { parseSportsM3uPlaylist(it, filterIndiaOnly = false) }
            .orEmpty()
        val indiaParsed = indiaDeferred.await()
            ?.let { parseSportsM3uPlaylist(it, filterIndiaOnly = true) }
            .orEmpty()

        (indiaParsed + sportsParsed)
            .distinctBy { it.streamM3u8Url ?: it.launchUrl }
            .sortedWith(
                compareBy<LiveSportsChannel> {
                    val lower = it.name.lowercase()
                    when {
                        "dd " in lower || "cricket" in lower -> 0
                        "mma" in lower || "ufc" in lower || "fight" in lower || "box" in lower || "wrestl" in lower -> 1
                        "red bull" in lower || "fuel" in lower || "pluto" in lower || "xtra" in lower || "fifa" in lower -> 2
                        else -> 3
                    }
                }.thenBy { it.name.lowercase() }
            )
            .take(40)
    }

    companion object {
        const val CRICINFO_RSS_URL = "https://static.cricinfo.com/rss/livescores.xml"
        const val BBC_CRICKET_FIXTURES_BASE = "https://www.bbc.com/sport/cricket/scores-fixtures"
        private const val ESPN_UFC_URL = "https://site.api.espn.com/apis/site/v2/sports/mma/ufc/scoreboard"
        const val WTV_HYPE_FC_URL = "https://w.tv/"
        const val DAZN_FREE_HYPE_FC_URL = "https://www.dazn.com/"
        const val IPTV_SPORTS_M3U_URL = "https://iptv-org.github.io/iptv/categories/sports.m3u"
        const val IPTV_INDIA_M3U_URL = "https://iptv-org.github.io/iptv/countries/in.m3u"

        fun parseSportsM3uPlaylist(
            m3uText: String,
            filterIndiaOnly: Boolean = false
        ): List<LiveSportsChannel> {
            if (m3uText.isBlank()) return emptyList()
            val lines = m3uText.lines()
            val results = mutableListOf<LiveSportsChannel>()
            var pendingName: String? = null
            var pendingLogo = ""
            var pendingGroup = ""

            for (rawLine in lines) {
                val line = rawLine.trim()
                if (line.isBlank()) continue
                if (line.startsWith("#EXTINF:", ignoreCase = true)) {
                    pendingName = line.substringAfterLast(",").trim()
                        .replace(Regex("\\s*\\(\\d+p\\)"), "")
                        .replace(Regex("\\s*\\[.*?\\]"), "")
                        .trim()
                    pendingLogo = Regex("""tvg-logo="([^"]*)"""").find(line)?.groupValues?.getOrNull(1).orEmpty()
                        .takeIf { it.startsWith("https://") }
                        .orEmpty()
                    pendingGroup = Regex("""group-title="([^"]*)"""").find(line)?.groupValues?.getOrNull(1).orEmpty()
                } else if (line.startsWith("#")) {
                    continue
                } else if (line.startsWith("https://", ignoreCase = true)) {
                    val url = line
                    val name = pendingName.orEmpty().trim()
                    pendingName = null
                    val currentLogo = pendingLogo
                    val currentGroup = pendingGroup
                    pendingLogo = ""
                    pendingGroup = ""

                    if (name.length < 2) continue
                    val lower = "$name $currentGroup".lowercase()
                    if ("xxx" in lower || "adult" in lower) continue

                    if (filterIndiaOnly) {
                        val isSportsOrDd = listOf("sport", "cricket", "dd ", "prasar", "kabaddi", "wrestl").any { it in lower }
                        if (!isSportsOrDd) continue
                    }

                    val isCombat = listOf(
                        "mma", "ufc", "fight", "box", "combat", "wrestl",
                        "martial", "kickbox", "karate", "judo", "bjj", "pfl", "glory", "fuel", "impact"
                    ).any { it in lower }

                    val discipline = if (isCombat) SportsDiscipline.UFC else SportsDiscipline.CRICKET
                    val safeLogo = currentLogo.ifBlank { "" }
                    val cleanId = "iptv_${url.hashCode().toUInt()}"
                    val subtitle = when {
                        isCombat -> "Live Fight & Combat TV • Free-to-Air HLS"
                        "cricket" in lower || "dd " in lower -> "Live Free-to-Air Cricket / Sports TV"
                        else -> "${currentGroup.ifBlank { "Sports" }} • Live Free-to-Air TV"
                    }

                    results += LiveSportsChannel(
                        id = cleanId,
                        name = name.take(36),
                        subtitle = subtitle,
                        discipline = discipline,
                        launchUrl = url,
                        badge = "LIVE IN APP",
                        isFree = true,
                        accentHex = if (isCombat) 0xFFFF3B5C else 0xFF24E38B,
                        streamM3u8Url = url,
                        logoUrl = safeLogo
                    )
                } else {
                    pendingName = null
                    pendingLogo = ""
                    pendingGroup = ""
                }
            }
            return results.distinctBy { it.streamM3u8Url }
        }

        fun resolveRealPlatformForMatch(match: SportsMatchEntry): OfficialSportsPlatform {
            val directOfficial = match.officialLegalUrl.takeIf { url ->
                val u = url.lowercase()
                u.startsWith("https://") && (
                    "w.tv" in u ||
                        "hotstar.com" in u ||
                        "fancode.com" in u ||
                        "sonyliv.com" in u ||
                        "jiocinema.com" in u ||
                        "wavespb.com" in u ||
                        "dazn.com" in u
                    )
            }
            val isHypeFc = match.id.startsWith("hype_fc_") ||
                match.competition.contains("Hype", ignoreCase = true) ||
                match.broadcasterName.contains("W.tv", ignoreCase = true) ||
                match.broadcasterName.contains("DAZN", ignoreCase = true)
            if (isHypeFc) {
                return OfficialSportsPlatform(
                    name = "W.tv Live (Hype FC)",
                    badge = "LIVE ON W.TV",
                    primaryUrl = directOfficial ?: WTV_HYPE_FC_URL,
                    isFree = true,
                    secondaryLabel = "DAZN Global (Outside India)",
                    secondaryUrl = DAZN_FREE_HYPE_FC_URL
                )
            }
            if (match.discipline == SportsDiscipline.UFC) {
                return OfficialSportsPlatform(
                    name = "Sony LIV UFC",
                    badge = "SONY LIV",
                    primaryUrl = directOfficial ?: "https://www.sonyliv.com/sports/ufc",
                    isFree = false,
                    secondaryLabel = "UFC Fight Hub",
                    secondaryUrl = match.officialLegalUrl.ifBlank { "https://www.ufc.com/events" }
                )
            }
            val combinedMeta = "${match.competition} ${match.title} ${match.venue}".lowercase()
            val isFanCodeTour = listOf(
                "ilt20", "bbl", "big bash", "sa20", "psl", "bpl",
                "t10", "super smash", "abu dhabi", "dubai", "sharjah",
                "nepal", "european cricket", "ipl" // keep ipl out -> FanCode for leagues outside India/ICC
            ).any { it != "ipl" && combinedMeta.contains(it) }
            if (isFanCodeTour) {
                return OfficialSportsPlatform(
                    name = "FanCode Cricket",
                    badge = "FANCODE",
                    primaryUrl = directOfficial ?: "https://www.fancode.com/cricket/matches",
                    isFree = false,
                    secondaryLabel = "Live Scorecard",
                    secondaryUrl = match.officialLegalUrl.ifBlank { "https://www.espncricinfo.com/" }
                )
            }
            return OfficialSportsPlatform(
                name = "JioHotstar Cricket",
                badge = "JIOHOTSTAR",
                primaryUrl = directOfficial ?: "https://www.hotstar.com/in/sports/cricket",
                isFree = false,
                secondaryLabel = "Live Scorecard",
                secondaryUrl = match.officialLegalUrl.ifBlank { "https://www.bbc.com/sport/cricket/scores-fixtures" }
            )
        }

        fun getVerifiedLiveChannels(): List<LiveSportsChannel> = listOf(
            LiveSportsChannel(
                id = "ch_jio_hotstar",
                name = "JioHotstar Cricket",
                subtitle = "India, ICC, WPL & IPL Live Broadcast",
                discipline = SportsDiscipline.CRICKET,
                launchUrl = "https://www.hotstar.com/in/sports/cricket",
                badge = "HOTSTAR LIVE",
                isFree = false,
                accentHex = 0xFF2CE6FF
            ),
            LiveSportsChannel(
                id = "ch_fancode",
                name = "FanCode Cricket",
                subtitle = "ILT20, BBL, SA20 & Bilateral Tours",
                discipline = SportsDiscipline.CRICKET,
                launchUrl = "https://www.fancode.com/cricket",
                badge = "FANCODE",
                isFree = false,
                accentHex = 0xFFFFA54F
            ),
            LiveSportsChannel(
                id = "ch_jio_cinema",
                name = "JioCinema Cricket",
                subtitle = "India Cricket, Domestic & T20 Coverage",
                discipline = SportsDiscipline.CRICKET,
                launchUrl = "https://www.jiocinema.com/sports/cricket",
                badge = "FREE CRICKET",
                isFree = true,
                accentHex = 0xFFE7C274
            ),
            LiveSportsChannel(
                id = "ch_dd_sports",
                name = "Waves / DD Sports",
                subtitle = "Prasar Bharati Official Free Live TV",
                discipline = SportsDiscipline.CRICKET,
                launchUrl = "https://www.wavespb.com/",
                badge = "FREE TV",
                isFree = true,
                accentHex = 0xFF24E38B
            ),
            LiveSportsChannel(
                id = "ch_wtv_hype",
                name = "W.tv • Hype FC Live",
                subtitle = "India-Accessible Exclusive • Owais vs Rizwan",
                discipline = SportsDiscipline.UFC,
                launchUrl = WTV_HYPE_FC_URL,
                badge = "LIVE ON W.TV",
                isFree = true,
                accentHex = 0xFF24E38B
            ),
            LiveSportsChannel(
                id = "ch_dazn_free",
                name = "DAZN Global • MMA",
                subtitle = "Global Partner (Outside India) • Fight Replay",
                discipline = SportsDiscipline.UFC,
                launchUrl = DAZN_FREE_HYPE_FC_URL,
                badge = "DAZN GLOBAL",
                isFree = true,
                accentHex = 0xFF2CE6FF
            ),
            LiveSportsChannel(
                id = "ch_sony_liv",
                name = "Sony LIV UFC",
                subtitle = "Official Live UFC Main Card & Prelims",
                discipline = SportsDiscipline.UFC,
                launchUrl = "https://www.sonyliv.com/sports/ufc",
                badge = "SONY LIV",
                isFree = false,
                accentHex = 0xFFFF5C7A
            ),
            LiveSportsChannel(
                id = "ch_ufc_fight_pass",
                name = "UFC Fight Pass",
                subtitle = "Early Prelims & Global Fight Library",
                discipline = SportsDiscipline.UFC,
                launchUrl = "https://www.ufc.com/events",
                badge = "FIGHT PASS",
                isFree = false,
                accentHex = 0xFFE7C274
            )
        )

        fun buildUpcomingDateStrings(
            nowMillis: Long = System.currentTimeMillis(),
            daysAhead: Int = 4,
            daysBack: Int = 1
        ): List<String> {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = nowMillis
            }
            return (-daysBack until daysAhead).map { offset ->
                val c = cal.clone() as Calendar
                c.add(Calendar.DAY_OF_YEAR, offset)
                fmt.format(Date(c.timeInMillis))
            }
        }

        fun mergeCricketMatches(
            bbcMatches: List<SportsMatchEntry>,
            cricinfoMatches: List<SportsMatchEntry>
        ): List<SportsMatchEntry> {
            val bbcByPair = bbcMatches.associateBy { normalizeTeamPairKey(it.teamAFull, it.teamBFull) }
            val result = mutableListOf<SportsMatchEntry>()
            val consumedCricKeys = mutableSetOf<String>()

            bbcMatches.forEach { bbc ->
                val key = normalizeTeamPairKey(bbc.teamAFull, bbc.teamBFull)
                val matchingRss = cricinfoMatches.firstOrNull {
                    normalizeTeamPairKey(it.teamAFull, it.teamBFull) == key
                }
                if (matchingRss != null) {
                    consumedCricKeys += key
                    val merged = if (matchingRss.status == MatchStatus.LIVE && bbc.status != MatchStatus.FINAL) {
                        bbc.copy(
                            status = MatchStatus.LIVE,
                            teamAScore = if (bbc.teamAScore == "Scheduled" || bbc.teamAScore == "Fixture") matchingRss.teamAScore else bbc.teamAScore,
                            teamBScore = if (bbc.teamBScore == "Scheduled" || bbc.teamBScore == "Fixture") matchingRss.teamBScore else bbc.teamBScore,
                            statusTicker = if (bbc.statusTicker.contains("Teams will be announced", ignoreCase = true)) matchingRss.statusTicker else bbc.statusTicker,
                            startTimeLabel = "LIVE NOW"
                        )
                    } else bbc
                    result += merged
                } else {
                    result += bbc
                }
            }

            cricinfoMatches.forEach { rss ->
                val key = normalizeTeamPairKey(rss.teamAFull, rss.teamBFull)
                if (key !in consumedCricKeys && key !in bbcByPair) {
                    result += rss
                }
            }
            return result
        }

        private fun normalizeTeamPairKey(teamA: String, teamB: String): String {
            val a = teamA.lowercase().replace(Regex("[^a-z0-9]"), "")
            val b = teamB.lowercase().replace(Regex("[^a-z0-9]"), "")
            return if (a <= b) "${a}_$b" else "${b}_$a"
        }

        fun parseBbcCricketHtml(html: String): List<SportsMatchEntry> {
            val marker = "window.__INITIAL_DATA__=\""
            val startIdx = html.indexOf(marker)
            if (startIdx < 0) return emptyList()
            val literalStart = startIdx + marker.length
            val literalEnd = findJsStringLiteralEnd(html, literalStart)
            if (literalEnd <= literalStart) return emptyList()

            val escapedLiteral = html.substring(literalStart, literalEnd)
            val unescapedJson = unescapeJsStringLiteral(escapedLiteral)
            return parseBbcCricketInitialDataJson(unescapedJson)
        }

        private fun findJsStringLiteralEnd(text: String, fromIndex: Int): Int {
            var i = fromIndex
            while (i < text.length) {
                val ch = text[i]
                if (ch == '\\') {
                    i += 2
                } else if (ch == '"') {
                    return i
                } else {
                    i++
                }
            }
            return -1
        }

        fun unescapeJsStringLiteral(escaped: String): String {
            val sb = StringBuilder(escaped.length)
            var i = 0
            while (i < escaped.length) {
                val ch = escaped[i]
                if (ch == '\\' && i + 1 < escaped.length) {
                    val next = escaped[i + 1]
                    when (next) {
                        '"' -> { sb.append('"'); i += 2 }
                        '\\' -> { sb.append('\\'); i += 2 }
                        '/' -> { sb.append('/'); i += 2 }
                        'n' -> { sb.append('\n'); i += 2 }
                        'r' -> { sb.append('\r'); i += 2 }
                        't' -> { sb.append('\t'); i += 2 }
                        'u' -> {
                            if (i + 5 < escaped.length) {
                                val hex = escaped.substring(i + 2, i + 6)
                                val code = hex.toIntOrNull(16)
                                if (code != null) {
                                    sb.append(code.toChar())
                                    i += 6
                                } else {
                                    sb.append(ch); i++
                                }
                            } else {
                                sb.append(ch); i++
                            }
                        }
                        else -> { sb.append(next); i += 2 }
                    }
                } else {
                    sb.append(ch)
                    i++
                }
            }
            return sb.toString()
        }

        fun parseBbcCricketInitialDataJson(jsonText: String): List<SportsMatchEntry> {
            return try {
                val root = SimpleJson.parse(jsonText).asObj() ?: return emptyList()
                val dataMap = root.obj("data") ?: return emptyList()
                val fixturesObj = dataMap.entries
                    .firstOrNull { (k, _) -> k.startsWith("sport-data-scores-fixtures") }
                    ?.value.asObj()
                    ?.obj("data") ?: return emptyList()

                val eventGroups = fixturesObj.arr("eventGroups") ?: return emptyList()
                val parsed = mutableListOf<SportsMatchEntry>()

                for (rawGroup in eventGroups) {
                    val group = rawGroup.asObj() ?: continue
                    val secondaryGroups = group.arr("secondaryGroups") ?: continue
                    for (rawSec in secondaryGroups) {
                        val sec = rawSec.asObj() ?: continue
                        val events = sec.arr("events") ?: continue
                        for (rawEv in events) {
                            val ev = rawEv.asObj() ?: continue
                            val eventId = ev.str("id").ifBlank { "bbc_${parsed.size}" }
                            val participants = ev.obj("participants") ?: continue
                            val home = participants.obj("homeTeam") ?: continue
                            val away = participants.obj("awayTeam") ?: continue

                            val teamAFull = home.str("name").trim()
                            val teamBFull = away.str("name").trim()
                            if (teamAFull.isBlank() || teamBFull.isBlank()) continue
                            if (teamAFull.equals("null", true) || teamBFull.equals("null", true)) continue

                            val statusRaw = ev.str("status")
                            val hasActiveInnings = (home.arr("innings").orEmpty() + away.arr("innings").orEmpty())
                                .any { it.asObj()?.get("isLive") == true }
                            val status = when {
                                hasActiveInnings ||
                                    statusRaw.equals("InPlay", ignoreCase = true) ||
                                    statusRaw.equals("Live", ignoreCase = true) ||
                                    statusRaw.equals("InProgress", ignoreCase = true) -> MatchStatus.LIVE
                                statusRaw.equals("PostEvent", ignoreCase = true) ||
                                    statusRaw.equals("Result", ignoreCase = true) ||
                                    statusRaw.equals("Complete", ignoreCase = true) -> MatchStatus.FINAL
                                else -> MatchStatus.UPCOMING
                            }

                            val startIso = ev.str("startDateTime")
                            val startEpoch = parseIsoTimestampMillis(startIso)
                            val localSchedule = SportsCatalogRepository.formatLocalDateTimeLabel(startEpoch)
                            val startTimeLabel = when (status) {
                                MatchStatus.LIVE -> "LIVE NOW"
                                MatchStatus.FINAL -> "Result • $localSchedule"
                                MatchStatus.UPCOMING -> localSchedule
                            }

                            val aScore = formatBbcInnings(home) ?: when (status) {
                                MatchStatus.UPCOMING -> "Scheduled"
                                MatchStatus.LIVE -> "In Play"
                                MatchStatus.FINAL -> "Completed"
                            }
                            val bScore = formatBbcInnings(away) ?: when (status) {
                                MatchStatus.UPCOMING -> localSchedule
                                MatchStatus.LIVE -> "Yet to bat"
                                MatchStatus.FINAL -> "Completed"
                            }

                            val competition = ev.str("tournamentName")
                                .ifBlank { ev.str("eventGroupingLabel") }
                                .ifBlank { "International Cricket" }
                            val venue = ev.str("groundName")
                                .ifBlank { ev.str("groundShortName") }
                                .ifBlank { "Cricket Ground" }
                            val summaryText = ev.obj("matchSummary")?.str("resultString").orEmpty()
                                .ifBlank {
                                    when (status) {
                                        MatchStatus.LIVE -> "Live action at $venue"
                                        MatchStatus.FINAL -> "Match completed at $venue"
                                        MatchStatus.UPCOMING -> "Starts $localSchedule at $venue"
                                    }
                                }

                            val aShort = home.str("shortName").take(6).ifBlank { generateShortCode(teamAFull) }
                            val bShort = away.str("shortName").take(6).ifBlank { generateShortCode(teamBFull) }
                            val aLogo = lookupCricketTeamLogo(teamAFull)
                            val bLogo = lookupCricketTeamLogo(teamBFull)
                            val relativeUrl = ev.str("conciseViewScorecardLinkUrl")
                            val officialUrl = if (relativeUrl.startsWith("/")) {
                                "https://www.bbc.com$relativeUrl"
                            } else {
                                "https://www.bbc.com/sport/cricket/scores-fixtures"
                            }

                            parsed += SportsMatchEntry(
                                id = "bbc_cric_$eventId",
                                title = "$teamAFull vs $teamBFull",
                                competition = competition,
                                discipline = SportsDiscipline.CRICKET,
                                status = status,
                                venue = venue,
                                startTimeLabel = startTimeLabel,
                                startEpochMillis = startEpoch,
                                teamAShort = aShort,
                                teamAFull = teamAFull,
                                teamAScore = aScore,
                                teamALogoUrl = aLogo,
                                teamBShort = bShort,
                                teamBFull = teamBFull,
                                teamBScore = bScore,
                                teamBLogoUrl = bLogo,
                                bannerImageUrl = lookupCricketBanner(competition, venue),
                                broadcasterName = if (competition.contains("India", ignoreCase = true) ||
                                    teamAFull.contains("India", ignoreCase = true) ||
                                    teamBFull.contains("India", ignoreCase = true)
                                ) "JioHotstar / DD Sports" else "FanCode / Hotstar",
                                surfaceOrFormatLabel = "$competition • $venue",
                                isLiveFromApi = true,
                                statusTicker = summaryText,
                                viewersLabel = when (status) {
                                    MatchStatus.LIVE -> "LIVE CRICKET"
                                    MatchStatus.UPCOMING -> "SCHEDULED"
                                    MatchStatus.FINAL -> "FINAL"
                                },
                                accentHex = 0xFF2CE6FF,
                                secondaryHex = 0xFFE7C274,
                                highlightTags = listOf(status.label, "CRICKET"),
                                officialLegalUrl = officialUrl,
                                commentary = listOf(
                                    SportsCommentaryItem(
                                        id = "bbc_cm_$eventId",
                                        timestampLabel = startTimeLabel,
                                        headline = "$teamAFull vs $teamBFull",
                                        detail = summaryText,
                                        isHighlight = status == MatchStatus.LIVE
                                    )
                                )
                            )
                        }
                    }
                }
                parsed
            } catch (_: Exception) {
                emptyList()
            }
        }

        private fun formatBbcInnings(teamObj: Map<String, Any?>): String? {
            val inningsList = teamObj.arr("innings") ?: return null
            if (inningsList.isEmpty()) return null
            val formatted = inningsList.mapNotNull { raw ->
                val inn = raw.asObj() ?: return@mapNotNull null
                val runs = inn.str("runs").ifBlank { return@mapNotNull null }
                val wkts = inn.str("wickets")
                val overs = inn.str("overs")
                val star = if (inn["isLive"] == true) "*" else ""
                val score = if (wkts.isNotBlank()) "$runs/$wkts$star" else "$runs$star"
                if (overs.isNotBlank()) "$score ($overs)" else score
            }
            return formatted.takeIf { it.isNotEmpty() }?.joinToString(" & ")
        }

        fun parseCricinfoRssXml(xml: String): List<SportsMatchEntry> {
            val results = mutableListOf<SportsMatchEntry>()
            val itemRegex = Regex("<item>(.*?)</item>", RegexOption.DOT_MATCHES_ALL)
            val titleRegex = Regex("<title>(.*?)</title>", RegexOption.DOT_MATCHES_ALL)
            val descRegex = Regex("<description>(.*?)</description>", RegexOption.DOT_MATCHES_ALL)
            val linkRegex = Regex("<link>(.*?)</link>", RegexOption.DOT_MATCHES_ALL)
            val guidRegex = Regex("<guid>(.*?)</guid>", RegexOption.DOT_MATCHES_ALL)

            var idx = 0
            for (match in itemRegex.findAll(xml)) {
                val block = match.groupValues[1]
                val rawTitle = titleRegex.find(block)?.groupValues?.get(1)?.replace("&amp;", "&")?.trim().orEmpty()
                val rawDesc = descRegex.find(block)?.groupValues?.get(1)?.replace("&amp;", "&")?.trim().orEmpty()
                val rawLink = linkRegex.find(block)?.groupValues?.get(1)?.replace("&amp;", "&")?.trim().orEmpty()
                val guid = guidRegex.find(block)?.groupValues?.get(1)?.trim().orEmpty()

                if (rawTitle.isBlank() || rawTitle.equals("Cricinfo Live Scores", ignoreCase = true)) continue
                val parts = rawTitle.split(Regex("\\s+v\\s+"))
                if (parts.size < 2) continue

                val (teamAFull, scoreA) = extractTeamAndScore(parts[0])
                val (teamBFull, scoreB) = extractTeamAndScore(parts[1])

                val isLive = scoreA.contains("*") || scoreB.contains("*")
                val status = if (isLive) MatchStatus.LIVE else MatchStatus.UPCOMING
                val statusLabel = if (isLive) "LIVE • Cricinfo" else "Today • Cricinfo"

                val aShort = generateShortCode(teamAFull)
                val bShort = generateShortCode(teamBFull)
                val aLogo = lookupCricketTeamLogo(teamAFull)
                val bLogo = lookupCricketTeamLogo(teamBFull)

                val link = if (rawLink.startsWith("http://")) rawLink.replace("http://", "https://") else rawLink
                val idClean = guid.substringAfterLast("/").substringBefore(".").ifBlank { "rss_$idx" }

                results += SportsMatchEntry(
                    id = "cric_rss_$idClean",
                    title = "$teamAFull vs $teamBFull",
                    competition = "ESPNcricinfo Cricket Feed",
                    discipline = SportsDiscipline.CRICKET,
                    status = status,
                    venue = "Official Cricket Ground",
                    startTimeLabel = statusLabel,
                    startEpochMillis = null,
                    teamAShort = aShort,
                    teamAFull = teamAFull,
                    teamAScore = scoreA.ifBlank { if (isLive) "In Play" else "Scheduled" },
                    teamALogoUrl = aLogo,
                    teamBShort = bShort,
                    teamBFull = teamBFull,
                    teamBScore = scoreB.ifBlank { if (isLive) "In Play" else "Yet to start" },
                    teamBLogoUrl = bLogo,
                    bannerImageUrl = lookupCricketBanner(rawDesc.ifBlank { rawTitle }, ""),
                    broadcasterName = "JioHotstar / Cricinfo",
                    surfaceOrFormatLabel = "Live Cricket Feed",
                    isLiveFromApi = true,
                    statusTicker = rawDesc.ifBlank { rawTitle },
                    viewersLabel = if (isLive) "LIVE CRICKET" else "TODAY",
                    accentHex = 0xFF2CE6FF,
                    secondaryHex = 0xFFE7C274,
                    isHeroFeatured = idx < 4,
                    highlightTags = listOf(status.label, "CRICKET"),
                    officialLegalUrl = link.ifBlank { "https://www.espncricinfo.com/" },
                    commentary = listOf(
                        SportsCommentaryItem(
                            id = "cric_c_$idx",
                            timestampLabel = if (isLive) "LIVE NOW" else "TODAY",
                            headline = "$teamAFull vs $teamBFull",
                            detail = rawTitle,
                            isHighlight = isLive
                        )
                    )
                )
                idx++
            }
            return results
        }

        fun extractTeamAndScore(input: String): Pair<String, String> {
            val trimmed = input.trim()
            val firstDigitIndex = trimmed.indexOfFirst { it.isDigit() }
            return if (firstDigitIndex > 0) {
                val team = trimmed.substring(0, firstDigitIndex).trim()
                val score = trimmed.substring(firstDigitIndex).trim()
                team to score
            } else {
                trimmed to ""
            }
        }

        fun generateShortCode(team: String): String {
            val words = team.split(" ").filter { it.isNotBlank() }
            return when {
                words.size >= 3 -> "${words[0].take(1)}${words[1].take(1)}${words[2].take(1)}".uppercase()
                words.size == 2 -> "${words[0].take(2)}${words[1].take(1)}".uppercase()
                team.length >= 3 -> team.take(3).uppercase()
                else -> team.uppercase()
            }
        }

        fun lookupCricketTeamLogo(teamName: String): String {
            val lower = teamName.lowercase()
            return when {
                "india" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/ind.png"
                "australia" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/aus.png"
                "new zealand" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/nzl.png"
                "south africa" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/sa.png"
                "england" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/eng.png"
                "pakistan" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/pak.png"
                "sri lanka" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/sl.png"
                "west indies" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/wi.png"
                "afghanistan" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/afg.png"
                "bangladesh" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/ban.png"
                "nepal" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/nep.png"
                "canada" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/can.png"
                "united arab emirates" in lower || "uae" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/uae.png"
                "ireland" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/ire.png"
                "zimbabwe" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/zim.png"
                "scotland" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/sco.png"
                "netherlands" in lower -> "https://a.espncdn.com/i/teamlogos/countries/500/ned.png"
                "dubai" in lower -> "https://a.espncdn.com/i/teamlogos/cricket/500/335978.png"
                "abu dhabi" in lower || "kolkata" in lower -> "https://a.espncdn.com/i/teamlogos/cricket/500/335974.png"
                "mumbai" in lower -> "https://a.espncdn.com/i/teamlogos/cricket/500/335978.png"
                "chennai" in lower -> "https://a.espncdn.com/i/teamlogos/cricket/500/335974.png"
                "bengaluru" in lower || "bangalore" in lower -> "https://a.espncdn.com/i/teamlogos/cricket/500/335970.png"
                else -> "https://a.espncdn.com/i/teamlogos/leagues/500/icc.png"
            }
        }

        private fun lookupCricketBanner(competition: String, venue: String): String {
            return when {
                venue.contains("Wankhede", true) || venue.contains("Mumbai", true) ->
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Narendra_Modi_Stadium_view_from_the_gallery.jpg/960px-Narendra_Modi_Stadium_view_from_the_gallery.jpg"
                else ->
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Narendra_Modi_Stadium_view_from_the_gallery.jpg/960px-Narendra_Modi_Stadium_view_from_the_gallery.jpg"
            }
        }

        fun extractEspnCalendarDateRanges(
            jsonText: String,
            nowMillis: Long = System.currentTimeMillis(),
            maxEvents: Int = 5
        ): List<String> {
            return try {
                val root = SimpleJson.parse(jsonText).asObj() ?: return emptyList()
                val calendar = root.arr("leagues")?.firstObj()?.arr("calendar") ?: return emptyList()
                val ymdFmt = SimpleDateFormat("yyyyMMdd", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val threshold = nowMillis - 12L * 3600_000L

                calendar.mapNotNull { rawItem ->
                    val item = rawItem.asObj() ?: return@mapNotNull null
                    val startEpoch = parseIsoTimestampMillis(item.str("startDate")) ?: return@mapNotNull null
                    val endEpoch = parseIsoTimestampMillis(item.str("endDate")) ?: (startEpoch + 86_400_000L)
                    if (endEpoch < threshold) return@mapNotNull null
                    val fromStr = ymdFmt.format(Date(startEpoch - 86_400_000L))
                    val toStr = ymdFmt.format(Date(endEpoch + 86_400_000L))
                    "$fromStr-$toStr"
                }.distinct().take(maxEvents)
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun parseEspnScoreboardJson(
            jsonText: String,
            discipline: SportsDiscipline,
            defaultCompetition: String
        ): List<SportsMatchEntry> {
            return try {
                val root = SimpleJson.parse(jsonText).asObj() ?: return emptyList()
                val leagueObj = root.arr("leagues").firstObj()
                val leagueName = leagueObj?.str("name")?.takeIf { it.isNotBlank() } ?: defaultCompetition
                val leagueLogo = leagueObj?.arr("logos")?.firstObj()?.str("href").orEmpty()
                val events = root.arr("events") ?: return emptyList()

                val parsed = mutableListOf<SportsMatchEntry>()
                events.forEachIndexed { i, rawEvent ->
                    val event = rawEvent.asObj() ?: return@forEachIndexed
                    val eventId = event.str("id").ifBlank { "espn_$i" }
                    val eventName = event.str("name").ifBlank { event.str("shortName") }
                    val competitions = event.arr("competitions") ?: return@forEachIndexed
                    // ESPN UFC orders prelims first and Main Event last
                    val mainComp = competitions.lastObj() ?: return@forEachIndexed

                    val dateIso = mainComp.str("date").ifBlank { event.str("date") }
                    val startEpoch = parseIsoTimestampMillis(dateIso)

                    val statusObj = mainComp.obj("status") ?: event.obj("status")
                    val statusType = statusObj?.obj("type")
                    val stateRaw = statusType?.str("state").orEmpty().lowercase()
                    val status = when (stateRaw) {
                        "in" -> MatchStatus.LIVE
                        "post" -> MatchStatus.FINAL
                        else -> MatchStatus.UPCOMING
                    }

                    val localSchedule = SportsCatalogRepository.formatLocalDateTimeLabel(startEpoch)
                    val statusDetail = statusType?.str("shortDetail")
                        ?.takeIf { it.isNotBlank() && !it.equals("Scheduled", ignoreCase = true) }
                        ?: localSchedule

                    val competitors = mainComp.arr("competitors") ?: return@forEachIndexed
                    if (competitors.size < 2) return@forEachIndexed
                    val compA = competitors[0].asObj() ?: return@forEachIndexed
                    val compB = competitors[1].asObj() ?: return@forEachIndexed

                    val (aShort, aFull, aScore, aLogo) = extractCompetitor(compA, discipline, status)
                    val (bShort, bFull, bScore, bLogo) = extractCompetitor(compB, discipline, status)

                    val venueObj = mainComp.obj("venue")
                    val venueName = listOfNotNull(
                        venueObj?.str("fullName")?.takeIf { it.isNotBlank() },
                        venueObj?.obj("address")?.str("city")?.takeIf { it.isNotBlank() }
                    ).joinToString(", ").ifBlank { "UFC Apex / Official Arena" }

                    val broadcastName = mainComp.arr("broadcasts")
                        ?.firstObj()
                        ?.arr("names")
                        ?.firstOrNull() as? String
                        ?: "Sony LIV / UFC Fight Pass"

                    val headlineText = when (status) {
                        MatchStatus.LIVE -> "LIVE Fight Night • ${eventName.ifBlank { leagueName }}"
                        MatchStatus.FINAL -> "Result • ${statusType?.str("description").orEmpty().ifBlank { "Final" }}"
                        MatchStatus.UPCOMING -> "Fight Card starts $localSchedule • ${competitions.size} Bouts"
                    }

                    val banner = extractEventImageUrl(event, mainComp).ifBlank {
                        leagueLogo.takeIf { it.startsWith("https://") }
                            ?: "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f8/T-Mobile_Arena_in_Las_Vegas.jpg/960px-T-Mobile_Arena_in_Las_Vegas.jpg"
                    }

                    val officialLink = event.arr("links")
                        ?.firstObj()
                        ?.str("href")
                        ?.takeIf { it.startsWith("https://") }
                        ?: "https://www.ufc.com/events"

                    val bouts = mutableListOf<UfcFightCardRow>()
                    competitions.reversed().take(6).forEachIndexed { bIdx, rawBComp ->
                        val bComp = rawBComp.asObj() ?: return@forEachIndexed
                        val cs = bComp.arr("competitors") ?: return@forEachIndexed
                        if (cs.size >= 2) {
                            val f1 = cs[0].asObj()?.obj("athlete")?.str("displayName").orEmpty()
                            val f2 = cs[1].asObj()?.obj("athlete")?.str("displayName").orEmpty()
                            val wc = bComp.obj("type")?.str("abbreviation").orEmpty().ifBlank { "Main Card" }
                            val boutEpoch = parseIsoTimestampMillis(bComp.str("date"))
                            val boutWhen = if (boutEpoch != null) {
                                SportsCatalogRepository.formatLocalDateTimeLabel(boutEpoch)
                            } else {
                                bComp.obj("status")?.obj("type")?.str("shortDetail").orEmpty().ifBlank { "Scheduled" }
                            }
                            if (f1.isNotBlank() && f2.isNotBlank()) {
                                bouts += UfcFightCardRow(
                                    slotLabel = when (bIdx) {
                                        0 -> "Main Event"
                                        1 -> "Co-Main Event"
                                        else -> "Fight ${bIdx + 1}"
                                    },
                                    matchup = "$f1 vs $f2",
                                    weightClass = wc,
                                    statusNote = boutWhen
                                )
                            }
                        }
                    }

                    val weightClass = mainComp.obj("type")?.str("abbreviation").orEmpty().ifBlank { "Main Event" }
                    val roundNum = statusObj?.intVal("period", 1)?.coerceAtLeast(1) ?: 1
                    val ufcDetail = UfcBoutDetail(
                        eventTitle = eventName.ifBlank { leagueName },
                        weightClass = weightClass,
                        roundCurrent = roundNum,
                        totalRounds = 5,
                        clockSecondsRemaining = 300,
                        isTitleBout = eventName.contains("UFC 3", ignoreCase = true),
                        redCorner = FighterProfile(aFull, "Red Corner", "UFC", aScore, "-", "-", "MMA", 0, 0, 0, "-", 0, 0, 0),
                        blueCorner = FighterProfile(bFull, "Blue Corner", "UFC", bScore, "-", "-", "MMA", 0, 0, 0, "-", 0, 0, 0),
                        fightCard = bouts
                    )

                    parsed += SportsMatchEntry(
                        id = "ufc_espn_$eventId",
                        title = "$aFull vs $bFull",
                        competition = eventName.ifBlank { leagueName },
                        discipline = discipline,
                        status = status,
                        venue = venueName,
                        startTimeLabel = when (status) {
                            MatchStatus.LIVE -> "LIVE • $statusDetail"
                            MatchStatus.FINAL -> "Final • $localSchedule"
                            MatchStatus.UPCOMING -> localSchedule
                        },
                        startEpochMillis = startEpoch,
                        teamAShort = aShort,
                        teamAFull = aFull,
                        teamAScore = aScore,
                        teamALogoUrl = aLogo,
                        teamBShort = bShort,
                        teamBFull = bFull,
                        teamBScore = bScore,
                        teamBLogoUrl = bLogo,
                        bannerImageUrl = banner,
                        broadcasterName = broadcastName,
                        surfaceOrFormatLabel = "$weightClass • ${competitions.size} Bouts on Card",
                        isLiveFromApi = true,
                        statusTicker = headlineText,
                        viewersLabel = when (status) {
                            MatchStatus.LIVE -> "LIVE OCTAGON"
                            MatchStatus.UPCOMING -> "UPCOMING CARD"
                            MatchStatus.FINAL -> "COMPLETED"
                        },
                        accentHex = 0xFFFF5C7A,
                        secondaryHex = 0xFF2CE6FF,
                        isHeroFeatured = parsed.size < 4,
                        highlightTags = listOf(status.label, weightClass),
                        officialLegalUrl = officialLink,
                        ufcBoutDetail = ufcDetail,
                        commentary = listOf(
                            SportsCommentaryItem(
                                id = "api_c_${eventId}_1",
                                timestampLabel = localSchedule,
                                headline = eventName.ifBlank { "$aFull vs $bFull" },
                                detail = "$aFull (${aScore}) vs $bFull (${bScore}) • $venueName • Watch on Sony LIV / UFC Fight Pass.",
                                isHighlight = status == MatchStatus.LIVE
                            )
                        )
                    )
                }
                parsed
            } catch (_: Exception) {
                emptyList()
            }
        }

        private data class CompetitorTuple(
            val short: String,
            val full: String,
            val score: String,
            val logoUrl: String
        )

        private fun extractCompetitor(
            comp: Map<String, Any?>,
            discipline: SportsDiscipline,
            status: MatchStatus
        ): CompetitorTuple {
            val athlete = comp.obj("athlete") ?: emptyMap()
            val fullName = athlete.str("displayName").ifBlank { "Fighter" }
            val shortCode = fullName.split(" ").lastOrNull()?.take(4)?.uppercase() ?: "UFC"
            val record = comp.arr("records")?.firstObj()?.str("summary").orEmpty()
            val explicitHeadshot = athlete.obj("headshot")?.str("href").orEmpty()
            val athleteOrCompId = athlete.str("id").ifBlank { comp.str("id") }
            val constructedHeadshot = if (athleteOrCompId.isNotBlank() && athleteOrCompId.all { it.isDigit() }) {
                "https://a.espncdn.com/i/headshots/mma/players/full/$athleteOrCompId.png"
            } else ""
            val flag = athlete.obj("flag")?.str("href").orEmpty()

            val logo = explicitHeadshot.takeIf { it.startsWith("https://") }
                ?: constructedHeadshot.takeIf { it.startsWith("https://") }
                ?: flag.takeIf { it.startsWith("https://") }
                ?: "https://a.espncdn.com/i/teamlogos/leagues/500/ufc.png"

            val score = when {
                status == MatchStatus.LIVE -> record.ifBlank { "In Octagon" }
                record.isNotBlank() -> "Record: $record"
                else -> "Main Card"
            }
            return CompetitorTuple(shortCode, fullName, score, logo)
        }

        private fun extractEventImageUrl(event: Map<String, Any?>, comp: Map<String, Any?>): String {
            val fromEvent = event.arr("images")?.firstObj()?.str("url").orEmpty()
            if (fromEvent.startsWith("https://")) return fromEvent
            val fromGeo = comp.arr("geoBroadcasts")?.firstObj()?.obj("media")?.str("logo").orEmpty()
            return if (fromGeo.startsWith("https://")) fromGeo else ""
        }

        fun parseIsoTimestampMillis(iso: String): Long? {
            if (iso.isBlank()) return null
            val patterns = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm'Z'"
            )
            for (pattern in patterns) {
                try {
                    val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                    val parsed = sdf.parse(iso)
                    if (parsed != null) return parsed.time
                } catch (_: Exception) {
                }
            }
            return null
        }

        @Suppress("UNCHECKED_CAST")
        private fun Any?.asObj(): Map<String, Any?>? = this as? Map<String, Any?>

        @Suppress("UNCHECKED_CAST")
        private fun Map<String, Any?>.obj(key: String): Map<String, Any?>? = this[key] as? Map<String, Any?>

        @Suppress("UNCHECKED_CAST")
        private fun Map<String, Any?>.arr(key: String): List<Any?>? = this[key] as? List<Any?>

        @Suppress("UNCHECKED_CAST")
        private fun List<Any?>?.firstObj(): Map<String, Any?>? = this?.firstOrNull() as? Map<String, Any?>

        @Suppress("UNCHECKED_CAST")
        private fun List<Any?>?.lastObj(): Map<String, Any?>? = this?.lastOrNull() as? Map<String, Any?>

        private fun Map<String, Any?>.str(key: String): String = (this[key] as? String).orEmpty()

        private fun Map<String, Any?>.intVal(key: String, default: Int): Int =
            (this[key] as? Number)?.toInt() ?: default

        fun buildHypeFcDubaiEvent(
            nowMillis: Long = System.currentTimeMillis()
        ): SportsMatchEntry {
            val startEpoch = parseIsoTimestampMillis("2026-12-14T15:30:00Z") ?: 1797262200000L
            val endEpoch = startEpoch + 5L * 3600_000L // 20:30Z event window
            val status = when {
                nowMillis < startEpoch -> MatchStatus.UPCOMING
                nowMillis <= endEpoch -> MatchStatus.LIVE
                else -> MatchStatus.FINAL
            }
            val localKickoff = SportsCatalogRepository.formatLocalDateTimeLabel(startEpoch, nowMillis)
            val startTimeLabel = when (status) {
                MatchStatus.LIVE -> "LIVE NOW • $localKickoff"
                MatchStatus.FINAL -> "Completed • $localKickoff"
                MatchStatus.UPCOMING -> localKickoff
            }
            val indPakCardLabel = SportsCatalogRepository.formatLocalDateTimeLabel(
                startEpoch + 90L * 60_000L, // Main card ~1.5h after card start (~10:30 PM IST)
                nowMillis
            )

            val fightCard = listOf(
                UfcFightCardRow(
                    slotLabel = "India vs Pakistan Feature",
                    matchup = "Owais Yaqoob (IND) vs Rizwan Ali (PAK)",
                    weightClass = "154 lbs • 10m Submission Grappling",
                    statusNote = if (status == MatchStatus.LIVE) "W.tv Live • $indPakCardLabel" else indPakCardLabel
                ),
                UfcFightCardRow(
                    slotLabel = "Main Event",
                    matchup = "Arman Tsarukyan vs Bykov",
                    weightClass = "Hype Fighting Championship",
                    statusNote = "W.tv Live • Main Event"
                ),
                UfcFightCardRow(
                    slotLabel = "Co-Feature",
                    matchup = "Ali Heybo vs David",
                    weightClass = "Hype FC Main Card",
                    statusNote = "La Perle Dubai"
                )
            )

            return SportsMatchEntry(
                id = "hype_fc_dubai_20261214",
                title = "Owais Yaqoob vs Rizwan Ali",
                competition = "Hype Fighting (Hype FC) • Dubai",
                discipline = SportsDiscipline.UFC,
                status = status,
                venue = "La Perle / Al Habtoor City, Dubai",
                startTimeLabel = startTimeLabel,
                startEpochMillis = startEpoch,
                teamAShort = "IND",
                teamAFull = "Owais Yaqoob (IND)",
                teamAScore = "6-1 MMA • Pulwama",
                teamALogoUrl = "https://a.espncdn.com/i/teamlogos/countries/500/ind.png",
                teamBShort = "PAK",
                teamBFull = "Rizwan Ali (PAK)",
                teamBScore = "11-1 MMA • Grappling",
                teamBLogoUrl = "https://a.espncdn.com/i/teamlogos/countries/500/pak.png",
                bannerImageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e6/Dubai_Marina_Skyline.jpg/960px-Dubai_Marina_Skyline.jpg",
                broadcasterName = "W.tv Live",
                surfaceOrFormatLabel = "Submission-Only Grappling (Not UFC) • 154 lbs / 70 kg",
                isLiveFromApi = true,
                statusTicker = when (status) {
                    MatchStatus.LIVE -> "LIVE ON W.TV • Hype FC Dubai (7:30 PM GST / 9:00 PM IST)"
                    MatchStatus.FINAL -> "Completed • Full Event Replay on W.tv"
                    MatchStatus.UPCOMING -> "Exclusive Live on W.tv • Card $localKickoff • IND vs PAK $indPakCardLabel"
                },
                viewersLabel = "LIVE ON W.TV",
                accentHex = if (status == MatchStatus.LIVE) 0xFFFF3B5C else 0xFF24E38B,
                secondaryHex = 0xFFE7C274,
                isHeroFeatured = true,
                highlightTags = listOf("LIVE ON W.TV", "HYPE FC", "IND vs PAK"),
                officialLegalUrl = WTV_HYPE_FC_URL,
                inAppStreamUrl = null,
                ufcBoutDetail = UfcBoutDetail(
                    eventTitle = "Hype Fighting Championship • Dubai",
                    weightClass = "Lightweight Grappling • 154 lbs (70 kg)",
                    roundCurrent = 1,
                    totalRounds = 1,
                    clockSecondsRemaining = 600,
                    isTitleBout = false,
                    redCorner = FighterProfile(
                        name = "Owais Yaqoob",
                        nickname = "\"Lion of Kashmir\" • Pulwama",
                        countryCode = "IND",
                        record = "6-1-0",
                        height = "-",
                        reach = "-",
                        stance = "Submission Grappling",
                        significantStrikesLanded = 0,
                        significantStrikesAttempted = 0,
                        takedownsLanded = 0,
                        controlTimeLabel = "10:00 Cap",
                        headStrikePct = 0,
                        bodyStrikePct = 0,
                        legStrikePct = 0
                    ),
                    blueCorner = FighterProfile(
                        name = "Rizwan Ali",
                        nickname = "\"Pakido Warrior\" • 5-0 vs IND",
                        countryCode = "PAK",
                        record = "11-1-0",
                        height = "-",
                        reach = "-",
                        stance = "Submission Grappling",
                        significantStrikesLanded = 0,
                        significantStrikesAttempted = 0,
                        takedownsLanded = 0,
                        controlTimeLabel = "10:00 Cap",
                        headStrikePct = 0,
                        bodyStrikePct = 0,
                        legStrikePct = 0
                    ),
                    fightCard = fightCard
                ),
                commentary = listOf(
                    SportsCommentaryItem(
                        id = "hype_wtv_1",
                        timestampLabel = localKickoff,
                        headline = "Stream Exclusive Live on W.tv (Works in India)",
                        detail = "Hype Fighting Championship Dubai is streaming exclusively on official partner W.tv (accessible in India, whereas DAZN is geo-restricted in India). Main card starts 7:30 PM GST / 9:00 PM IST.",
                        isHighlight = true
                    ),
                    SportsCommentaryItem(
                        id = "hype_wtv_2",
                        timestampLabel = "HYPE FC",
                        headline = "Hype Fighting Promotion (Not UFC) • Match Rules",
                        detail = "Owais Yaqoob (Pulwama, Kashmir, India) vs Rizwan Ali (Pakistan) in a 10-minute submission-only grappling bout at 154 lbs (no strikes) at La Perle / Al Habtoor City, Dubai.",
                        isHighlight = false
                    )
                )
            )
        }
    }
}
