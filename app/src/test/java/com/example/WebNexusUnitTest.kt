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
import com.example.data.local.EducationSyllabusData
import com.example.data.local.EducationCurriculumRepository
import com.example.data.local.EducationLibraryRepository
import com.example.model.CurriculumVerificationStatus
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
    fun `premium access password accepts exact WEBNEXUS0 and gaming premium accepts WEBNEXUS1`() {
        assertTrue(WebNexusViewModel.isValidPremiumPassword("WEBNEXUS0"))
        assertTrue(WebNexusViewModel.isValidPremiumPassword("  WEBNEXUS0  "))
        assertFalse(WebNexusViewModel.isValidPremiumPassword("WEBNEXUS1"))
        assertFalse(WebNexusViewModel.isValidPremiumPassword("webnexus0"))
        assertFalse(WebNexusViewModel.isValidPremiumPassword(""))

        assertTrue(WebNexusViewModel.isValidGamingPremiumPassword("WEBNEXUS1"))
        assertTrue(WebNexusViewModel.isValidGamingPremiumPassword("  WEBNEXUS1  "))
        assertFalse(WebNexusViewModel.isValidGamingPremiumPassword("WEBNEXUS0"))
        assertFalse(WebNexusViewModel.isValidGamingPremiumPassword("webnexus1"))
        assertFalse(WebNexusViewModel.isValidGamingPremiumPassword(""))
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
