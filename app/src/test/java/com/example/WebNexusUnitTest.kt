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
import com.example.data.ai.AiGeneratedLessonPack
import com.example.data.ai.AiMcqItem
import com.example.data.ai.EducationAiService
import com.example.data.local.EducationSyllabusData
import com.example.data.local.EducationCurriculumRepository
import com.example.data.local.EducationLibraryRepository
import com.example.data.local.LocalPhoneAudioHelper
import com.example.data.local.MusicCatalogRepository
import com.example.data.network.MusicOnlineSearchService
import com.example.data.network.SyllabusVerificationService
import com.example.data.network.UniversalEducationSearchService
import com.example.model.CurriculumVerificationStatus
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.data.local.GovtGuidesData
import com.example.security.AppCheckMode
import com.example.security.resolveAppCheckMode
import com.example.ui.WebNexusViewModel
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
    fun `premium catalog contains 43 released titles and 7 locked upcoming December 2026 movies`() {
        val allItems = PremiumCatalogData.newReleases
        assertEquals(50, allItems.size)
        assertEquals(allItems.size, allItems.map { it.id }.toSet().size)
        assertTrue(allItems.all { it.features.isNotEmpty() })

        val released = allItems.filter { !it.isUpcoming }
        val upcoming = allItems.filter { it.isUpcoming }
        assertEquals(43, released.size)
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

        val fall2 = released.first { it.id == "hollywood_fall_2_deadpoint_2026" }
        assertEquals("https://new6.filesdl.top/cloud/mltTMzWBIQ", fall2.directRedirectUrl)

        val kheti = released.first { it.id == "bollywood_kheti_2026" }
        assertEquals("https://www.filmyzilla97.com/server/40572/Kheti-(2026)-Hindi-Movie-1080p-HDTC.mkv.html", kheti.directRedirectUrl)

        val howToMakeAKilling = released.first { it.id == "hollywood_how_to_make_a_killing_2026" }
        assertEquals("https://new6.filesdl.top/cloud/bpvYJ5SccP", howToMakeAKilling.directRedirectUrl)

        val itlluArjuna = released.first { it.id == "south_itllu_arjuna_2026" }
        assertEquals("https://new6.filesdl.top/cloud/qgtovwnPTe", itlluArjuna.directRedirectUrl)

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
    }

    @Test
    fun `offline govt document guides cover major tasks with valid https official urls`() {
        val guides = GovtGuidesData.guides
        assertTrue(guides.size >= 8)
        assertTrue(guides.all { it.requiredDocs.isNotEmpty() && it.steps.isNotEmpty() })
        assertTrue(guides.all { it.officialPortalUrl.startsWith("https://") })
        assertTrue(guides.all { it.photoSpec.isNotBlank() })
    }

    @Test
    fun `all premium sections accept unified WEBNEXUS01 password and reject legacy passwords`() {
        val legacyPasswords = listOf("WEBNEXUS0", "WEBNEXUS1", "WEBNEXUS2", "webnexus01", "")
        val validators: List<(String) -> Boolean> = listOf(
            WebNexusViewModel::isValidPremiumPassword,
            WebNexusViewModel::isValidGamingPremiumPassword,
            WebNexusViewModel::isValidEducationPremiumPassword,
            WebNexusViewModel::isValidMusicPremiumPassword
        )

        validators.forEach { validator ->
            assertTrue(validator("WEBNEXUS01"))
            assertTrue(validator("  WEBNEXUS01  "))
            legacyPasswords.forEach { rejected ->
                assertFalse("Legacy/invalid password '$rejected' must be rejected", validator(rejected))
            }
        }
    }

    @Test
    fun `education syllabus dataset covers Class 1 to Class 12 with genuine subjects and valid youtube and ncert links`() {
        val grades = EducationSyllabusData.grades
        assertEquals(12, grades.size)
        (1..12).forEach { gradeNum ->
            val subjects = EducationSyllabusData.getSubjectsForGrade(gradeNum)
            assertTrue("Class $gradeNum must have at least 2 subjects", subjects.size >= 2)
            assertTrue(
                "Class $gradeNum subjects must have real chapters",
                subjects.all { it.chapters.isNotEmpty() }
            )
        }

        val class10 = EducationSyllabusData.getSubjectsForGrade(10)
        assertTrue(class10.any { it.id == "science_10" && it.chapters.size >= 10 })
        assertTrue(class10.any { it.id == "maths_10" && it.chapters.size >= 10 })

        val class12 = EducationSyllabusData.getSubjectsForGrade(12)
        assertTrue(class12.any { it.id == "physics_12" && it.chapters.size >= 10 })
        assertTrue(class12.any { it.id == "chemistry_12" && it.chapters.size >= 8 })
        assertTrue(class12.any { it.id == "maths_12" && it.chapters.size >= 8 })
        assertTrue(class12.any { it.id == "biology_12" && it.chapters.size >= 5 })

        val ytUrl = EducationSyllabusData.buildYoutubeLectureUrl(10, "Science", "Life Processes")
        assertTrue(ytUrl.startsWith("https://www.youtube.com/results?search_query="))
        assertTrue(ytUrl.contains("Life+Processes") || ytUrl.contains("Life%20Processes"))

        val ncertUrl = EducationSyllabusData.buildNcertBookUrl(10, "Science")
        assertTrue(ncertUrl.startsWith("https://ncert.nic.in/"))

        val portals = EducationSyllabusData.nationalPortals
        assertTrue(portals.size >= 5)
        assertTrue(portals.all { it.officialUrl.startsWith("https://") })
    }

    @Test
    fun `education curriculum repository supports multi-board state selection authentic 2026-27 session and rich chapter learning data`() {
        val states = EducationCurriculumRepository.states
        assertTrue(states.size >= 7)
        assertTrue(states.any { it.id == "punjab" })
        assertTrue(states.any { it.isNational })

        val boards = EducationCurriculumRepository.boards
        assertTrue(boards.any { it.id == "cbse_ncert" })
        assertTrue(boards.any { it.id == "pseb" })
        assertTrue(boards.any { it.id == "hbse" })
        assertTrue(boards.any { it.id == "upmsp" })

        // Check CBSE Class 10 Science has full rich learning sections
        val cbse10 = EducationCurriculumRepository.getSubjects("cbse_ncert", 10, "English")
        val science = cbse10.first { it.name == "Science" }
        assertEquals(CurriculumVerificationStatus.VERIFIED, science.curriculumMeta.verificationStatus)
        assertEquals("2026–27", science.curriculumMeta.academicSession)
        val ch1 = science.chapters.first { it.chapterNum == 1 }
        assertTrue("Chapter 1 must have detailed topics", ch1.topics.isNotEmpty())
        assertTrue("Chapter 1 must have interactive MCQs", ch1.mcqs.isNotEmpty())
        assertTrue("Chapter 1 must have practice questions with model answers", ch1.practiceQuestions.isNotEmpty())
        assertTrue("Chapter 1 must have board exam questions", ch1.examQuestions.isNotEmpty())

        // Check PSEB Class 10 Punjabi medium Mathematics
        val pseb10 = EducationCurriculumRepository.getSubjects("pseb", 10, "Punjabi")
        assertTrue(pseb10.any { it.name.contains("Mathematics") || it.name.contains("ਗਣਿਤ") })
        val psebMath = pseb10.first { it.name.contains("Mathematics") || it.name.contains("ਗਣਿਤ") }
        assertEquals("PSEB", psebMath.curriculumMeta.boardCode)
        val psebCh4 = psebMath.chapters.first { it.chapterNum == 4 }
        assertTrue(psebCh4.regionalTitle.contains("ਦੋ ਘਾਤੀ ਸਮੀਕਰਣ"))
        assertTrue(psebCh4.topics.isNotEmpty())

        // Test dynamic YouTube URL generation
        val dynamicYt = EducationCurriculumRepository.buildDynamicYoutubeUrl(
            boardCode = "Punjab Board",
            classNum = 10,
            subjectName = "Mathematics",
            chapterTitle = "Quadratic Equations",
            medium = "Punjabi",
            isOneShot = true
        )
        assertTrue(dynamicYt.startsWith("https://www.youtube.com/results?search_query="))
        assertTrue(dynamicYt.contains("Punjab+Board") || dynamicYt.contains("Punjab%20Board"))
        assertTrue(dynamicYt.contains("Quadratic+Equations") || dynamicYt.contains("Quadratic%20Equations"))
        assertTrue(dynamicYt.contains("Punjabi"))
    }

    @Test
    fun `digital library video lessons study notes quizzes and global search are fully functional`() {
        val books = EducationLibraryRepository.books
        assertTrue("Digital Library must contain books", books.isNotEmpty())
        assertTrue(books.any { it.id == "ncert_10_science" })
        assertTrue(books.any { it.id == "pseb_10_maths_pb" })
        val scBook = EducationLibraryRepository.getBookById("ncert_10_science")!!
        assertTrue(scBook.tableOfContents.isNotEmpty())
        assertTrue(scBook.samplePages.isNotEmpty())
        assertTrue(scBook.officialPdfUrl.startsWith("https://"))

        val videos = EducationLibraryRepository.videoLessons
        assertTrue(videos.isNotEmpty())
        assertTrue(videos.any { it.language.contains("Punjabi") })

        val notes = EducationLibraryRepository.studyNotes
        assertTrue(notes.isNotEmpty())
        val chemNote = notes.first { it.subject == "Science" }
        assertTrue(chemNote.formulas.isNotEmpty())
        assertTrue(chemNote.keyDefinitions.isNotEmpty())

        val quizzes = EducationLibraryRepository.practiceQuizzes
        assertTrue(quizzes.isNotEmpty())
        val sciQuiz = quizzes.first { it.subject == "Science" }
        assertTrue(sciQuiz.questions.size >= 4)

        val exams = EducationLibraryRepository.examPapers
        assertTrue(exams.isNotEmpty())

        // Global search test
        val sciResults = EducationLibraryRepository.searchAll("Science")
        assertTrue(sciResults.isNotEmpty())
        assertTrue(sciResults.any { it.type == "Book" })

        val mathResults = EducationLibraryRepository.searchAll("Quadratic")
        assertTrue(mathResults.isNotEmpty())

        assertTrue(books.any { it.id == "ncert_1_rimjhim_hindi" })
        assertTrue(books.any { it.id == "ncert_9_science" })
        assertTrue(books.any { it.id == "icse_10_computer_java" })
        assertTrue(videos.any { it.id == "vid_hindi_1_titli" })
        assertTrue(videos.any { it.id == "vid_icse_10_java" })
        assertTrue(quizzes.any { it.id == "quiz_8_eng_grammar" })
        assertTrue(quizzes.any { it.id == "quiz_12_physics_basics" })
        assertTrue(exams.any { it.id == "icse_10_math_2026" })
        assertTrue(exams.any { it.id == "upmsp_10_sci_2026" })
        assertTrue(exams.any { it.id == "pseb_12_phys_2026" })
    }

    @Test
    fun `universal education search resolves bundled poems and parses wikipedia dictionary and duckduckgo live json`() {
        val titli = UniversalEducationSearchService.findTopicSample("titli udi")
        assertTrue(titli.title.contains("Titli Udi", ignoreCase = true))
        assertTrue(titli.sampleText.contains("तितली उड़ी"))
        assertTrue(titli.youtubeVideoUrl.startsWith("https://www.youtube.com/"))
        assertTrue(titli.officialPortalUrl.startsWith("https://diksha.gov.in/"))

        val wikiJson = """
            {
              "query": {
                "pages": {
                  "42": {
                    "index": 1,
                    "title": "Photosynthesis",
                    "extract": "Photosynthesis is a system of biological processes by which photosynthetic organisms convert light energy into chemical energy.",
                    "fullurl": "https://en.wikipedia.org/wiki/Photosynthesis",
                    "thumbnail": { "source": "https://upload.wikimedia.org/photo.jpg" }
                  }
                }
              }
            }
        """.trimIndent()
        val wikiParsed = UniversalEducationSearchService.parseWikipediaTopicJson(wikiJson, "en")
        assertTrue(wikiParsed != null)
        assertEquals("Photosynthesis", wikiParsed!!.title)
        assertEquals("https://en.wikipedia.org/wiki/Photosynthesis", wikiParsed.pageUrl)
        assertEquals("https://upload.wikimedia.org/photo.jpg", wikiParsed.thumbnailUrl)

        val dictJson = """
            [
              {
                "word": "gravity",
                "phonetic": "/ˈɡrævɪti/",
                "meanings": [
                  {
                    "partOfSpeech": "noun",
                    "definitions": [
                      {
                        "definition": "The force that attracts a body towards the centre of the earth.",
                        "example": "Newton studied the laws of gravity."
                      }
                    ]
                  }
                ]
              }
            ]
        """.trimIndent()
        val dictParsed = UniversalEducationSearchService.parseDictionaryJson(dictJson)
        assertTrue(dictParsed != null)
        assertEquals("Gravity", dictParsed!!.word)
        assertEquals("noun", dictParsed.partOfSpeech)
        assertTrue(dictParsed.definition.contains("force"))

        val ddgJson = """
            {
              "Heading": "Newton's laws of motion",
              "AbstractText": "Newton's laws of motion are three basic laws of classical mechanics that describe the relationship between the motion of an object and the forces acting on it.",
              "AbstractSource": "Wikipedia",
              "AbstractURL": "https://en.wikipedia.org/wiki/Newton%27s_laws_of_motion",
              "Image": "/i/newton.png"
            }
        """.trimIndent()
        val ddgParsed = UniversalEducationSearchService.parseDuckDuckGoEduJson(ddgJson, "newton laws")
        assertTrue(ddgParsed != null)
        assertTrue(ddgParsed!!.isLiveFromInternet)
        assertEquals("https://duckduckgo.com/i/newton.png", ddgParsed.thumbnailUrl)
    }

    @Test
    fun `syllabus verification parses official html title and 2026-27 academic session`() {
        val html = """
            <html>
              <head><title>CBSE Academic Curriculum 2026-27 Portal</title></head>
              <body>Updated Secondary and Senior Secondary Syllabus for 2026-27</body>
            </html>
        """.trimIndent()
        val result = SyllabusVerificationService.parseSyllabusHtml(
            boardId = "cbse_ncert",
            boardCode = "CBSE / NCERT",
            checkedUrl = "https://cbseacademic.nic.in/curriculum_2026.html",
            httpCode = 200,
            html = html,
            timestamp = "11 Dec 2026"
        )
        assertTrue(result.isPortalReachable)
        assertEquals("CBSE Academic Curriculum 2026-27 Portal", result.portalTitle)
        assertTrue(result.detectedSessionLabel.contains("2026-27"))
    }

    @Test
    fun `curriculum supports icse bihar mp boards primary rimjhim chapters and storage key resolution`() {
        assertTrue(EducationCurriculumRepository.states.any { it.id == "bihar" })
        assertTrue(EducationCurriculumRepository.states.any { it.id == "madhya_pradesh" })
        assertTrue(EducationCurriculumRepository.boards.any { it.id == "icse_cisce" })
        assertTrue(EducationCurriculumRepository.boards.any { it.id == "bseb" })
        assertTrue(EducationCurriculumRepository.boards.any { it.id == "mpbse" })

        val primarySubjects = EducationCurriculumRepository.getSubjects("cbse_ncert", 1, "Hindi")
        val hindiRimjhim = primarySubjects.firstOrNull { it.name.contains("Rimjhim") }
        assertTrue("Class 1 must include Hindi Rimjhim", hindiRimjhim != null)
        assertTrue(hindiRimjhim!!.chapters.any { it.title.contains("Titli Udi") })
        assertTrue(hindiRimjhim.chapters.any { it.title.contains("Jhoola") })

        val resolved = EducationCurriculumRepository.findChapterByStorageKey("cbse_ncert_10_science_1")
        assertTrue(resolved != null)
        assertEquals(10, resolved!!.first.classNum)
        assertEquals(1, resolved.second.chapterNum)
    }

    @Test
    fun `ai lesson pack json round-trip preserves bilingual notes, key terms, and mcqs`() {
        val original = AiGeneratedLessonPack(
            topicTitle = "Photosynthesis (प्रकाश संश्लेषण)",
            simpleExplanation = "Plants convert sunlight, CO2, and water into \"glucose\" and oxygen.",
            bulletNotes = listOf("Occurs in chloroplasts", "Chlorophyll absorbs sunlight"),
            keyTerms = listOf("Chloroplast" to "Organelle where photosynthesis happens"),
            realLifeExample = "Green leaves in sunlight releasing O2 bubbles in water.",
            examTip = "Always write the balanced equation: 6CO2 + 6H2O -> C6H12O6 + 6O2.",
            practiceMcqs = listOf(
                AiMcqItem(
                    question = "Which pigment absorbs light energy?",
                    options = listOf("Chlorophyll", "Haemoglobin", "Melanin", "Keratin"),
                    correctIndex = 0,
                    explanation = "Chlorophyll traps solar energy inside thylakoids."
                )
            ),
            modelUsed = "gemini-4-hydrogen",
            cachedAtMillis = 1700000000000L
        )
        val encoded = original.toJsonString()
        val decoded = AiGeneratedLessonPack.fromJsonString(encoded)
        assertTrue(decoded != null)
        assertEquals(original.topicTitle, decoded!!.topicTitle)
        assertEquals(original.simpleExplanation, decoded.simpleExplanation)
        assertEquals(2, decoded.bulletNotes.size)
        assertEquals(1, decoded.keyTerms.size)
        assertEquals("Chloroplast", decoded.keyTerms.first().first)
        assertEquals(1, decoded.practiceMcqs.size)
        assertEquals(0, decoded.practiceMcqs.first().correctIndex)
        assertEquals("gemini-4-hydrogen", decoded.modelUsed)
    }

    @Test
    fun `gemini ai error handling identifies quota exhaustion and transient server failures cleanly`() {
        val quotaMsg = EducationAiService.formatFriendlyAiError(
            IllegalStateException("429 RESOURCE_EXHAUSTED quota exceeded")
        )
        assertTrue(quotaMsg.contains("live web study backup", ignoreCase = true))

        val appCheckMsg = EducationAiService.formatFriendlyAiError(
            IllegalStateException("403 App Check token invalid")
        )
        assertTrue(appCheckMsg.contains("App Check", ignoreCase = true))

        assertTrue(EducationAiService.isTransientStatusOrMessage("503 service unavailable"))
        assertTrue(EducationAiService.isTransientStatusOrMessage("429 Too Many Requests quota"))
        assertFalse(EducationAiService.isTransientStatusOrMessage("403 App Check token invalid"))
        assertFalse(EducationAiService.isTransientAiFailure(IllegalArgumentException("bad argument")))
    }

    @Test
    fun `expanded maharashtra bihar biology books quizzes and diksha links resolve cleanly`() {
        val mhScience = EducationCurriculumRepository.getSubjects("msbshse", 10, "Marathi")
        assertTrue(mhScience.isNotEmpty())
        assertTrue(mhScience.any { it.name.contains("Science") || it.name.contains("विज्ञान") })

        val biharHindi = EducationCurriculumRepository.getSubjects("bseb", 10, "Hindi")
        assertTrue(biharHindi.isNotEmpty())

        val class11Bio = EducationCurriculumRepository.getSubjects("cbse_ncert", 11, "English")
        assertTrue(class11Bio.any { it.name == "Biology" })

        val dikshaUrl = EducationCurriculumRepository.buildDikshaChapterUrl(10, "Science", "Life Processes", "English")
        assertTrue(dikshaUrl.startsWith("https://diksha.gov.in/"))

        val officialBookUrl = EducationCurriculumRepository.buildOfficialChapterBookUrl(
            boardId = "msbshse",
            classNum = 10,
            subjectName = "Science",
            chapterTitle = "Gravitation",
            medium = "Marathi"
        )
        assertTrue(officialBookUrl.startsWith("https://books.ebalbharati.in/"))

        assertTrue(EducationLibraryRepository.books.any { it.id == "msbshse_10_science_part1" })
        assertTrue(EducationLibraryRepository.books.any { it.id == "ncert_6_ganita_prakash" })
        assertTrue(EducationLibraryRepository.practiceQuizzes.any { it.id == "quiz_primary_1_5_fun" })
        assertTrue(EducationLibraryRepository.practiceQuizzes.any { it.id == "quiz_6_8_foundation" })
        assertTrue(EducationLibraryRepository.practiceQuizzes.any { it.id == "quiz_12_biology_neet" })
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
