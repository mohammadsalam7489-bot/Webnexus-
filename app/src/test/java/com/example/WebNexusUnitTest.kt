package com.example

import com.example.data.local.CatalogSeedData
import com.example.model.TrustStatus
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WebNexusUnitTest {

    @Test
    fun `curated catalog covers all twelve categories with valid https URLs and unique IDs`() {
        val sites = CatalogSeedData.curatedWebsites
        val ids = sites.map { it.id }.toSet()
        assertEquals("All website IDs must be unique", sites.size, ids.size)

        WebsiteCategory.entries.forEach { category ->
            assertTrue(
                "Category ${category.displayName} must have at least 3 curated websites",
                sites.count { it.category == category } >= 3
            )
        }

        sites.forEach { site ->
            assertTrue(
                "${site.name} must use https://",
                site.officialUrl.startsWith("https://")
            )
            assertTrue(
                "${site.name} must be OFFICIAL or VERIFIED",
                site.trustStatus == TrustStatus.OFFICIAL || site.trustStatus == TrustStatus.VERIFIED
            )
        }
    }

    @Test
    fun `government services portals are marked OFFICIAL`() {
        val govSites = CatalogSeedData.curatedWebsites.filter {
            it.category == WebsiteCategory.GOVERNMENT_SERVICES
        }
        assertTrue(govSites.size >= 8)
        assertTrue(govSites.all { it.trustStatus == TrustStatus.OFFICIAL })
    }

    @Test
    fun `entertainment, gaming, and education hubs have dedicated verified websites`() {
        val sites = CatalogSeedData.curatedWebsites
        assertTrue(sites.count { it.category == WebsiteCategory.ENTERTAINMENT } >= 6)
        assertTrue(sites.count { it.category == WebsiteCategory.GAMING } >= 8)
        assertTrue(sites.count { it.category == WebsiteCategory.EDUCATION } >= 7)
    }

    @Test
    fun `local keyword matching handles vocal removal, PAN card, gaming, and Hinglish tasks`() {
        val sites = CatalogSeedData.curatedWebsites

        val vocalMatch = findBestLocalMatch("remove singer voice from song", sites)
        assertTrue(vocalMatch.any { it.id == "vocalremover_org" || it.id == "lalal_ai" })

        val hinglishBgMatch = findBestLocalMatch("photo background hataye", sites)
        assertEquals("removebg", hinglishBgMatch.firstOrNull()?.id)

        val panMatch = findBestLocalMatch("update my pan card", sites)
        assertTrue(panMatch.any { it.id == "protean_pan" || it.id == "utiitsl_pan" })

        val gameMatch = findBestLocalMatch("play chess online free", sites)
        assertTrue(gameMatch.any { it.id == "lichess_org" || it.id == "chess_com" })
    }

    private fun findBestLocalMatch(query: String, catalog: List<WebsiteEntry>): List<WebsiteEntry> {
        val tokens = query.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 }
        return catalog.mapNotNull { site ->
            var score = 0
            val keywordsLower = site.keywords.map { it.lowercase() }
            if (keywordsLower.any { query.lowercase().contains(it) }) score += 60
            tokens.forEach { t ->
                if (site.name.lowercase().contains(t)) score += 30
                if (keywordsLower.any { it.contains(t) }) score += 22
                if (site.subcategory.lowercase().contains(t)) score += 15
                if (site.description.lowercase().contains(t)) score += 10
            }
            if (score >= 18) site to score else null
        }.sortedByDescending { it.second }.map { it.first }
    }
}
