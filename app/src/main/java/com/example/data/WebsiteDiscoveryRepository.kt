package com.example.data

import android.util.Log
import com.example.data.ai.AiWebsiteSearchService
import com.example.data.local.CatalogSeedData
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

sealed interface SearchOutcome {
    data class Success(val data: DiscoverySearchResult) : SearchOutcome
    data class ErrorWithLocalFallback(
        val errorMessage: String,
        val localMatches: DiscoverySearchResult?
    ) : SearchOutcome
}

class WebsiteDiscoveryRepository(
    private val dao: WebNexusDao,
    private val aiService: AiWebsiteSearchService = AiWebsiteSearchService(),
    private val linkVerifier: LinkVerifier = LinkVerifier()
) {
    // Ephemeral in-memory session cache only (no user search history or data stored on disk/cloud)
    private val sessionCache = ConcurrentHashMap<String, DiscoverySearchResult>()

    suspend fun ensureCatalogSeeded() {
        val existingCount = dao.getWebsiteCount()
        if (existingCount != CatalogSeedData.curatedWebsites.size) {
            dao.insertWebsites(CatalogSeedData.curatedWebsites.map { it.toEntity() })
        }
    }

    fun observeCatalog(): Flow<List<WebsiteEntry>> =
        dao.observeAllWebsites().map { sites -> sites.map { it.toDomain() } }

    suspend fun verifySingleLink(url: String): LinkCheckResult =
        linkVerifier.verifyLiveReachability(url)

    suspend fun search(
        rawQuery: String,
        forceRefresh: Boolean = false
    ): SearchOutcome {
        val query = rawQuery.trim()
        val normalized = normalizeQuery(query)
        ensureCatalogSeeded()

        val catalog = dao.getAllWebsitesOnce().map { it.toDomain() }

        // 1. Check ephemeral in-memory session cache for repeat queries in the current session
        if (!forceRefresh) {
            sessionCache[normalized]?.let { cached ->
                return SearchOutcome.Success(cached.copy(query = query, fromCache = true))
            }
        }

        // 2. Run AI Search (searching structured catalog first, then discovering & verifying new URLs if needed)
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

            // Concurrently verify any newly discovered websites before presenting them
            val seenDomains = curatedHits.map { it.domain.lowercase() }.toMutableSet()
            val discoveredHits = coroutineScope {
                aiPayload.discoveredSites
                    .take(4)
                    .map { raw ->
                        async {
                            val check = linkVerifier.verifyLiveReachability(raw.officialUrl)
                            val cleanUrl = check.sanitizedUrl ?: return@async null
                            val domain = check.domain
                            if (domain.isBlank() || domain in seenDomains) return@async null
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

            val combined = (curatedHits + discoveredHits)
                .distinctBy { it.domain.lowercase() }
                .sortedByDescending { it.relevanceScore }

            val finalResults = if (combined.isNotEmpty()) {
                combined
            } else {
                matchLocalCatalog(query, catalog)
            }

            val result = DiscoverySearchResult(
                query = query,
                understoodIntent = aiPayload.understoodIntent,
                detectedLanguage = aiPayload.detectedLanguage,
                primaryCategory = aiPayload.primaryCategory,
                results = finalResults,
                relatedSearches = aiPayload.relatedSearches,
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
            val localMatches = matchLocalCatalog(query, catalog)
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

    fun matchLocalCatalog(query: String, catalog: List<WebsiteEntry>): List<WebsiteEntry> {
        val tokens = query.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 }
        if (tokens.isEmpty()) return emptyList()

        return catalog.mapNotNull { site ->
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

    private fun normalizeQuery(query: String): String =
        query.trim().lowercase().replace(Regex("\\s+"), " ")
}
