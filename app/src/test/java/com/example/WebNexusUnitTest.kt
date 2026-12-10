package com.example

import com.example.data.WebsiteDiscoveryRepository
import com.example.data.local.CatalogSeedData
import com.example.data.local.PremiumCatalogData
import com.example.data.local.WebNexusDao
import com.example.data.local.WebsiteEntity
import com.example.data.network.LinkVerifier
import com.example.data.network.LiveWebDiscoveryService
import com.example.data.network.MoviePosterLookupService
import com.example.data.network.WebsitePreviewLookupService
import com.example.model.PremiumMediaCategory
import com.example.model.TrustStatus
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import com.example.security.AppCheckMode
import com.example.security.resolveAppCheckMode
import com.example.ui.WebNexusViewModel
import com.example.ui.components.buildShowcaseSlides
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WebNexusUnitTest {

    private class FakeWebNexusDao : WebNexusDao {
        override fun observeAllWebsites(): Flow<List<WebsiteEntity>> = flowOf(emptyList())
        override suspend fun getAllWebsitesOnce(): List<WebsiteEntity> = emptyList()
        override suspend fun getWebsiteCount(): Int = 0
        override suspend fun insertWebsites(websites: List<WebsiteEntity>) {}
        override suspend fun updateWebsiteStatus(id: String, enabled: Boolean, checkedDate: String) {}
        override suspend fun clearAllWebsites() {}
    }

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
    fun `approved government services match exact 20 PDF portals with no legacy or fake URLs`() {
        val expectedOfficialUrls = listOf(
            "https://www.india.gov.in/services/",
            "https://web.umang.gov.in/",
            "https://uidai.gov.in/",
            "https://www.digilocker.gov.in/",
            "https://www.incometax.gov.in/",
            "https://www.passportindia.gov.in/",
            "https://voters.eci.gov.in/",
            "https://parivahan.gov.in/",
            "https://www.epfindia.gov.in/",
            "https://www.eshram.gov.in/",
            "https://pmkisan.gov.in/",
            "https://scholarships.gov.in/",
            "https://pgportal.gov.in/",
            "https://consumerhelpline.gov.in/",
            "https://cybercrime.gov.in/",
            "https://rtionline.gov.in/",
            "https://www.gst.gov.in/",
            "https://www.indiapost.gov.in/",
            "https://www.irctc.co.in/",
            "https://www.myscheme.gov.in/"
        )

        val govSites = CatalogSeedData.approvedGovernmentServices
        assertEquals(20, govSites.size)
        assertTrue(govSites.all { it.trustStatus == TrustStatus.OFFICIAL })
        assertTrue(govSites.all { it.isEnabled })
        assertTrue(govSites.all { it.verificationSource.isNotBlank() })
        assertTrue(govSites.all { it.departmentOrAgency.isNotBlank() })
        assertTrue(govSites.all { it.lastVerifiedDate.isNotBlank() })
        assertTrue(govSites.all { it.reviewer.isNotBlank() })

        val actualUrls = govSites.map { it.officialUrl }
        expectedOfficialUrls.forEach { expectedUrl ->
            assertTrue("Missing official PDF URL: $expectedUrl", expectedUrl in actualUrls)
        }

        val forbiddenLegacyUrls = listOf(
            "onlineservices.nsdl.com",
            "pan.utiitsl.com",
            "myaadhaar.uidai.gov.in",
            "unifiedportal-mem.epfindia.gov.in",
            "bit.ly",
            "tinyurl.com"
        )
        forbiddenLegacyUrls.forEach { badHost ->
            assertFalse(
                "Legacy or shortener host must not exist in government catalog: $badHost",
                actualUrls.any { it.contains(badHost, ignoreCase = true) }
            )
        }

        // Confirm bundled editable JSON asset contains all 20 official PDF URLs too
        val jsonFile = listOf(
            File("src/main/assets/government_services.json"),
            File("app/src/main/assets/government_services.json")
        ).firstOrNull { it.exists() }
        assertTrue("Editable government_services.json asset must exist", jsonFile != null)
        val jsonText = jsonFile!!.readText()
        expectedOfficialUrls.forEach { expectedUrl ->
            assertTrue("JSON asset missing PDF URL: $expectedUrl", jsonText.contains(expectedUrl))
        }
        forbiddenLegacyUrls.forEach { badHost ->
            assertFalse("JSON asset contains removed/unapproved host: $badHost", jsonText.contains(badHost))
        }
    }

    @Test
    fun `natural language government directory search matches exact PDF records and returns empty for unrelated queries`() {
        val repo = WebsiteDiscoveryRepository(dao = FakeWebNexusDao())
        val approvedGovt = CatalogSeedData.approvedGovernmentServices

        val panHits = repo.matchApprovedGovtLocally("I want to apply for a PAN card.", approvedGovt)
        assertEquals("https://www.incometax.gov.in/", panHits.firstOrNull()?.officialUrl)

        val aadhaarHits = repo.matchApprovedGovtLocally("I need to update my Aadhaar.", approvedGovt)
        assertEquals("https://uidai.gov.in/", aadhaarHits.firstOrNull()?.officialUrl)

        val passportHits = repo.matchApprovedGovtLocally("Where can I apply for a passport?", approvedGovt)
        assertEquals("https://www.passportindia.gov.in/", passportHits.firstOrNull()?.officialUrl)

        val scholarshipHits = repo.matchApprovedGovtLocally("I want to check my scholarship.", approvedGovt)
        assertEquals("https://scholarships.gov.in/", scholarshipHits.firstOrNull()?.officialUrl)

        val voterHits = repo.matchApprovedGovtLocally("voter card", approvedGovt)
        assertEquals("https://voters.eci.gov.in/", voterHits.firstOrNull()?.officialUrl)

        val unmatchedHits = repo.matchApprovedGovtLocally("order pizza and burgers tonight", approvedGovt)
        assertTrue("Unrelated search must return empty without inventing links", unmatchedHits.isEmpty())
    }

    @Test
    fun `link verifier detects unexpected cross-domain redirects vs official subdomain redirects`() {
        val verifier = LinkVerifier()
        assertTrue(verifier.isSameOrganizationHost("uidai.gov.in", "myaadhaar.uidai.gov.in"))
        assertTrue(verifier.isSameOrganizationHost("incometax.gov.in", "eportal.incometax.gov.in"))
        assertFalse(verifier.isSameOrganizationHost("incometax.gov.in", "unverified-agent-pan.com"))
        assertFalse(verifier.isSameOrganizationHost("uidai.gov.in", "bit.ly"))
    }

    @Test
    fun `entertainment, gaming, and education hubs have dedicated verified websites`() {
        val sites = CatalogSeedData.curatedWebsites
        assertTrue(sites.count { it.category == WebsiteCategory.ENTERTAINMENT } >= 6)
        assertTrue(sites.count { it.category == WebsiteCategory.GAMING } >= 8)
        assertTrue(sites.count { it.category == WebsiteCategory.EDUCATION } >= 7)
    }

    @Test
    fun `local keyword matching handles vocal removal, gaming, and Hinglish tasks`() {
        val sites = CatalogSeedData.curatedWebsites

        val vocalMatch = findBestLocalMatch("remove singer voice from song", sites)
        assertTrue(vocalMatch.any { it.id == "vocalremover_org" || it.id == "lalal_ai" })

        val hinglishBgMatch = findBestLocalMatch("photo background hataye", sites)
        assertEquals("removebg", hinglishBgMatch.firstOrNull()?.id)

        val gameMatch = findBestLocalMatch("play chess online free", sites)
        assertTrue(gameMatch.any { it.id == "lichess_org" || it.id == "chess_com" })
    }

    @Test
    fun `resolveAppCheckMode picks reCAPTCHA for real-device GitHub APKs without injected debug token`() {
        val configFile = listOf(
            File("src/main/res/values/firebase_applet_config.xml"),
            File("app/src/main/res/values/firebase_applet_config.xml")
        ).firstOrNull { it.exists() }
        assertTrue("firebase_applet_config.xml must exist", configFile != null)
        assertTrue(
            "recaptcha_site_key must be present in firebase_applet_config.xml",
            configFile!!.readText().contains("recaptcha_site_key")
        )

        val siteKey = "6LcrK0IuAAAAACOODM3mQN0cbWcVB_UlIJ1PIJ2a"

        assertEquals(
            AppCheckMode.RECAPTCHA_PROVIDER,
            resolveAppCheckMode(
                isDebugBuild = true,
                intentDebugToken = null,
                hasPreviouslyInjectedDebugToken = false,
                storedDebugSecret = "stale-random-uuid",
                recaptchaSiteKey = siteKey
            )
        )

        assertEquals(
            AppCheckMode.DEBUG_PROVIDER,
            resolveAppCheckMode(
                isDebugBuild = true,
                intentDebugToken = "injected-emulator-token",
                hasPreviouslyInjectedDebugToken = false,
                storedDebugSecret = null,
                recaptchaSiteKey = siteKey
            )
        )

        assertEquals(
            AppCheckMode.DEBUG_PROVIDER,
            resolveAppCheckMode(
                isDebugBuild = true,
                intentDebugToken = null,
                hasPreviouslyInjectedDebugToken = true,
                storedDebugSecret = "injected-emulator-token",
                recaptchaSiteKey = siteKey
            )
        )
    }

    @Test
    fun `premium catalog contains 33 released titles and 7 locked upcoming December 2026 movies`() {
        val allItems = PremiumCatalogData.newReleases
        assertEquals(40, allItems.size)
        assertEquals(allItems.size, allItems.map { it.id }.toSet().size)
        assertTrue(allItems.all { it.features.isNotEmpty() })

        val released = allItems.filter { !it.isUpcoming }
        val upcoming = allItems.filter { it.isUpcoming }
        assertEquals(33, released.size)
        assertEquals(7, upcoming.size)
        assertTrue(released.all { it.directRedirectUrl.startsWith("https://") })
        assertTrue(released.any { it.isTrending })

        // Upcoming December movies MUST have release dates and MUST have download locked (no URL)
        assertTrue(upcoming.all { it.directRedirectUrl.isBlank() })
        assertTrue(upcoming.all { it.upcomingReleaseDate.contains("Dec", ignoreCase = true) })
        assertTrue(upcoming.all { it.upcomingReleaseDate.contains("2026") })

        val slides = buildShowcaseSlides(allItems)
        assertTrue(slides.any { it.isTrending && !it.isUpcoming })
        assertTrue(slides.any { it.isUpcoming })

        val scene = released.first { it.id == "south_scene_movie" }
        assertEquals("https://new6.filesdl.top/cloud/LdraUCQelV", scene.directRedirectUrl)
        assertTrue(scene.hasOriginalPosterArtwork)

        val jailer2 = released.first { it.id == "south_jailer_2" }
        assertEquals("https://new8.filesdl.top/drive/ZFIjaAnMBQ?d=1", jailer2.directRedirectUrl)

        val drishyam3 = released.first { it.id == "bollywood_drishyam_3" }
        assertEquals("https://new8.filesdl.top/drive/AhA6kXo4P1", drishyam3.directRedirectUrl)

        val panchayat5 = released.first { it.id == "series_panchayat_s05" }
        assertEquals("https://linkmake.in/view/ab52Jl1LAU", panchayat5.directRedirectUrl)

        val ringsOfPower = released.first { it.id == "series_lotr_rings_of_power_s03" }
        assertEquals("https://linkmake.in/view/au4iJT1vt5", ringsOfPower.directRedirectUrl)

        val bladeRunner = released.first { it.id == "series_blade_runner_2099_s01" }
        assertEquals("https://linkmake.in/view/c9bqkgdZ5D", bladeRunner.directRedirectUrl)

        val garividiLakshmi = released.first { it.id == "south_garividi_lakshmi_2026" }
        assertEquals("https://new6.filesdl.top/cloud/v2LIWk0td5", garividiLakshmi.directRedirectUrl)

        val mayookha = released.first { it.id == "south_mayookha_2026" }
        assertEquals("https://new6.filesdl.top/cloud/vZpJGtsCph", mayookha.directRedirectUrl)
    }

    @Test
    fun `movie poster lookup normalizes titles, filters non-matching names, and extracts ddg tokens`() {
        assertEquals("Panchayat", MoviePosterLookupService.normalizeSearchTitle("Panchayat S05"))
        assertEquals("Drishyam 3", MoviePosterLookupService.normalizeSearchTitle("Drishyam 3 - The Conclusion"))
        assertEquals("Drishyam 3 The Conclusion", MoviePosterLookupService.normalizeFullTitle("Drishyam 3 - The Conclusion"))
        assertEquals("Bhedh Sach Ki Keemat", MoviePosterLookupService.normalizeFullTitle("Bhedh - Sach Ki Keemat S01"))
        assertEquals("Blade Runner 2099", MoviePosterLookupService.normalizeFullTitle("Blade Runner 2099 S01"))
        assertEquals("Street Fighter", MoviePosterLookupService.normalizeSearchTitle("Street Fighter 2026"))
        assertTrue(MoviePosterLookupService.isReasonableTitleMatch("Drishyam 3", "Drishyam 3 (2026 film)"))
        assertFalse(MoviePosterLookupService.isReasonableTitleMatch("Hope", "Arizona Desert"))
        assertEquals(
            "4-1234567890",
            MoviePosterLookupService.extractDuckDuckGoVqd("vqd=4-1234567890&amp;other=1")
        )
    }

    @Test
    fun `live web discovery cleans hinglish prompts and blocks unsafe or social noise domains`() {
        assertEquals(
            "photo background remove",
            LiveWebDiscoveryService.buildWebSearchQuery("photo ka background hatane wala new website btao")
        )
        assertEquals(
            "video editing watermark",
            LiveWebDiscoveryService.buildWebSearchQuery("free video editing without watermark site")
        )
        assertTrue(LiveWebDiscoveryService.isBlockedDomain("uidai.gov.in"))
        assertTrue(LiveWebDiscoveryService.isBlockedDomain("duckduckgo.com"))
        assertFalse(LiveWebDiscoveryService.isBlockedDomain("remove.bg"))
        assertFalse(LiveWebDiscoveryService.isBlockedDomain("photopea.com"))
    }

    @Test
    fun `website preview lookup extracts og and twitter images cleanly`() {
        val htmlWithOg = """<html><head><meta property="og:image" content="https://example.com/banner.jpg?w=800&amp;q=80"/></head></html>"""
        assertEquals(
            "https://example.com/banner.jpg?w=800&q=80",
            WebsitePreviewLookupService.extractPreviewImageUrl(htmlWithOg, "https://example.com/")
        )

        val htmlRelative = """<html><head><meta content="/assets/hero-shot.png" name="twitter:image"/></head></html>"""
        assertEquals(
            "https://lichess.org/assets/hero-shot.png",
            WebsitePreviewLookupService.extractPreviewImageUrl(htmlRelative, "https://lichess.org/play")
        )
    }

    @Test
    fun `zero-api discovery parses duckduckgo html, play store apps, and free or app intents`() {
        val intentsApp = LiveWebDiscoveryService.detectSearchIntents("free video editing wala playstore app btao")
        assertTrue(intentsApp.wantsFree)
        assertTrue(intentsApp.wantsPlayStoreApp)
        assertFalse(intentsApp.wantsWebsiteOnly)

        val intentsWeb = LiveWebDiscoveryService.detectSearchIntents("free resume maker website")
        assertTrue(intentsWeb.wantsFree)
        assertFalse(intentsWeb.wantsPlayStoreApp)
        assertTrue(intentsWeb.wantsWebsiteOnly)

        val sampleDdg = """
            <div class="result">
              <a class="result__a" href="//duckduckgo.com/l/?uddg=https%3A%2F%2Fclipchamp.com%2Fen%2F&amp;rut=1">Clipchamp Free Video Editor - Online</a>
              <a class="result__snippet">Create videos for free without watermark directly in browser.</a>
            </div>
        """.trimIndent()
        val webHits = LiveWebDiscoveryService.parseDuckDuckGoHtml(sampleDdg, wantsFree = true)
        assertEquals(1, webHits.size)
        assertEquals("https://clipchamp.com/en/", webHits.first().rawUrl)
        assertEquals("Free", webHits.first().pricingLabel)

        val samplePlay = """
            <a class="Si6A0c Gy4nib" href="/store/apps/details?id=com.photoroom.app">
              <span>Photoroom: AI Photo Editor</span><span>Photoroom Studio</span><span>4.5</span><span>star</span>
            </a>
        """.trimIndent()
        val playHits = LiveWebDiscoveryService.parseGooglePlaySearchHtml(samplePlay, wantsFree = true, explicitAppRequest = true)
        assertEquals(1, playHits.size)
        assertEquals("https://play.google.com/store/apps/details?id=com.photoroom.app", playHits.first().rawUrl)
        assertTrue(playHits.first().isPlayStoreApp)
        assertEquals("Photoroom: AI Photo Editor", playHits.first().name)
    }

    @Test
    fun `premium access password accepts exact WEBNEXUS0 and rejects invalid inputs`() {
        assertTrue(WebNexusViewModel.isValidPremiumPassword("WEBNEXUS0"))
        assertTrue(WebNexusViewModel.isValidPremiumPassword("  WEBNEXUS0  "))
        assertFalse(WebNexusViewModel.isValidPremiumPassword("webnexus0"))
        assertFalse(WebNexusViewModel.isValidPremiumPassword("WEBNEXUS"))
        assertFalse(WebNexusViewModel.isValidPremiumPassword(""))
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
