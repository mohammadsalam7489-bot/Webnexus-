package com.example

import com.example.data.WebsiteDiscoveryRepository
import com.example.data.local.CatalogSeedData
import com.example.data.local.PremiumCatalogData
import com.example.data.local.WebNexusDao
import com.example.data.local.WebsiteEntity
import com.example.data.network.LinkVerifier
import com.example.data.network.LiveWebDiscoveryService
import com.example.data.network.MoviePosterLookupService
import com.example.data.network.OnlineMovieSearchService
import com.example.data.network.WebsitePreviewLookupService
import com.example.model.PremiumMediaCategory
import com.example.model.TrustStatus
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import com.example.data.local.LocalPhoneAudioHelper
import com.example.data.local.MusicCatalogRepository
import com.example.data.local.SportsCatalogRepository
import com.example.data.network.LiveSportsNetworkService
import com.example.data.network.MusicOnlineSearchService
import com.example.model.MatchStatus
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.model.SportsDiscipline
import com.example.security.AppCheckMode
import com.example.security.resolveAppCheckMode
import com.example.service.MusicSleepTimerManager
import com.example.ui.components.buildShowcaseSlides
import com.example.util.LinkSafetyVerdict
import com.example.util.ScamLinkAnalyzer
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
    fun `premium catalog contains 91 released titles and 4 locked upcoming December 2026 movies`() {
        val allItems = PremiumCatalogData.newReleases
        assertEquals(95, allItems.size)
        assertEquals(allItems.size, allItems.map { it.id }.toSet().size)
        assertTrue(allItems.all { it.features.isNotEmpty() })

        val released = allItems.filter { !it.isUpcoming }
        val upcoming = allItems.filter { it.isUpcoming }
        assertEquals(91, released.size)
        assertEquals(4, upcoming.size)
        assertTrue(released.all { it.directRedirectUrl.startsWith("https://") })
        assertTrue(released.any { it.isTrending })

        // Ghar No. 666 is now released and available via user's BollyDrive link
        val gharNo666 = released.first { it.id == "upcoming_ghar_no_666" }
        assertEquals("https://bollydrive.bond/file/77221814", gharNo666.directRedirectUrl)
        assertFalse(gharNo666.isUpcoming)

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

        val fall2 = released.first { it.id == "hollywood_fall_2_deadpoint_2026" }
        assertEquals("https://new6.filesdl.top/cloud/mltTMzWBIQ", fall2.directRedirectUrl)

        val kheti = released.first { it.id == "bollywood_kheti_2026" }
        assertEquals("https://www.filmyzilla97.com/server/40572/Kheti-(2026)-Hindi-Movie-1080p-HDTC.mkv.html", kheti.directRedirectUrl)

        val howToMakeAKilling = released.first { it.id == "hollywood_how_to_make_a_killing_2026" }
        assertEquals("https://new6.filesdl.top/cloud/bpvYJ5SccP", howToMakeAKilling.directRedirectUrl)

        val itlluArjuna = released.first { it.id == "south_itllu_arjuna_2026" }
        assertEquals("https://transfer.it/t/BSpXLHo3EJhY", itlluArjuna.directRedirectUrl)

        val dunePartThree = released.first { it.id == "hollywood_dune_part_three_2026" }
        assertEquals("https://transfer.it/t/gaZ4rX5VGZJA", dunePartThree.directRedirectUrl)

        val sacredJewel = released.first { it.id == "series_sacred_jewel_s01" }
        assertEquals("https://transfer.it/t/FDPHWS5FBDKA", sacredJewel.directRedirectUrl)

        val minions = released.first { it.id == "hollywood_minions_and_monsters_2026" }
        assertEquals("https://www.filmyzilla108.com/server/37623/Minions-&-Monsters-(2026)-Hindi-Dubbed-Movie-1080p-HDTC.mkv.html", minions.directRedirectUrl)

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
    fun `scam link analyzer verifies official govt links and catches apk or phishing traps`() {
        val official = ScamLinkAnalyzer.analyze("https://uidai.gov.in/")
        assertEquals(LinkSafetyVerdict.OFFICIAL_SAFE, official.verdict)

        val fakeApk = ScamLinkAnalyzer.analyze("http://pm-kisan-free-money.tk/claim.apk")
        assertEquals(LinkSafetyVerdict.HIGH_RISK, fakeApk.verdict)

        val fakeAadhaar = ScamLinkAnalyzer.analyze("https://aadhaar-kyc-update.xyz/login")
        assertEquals(LinkSafetyVerdict.HIGH_RISK, fakeAadhaar.verdict)

        val shortener = ScamLinkAnalyzer.analyze("https://bit.ly/free-govt-scheme")
        assertEquals(LinkSafetyVerdict.CAUTION, shortener.verdict)

        val smsText = "PM Kisan 2000 KYC urgent click http://pm-kisan-free-money.tk/claim.apk now!"
        val extracted = ScamLinkAnalyzer.extractLinksFromText(smsText)
        assertEquals(listOf("http://pm-kisan-free-money.tk/claim.apk"), extracted)
        assertEquals(LinkSafetyVerdict.HIGH_RISK, ScamLinkAnalyzer.analyze(smsText).verdict)
    }

    @Test
    fun `music studio provides full viral showcase queries, radio presets, mood feeds, and parses live 600px itunes json`() {
        val fullShowcase = MusicCatalogRepository.fullViralShowcaseQueries
        assertTrue(fullShowcase.size >= 4)
        assertTrue(fullShowcase.all { it.first.isNotBlank() && it.second.isNotBlank() })
        assertTrue(MusicCatalogRepository.radioPresets.size >= 6)

        MusicMood.entries.forEach { mood ->
            val (itunesQ, _) = MusicCatalogRepository.getMoodQueryPair(mood, 0)
            val (itunesNext, _) = MusicCatalogRepository.getMoodQueryPair(mood, 1)
            val archiveQ = MusicCatalogRepository.getArchiveMoodQuery(mood, 0)
            assertTrue(itunesQ.isNotBlank())
            assertTrue(itunesNext.isNotBlank())
            assertTrue(archiveQ.isNotBlank())
        }

        val itunesSample = """
            {
              "resultCount": 1,
              "results": [
                {
                  "trackId": 16234987,
                  "trackName": "Kesariya (From Brahmastra)",
                  "artistName": "Arijit Singh & Pritam",
                  "collectionName": "Brahmastra (Original Motion Picture Soundtrack)",
                  "primaryGenreName": "Bollywood",
                  "artworkUrl100": "https://is1-ssl.mzstatic.com/image/thumb/Music122/100x100bb.jpg",
                  "previewUrl": "https://audio-ssl.itunes.apple.com/itunes-assets/sample_kesariya.m4a",
                  "trackTimeMillis": 268000,
                  "releaseDate": "2022-07-17T07:00:00Z"
                }
              ]
            }
        """.trimIndent()

        val parsed = MusicOnlineSearchService.parseItunesSearchJson(itunesSample)
        assertEquals(1, parsed.size)
        val track = parsed.first()
        assertEquals("Kesariya (From Brahmastra)", track.title)
        assertEquals("Arijit Singh & Pritam", track.artist)
        assertTrue(track.isOnlineLive)
        assertEquals("https://is1-ssl.mzstatic.com/image/thumb/Music122/600x600bb.jpg", track.artworkUrl)
        assertEquals("https://audio-ssl.itunes.apple.com/itunes-assets/sample_kesariya.m4a", track.previewAudioUrl)
        assertEquals("4:28", track.durationLabel)
        assertEquals("30s Preview", track.sourceBadge)
        assertFalse(track.isFullStream)
        assertEquals(MusicMood.BOLLYWOOD, track.mood)

        val audiusSample = """
            {
              "data": [
                {
                  "id": "D7KyD",
                  "title": "Midnight Lofi Study",
                  "duration": 215,
                  "genre": "Lo-Fi",
                  "mood": "Chill",
                  "release_date": "2025-11-01T00:00:00Z",
                  "is_streamable": true,
                  "artwork": {
                    "480x480": "https://creatornode.audius.co/content/art480.jpg"
                  },
                  "user": {
                    "name": "Kaito LoFi"
                  }
                }
              ]
            }
        """.trimIndent()

        val audiusParsed = MusicOnlineSearchService.parseAudiusJson(audiusSample, "https://discoveryprovider.audius.co")
        assertEquals(1, audiusParsed.size)
        val fullTrack = audiusParsed.first()
        assertEquals("Midnight Lofi Study", fullTrack.title)
        assertEquals("Kaito LoFi", fullTrack.artist)
        assertTrue(fullTrack.isOnlineLive)
        assertTrue(fullTrack.isFullStream)
        assertEquals("Full • Ad-Free", fullTrack.sourceBadge)
        assertEquals("3:35", fullTrack.durationLabel)
        assertEquals("https://discoveryprovider.audius.co/v1/tracks/D7KyD/stream?app_name=WebNexus", fullTrack.previewAudioUrl)
    }

    @Test
    fun `local phone audio helper serializes and deserializes offline tracks preserving content uris`() {
        val sampleTracks = listOf(
            MusicTrack(
                id = "phone_101",
                title = "Apna Bana Le (Offline MP3)",
                artist = "Arijit Singh",
                album = "Phone Downloads",
                mood = MusicMood.BOLLYWOOD,
                language = "Offline MP3",
                durationLabel = "4:21",
                durationMillis = 261_000L,
                bpm = 100,
                artworkUrl = null,
                previewAudioUrl = "content://com.android.externalstorage.documents/document/primary%3ADownload%2Fapna_bana_le.mp3",
                externalListenUrl = "https://music.youtube.com/search?q=Apna+Bana+Le",
                accentHex = 0xFF22E58A,
                isOnlineLive = false,
                isFullStream = true,
                sourceBadge = "Offline • Ad-Free",
                releaseYear = "Local"
            )
        )

        val json = LocalPhoneAudioHelper.serializeTracks(sampleTracks)
        val decoded = LocalPhoneAudioHelper.deserializeTracks(json)
        assertEquals(1, decoded.size)
        val restored = decoded.first()
        assertEquals("phone_101", restored.id)
        assertEquals("Apna Bana Le (Offline MP3)", restored.title)
        assertEquals("Arijit Singh", restored.artist)
        assertEquals("4:21", restored.durationLabel)
        assertEquals(261_000L, restored.durationMillis)
        assertEquals(
            "content://com.android.externalstorage.documents/document/primary%3ADownload%2Fapna_bana_le.mp3",
            restored.previewAudioUrl
        )
        assertTrue(restored.isFullStream)
        assertFalse(restored.isOnlineLive)
        assertEquals("Offline • Ad-Free", restored.sourceBadge)
    }

    @Test
    fun `music online search parses internet archive json and constructs full mp3 stream urls`() {
        val archiveSearchJson = """
            {
              "response": {
                "docs": [
                  {
                    "identifier": "raaga_yaman_instrumental_2025",
                    "title": ["Raaga Yaman Evening Flute"],
                    "creator": "Pandit Hariprasad Studio",
                    "year": "2025"
                  }
                ]
              }
            }
        """.trimIndent()
        val docs = MusicOnlineSearchService.parseArchiveSearchJson(archiveSearchJson)
        assertEquals(1, docs.size)
        val doc = docs.first()
        assertEquals("raaga_yaman_instrumental_2025", doc.identifier)
        assertEquals("Raaga Yaman Evening Flute", doc.title)
        assertEquals("Pandit Hariprasad Studio", doc.creator)
        assertEquals("2025", doc.year)

        val archiveFilesJson = """
            {
              "result": [
                { "name": "cover.jpg", "format": "JPEG" },
                { "name": "flute_sample.ogg", "format": "Ogg Vorbis", "length": "30" },
                { "name": "01 Raaga Yaman Full.mp3", "format": "VBR MP3", "source": "original", "length": "04:15" }
              ]
            }
        """.trimIndent()
        val track = MusicOnlineSearchService.pickBestArchiveAudioFile(archiveFilesJson, doc)
        assertTrue(track != null)
        assertEquals("archive_raaga_yaman_instrumental_2025", track!!.id)
        assertTrue(track.isFullStream)
        assertTrue(track.isOnlineLive)
        assertEquals("Archive Full • Ad-Free", track.sourceBadge)
        assertEquals("4:15", track.durationLabel)
        assertEquals(255_000L, track.durationMillis)
        assertEquals(
            "https://archive.org/download/raaga_yaman_instrumental_2025/01%20Raaga%20Yaman%20Full.mp3",
            track.previewAudioUrl
        )
    }

    @Test
    fun `radio browser parser filters only healthy https mp3 aac streams for 24 7 playback`() {
        val radioJson = """
            [
              {
                "stationuuid": "st-valid-1",
                "name": "Bollywood Hungama 24/7",
                "url_resolved": "https://stream.example.com/bollywood.mp3",
                "favicon": "https://stream.example.com/logo.png",
                "tags": "bollywood,hindi,hits",
                "country": "India",
                "codec": "MP3",
                "bitrate": 128,
                "lastcheckok": 1
              },
              {
                "stationuuid": "st-http-blocked",
                "name": "Insecure HTTP Station",
                "url_resolved": "http://stream.example.com/old.mp3",
                "tags": "hindi",
                "codec": "MP3",
                "bitrate": 128,
                "lastcheckok": 1
              },
              {
                "stationuuid": "st-hls-skip",
                "name": "HLS Playlist Station",
                "url_resolved": "https://stream.example.com/live.m3u8",
                "tags": "pop",
                "codec": "AAC",
                "bitrate": 96,
                "lastcheckok": 1
              },
              {
                "stationuuid": "st-broken-0",
                "name": "Offline Broken Station",
                "url_resolved": "https://stream.example.com/down.mp3",
                "tags": "punjabi",
                "codec": "MP3",
                "bitrate": 128,
                "lastcheckok": 0
              }
            ]
        """.trimIndent()

        val stations = MusicOnlineSearchService.parseRadioBrowserJson(radioJson)
        assertEquals(1, stations.size)
        val station = stations.first()
        assertEquals("radio_st-valid-1", station.id)
        assertEquals("Bollywood Hungama 24/7", station.title)
        assertTrue(station.isLiveRadio)
        assertTrue(station.isFullStream)
        assertTrue(station.isOnlineLive)
        assertEquals("LIVE 24/7", station.durationLabel)
        assertEquals("24/7 Radio • 128kbps", station.sourceBadge)
        assertEquals("https://stream.example.com/bollywood.mp3", station.previewAudioUrl)
    }

    @Test
    fun `smart radio tag inference and audius multi query expansion map indian and global searches cleanly`() {
        assertEquals("bollywood", MusicCatalogRepository.inferSmartRadioTag("Arijit Singh Kesariya"))
        assertEquals("bhojpuri", MusicCatalogRepository.inferSmartRadioTag("Pawan Singh Bhojpuri DJ"))
        assertEquals("tamil", MusicCatalogRepository.inferSmartRadioTag("Pushpa 2 Anirudh South Hit"))
        assertEquals("punjabi", MusicCatalogRepository.inferSmartRadioTag("Karan Aujla Tauba Tauba"))
        assertEquals("lofi", MusicCatalogRepository.inferSmartRadioTag("Hindi Lofi Study Mix"))
        assertEquals("hindi", MusicCatalogRepository.inferSmartRadioTag("90s Kumar Sanu Retro"))
        assertEquals("indian", MusicCatalogRepository.inferSmartRadioTag("Nusrat Fateh Ali Khan Sufi"))

        MusicMood.entries.forEach { mood ->
            assertTrue(MusicCatalogRepository.getSaavnMoodQuery(mood, 0).isNotBlank())
            assertTrue(MusicCatalogRepository.getYtMusicMoodQuery(mood, 0).isNotBlank())
        }

        val expanded = MusicOnlineSearchService.buildAudiusExpansionTerms(
            cleaned = "arijit singh lofi",
            tokens = listOf("arijit", "singh", "lofi")
        )
        assertTrue(expanded.contains("arijit singh"))
        assertTrue(expanded.contains("singh lofi"))
        assertTrue(expanded.contains("arijit lofi"))
    }

    @Test
    fun `saavn and youtube audio parsers decode bhojpuri south and meta viral streams cleanly`() {
        val saavnJson = """
            {
              "success": true,
              "data": {
                "results": [
                  {
                    "id": "bhoj_991",
                    "name": "Lollipop &amp; Lagelu",
                    "year": "2024",
                    "duration": 235,
                    "language": "bhojpuri",
                    "album": { "name": "Bhojpuri &quot;DJ&quot; Special" },
                    "artists": { "primary": [ { "name": "Pawan Singh" } ] },
                    "image": [
                      { "quality": "150x150", "url": "https://c.saavncdn.com/art_150.jpg" },
                      { "quality": "500x500", "url": "https://c.saavncdn.com/art_500.jpg" }
                    ],
                    "downloadUrl": [
                      { "quality": "96kbps", "url": "https://aac.saavncdn.com/track_96.mp4" },
                      { "quality": "320kbps", "url": "https://aac.saavncdn.com/track_320.mp4" }
                    ]
                  }
                ]
              }
            }
        """.trimIndent()
        val saavnTracks = MusicOnlineSearchService.parseSaavnSongsJson(saavnJson)
        assertEquals(1, saavnTracks.size)
        val bhoj = saavnTracks.first()
        assertEquals("saavn_bhoj_991", bhoj.id)
        assertEquals("Lollipop & Lagelu", bhoj.title)
        assertEquals("Pawan Singh", bhoj.artist)
        assertEquals("Bhojpuri \"DJ\" Special", bhoj.album)
        assertEquals(MusicMood.BHOJPURI, bhoj.mood)
        assertEquals("https://c.saavncdn.com/art_500.jpg", bhoj.artworkUrl)
        assertEquals("https://aac.saavncdn.com/track_320.mp4", bhoj.previewAudioUrl)
        assertEquals("Full • 320kbps", bhoj.sourceBadge)
        assertEquals("3:55", bhoj.durationLabel)
        assertTrue(bhoj.isFullStream)

        val pipedSearchJson = """
            {
              "items": [
                {
                  "url": "/watch?v=dQw4w9WgXcQ",
                  "title": "Pushpa 2 Kissik Viral Reels Edit",
                  "uploaderName": "South Mass Beats",
                  "duration": 212,
                  "thumbnail": "https://i.ytimg.com/vi/dQw4w9WgXcQ/hqdefault.jpg"
                },
                {
                  "url": "/watch?v=shortClip01",
                  "title": "Too Short Clip",
                  "uploaderName": "Shorts",
                  "duration": 15
                }
              ]
            }
        """.trimIndent()
        val pipedTracks = MusicOnlineSearchService.parsePipedSearchJson(pipedSearchJson)
        assertEquals(1, pipedTracks.size)
        val ytTrack = pipedTracks.first()
        assertEquals("webyt_dQw4w9WgXcQ", ytTrack.id)
        assertEquals("webyt://dQw4w9WgXcQ", ytTrack.previewAudioUrl)
        assertEquals(MusicMood.SOUTH, ytTrack.mood)
        assertEquals("YT Audio • Full", ytTrack.sourceBadge)

        val pipedStreamsJson = """
            {
              "audioStreams": [
                { "url": "https://cdn.example.com/audio_opus.webm", "mimeType": "audio/webm", "bitrate": 160000 },
                { "url": "https://cdn.example.com/audio_aac.m4a", "mimeType": "audio/mp4", "bitrate": 128000 }
              ]
            }
        """.trimIndent()
        assertEquals(
            "https://cdn.example.com/audio_aac.m4a",
            MusicOnlineSearchService.parsePipedAudioStreamsJson(pipedStreamsJson)
        )

        val invidiousSearchJson = """
            [
              {
                "videoId": "abcXYZ12345",
                "title": "Instagram Trending Reel Song 2025",
                "author": "Meta Viral Audio",
                "lengthSeconds": 195,
                "videoThumbnails": [
                  { "quality": "medium", "url": "https://inv.example.com/vi/abcXYZ12345/mqdefault.jpg" },
                  { "quality": "high", "url": "https://inv.example.com/vi/abcXYZ12345/hqdefault.jpg" }
                ]
              }
            ]
        """.trimIndent()
        val invTracks = MusicOnlineSearchService.parseInvidiousSearchJson(invidiousSearchJson)
        assertEquals(1, invTracks.size)
        assertEquals("webyt_abcXYZ12345", invTracks.first().id)
        assertEquals("webyt://abcXYZ12345", invTracks.first().previewAudioUrl)
        assertEquals(MusicMood.META_REELS, invTracks.first().mood)
        assertEquals("https://inv.example.com/vi/abcXYZ12345/hqdefault.jpg", invTracks.first().artworkUrl)

        val invStreamsJson = """
            {
              "adaptiveFormats": [
                { "type": "video/mp4", "url": "https://cdn.example.com/video.mp4", "bitrate": "1200000" },
                { "type": "audio/mp4; codecs=\"mp4a.40.2\"", "url": "https://cdn.example.com/audio_hd.m4a", "bitrate": "130000" }
              ]
            }
        """.trimIndent()
        assertEquals(
            "https://cdn.example.com/audio_hd.m4a",
            MusicOnlineSearchService.parseInvidiousAudioStreamsJson(invStreamsJson)
        )
    }

    @Test
    fun `manifest declares background MusicPlaybackService with mediaPlayback type and notification permission`() {
        val manifestFile = listOf(
            File("src/main/AndroidManifest.xml"),
            File("app/src/main/AndroidManifest.xml")
        ).firstOrNull { it.exists() }
        assertTrue("AndroidManifest.xml must exist", manifestFile != null)
        val xml = manifestFile!!.readText()
        assertTrue(xml.contains("android.permission.FOREGROUND_SERVICE"))
        assertTrue(xml.contains("android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"))
        assertTrue(xml.contains("android.permission.POST_NOTIFICATIONS"))
        assertTrue(xml.contains(".service.MusicPlaybackService"))
        assertTrue(xml.contains("android:foregroundServiceType=\"mediaPlayback\""))
        assertTrue(xml.contains("androidx.media3.session.MediaSessionService"))
    }

    @Test
    fun `classic pre-2026 catalog has curated legal bollywood south hollywood and series merged into allCatalogMovies`() {
        val classics = PremiumCatalogData.classicMovies
        assertTrue("Expected at least 20 legal pre-2026 classic films & series", classics.size >= 20)
        assertTrue(classics.all { it.isClassicPublicDomain })
        assertTrue(classics.all { !it.isUpcoming })
        assertTrue(classics.all { (it.releaseYear.toIntOrNull() ?: 9999) < 2026 })
        assertTrue(classics.all { it.directRedirectUrl.startsWith("https://archive.org/") })

        // Verify all major categories are legally covered: Bollywood, South, Hollywood, Series
        assertTrue(classics.any { it.category == PremiumMediaCategory.BOLLYWOOD })
        assertTrue(classics.any { it.category == PremiumMediaCategory.SOUTH })
        assertTrue(classics.any { it.category == PremiumMediaCategory.HOLLYWOOD })
        assertTrue(classics.any { it.category == PremiumMediaCategory.SERIES })

        assertTrue(classics.any { it.title.contains("Awaara", ignoreCase = true) })
        assertTrue(classics.any { it.title.contains("Mayabazar", ignoreCase = true) })
        assertTrue(classics.any { it.title.contains("Charade", ignoreCase = true) })
        assertTrue(classics.any { it.title.contains("Sherlock Holmes", ignoreCase = true) })

        val allMovies = PremiumCatalogData.allCatalogMovies
        assertEquals(
            PremiumCatalogData.newReleases.size + classics.size,
            allMovies.size
        )
        assertEquals(allMovies.size, allMovies.map { it.id }.toSet().size)
    }

    @Test
    fun `online movie search parses archive metadata, picks feature mp4 over trailer, and builds legal portal urls`() {
        val searchJson = """
            {
              "response": {
                "docs": [
                  {
                    "identifier": "awaara_1951_classic",
                    "title": ["Awaara (1951)"],
                    "creator": "Raj Kapoor",
                    "year": "1951",
                    "description": "<p>Classic <b>Hindi</b> drama by Raj Kapoor.</p>",
                    "downloads": 84210
                  }
                ]
              }
            }
        """.trimIndent()
        val docs = OnlineMovieSearchService.parseArchiveMovieSearchJson(searchJson)
        assertEquals(1, docs.size)
        val doc = docs.first()
        assertEquals("awaara_1951_classic", doc.identifier)
        assertEquals("Awaara (1951)", doc.title)
        assertEquals("Raj Kapoor", doc.creator)
        assertEquals("1951", doc.year)
        assertEquals(84210, doc.downloads)
        assertFalse(doc.description.contains("<p>"))

        val filesJson = """
            {
              "result": [
                { "name": "awaara_trailer.mp4", "size": "12000000", "length": "120" },
                { "name": "Awaara 1951 Full Movie.mp4", "source": "original", "size": "786432000", "length": "02:50:00" }
              ]
            }
        """.trimIndent()
        val pick = OnlineMovieSearchService.pickBestArchiveVideoFile(filesJson, doc.identifier)
        assertTrue(pick != null)
        assertEquals(
            "https://archive.org/download/awaara_1951_classic/Awaara%201951%20Full%20Movie.mp4",
            pick!!.downloadUrl
        )
        assertEquals("MP4", pick.formatLabel)
        assertEquals("750 MB", pick.sizeLabel)
        assertEquals("2h 50m", pick.durationLabel)

        val archiveWeb = OnlineMovieSearchService.buildArchiveMoviesSearchUrl("Mughal e Azam")
        assertTrue(archiveWeb.startsWith("https://archive.org/search?query="))
        val ytOfficial = OnlineMovieSearchService.buildYoutubeOfficialFreeMovieUrl("Pyaasa 1957")
        assertTrue(ytOfficial.startsWith("https://www.youtube.com/results?search_query="))
        val plexFree = OnlineMovieSearchService.buildPlexFreeSearchUrl("Awaara")
        assertTrue(plexFree.startsWith("https://watch.plex.tv/search?q="))
    }

    @Test
    fun `archive stream bundle parser extracts multi quality variants, series episodes, and subtitles for mx player`() {
        assertEquals(
            "Charade_1963",
            OnlineMovieSearchService.extractArchiveIdentifierFromUrl("https://archive.org/details/Charade_1963")
        )
        assertEquals(
            "FlashGordon1936",
            OnlineMovieSearchService.extractArchiveIdentifierFromUrl("https://archive.org/download/FlashGordon1936/ep1.mp4")
        )

        val seriesMetadataJson = """
            {
              "result": [
                { "name": "Ep01_Planet_Mongo.mp4", "source": "original", "height": "720", "size": "320000000", "length": "1200" },
                { "name": "Ep01_Planet_Mongo_512kb.mp4", "source": "derivative", "height": "360", "size": "95000000", "length": "1200" },
                { "name": "Ep02_Tunnel_of_Terror.mp4", "source": "original", "height": "720", "size": "310000000", "length": "1180" },
                { "name": "english_cc.vtt", "format": "WebVTT" },
                { "name": "hindi_subtitles.srt", "format": "SubRip" }
              ]
            }
        """.trimIndent()

        val bundle = OnlineMovieSearchService.parseArchiveItemStreamsBundle(seriesMetadataJson, "FlashGordon1936")
        assertTrue(bundle != null)
        assertEquals(2, bundle!!.episodes.size)
        assertEquals(2, bundle.episodes.first().variants.size)
        assertEquals("720p HD", bundle.episodes.first().variants.first().label)
        assertEquals("360p Saver", bundle.episodes.first().variants[1].label)
        assertEquals(2, bundle.subtitles.size)
        assertTrue(bundle.subtitles.any { it.mimeType == "text/vtt" })
        assertTrue(bundle.subtitles.any { it.mimeType == "application/x-subrip" })

        // Verify HD original beats _512kb derivative and multi-language variants both survive
        val multiLangJson = """
            {
              "result": [
                { "name": "HeroFilm_512kb.mp4", "source": "derivative", "height": "240", "size": "70000000", "length": "5400" },
                { "name": "HeroFilm_720p_hindi.mp4", "source": "original", "height": "720", "size": "720000000", "length": "5400" },
                { "name": "HeroFilm_720p_english.mp4", "source": "original", "height": "720", "size": "710000000", "length": "5400" }
              ]
            }
        """.trimIndent()
        val hdPick = OnlineMovieSearchService.pickBestArchiveVideoFile(multiLangJson, "herofilm_id")
        assertTrue(hdPick != null)
        assertEquals("720p HD", hdPick!!.qualityLabel)
        assertFalse(hdPick.isLowBitrateDerivative)

        val multiLangBundle = OnlineMovieSearchService.parseArchiveItemStreamsBundle(multiLangJson, "herofilm_id")
        assertTrue(multiLangBundle != null)
        assertEquals(1, multiLangBundle!!.episodes.size)
        val langs = multiLangBundle.episodes.first().variants.mapNotNull { it.languageLabel }
        assertTrue(langs.contains("Hindi"))
        assertTrue(langs.contains("English"))
    }

    @Test
    fun `spotify music groups, sleep timer formatting, and online movie title normalization work accurately`() {
        assertEquals(
            MusicMood.BHOJPURI,
            MusicCatalogRepository.detectGroupFromTrackOrQuery(
                trackTitle = "Lollipop Lagelu",
                trackArtist = "Pawan Singh",
                trackLanguage = "Bhojpuri",
                trackMood = MusicMood.ALL
            )
        )
        assertEquals(
            MusicMood.WEDDING_SHAADI,
            MusicCatalogRepository.detectGroupFromTrackOrQuery(
                trackTitle = "Banno Ki Mehndi Baraat",
                trackArtist = "DJ Wedding Mix",
                trackLanguage = "Hindi",
                trackMood = MusicMood.ALL
            )
        )
        assertEquals(
            MusicMood.SAD_HEARTBREAK,
            MusicCatalogRepository.detectGroupFromTrackOrQuery(
                trackTitle = "Filhall",
                trackArtist = "B Praak",
                trackLanguage = "Hindi",
                trackMood = MusicMood.ALL
            )
        )

        assertEquals("30:00", MusicSleepTimerManager.formatCountdown(1800L))
        assertEquals("1:30:00", MusicSleepTimerManager.formatCountdown(5400L))
        assertEquals("00:05", MusicSleepTimerManager.formatCountdown(5L))

        assertEquals(
            "Awaara",
            MoviePosterLookupService.normalizeOnlineMovieTitle("Awaara (1951) Full Hindi Movie HD 720p")
        )
        assertEquals(
            "Sholay",
            MoviePosterLookupService.normalizeOnlineMovieTitle("Sholay [1975] Restored 1080p BluRay")
        )
        assertEquals(
            "Charade",
            MoviePosterLookupService.normalizeOnlineMovieTitle("Charade (1963) Public Domain Colorized")
        )

        assertEquals(
            "pawan singh bhojpuri",
            MusicOnlineSearchService.simplifyMusicSearchQuery("pawan singh ka new bhojpuri full song mp3")
        )
        assertEquals(
            "kesariya",
            MusicOnlineSearchService.simplifyMusicSearchQuery("kesariya full audio official")
        )
    }

    @Test
    fun `sports time utilities format match countdown and local schedule accurately`() {
        val now = 1_700_000_000_000L
        assertEquals("01h 05m 30s", SportsCatalogRepository.formatMatchCountdown(now + 3930_000L, now))
        assertEquals("Starting Soon", SportsCatalogRepository.formatMatchCountdown(now - 5000L, now))
        assertEquals("Scheduled", SportsCatalogRepository.formatMatchCountdown(null, now))

        val labelToday = SportsCatalogRepository.formatLocalDateTimeLabel(now + 3_600_000L, now)
        assertTrue(labelToday.startsWith("Today • "))
        val labelTomorrow = SportsCatalogRepository.formatLocalDateTimeLabel(now + 86_400_000L, now)
        assertTrue(labelTomorrow.startsWith("Tomorrow • "))
    }

    @Test
    fun `espn ufc parser extracts main event, headshots, upcoming calendar ranges, and never fakes post bouts as live`() {
        val espnUfcJson = """
            {
              "leagues": [
                {
                  "name": "Ultimate Fighting Championship",
                  "logos": [{ "href": "https://a.espncdn.com/i/teamlogos/leagues/500/ufc.png" }],
                  "calendar": [
                    { "label": "UFC Fight Night: Rodriguez vs. Garcia", "startDate": "2027-01-17T01:00Z", "endDate": "2027-01-17T07:59Z" }
                  ]
                }
              ],
              "events": [
                {
                  "id": "600062421",
                  "name": "UFC Fight Night: Rodriguez vs. Garcia",
                  "date": "2027-01-16T22:00Z",
                  "competitions": [
                    {
                      "date": "2027-01-16T22:00Z",
                      "status": { "period": 3, "type": { "state": "post", "shortDetail": "Final" } },
                      "competitors": [
                        { "id": "1001", "athlete": { "displayName": "Prelim Fighter A" }, "records": [{ "summary": "10-2-0" }] },
                        { "id": "1002", "athlete": { "displayName": "Prelim Fighter B" }, "records": [{ "summary": "9-3-0" }] }
                      ]
                    },
                    {
                      "date": "2027-01-17T01:00Z",
                      "type": { "abbreviation": "Featherweight" },
                      "status": { "period": 1, "type": { "state": "pre", "shortDetail": "1/16 - 8:00 PM EST" } },
                      "venue": { "fullName": "UFC Apex", "address": { "city": "Las Vegas" } },
                      "broadcasts": [{ "names": ["ESPN+"] }],
                      "competitors": [
                        { "id": "3023804", "athlete": { "displayName": "Steve Garcia" }, "records": [{ "summary": "19-6-0" }] },
                        { "id": "3155420", "athlete": { "displayName": "Yair Rodriguez" }, "records": [{ "summary": "21-5-0" }] }
                      ]
                    }
                  ]
                },
                {
                  "id": "600050000",
                  "name": "UFC Finished Card",
                  "date": "2026-12-01T01:00Z",
                  "competitions": [
                    {
                      "date": "2026-12-01T01:00Z",
                      "status": { "period": 5, "type": { "state": "post", "description": "Final" } },
                      "competitors": [
                        { "id": "4683786", "athlete": { "displayName": "Fighter Red" } },
                        { "id": "2614933", "athlete": { "displayName": "Fighter Blue" } }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val ufcParsed = LiveSportsNetworkService.parseEspnScoreboardJson(espnUfcJson, SportsDiscipline.UFC, "UFC")
        assertEquals(2, ufcParsed.size)

        val upcomingMain = ufcParsed[0]
        assertEquals(MatchStatus.UPCOMING, upcomingMain.status)
        assertEquals("Steve Garcia", upcomingMain.teamAFull)
        assertEquals("Yair Rodriguez", upcomingMain.teamBFull)
        assertEquals("https://a.espncdn.com/i/headshots/mma/players/full/3023804.png", upcomingMain.teamALogoUrl)
        assertEquals("https://a.espncdn.com/i/headshots/mma/players/full/3155420.png", upcomingMain.teamBLogoUrl)
        assertTrue(upcomingMain.startEpochMillis != null)
        assertEquals(2, upcomingMain.ufcBoutDetail?.fightCard?.size)

        val completedCard = ufcParsed[1]
        assertEquals(MatchStatus.FINAL, completedCard.status)

        val ranges = LiveSportsNetworkService.extractEspnCalendarDateRanges(espnUfcJson, nowMillis = 1_790_000_000_000L)
        assertTrue(ranges.contains("20270116-20270118"))
    }

    @Test
    fun `bbc cricket fixtures html parser decodes real live and upcoming matches accurately`() {
        val innerJson = """
            {
              "data": {
                "sport-data-scores-fixtures?todayDate=2026-12-14": {
                  "data": {
                    "eventGroups": [
                      {
                        "secondaryGroups": [
                          {
                            "events": [
                              {
                                "id": "e-239661",
                                "startDateTime": "2026-12-14T08:30:00.000Z",
                                "status": "InPlay",
                                "groundName": "Wankhede Stadium, Mumbai",
                                "tournamentName": "Women's One Day Match",
                                "matchSummary": { "resultString": "India A Women are 173 for 1 with 23.5 overs remaining" },
                                "participants": {
                                  "homeTeam": {
                                    "name": "India A Women",
                                    "shortName": "India A W",
                                    "innings": [{ "runs": "173", "wickets": "1", "overs": "26.1", "isLive": true }]
                                  },
                                  "awayTeam": {
                                    "name": "England A Women",
                                    "shortName": "England A W"
                                  }
                                },
                                "conciseViewScorecardLinkUrl": "/sport/cricket/live/c86699"
                              },
                              {
                                "id": "e-237263",
                                "startDateTime": "2026-12-16T08:30:00.000Z",
                                "status": "PreEvent",
                                "groundName": "M.Chinnaswamy Stadium, Bengaluru",
                                "tournamentName": "Men's One Day International Series",
                                "matchSummary": { "resultString": "Teams will be announced at the toss" },
                                "participants": {
                                  "homeTeam": { "name": "India", "shortName": "India" },
                                  "awayTeam": { "name": "Sri Lanka", "shortName": "Sri Lanka" }
                                }
                              },
                              {
                                "id": "e-empty",
                                "status": "PreEvent",
                                "participants": { "homeTeam": {}, "awayTeam": {} }
                              }
                            ]
                          }
                        ]
                      }
                    ]
                  }
                }
              }
            }
        """.trimIndent().replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "")

        val html = "<script>window.__INITIAL_DATA__=\"$innerJson\";</script>"
        val parsed = LiveSportsNetworkService.parseBbcCricketHtml(html)
        assertEquals(2, parsed.size)

        val liveMatch = parsed[0]
        assertEquals(MatchStatus.LIVE, liveMatch.status)
        assertEquals("India A Women", liveMatch.teamAFull)
        assertEquals("173/1* (26.1)", liveMatch.teamAScore)
        assertEquals("https://www.bbc.com/sport/cricket/live/c86699", liveMatch.officialLegalUrl)

        val upcomingMatch = parsed[1]
        assertEquals(MatchStatus.UPCOMING, upcomingMatch.status)
        assertEquals("India", upcomingMatch.teamAFull)
        assertEquals("Sri Lanka", upcomingMatch.teamBFull)
        assertEquals("Men's One Day International Series", upcomingMatch.competition)
        assertTrue(upcomingMatch.startEpochMillis != null)
    }

    @Test
    fun `live sports network parses cricinfo RSS without fabricating timestamps and keeps only cricket and ufc channels`() {
        val sampleRssXml = """
            <?xml version="1.0" encoding="utf-8"?>
            <rss version="2.0">
              <channel>
                <title>ESPNcricinfo - Live Scores</title>
                <item>
                  <title>Australia 307/6 &amp; 379/10 * v New Zealand 480/10</title>
                  <description>2nd Test, Trans-Tasman Trophy, Day 4</description>
                  <link>https://www.espncricinfo.com/series/aus-vs-nz-2026/match/1429812/live-cricket-score</link>
                  <guid>https://www.espncricinfo.com/series/aus-vs-nz-2026/match/1429812/live-cricket-score</guid>
                </item>
                <item>
                  <title>Abu Dhabi Knight Riders v Dubai Capitals</title>
                  <description>ILT20</description>
                  <link>https://www.espncricinfo.com/series/ilt20/match/1557472</link>
                  <guid>https://www.espncricinfo.com/series/ilt20/match/1557472</guid>
                </item>
              </channel>
            </rss>
        """.trimIndent()
        val parsed = LiveSportsNetworkService.parseCricinfoRssXml(sampleRssXml)
        assertEquals(2, parsed.size)
        val firstMatch = parsed.first()
        assertEquals(MatchStatus.LIVE, firstMatch.status)
        assertEquals("Australia", firstMatch.teamAFull)
        assertEquals("New Zealand", firstMatch.teamBFull)
        assertEquals("307/6 & 379/10 *", firstMatch.teamAScore)
        assertEquals("480/10", firstMatch.teamBScore)
        assertTrue(firstMatch.startEpochMillis == null)

        val secondMatch = parsed[1]
        assertEquals(MatchStatus.UPCOMING, secondMatch.status)
        assertTrue(secondMatch.startEpochMillis == null)

        val channels = LiveSportsNetworkService.getVerifiedLiveChannels()
        assertTrue(channels.all { it.discipline == SportsDiscipline.CRICKET || it.discipline == SportsDiscipline.UFC })
        assertTrue(channels.none { it.launchUrl.contains("youtube", ignoreCase = true) || it.launchUrl.contains("youtu.be", ignoreCase = true) })
        assertTrue(channels.any { it.discipline == SportsDiscipline.CRICKET && it.name.contains("Hotstar") })
        assertTrue(channels.any { it.discipline == SportsDiscipline.CRICKET && it.name.contains("FanCode") })
        assertTrue(channels.any { it.discipline == SportsDiscipline.CRICKET && it.launchUrl == "https://www.wavespb.com/" })
        assertTrue(channels.any { it.discipline == SportsDiscipline.UFC && it.name.contains("Sony LIV") })
        val wtvChannel = channels.firstOrNull { it.id == "ch_wtv_hype" }
        assertTrue(wtvChannel != null)
        assertEquals(SportsDiscipline.UFC, wtvChannel!!.discipline)
        assertEquals("https://w.tv/", wtvChannel.launchUrl)
        assertTrue(wtvChannel.isFree)

        val daznChannel = channels.firstOrNull { it.id == "ch_dazn_free" }
        assertTrue(daznChannel != null)
        assertEquals(SportsDiscipline.UFC, daznChannel!!.discipline)
        assertEquals("https://www.dazn.com/", daznChannel.launchUrl)
        assertTrue(daznChannel.isFree)
    }

    @Test
    fun `hype fc dubai event resolves real Dec 14 kickoff window on W_tv and never points to YouTube`() {
        val kickoffUtc = LiveSportsNetworkService.parseIsoTimestampMillis("2026-12-14T15:30:00Z")!!

        val preEvent = LiveSportsNetworkService.buildHypeFcDubaiEvent(nowMillis = kickoffUtc - 30 * 60_000L)
        assertEquals(MatchStatus.UPCOMING, preEvent.status)
        assertEquals("Owais Yaqoob (IND)", preEvent.teamAFull)
        assertEquals("Rizwan Ali (PAK)", preEvent.teamBFull)
        assertEquals("W.tv Live", preEvent.broadcasterName)
        assertEquals("https://w.tv/", preEvent.officialLegalUrl)
        assertTrue(preEvent.inAppStreamUrl == null)
        assertEquals(kickoffUtc, preEvent.startEpochMillis)
        assertTrue(preEvent.venue.contains("Dubai"))
        assertTrue((preEvent.ufcBoutDetail?.fightCard?.size ?: 0) >= 2)

        val liveEvent = LiveSportsNetworkService.buildHypeFcDubaiEvent(nowMillis = kickoffUtc + 60 * 60_000L)
        assertEquals(MatchStatus.LIVE, liveEvent.status)
        assertTrue(liveEvent.startTimeLabel.startsWith("LIVE NOW"))

        val finalEvent = LiveSportsNetworkService.buildHypeFcDubaiEvent(nowMillis = kickoffUtc + 6 * 3600_000L)
        assertEquals(MatchStatus.FINAL, finalEvent.status)

        val platform = LiveSportsNetworkService.resolveRealPlatformForMatch(preEvent)
        assertEquals("W.tv Live (Hype FC)", platform.name)
        assertEquals("https://w.tv/", platform.primaryUrl)
        assertEquals("https://www.dazn.com/", platform.secondaryUrl)
        assertTrue(platform.isFree)
    }

    @Test
    fun `real platform resolver routes each cricket and ufc competition to its authentic broadcaster and includes yesterday UTC`() {
        val ufcMatch = com.example.model.SportsMatchEntry(
            id = "ufc_1",
            title = "UFC Main Event",
            competition = "UFC Fight Night",
            discipline = SportsDiscipline.UFC,
            status = MatchStatus.UPCOMING,
            venue = "UFC Apex",
            startTimeLabel = "Tomorrow",
            teamAShort = "A",
            teamAFull = "Fighter A",
            teamAScore = "10-0",
            teamBShort = "B",
            teamBFull = "Fighter B",
            teamBScore = "9-1",
            broadcasterName = "Sony LIV",
            statusTicker = "Main Card",
            accentHex = 0xFFFF5C7A,
            secondaryHex = 0xFF2CE6FF,
            officialLegalUrl = "https://www.ufc.com/events"
        )
        val ufcPlatform = LiveSportsNetworkService.resolveRealPlatformForMatch(ufcMatch)
        assertEquals("Sony LIV UFC", ufcPlatform.name)
        assertEquals("https://www.sonyliv.com/sports/ufc", ufcPlatform.primaryUrl)

        val bblMatch = ufcMatch.copy(
            id = "cric_bbl",
            competition = "Big Bash League (BBL)",
            discipline = SportsDiscipline.CRICKET,
            venue = "Melbourne",
            officialLegalUrl = "https://www.espncricinfo.com/"
        )
        assertEquals("FanCode Cricket", LiveSportsNetworkService.resolveRealPlatformForMatch(bblMatch).name)

        val indMatch = bblMatch.copy(
            id = "cric_ind",
            competition = "India vs Australia Test",
            venue = "Wankhede"
        )
        assertEquals("JioHotstar Cricket", LiveSportsNetworkService.resolveRealPlatformForMatch(indMatch).name)

        val fixedUtcNoonDec14 = 1797249600000L // 2026-12-14T12:00:00Z
        val dates = LiveSportsNetworkService.buildUpcomingDateStrings(nowMillis = fixedUtcNoonDec14, daysAhead = 4, daysBack = 1)
        assertEquals(5, dates.size)
        assertEquals("2026-12-13", dates.first())
        assertEquals("2026-12-14", dates[1])
    }

    @Test
    fun `sports m3u parser extracts https live hls channels with logos and routes combat vs cricket channels cleanly`() {
        val sampleM3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="MMAFight.us" tvg-logo="https://cdn.example.com/mma.png" group-title="Sports",Combat MMA TV (1080p) [Geo-blocked]
            https://cdn.example.com/live/mma.m3u8
            #EXTINF:-1 tvg-id="DDSports.in" tvg-logo="https://cdn.example.com/dd.png" group-title="Sports",DD Sports India
            https://cdn.example.com/live/ddsports.m3u8
            #EXTINF:-1 tvg-id="NewsOnly.in" group-title="News",Random News Channel
            https://cdn.example.com/live/news.m3u8
            #EXTINF:-1 tvg-id="Insecure.us" group-title="Sports",Old Insecure Stream
            http://cdn.example.com/live/insecure.m3u8
        """.trimIndent()

        val allParsed = LiveSportsNetworkService.parseSportsM3uPlaylist(sampleM3u, filterIndiaOnly = false)
        assertEquals(3, allParsed.size)
        assertTrue(allParsed.none { it.streamM3u8Url?.startsWith("http://") == true })

        val combat = allParsed.first { it.name == "Combat MMA TV" }
        assertEquals(SportsDiscipline.UFC, combat.discipline)
        assertEquals("https://cdn.example.com/live/mma.m3u8", combat.streamM3u8Url)
        assertEquals("https://cdn.example.com/mma.png", combat.logoUrl)
        assertEquals("LIVE IN APP", combat.badge)

        val ddSports = allParsed.first { it.name == "DD Sports India" }
        assertEquals(SportsDiscipline.CRICKET, ddSports.discipline)
        assertEquals("https://cdn.example.com/live/ddsports.m3u8", ddSports.streamM3u8Url)

        val indiaOnlyParsed = LiveSportsNetworkService.parseSportsM3uPlaylist(sampleM3u, filterIndiaOnly = true)
        assertEquals(2, indiaOnlyParsed.size)
        assertTrue(indiaOnlyParsed.none { it.name == "Random News Channel" })
    }

    @Test
    fun `car edition catalog keeps only bmw mercedes audi brands plus 21 transparent logos and customization defaults`() {
        val brandEditions = com.example.ui.components.CarEdition.brandEditions
        assertEquals(3, brandEditions.size)
        assertTrue(brandEditions.contains(com.example.ui.components.CarEdition.BMW_M))
        assertTrue(brandEditions.contains(com.example.ui.components.CarEdition.MERCEDES_AMG))
        assertTrue(brandEditions.contains(com.example.ui.components.CarEdition.AUDI_RS))

        val customLogos = com.example.ui.components.CarEdition.customLogoEditions
        assertEquals(21, customLogos.size)
        assertTrue(customLogos.all { it.customDrawableRes != null })

        val editions = com.example.ui.components.CarEdition.entries
        assertEquals(24, editions.size)
        assertEquals(24, editions.map { it.id }.toSet().size)

        // Check kept brands, custom logo lookup, and removed brand fallback to BMW_M
        assertEquals(com.example.ui.components.CarEdition.BMW_M, com.example.ui.components.CarEdition.fromId("bmw_m"))
        assertEquals(com.example.ui.components.CarEdition.MERCEDES_AMG, com.example.ui.components.CarEdition.fromId("mercedes_amg"))
        assertEquals(com.example.ui.components.CarEdition.AUDI_RS, com.example.ui.components.CarEdition.fromId("audi_rs"))
        assertEquals(com.example.ui.components.CarEdition.CUSTOM_RETRO_GOLD, com.example.ui.components.CarEdition.fromId("custom_retro_gold"))
        assertEquals(com.example.ui.components.CarEdition.BMW_M, com.example.ui.components.CarEdition.fromId("porsche_gt"))
        assertEquals(com.example.ui.components.CarEdition.BMW_M, com.example.ui.components.CarEdition.fromId("ferrari_scuderia"))
        assertEquals(com.example.ui.components.CarEdition.BMW_M, com.example.ui.components.CarEdition.fromId("lamborghini_squadra"))
        assertEquals(com.example.ui.components.CarEdition.BMW_M, com.example.ui.components.CarEdition.fromId("unknown_fallback"))

        // Check each has rich edge palette and non-empty badge labels
        editions.forEach { car ->
            assertTrue("${car.title} must have at least 4 edge color stops", car.edgeColors.size >= 4)
            assertTrue("${car.title} must have non-blank badge label", car.badgeLabel.isNotBlank())
            assertTrue("${car.title} must have non-blank subtitle", car.subtitle.isNotBlank())
        }

        // Verify customization defaults and presets
        val defaultConfig = com.example.ui.components.CarRgbCustomization()
        assertEquals(com.example.ui.components.CarEdition.BMW_M, defaultConfig.edition)
        assertEquals(com.example.ui.components.RgbColorPreset.AUTO_MOOD, defaultConfig.colorPreset)
        assertEquals(com.example.ui.components.LogoMotionMode.BEAT_PULSE, defaultConfig.motionMode)
        assertEquals(com.example.ui.components.RgbColorPreset.TOXIC_LIME, com.example.ui.components.RgbColorPreset.fromId("toxic_lime"))
        assertEquals(com.example.ui.components.LogoMotionMode.SMOOTH_FLOAT, com.example.ui.components.LogoMotionMode.fromId("smooth_float"))

        // Verify full perimeter edge color palette validity
        editions.forEach { edition ->
            assertTrue(edition.edgeColors.isNotEmpty())
            assertTrue(edition.edgeColors.first() == edition.edgeColors.last())
        }

        // Verify service intent constants & RGB toggle state synchronization
        assertEquals("extra_open_rgb_show", com.example.service.MusicPlaybackService.EXTRA_OPEN_RGB_SHOW)
        assertEquals("extra_toggle_rgb_show", com.example.service.MusicPlaybackService.EXTRA_TOGGLE_RGB_SHOW)
        assertEquals("extra_set_rgb_show", com.example.service.MusicPlaybackService.EXTRA_SET_RGB_SHOW)
        assertEquals("com.example.action.TURN_OFF_RGB", com.example.service.MusicPlaybackService.ACTION_TURN_OFF_RGB)

        com.example.service.MusicRgbStateHolder.setActive(false)
        assertFalse(com.example.service.MusicRgbStateHolder.isRgbShowActive.value)
        assertTrue(com.example.service.MusicRgbStateHolder.toggle())
        assertTrue(com.example.service.MusicRgbStateHolder.isRgbShowActive.value)
        com.example.service.MusicRgbStateHolder.setActive(true)
        assertTrue(com.example.service.MusicRgbStateHolder.isRgbShowActive.value)
        assertFalse(com.example.service.MusicRgbStateHolder.toggle())
        assertFalse(com.example.service.MusicRgbStateHolder.isRgbShowActive.value)
    }

    @Test
    fun `music deduplication collapses duplicate variants preferring full streams and respects explicit lofi modifiers`() {
        val preview = MusicTrack(
            id = "itunes_1",
            title = "Kesariya (From Brahmastra) [Official Audio]",
            artist = "Arijit Singh, Pritam",
            album = "Brahmastra",
            mood = MusicMood.ROMANTIC_LOVE,
            language = "Hindi",
            durationLabel = "4:28",
            durationMillis = 268_000L,
            bpm = 92,
            previewAudioUrl = "https://audio-ssl.itunes.apple.com/preview.m4a",
            externalListenUrl = "https://music.youtube.com/search?q=Kesariya",
            accentHex = 0xFF00E5FF,
            isOnlineLive = true,
            isFullStream = false,
            sourceBadge = "30s Preview"
        )
        val saavnFull = preview.copy(
            id = "saavn_99",
            title = "Kesariya (Full Song Lyrics)",
            artist = "Arijit Singh & Pritam",
            previewAudioUrl = "https://aac.saavncdn.com/kesariya_320.mp4",
            isFullStream = true,
            sourceBadge = "Full • 320kbps"
        )
        val lofiVariant = preview.copy(
            id = "webyt_abc",
            title = "Kesariya Lofi Slowed Reverb",
            artist = "Arijit Singh",
            previewAudioUrl = "webyt://abc",
            isFullStream = true,
            sourceBadge = "YT Audio • Full"
        )

        val collapsedDefault = MusicOnlineSearchService.deduplicateTracks(
            listOf(preview, saavnFull, lofiVariant),
            preserveVariantTags = false
        )
        assertEquals(1, collapsedDefault.size)
        assertEquals("saavn_99", collapsedDefault.first().id)

        val preservedVariants = MusicOnlineSearchService.deduplicateTracks(
            listOf(saavnFull, lofiVariant),
            preserveVariantTags = true
        )
        assertEquals(2, preservedVariants.size)
    }

    @Test
    fun `mood bpm estimation and related radio progression differentiate energy profiles`() {
        val phonkBpm = MusicCatalogRepository.estimateBpmForMood(MusicMood.WORKOUT_PHONK, "Metamorphosis")
        val partyBpm = MusicCatalogRepository.estimateBpmForMood(MusicMood.PARTY_DJ, "DJ Night")
        val romanticBpm = MusicCatalogRepository.estimateBpmForMood(MusicMood.ROMANTIC_LOVE, "Tum Hi Ho")
        val lofiBpm = MusicCatalogRepository.estimateBpmForMood(MusicMood.LOFI_CHILL, "Midnight Rain")

        assertTrue(phonkBpm > partyBpm)
        assertTrue(partyBpm > romanticBpm)
        assertTrue(romanticBpm > lofiBpm)

        MusicMood.entries.forEach { mood ->
            val related = MusicCatalogRepository.relatedMoodsFor(mood)
            assertTrue("relatedMoodsFor($mood) must not be empty", related.isNotEmpty())
        }
    }

    @Test
    fun `car cockpit skins and mood rgb profiles provide distinct lighting and valid lookups`() {
        val skins = com.example.ui.components.CarSkinTheme.entries
        assertEquals(5, skins.size)
        assertEquals(5, skins.map { it.id }.toSet().size)
        assertEquals(com.example.ui.components.CarSkinTheme.HYPER_TACH, com.example.ui.components.CarSkinTheme.fromId("hyper_tach"))
        assertEquals(com.example.ui.components.CarSkinTheme.GT_CARBON, com.example.ui.components.CarSkinTheme.fromId("gt_carbon"))
        assertEquals(com.example.ui.components.CarSkinTheme.STEALTH_HEX, com.example.ui.components.CarSkinTheme.fromId("stealth_hex"))
        assertEquals(com.example.ui.components.CarSkinTheme.CYBER_GRID, com.example.ui.components.CarSkinTheme.fromId("cyber_grid"))
        assertEquals(com.example.ui.components.CarSkinTheme.PURE_OLED, com.example.ui.components.CarSkinTheme.fromId("pure_oled"))
        assertEquals(com.example.ui.components.CarSkinTheme.HYPER_TACH, com.example.ui.components.CarSkinTheme.fromId("invalid_skin"))

        val partyRgb = com.example.ui.components.resolveMoodRgbProfile(MusicMood.PARTY_DJ)
        val sadRgb = com.example.ui.components.resolveMoodRgbProfile(MusicMood.SAD_HEARTBREAK)
        val romanticRgb = com.example.ui.components.resolveMoodRgbProfile(MusicMood.ROMANTIC_LOVE)
        assertTrue(partyRgb.shimmerDurationMs < sadRgb.shimmerDurationMs)
        assertTrue(partyRgb.intensityBoost > sadRgb.intensityBoost)
        assertFalse(romanticRgb.primaryGlow == sadRgb.primaryGlow)

        MusicMood.entries.forEach { mood ->
            val profile = com.example.ui.components.resolveMoodRgbProfile(mood)
            assertTrue(profile.tagLabel.isNotBlank())
            assertTrue(profile.shimmerDurationMs > 0)
        }

        val defaultConfig = com.example.ui.components.CarRgbCustomization()
        val (autoPrimary, autoSecondary, autoAccent) = com.example.ui.components.resolveCarRgbBasePalette(defaultConfig)
        assertEquals(defaultConfig.edition.primaryColor, autoPrimary)
        assertEquals(defaultConfig.edition.secondaryColor, autoSecondary)
        assertEquals(defaultConfig.edition.accentColor, autoAccent)
        assertEquals(3, com.example.ui.components.CarEdition.brandEditions.size)
        assertEquals(21, com.example.ui.components.CarEdition.customLogoEditions.size)

        val customPresetConfig = defaultConfig.copy(colorPreset = com.example.ui.components.RgbColorPreset.NEON_CYBER)
        val (cyberPrimary, cyberSecondary, cyberAccent) = com.example.ui.components.resolveCarRgbBasePalette(customPresetConfig)
        val customEdges = com.example.ui.components.resolveCarRgbEdgeColors(
            customPresetConfig,
            cyberPrimary,
            cyberSecondary,
            cyberAccent
        )
        assertTrue(customEdges.size >= 4)
        assertEquals(cyberPrimary, customEdges.first())

        com.example.service.MusicRgbStateHolder.requestOpenCustomizer()
        assertTrue(com.example.service.MusicRgbStateHolder.isRgbShowActive.value)
        assertTrue(com.example.service.MusicRgbStateHolder.openCustomizerRequested.value)
        com.example.service.MusicRgbStateHolder.consumeOpenCustomizerRequest()
        assertFalse(com.example.service.MusicRgbStateHolder.openCustomizerRequested.value)
        com.example.service.MusicRgbStateHolder.setActive(false)
        assertFalse(com.example.service.MusicRgbStateHolder.isRgbShowActive.value)
    }

    @Test
    fun `offline music manager serializes, deserializes, formats storage bytes, and checks downloaded state accurately`() {
        val sampleTrack = MusicTrack(
            id = "saavn_1001",
            title = "Kesariya (320kbps Offline)",
            artist = "Arijit Singh",
            album = "Brahmastra",
            mood = MusicMood.ROMANTIC_LOVE,
            language = "Hindi",
            durationLabel = "4:28",
            durationMillis = 268_000L,
            bpm = 92,
            artworkUrl = "https://c.saavncdn.com/kesariya.jpg",
            previewAudioUrl = "file:///storage/emulated/0/Android/data/com.example/files/Music/webnexus_offline_music/offline_saavn_1001.m4a",
            externalListenUrl = "https://music.youtube.com/search?q=Kesariya",
            accentHex = 0xFF00E5FF,
            isOnlineLive = false,
            isFullStream = true,
            sourceBadge = "Offline • 320kbps",
            releaseYear = "Offline"
        )

        val json = com.example.data.local.OfflineMusicManager.serializeTracks(listOf(sampleTrack))
        val restored = com.example.data.local.OfflineMusicManager.deserializeTracks(json)
        assertEquals(1, restored.size)
        val track = restored.first()
        assertEquals("saavn_1001", track.id)
        assertEquals("Kesariya (320kbps Offline)", track.title)
        assertEquals("Arijit Singh", track.artist)
        assertEquals("Brahmastra", track.album)
        assertEquals(MusicMood.ROMANTIC_LOVE, track.mood)
        assertEquals("file:///storage/emulated/0/Android/data/com.example/files/Music/webnexus_offline_music/offline_saavn_1001.m4a", track.previewAudioUrl)
        assertEquals("Offline • 320kbps", track.sourceBadge)
        assertFalse(track.isOnlineLive)
        assertTrue(track.isFullStream)

        // Storage size formatting check
        assertEquals("0 MB", com.example.data.local.OfflineMusicManager.formatBytes(0L))
        assertEquals("512.0 KB", com.example.data.local.OfflineMusicManager.formatBytes(524_288L))
        assertEquals("45.5 MB", com.example.data.local.OfflineMusicManager.formatBytes(47_710_208L))
        assertEquals("1.25 GB", com.example.data.local.OfflineMusicManager.formatBytes(1_342_177_280L))
    }

    @Test
    fun `navigation has exactly 4 main tabs and Discover catalog includes all former tab websites`() {
        val tabs = com.example.ui.AppTab.entries
        assertEquals(4, tabs.size)
        assertEquals(
            listOf(
                com.example.ui.AppTab.DISCOVER,
                com.example.ui.AppTab.PREMIUM,
                com.example.ui.AppTab.MUSIC_PREMIUM,
                com.example.ui.AppTab.SPORTS_PREMIUM
            ),
            tabs
        )

        val discoverSites = CatalogSeedData.curatedWebsites
        assertTrue(discoverSites.any { it.category == WebsiteCategory.ENTERTAINMENT })
        assertTrue(discoverSites.any { it.category == WebsiteCategory.GOVERNMENT_SERVICES })
        assertTrue(discoverSites.any { it.category == WebsiteCategory.SHOPPING })
        assertTrue(discoverSites.any { it.category == WebsiteCategory.EDUCATION })
        assertTrue(discoverSites.any { it.category == WebsiteCategory.GAMING })
    }

    @Test
    fun `original full vocal song filter rejects AI, instrumental, dhun, vibrate, preview, and FM radio tracks`() {
        fun sampleTrack(
            id: String = "saavn_999",
            title: String = "Kesariya",
            artist: String = "Arijit Singh",
            album: String = "Brahmastra",
            durationMillis: Long = 268_000L,
            isFullStream: Boolean = true,
            isLiveRadio: Boolean = false,
            sourceBadge: String = "Full • 320kbps"
        ) = MusicTrack(
            id = id,
            title = title,
            artist = artist,
            album = album,
            mood = MusicMood.BOLLYWOOD,
            language = "Hindi",
            durationLabel = "4:28",
            durationMillis = durationMillis,
            bpm = 104,
            artworkUrl = "https://c.saavncdn.com/art.jpg",
            previewAudioUrl = "https://aac.saavncdn.com/song_320.mp4",
            externalListenUrl = "https://music.youtube.com/search?q=test",
            accentHex = 0xFF00E5FF,
            isOnlineLive = true,
            isFullStream = isFullStream,
            sourceBadge = sourceBadge,
            releaseYear = "2024",
            isLiveRadio = isLiveRadio
        )

        // Real full original vocal songs pass
        assertTrue(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack()))
        assertTrue(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(title = "Suno Na Sangemarmar", artist = "Arijit Singh")))
        assertTrue(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(title = "Ai Watan", artist = "Arijit Singh")))

        // AI-generated, instrumental/dhun, vibrate, preview, short, Audius, Archive, FM tracks rejected
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(title = "Kesariya (AI Cover)")))
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(title = "Suno AI Remix Song")))
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(title = "Romantic Flute Instrumental")))
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(title = "Bhojpuri Dhun (No Vocal)")))
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(title = "Bass Vibrate Test 432Hz")))
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(title = "Half Clip", durationMillis = 30_000L)))
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(id = "live_1", isFullStream = false, sourceBadge = "30s Preview")))
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(id = "audius_123")))
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(id = "archive_123")))
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(id = "radio_123", isLiveRadio = true, sourceBadge = "24/7 Radio")))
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
