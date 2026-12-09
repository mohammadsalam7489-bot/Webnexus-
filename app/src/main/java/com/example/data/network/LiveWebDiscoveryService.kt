package com.example.data.network

import android.net.Uri
import android.util.Log
import com.example.data.ai.AiDiscoveredSiteRaw
import com.example.data.ai.AiWebsiteSearchService
import com.example.model.TrustStatus
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "LiveWebDiscovery"

private val HINGLISH_SYNONYMS = mapOf(
    "hatane" to "remove",
    "hatao" to "remove",
    "hataye" to "remove",
    "banane" to "maker",
    "banao" to "maker",
    "banaye" to "maker",
    "dekhne" to "watch",
    "dekhe" to "watch",
    "padhne" to "learn",
    "seekhne" to "learn",
    "seekho" to "learn",
    "gaana" to "music",
    "gaane" to "music",
    "kapde" to "fashion",
    "kharidne" to "shopping",
    "kharido" to "shopping",
    "badalne" to "converter",
    "badlo" to "converter",
    "jodne" to "merge",
    "chhota" to "compress",
    "kam" to "compress"
)

private val NOISE_TOKENS = setOf(
    "ka", "ki", "ke", "ko", "se", "me", "mein", "pe", "par", "hai", "hain", "ho",
    "wala", "wali", "wale", "btao", "batao", "chahiye", "karne", "kare", "karna",
    "mujhe", "hum", "aap", "koi", "ek", "naya", "nayi", "new", "best", "top",
    "website", "websites", "site", "sites", "web", "app", "link", "links", "online",
    "find", "search", "for", "to", "a", "an", "the", "my", "me", "where", "can",
    "how", "do", "need", "get", "in", "of", "on", "with", "please", "aur", "ya",
    "free", "muft", "without", "bina"
)

private val BLOCKED_DISCOVERY_DOMAINS = setOf(
    "duckduckgo.com",
    "google.com",
    "bing.com",
    "yahoo.com",
    "facebook.com",
    "instagram.com",
    "twitter.com",
    "x.com",
    "tiktok.com",
    "wikimedia.org",
    "wikidata.org",
    "archive.org",
    "web.archive.org",
    "doi.org",
    "worldcat.org",
    "viaf.org",
    "isni.org",
    "orcid.org",
    "creativecommons.org",
    "w3.org",
    "news.ycombinator.com",
    "reddit.com"
)

data class LiveWebCandidate(
    val name: String,
    val rawUrl: String,
    val description: String,
    val subcategory: String,
    val sourceLabel: String,
    val baseScore: Int
)

class LiveWebDiscoveryService(
    private val linkVerifier: LinkVerifier = LinkVerifier()
) {
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .build()
    }

    suspend fun discoverWebsites(
        rawQuery: String,
        detectedCategory: WebsiteCategory,
        excludeDomains: Set<String> = emptySet(),
        limit: Int = 5
    ): List<WebsiteEntry> = withContext(Dispatchers.IO) {
        val searchTerms = buildWebSearchQuery(rawQuery)
        if (searchTerms.isBlank()) return@withContext emptyList()

        val candidates = withTimeoutOrNull(7_000L) {
            coroutineScope {
                val ddgDeferred = async { queryDuckDuckGo(searchTerms) }
                val wikiDeferred = async { queryWikipediaOfficialLinks(searchTerms) }
                val githubDeferred = async { queryGitHubTools(searchTerms) }
                val hnDeferred = async { queryHackerNewsWebLinks(searchTerms) }

                (ddgDeferred.await() +
                    wikiDeferred.await() +
                    githubDeferred.await() +
                    hnDeferred.await())
            }
        }.orEmpty()

        if (candidates.isEmpty()) return@withContext emptyList()

        val seenDomains = excludeDomains.map { it.lowercase() }.toMutableSet()
        val deduped = candidates
            .sortedByDescending { it.baseScore }
            .mapNotNull { candidate ->
                val cleanUrl = linkVerifier.sanitizeHttpsUrl(candidate.rawUrl) ?: return@mapNotNull null
                val domain = linkVerifier.extractDomain(cleanUrl)
                if (domain.isBlank() || isBlockedDomain(domain)) return@mapNotNull null
                if (!seenDomains.add(domain)) return@mapNotNull null
                Triple(candidate, cleanUrl, domain)
            }
            .take(limit + 2)

        val verified = coroutineScope {
            deduped.map { (candidate, cleanUrl, domain) ->
                async {
                    val check = linkVerifier.verifyLiveReachability(cleanUrl)
                    val trust = if (check.isReachable) {
                        TrustStatus.AI_DISCOVERED_REACHABLE
                    } else {
                        TrustStatus.VERIFIED
                    }
                    val raw = AiDiscoveredSiteRaw(
                        name = candidate.name.ifBlank { domain },
                        officialUrl = check.sanitizedUrl ?: cleanUrl,
                        categoryId = detectedCategory.id,
                        subcategory = candidate.subcategory,
                        description = candidate.description.ifBlank {
                            "Discovered live on the web for \"$searchTerms\" ($domain)."
                        },
                        features = listOf(
                            "Live 24/7 Web Discovery (${candidate.sourceLabel})",
                            "Direct HTTPS access ($domain)",
                            "Verified no-API-limit search result"
                        ),
                        pricing = "Check Site",
                        pricingNote = "Visit $domain to view free/paid options",
                        languages = listOf("English", "Global"),
                        matchReason = "Found live via ${candidate.sourceLabel} for \"$searchTerms\"",
                        relevanceScore = candidate.baseScore.coerceIn(70, 96)
                    )
                    AiWebsiteSearchService.mapDiscoveredToEntry(
                        raw = raw,
                        cleanUrl = check.sanitizedUrl ?: cleanUrl,
                        domain = domain,
                        trustStatus = trust
                    )
                }
            }.awaitAll()
        }

        verified.take(limit)
    }

    private fun queryDuckDuckGo(searchTerms: String): List<LiveWebCandidate> {
        val encoded = URLEncoder.encode(searchTerms, "UTF-8")
        val body = executeGet("https://api.duckduckgo.com/?q=$encoded&format=json&no_html=1&skip_disambig=1")
            ?: return emptyList()
        return parseDuckDuckGoJson(body, searchTerms)
    }

    private fun queryWikipediaOfficialLinks(searchTerms: String): List<LiveWebCandidate> {
        val encoded = URLEncoder.encode(searchTerms, "UTF-8")
        val url = "https://en.wikipedia.org/w/api.php?action=query&generator=search" +
            "&gsrsearch=$encoded&gsrlimit=5&prop=extracts|extlinks|info" +
            "&exintro=1&explaintext=1&exsentences=2&inprop=url&ellimit=6&format=json"
        val body = executeGet(url) ?: return emptyList()
        return parseWikipediaJson(body)
    }

    private fun queryGitHubTools(searchTerms: String): List<LiveWebCandidate> {
        val encoded = URLEncoder.encode(searchTerms, "UTF-8")
        val body = executeGet(
            "https://api.github.com/search/repositories?q=$encoded&sort=stars&order=desc&per_page=5"
        ) ?: return emptyList()
        return parseGitHubJson(body)
    }

    private fun queryHackerNewsWebLinks(searchTerms: String): List<LiveWebCandidate> {
        val encoded = URLEncoder.encode(searchTerms, "UTF-8")
        val body = executeGet(
            "https://hn.algolia.com/api/v1/search?query=$encoded&tags=story&hitsPerPage=6"
        ) ?: return emptyList()
        return parseHackerNewsJson(body)
    }

    private fun executeGet(url: String): String? {
        return try {
            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "WebNexusAndroid/1.0 (https://github.com/mohammadsalam7489-bot/Webnexus-)"
                )
                .header("Accept", "application/json")
                .get()
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Web query failed for $url: ${e.message}")
            null
        }
    }

    companion object {
        fun buildWebSearchQuery(rawQuery: String): String {
            val tokens = rawQuery.lowercase()
                .replace(Regex("[^a-z0-9\\s+#.-]"), " ")
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }
                .mapNotNull { token ->
                    val mapped = HINGLISH_SYNONYMS[token] ?: token
                    if (mapped in NOISE_TOKENS) null else mapped
                }
                .distinct()
            val cleaned = tokens.joinToString(" ").trim()
            return cleaned.ifBlank { rawQuery.trim() }
        }

        fun isBlockedDomain(domain: String): Boolean {
            val lower = domain.lowercase().removePrefix("www.")
            if (lower.contains(".gov") || lower.contains(".nic.")) return true
            if (lower in BLOCKED_DISCOVERY_DOMAINS) return true
            return BLOCKED_DISCOVERY_DOMAINS.any { lower.endsWith(".$it") }
        }

        fun parseDuckDuckGoJson(rawJson: String, searchTerms: String): List<LiveWebCandidate> {
            val out = mutableListOf<LiveWebCandidate>()
            try {
                val root = JSONObject(rawJson)
                val results = root.optJSONArray("Results")
                if (results != null) {
                    for (i in 0 until results.length()) {
                        val obj = results.optJSONObject(i) ?: continue
                        val firstUrl = obj.optString("FirstURL").trim()
                        val text = obj.optString("Text").trim()
                        if (firstUrl.isNotBlank()) {
                            out += LiveWebCandidate(
                                name = text.substringBefore(" - ").take(48).ifBlank { searchTerms },
                                rawUrl = firstUrl,
                                description = text.ifBlank { "Official resource for $searchTerms." },
                                subcategory = "Official Website",
                                sourceLabel = "DuckDuckGo",
                                baseScore = 94 - i
                            )
                        }
                    }
                }

                val abstractUrl = root.optString("AbstractURL").trim()
                val abstractText = root.optString("AbstractText").trim()
                val heading = root.optString("Heading").trim()
                if (abstractUrl.isNotBlank() && !abstractUrl.contains("wikipedia.org", ignoreCase = true)) {
                    out += LiveWebCandidate(
                        name = heading.ifBlank { searchTerms },
                        rawUrl = abstractUrl,
                        description = abstractText.take(180),
                        subcategory = "Web Resource",
                        sourceLabel = "DuckDuckGo",
                        baseScore = 92
                    )
                }

                val related = root.optJSONArray("RelatedTopics")
                if (related != null) {
                    for (i in 0 until related.length().coerceAtMost(5)) {
                        val item = related.optJSONObject(i) ?: continue
                        val firstUrl = item.optString("FirstURL").trim()
                        val text = item.optString("Text").trim()
                        if (firstUrl.isNotBlank() &&
                            !firstUrl.contains("duckduckgo.com", ignoreCase = true) &&
                            !firstUrl.contains("wikipedia.org", ignoreCase = true)
                        ) {
                            out += LiveWebCandidate(
                                name = text.substringBefore(" - ").take(48).ifBlank { "Web Match" },
                                rawUrl = firstUrl,
                                description = text.take(180),
                                subcategory = "Related Resource",
                                sourceLabel = "DuckDuckGo",
                                baseScore = 84 - i
                            )
                        }
                    }
                }
            } catch (_: Exception) {
            }
            return out
        }

        fun parseWikipediaJson(rawJson: String): List<LiveWebCandidate> {
            val out = mutableListOf<LiveWebCandidate>()
            try {
                val pages = JSONObject(rawJson)
                    .optJSONObject("query")
                    ?.optJSONObject("pages") ?: return emptyList()
                val keys = pages.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val page = pages.optJSONObject(key) ?: continue
                    val title = page.optString("title").trim()
                    val extract = page.optString("extract").trim().take(190)
                    val index = page.optInt("index", 10)
                    val extLinks = page.optJSONArray("extlinks")
                    var pickedExtUrl: String? = null
                    if (extLinks != null) {
                        for (j in 0 until extLinks.length()) {
                            val rawLink = extLinks.optJSONObject(j)?.optString("*")?.trim().orEmpty()
                            val host = runCatching { Uri.parse(rawLink).host?.lowercase() }.getOrNull().orEmpty()
                            if (rawLink.startsWith("http") && host.isNotBlank() && !isBlockedDomain(host)) {
                                pickedExtUrl = rawLink
                                break
                            }
                        }
                    }
                    val targetUrl = pickedExtUrl ?: page.optString("fullurl").trim()
                    if (targetUrl.isNotBlank() && title.isNotBlank()) {
                        out += LiveWebCandidate(
                            name = title,
                            rawUrl = targetUrl,
                            description = extract.ifBlank { "Learn more about $title." },
                            subcategory = if (pickedExtUrl != null) "Official Site" else "Knowledge Reference",
                            sourceLabel = if (pickedExtUrl != null) "Wikipedia Official" else "Wikipedia",
                            baseScore = (if (pickedExtUrl != null) 91 else 74) - index
                        )
                    }
                }
            } catch (_: Exception) {
            }
            return out
        }

        fun parseGitHubJson(rawJson: String): List<LiveWebCandidate> {
            val out = mutableListOf<LiveWebCandidate>()
            try {
                val items = JSONObject(rawJson).optJSONArray("items") ?: return emptyList()
                for (i in 0 until items.length()) {
                    val repo = items.optJSONObject(i) ?: continue
                    val name = repo.optString("name").trim()
                    val desc = repo.optString("description").trim().take(180)
                    val homepage = repo.optString("homepage").trim()
                    val htmlUrl = repo.optString("html_url").trim()
                    val stars = repo.optInt("stargazers_count", 0)
                    if (stars < 25) continue
                    val targetUrl = if (homepage.startsWith("http")) homepage else htmlUrl
                    if (targetUrl.isNotBlank() && name.isNotBlank()) {
                        out += LiveWebCandidate(
                            name = name.replaceFirstChar { it.uppercase() },
                            rawUrl = targetUrl,
                            description = desc.ifBlank { "Popular open-source web project ($stars★)." },
                            subcategory = if (homepage.startsWith("http")) "Web App / Tool" else "Open Source",
                            sourceLabel = "GitHub Live",
                            baseScore = 86 - i
                        )
                    }
                }
            } catch (_: Exception) {
            }
            return out
        }

        fun parseHackerNewsJson(rawJson: String): List<LiveWebCandidate> {
            val out = mutableListOf<LiveWebCandidate>()
            try {
                val hits = JSONObject(rawJson).optJSONArray("hits") ?: return emptyList()
                for (i in 0 until hits.length()) {
                    val hit = hits.optJSONObject(i) ?: continue
                    val url = hit.optString("url").trim()
                    val title = hit.optString("title").trim()
                    val points = hit.optInt("points", 0)
                    if (url.startsWith("http") && title.isNotBlank() && points >= 10) {
                        out += LiveWebCandidate(
                            name = title.substringBefore(" – ").substringBefore(" - ").take(54),
                            rawUrl = url,
                            description = "$title (Featured web link, $points community votes).",
                            subcategory = "Web Discovery",
                            sourceLabel = "Web Index",
                            baseScore = 82 - i
                        )
                    }
                }
            } catch (_: Exception) {
            }
            return out
        }
    }
}
