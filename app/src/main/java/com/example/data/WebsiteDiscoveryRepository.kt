package com.example.data

import android.content.Context
import android.util.Log
import com.example.data.ai.AiWebsiteSearchService
import com.example.data.local.CatalogSeedData
import com.example.data.local.GovernmentDirectoryLoader
import com.example.data.local.WebNexusDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.network.LinkCheckResult
import com.example.data.network.LinkVerifier
import com.example.model.DiscoverySearchResult
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "WebsiteRepo"
private const val MAX_SESSION_CACHE_ENTRIES = 30

private val GOVT_INTENT_KEYWORDS = setOf(
    "aadhaar", "aadhar", "uidai", "pan card", "pan", "incometax", "income tax", "itr",
    "passport", "voter", "epic", "eci", "digilocker", "driving licence", "driving license",
    "parivahan", "challan", "vahan", "sarathi", "epfo", "provident fund", "uan", "eshram",
    "e-shram", "pm kisan", "pmkisan", "scholarship", "cpgrams", "grievance", "consumer helpline",
    "cybercrime", "cyber crime", "rti", "gst", "india post", "speed post", "irctc", "umang",
    "myscheme", "sarkari", "government", "govt", "ration card", "pension", "yojana"
)

private val QUERY_STOPWORDS = setOf(
    "i", "want", "to", "for", "a", "an", "the", "my", "me", "where", "can", "how",
    "do", "need", "apply", "check", "update", "get", "find", "online", "is", "in",
    "of", "on", "with", "from", "please", "website", "site", "portal", "link", "app",
    "and", "or", "but", "not", "are", "was", "were", "will", "have", "has", "had",
    "this", "that", "these", "those", "here", "there", "what", "which", "who", "when",
    "why", "service", "services", "info", "information", "details", "about",
    "kare", "karna", "hai", "chahiye", "kaise", "kaha", "ka", "ki", "ko", "se", "aur"
)

sealed interface SearchOutcome {
    data class Success(val data: DiscoverySearchResult) : SearchOutcome
    data class ErrorWithLocalFallback(
        val errorMessage: String,
        val localMatches: DiscoverySearchResult?
    ) : SearchOutcome
}

data class GovtSearchOutcome(
    val query: String,
    val understoodIntent: String,
    val matches: List<WebsiteEntry>,
    val usedAiMatcher: Boolean
)

class WebsiteDiscoveryRepository(
    private val dao: WebNexusDao,
    private val appContext: Context? = null,
    private val aiService: AiWebsiteSearchService = AiWebsiteSearchService(),
    private val linkVerifier: LinkVerifier = LinkVerifier()
) {
    // Ephemeral in-memory session cache only (no user search history or data stored on disk/cloud)
    private val sessionCache = ConcurrentHashMap<String, DiscoverySearchResult>()

    suspend fun ensureCatalogSeeded() {
        val approvedGovt = if (appContext != null) {
            GovernmentDirectoryLoader.loadApprovedServices(appContext)
        } else {
            CatalogSeedData.approvedGovernmentServices
        }
        val nonGovt = CatalogSeedData.curatedWebsites.filter {
            it.category != WebsiteCategory.GOVERNMENT_SERVICES
        }
        val expectedCatalog = approvedGovt + nonGovt

        val existing = dao.getAllWebsitesOnce()
        val expectedSignature = expectedCatalog.associate { it.id to it.officialUrl }
        val existingSignature = existing.associate { it.id to it.officialUrl }

        if (existing.size != expectedCatalog.size || existingSignature != expectedSignature) {
            dao.clearAllWebsites()
            dao.insertWebsites(expectedCatalog.map { it.toEntity() })
        }
    }

    fun observeCatalog(): Flow<List<WebsiteEntry>> =
        dao.observeAllWebsites().map { sites -> sites.map { it.toDomain() } }

    suspend fun verifySingleLink(website: WebsiteEntry): LinkCheckResult {
        val result = linkVerifier.verifyLiveReachability(website.officialUrl)
        if (website.category == WebsiteCategory.GOVERNMENT_SERVICES) {
            val definitiveBroken = result.httpCode == 404 || result.httpCode == 410
            if (result.unexpectedRedirect || definitiveBroken) {
                dao.updateWebsiteStatus(
                    id = website.id,
                    enabled = false,
                    checkedDate = "Disabled (verify failed)"
                )
            }
        }
        return result
    }

    suspend fun searchApprovedGovtDirectory(rawQuery: String): GovtSearchOutcome {
        val query = rawQuery.trim()
        ensureCatalogSeeded()

        val approvedGovt = dao.getAllWebsitesOnce()
            .map { it.toDomain() }
            .filter { it.category == WebsiteCategory.GOVERNMENT_SERVICES && it.isEnabled }

        if (query.isBlank()) {
            return GovtSearchOutcome(
                query = "",
                understoodIntent = "",
                matches = approvedGovt,
                usedAiMatcher = false
            )
        }

        return try {
            val aiMatch = aiService.matchApprovedGovtServices(query, approvedGovt)
            val byId = approvedGovt.associateBy { it.id }
            val matchedEntries = aiMatch.matchedRecords.mapNotNull { pick ->
                val entry = byId[pick.id] ?: return@mapNotNull null
                entry.copy(
                    matchReason = pick.matchReason.ifBlank { entry.description },
                    relevanceScore = pick.relevanceScore
                )
            }.sortedByDescending { it.relevanceScore }

            GovtSearchOutcome(
                query = query,
                understoodIntent = aiMatch.understoodIntent,
                matches = matchedEntries,
                usedAiMatcher = true
            )
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException &&
                e !is kotlinx.coroutines.TimeoutCancellationException
            ) {
                throw e
            }
            Log.w(TAG, "Govt AI matcher unavailable; using verified local matcher: ${e.message}")
            val localMatches = matchApprovedGovtLocally(query, approvedGovt)
            GovtSearchOutcome(
                query = query,
                understoodIntent = if (localMatches.isNotEmpty()) {
                    "Matched in approved official government directory"
                } else {
                    "No matching service in approved government directory"
                },
                matches = localMatches,
                usedAiMatcher = false
            )
        }
    }

    suspend fun search(
        rawQuery: String,
        forceRefresh: Boolean = false
    ): SearchOutcome {
        val query = rawQuery.trim()
        val normalized = normalizeQuery(query)
        ensureCatalogSeeded()

        val catalog = dao.getAllWebsitesOnce()
            .map { it.toDomain() }
            .filter { it.isEnabled }

        // 1. Check ephemeral in-memory session cache for repeat queries in the current session
        if (!forceRefresh) {
            sessionCache[normalized]?.let { cached ->
                return SearchOutcome.Success(cached.copy(query = query, fromCache = true))
            }
        }

        val queryHasGovtIntent = isGovernmentIntentQuery(query)

        // 2. Run AI Search (searching structured catalog first; NEVER generating govt URLs)
        return try {
            val aiPayload = aiService.searchWebsites(query, catalog)
            val catalogById = catalog.associateBy { it.id }

            val curatedHits = aiPayload.catalogMatches.mapNotNull { pick ->
                val base = catalogById[pick.id] ?: return@mapNotNull null
                base.copy(
                    matchReason = pick.matchReason.ifBlank { base.description },
                    relevanceScore = pick.relevanceScore
                )
            }

            // HARD SAFETY RULE: Never allow AI to generate or inject government URLs
            val allowDiscoveredSites = !queryHasGovtIntent &&
                aiPayload.primaryCategory != WebsiteCategory.GOVERNMENT_SERVICES

            val seenDomains = curatedHits.map { it.domain.lowercase() }.toMutableSet()
            val discoveredHits = if (allowDiscoveredSites) {
                coroutineScope {
                    aiPayload.discoveredSites
                        .filterNot { isPotentialGovtSite(it.categoryId, it.officialUrl, it.name) }
                        .take(4)
                        .map { raw ->
                            async {
                                val check = linkVerifier.verifyLiveReachability(raw.officialUrl)
                                val cleanUrl = check.sanitizedUrl ?: return@async null
                                val domain = check.domain
                                if (domain.isBlank() || domain in seenDomains) return@async null
                                if (isGovOrNicDomain(domain)) return@async null
                                AiWebsiteSearchService.mapDiscoveredToEntry(
                                    raw = raw,
                                    cleanUrl = cleanUrl,
                                    domain = domain,
                                    trustStatus = check.status
                                )
                            }
                        }
                        .awaitAll()
                        .filterNotNull()
                        .filter { seenDomains.add(it.domain.lowercase()) }
                }
            } else {
                emptyList()
            }

            val combined = (curatedHits + discoveredHits)
                .distinctBy { it.domain.lowercase() }
                .sortedByDescending { it.relevanceScore }

            val finalResults = when {
                combined.isNotEmpty() -> combined
                queryHasGovtIntent -> matchApprovedGovtLocally(
                    query,
                    catalog.filter { it.category == WebsiteCategory.GOVERNMENT_SERVICES }
                )
                else -> matchLocalCatalog(query, catalog)
            }

            val result = DiscoverySearchResult(
                query = query,
                understoodIntent = aiPayload.understoodIntent,
                detectedLanguage = aiPayload.detectedLanguage,
                primaryCategory = if (queryHasGovtIntent) WebsiteCategory.GOVERNMENT_SERVICES else aiPayload.primaryCategory,
                results = finalResults,
                relatedSearches = if (queryHasGovtIntent) emptyList() else aiPayload.relatedSearches,
                usedAiSearch = true,
                fromCache = false
            )

            if (finalResults.isNotEmpty()) {
                if (sessionCache.size >= MAX_SESSION_CACHE_ENTRIES) {
                    sessionCache.clear()
                }
                sessionCache[normalized] = result
            }
            SearchOutcome.Success(result)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException &&
                e !is kotlinx.coroutines.TimeoutCancellationException
            ) {
                throw e
            }
            Log.e(TAG, "AI website search failed for '$query'", e)
            val localMatches = if (queryHasGovtIntent) {
                matchApprovedGovtLocally(
                    query,
                    catalog.filter { it.category == WebsiteCategory.GOVERNMENT_SERVICES }
                )
            } else {
                matchLocalCatalog(query, catalog)
            }

            val fallbackResult = if (localMatches.isNotEmpty()) {
                val topCat = localMatches.first().category
                DiscoverySearchResult(
                    query = query,
                    understoodIntent = "Showing curated database matches while AI search is unavailable",
                    detectedLanguage = "Local Catalog",
                    primaryCategory = topCat,
                    results = localMatches,
                    relatedSearches = emptyList(),
                    usedAiSearch = false,
                    fromCache = false
                )
            } else null

            val friendlyError = when {
                e is kotlinx.coroutines.TimeoutCancellationException ->
                    "AI search timed out due to a slow connection. Please try again."
                e.message.orEmpty().contains("403") || e.message.orEmpty().contains("App Check", ignoreCase = true) ->
                    "AI service attestation failed (HTTP 403). Please verify App Check / Firebase configuration."
                else -> e.localizedMessage ?: "Unable to reach AI search right now. Check your internet connection."
            }
            SearchOutcome.ErrorWithLocalFallback(
                errorMessage = friendlyError,
                localMatches = fallbackResult
            )
        }
    }

    fun matchApprovedGovtLocally(query: String, approvedGovtCatalog: List<WebsiteEntry>): List<WebsiteEntry> {
        val normalizedQuery = query.lowercase().trim()
        if (normalizedQuery.isBlank()) return approvedGovtCatalog

        val tokens = normalizedQuery
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in QUERY_STOPWORDS }

        if (tokens.isEmpty()) return emptyList()

        return approvedGovtCatalog.filter { it.isEnabled }.mapNotNull { site ->
            var score = 0
            val nameLower = site.name.lowercase()
            val descLower = site.description.lowercase()
            val subLower = site.subcategory.lowercase()
            val deptLower = site.departmentOrAgency.lowercase()
            val keywordsLower = site.keywords.map { it.lowercase() }

            if (keywordsLower.any { kw ->
                    kw.split(Regex("\\s+")).any { word -> word.length >= 3 && word !in QUERY_STOPWORDS } &&
                        Regex("\\b${Regex.escape(kw)}\\b").containsMatchIn(normalizedQuery)
                }
            ) {
                score += 65
            }
            tokens.forEach { token ->
                val wordPrefixRegex = Regex("\\b${Regex.escape(token)}")
                if (wordPrefixRegex.containsMatchIn(nameLower)) score += 38
                if (keywordsLower.any { wordPrefixRegex.containsMatchIn(it) }) score += 30
                if (wordPrefixRegex.containsMatchIn(deptLower)) score += 16
                if (wordPrefixRegex.containsMatchIn(subLower)) score += 12
                if (wordPrefixRegex.containsMatchIn(descLower)) score += 10
                if (site.features.any { wordPrefixRegex.containsMatchIn(it.lowercase()) }) score += 8
            }

            if (score >= 28) {
                site.copy(
                    relevanceScore = score.coerceAtMost(100),
                    matchReason = "Matched in approved Government directory (${site.departmentOrAgency.ifBlank { site.subcategory }})"
                )
            } else {
                null
            }
        }.sortedByDescending { it.relevanceScore }
    }

    fun matchLocalCatalog(query: String, catalog: List<WebsiteEntry>): List<WebsiteEntry> {
        val tokens = query.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in QUERY_STOPWORDS }
        if (tokens.isEmpty()) return emptyList()

        return catalog.filter { it.isEnabled }.mapNotNull { site ->
            var score = 0
            val nameLower = site.name.lowercase()
            val descLower = site.description.lowercase()
            val subLower = site.subcategory.lowercase()
            val catLower = site.category.displayName.lowercase()
            val keywordsLower = site.keywords.map { it.lowercase() }

            if (query.lowercase() in keywordsLower || keywordsLower.any { query.lowercase().contains(it) }) {
                score += 60
            }
            tokens.forEach { token ->
                if (nameLower.contains(token)) score += 30
                if (keywordsLower.any { it.contains(token) }) score += 22
                if (subLower.contains(token) || catLower.contains(token)) score += 15
                if (descLower.contains(token)) score += 10
                if (site.features.any { it.lowercase().contains(token) }) score += 8
            }
            if (score >= 18) {
                site.copy(
                    relevanceScore = score.coerceAtMost(100),
                    matchReason = "Matched in curated catalog (${site.subcategory})"
                )
            } else null
        }.sortedByDescending { it.relevanceScore }.take(6)
    }

    private fun isGovernmentIntentQuery(query: String): Boolean {
        val q = query.lowercase()
        return GOVT_INTENT_KEYWORDS.any { keyword ->
            Regex("\\b${Regex.escape(keyword)}\\b").containsMatchIn(q)
        }
    }

    private fun isPotentialGovtSite(categoryId: String, url: String, name: String): Boolean {
        if (categoryId.equals(WebsiteCategory.GOVERNMENT_SERVICES.id, ignoreCase = true)) return true
        if (isGovOrNicDomain(url)) return true
        val lowerName = name.lowercase()
        return lowerName.contains("aadhaar") || lowerName.contains("pan card") ||
            lowerName.contains("passport seva") || lowerName.contains("parivahan") ||
            lowerName.contains("digilocker") || lowerName.contains("epfo")
    }

    private fun isGovOrNicDomain(urlOrHost: String): Boolean {
        val lower = urlOrHost.lowercase()
        return lower.contains(".gov") || lower.contains(".nic.")
    }

    private fun normalizeQuery(query: String): String =
        query.trim().lowercase().replace(Regex("\\s+"), " ")
}
