package com.example

import com.example.data.local.LocalPhoneAudioHelper
import com.example.data.local.MusicCatalogRepository
import com.example.data.local.OfflineMusicManager
import com.example.data.network.MusicOnlineSearchService
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.security.AppCheckMode
import com.example.security.resolveAppCheckMode
import com.example.service.MusicPlaybackService
import com.example.service.MusicRgbStateHolder
import com.example.service.MusicSleepTimerManager
import com.example.ui.components.CarEdition
import com.example.ui.components.CarRgbCustomization
import com.example.ui.components.CarSkinTheme
import com.example.ui.components.LogoMotionMode
import com.example.ui.components.RgbColorPreset
import com.example.ui.components.resolveCarRgbBasePalette
import com.example.ui.components.resolveCarRgbEdgeColors
import com.example.ui.components.resolveMoodRgbProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WebNexusUnitTest {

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
    fun `manifest declares background MusicPlaybackService with mediaPlayback type and notification permission without removed FF components`() {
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
        assertFalse(xml.contains("FfMonitorService"))
        assertFalse(xml.contains("FfMusicPlaybackService"))
        assertFalse(xml.contains("SYSTEM_ALERT_WINDOW"))
        assertFalse(xml.contains("PACKAGE_USAGE_STATS"))
    }

    @Test
    fun `spotify music groups, sleep timer formatting, and search query simplification work accurately`() {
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
            "pawan singh bhojpuri",
            MusicOnlineSearchService.simplifyMusicSearchQuery("pawan singh ka new bhojpuri full song mp3")
        )
        assertEquals(
            "kesariya",
            MusicOnlineSearchService.simplifyMusicSearchQuery("kesariya full audio official")
        )
    }

    @Test
    fun `car edition catalog keeps only bmw mercedes audi brands plus 21 transparent logos and customization defaults`() {
        val brandEditions = CarEdition.brandEditions
        assertEquals(3, brandEditions.size)
        assertTrue(brandEditions.contains(CarEdition.BMW_M))
        assertTrue(brandEditions.contains(CarEdition.MERCEDES_AMG))
        assertTrue(brandEditions.contains(CarEdition.AUDI_RS))

        val customLogos = CarEdition.customLogoEditions
        assertEquals(21, customLogos.size)
        assertTrue(customLogos.all { it.customDrawableRes != null })

        val editions = CarEdition.entries
        assertEquals(24, editions.size)
        assertEquals(24, editions.map { it.id }.toSet().size)

        assertEquals(CarEdition.BMW_M, CarEdition.fromId("bmw_m"))
        assertEquals(CarEdition.MERCEDES_AMG, CarEdition.fromId("mercedes_amg"))
        assertEquals(CarEdition.AUDI_RS, CarEdition.fromId("audi_rs"))
        assertEquals(CarEdition.CUSTOM_RETRO_GOLD, CarEdition.fromId("custom_retro_gold"))
        assertEquals(CarEdition.BMW_M, CarEdition.fromId("porsche_gt"))
        assertEquals(CarEdition.BMW_M, CarEdition.fromId("ferrari_scuderia"))
        assertEquals(CarEdition.BMW_M, CarEdition.fromId("lamborghini_squadra"))
        assertEquals(CarEdition.BMW_M, CarEdition.fromId("unknown_fallback"))

        editions.forEach { car ->
            assertTrue("${car.title} must have at least 4 edge color stops", car.edgeColors.size >= 4)
            assertTrue("${car.title} must have non-blank badge label", car.badgeLabel.isNotBlank())
            assertTrue("${car.title} must have non-blank subtitle", car.subtitle.isNotBlank())
            assertTrue(car.edgeColors.first() == car.edgeColors.last())
        }

        val defaultConfig = CarRgbCustomization()
        assertEquals(CarEdition.BMW_M, defaultConfig.edition)
        assertEquals(RgbColorPreset.AUTO_MOOD, defaultConfig.colorPreset)
        assertEquals(LogoMotionMode.BEAT_PULSE, defaultConfig.motionMode)
        assertEquals(RgbColorPreset.TOXIC_LIME, RgbColorPreset.fromId("toxic_lime"))
        assertEquals(LogoMotionMode.SMOOTH_FLOAT, LogoMotionMode.fromId("smooth_float"))

        assertEquals("extra_open_rgb_show", MusicPlaybackService.EXTRA_OPEN_RGB_SHOW)
        assertEquals("extra_toggle_rgb_show", MusicPlaybackService.EXTRA_TOGGLE_RGB_SHOW)
        assertEquals("extra_set_rgb_show", MusicPlaybackService.EXTRA_SET_RGB_SHOW)
        assertEquals("com.example.action.TURN_OFF_RGB", MusicPlaybackService.ACTION_TURN_OFF_RGB)

        MusicRgbStateHolder.setActive(false)
        assertFalse(MusicRgbStateHolder.isRgbShowActive.value)
        assertTrue(MusicRgbStateHolder.toggle())
        assertTrue(MusicRgbStateHolder.isRgbShowActive.value)
        MusicRgbStateHolder.setActive(true)
        assertTrue(MusicRgbStateHolder.isRgbShowActive.value)
        assertFalse(MusicRgbStateHolder.toggle())
        assertFalse(MusicRgbStateHolder.isRgbShowActive.value)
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
        val skins = CarSkinTheme.entries
        assertEquals(5, skins.size)
        assertEquals(5, skins.map { it.id }.toSet().size)
        assertEquals(CarSkinTheme.HYPER_TACH, CarSkinTheme.fromId("hyper_tach"))
        assertEquals(CarSkinTheme.GT_CARBON, CarSkinTheme.fromId("gt_carbon"))
        assertEquals(CarSkinTheme.STEALTH_HEX, CarSkinTheme.fromId("stealth_hex"))
        assertEquals(CarSkinTheme.CYBER_GRID, CarSkinTheme.fromId("cyber_grid"))
        assertEquals(CarSkinTheme.PURE_OLED, CarSkinTheme.fromId("pure_oled"))
        assertEquals(CarSkinTheme.HYPER_TACH, CarSkinTheme.fromId("invalid_skin"))

        val partyRgb = resolveMoodRgbProfile(MusicMood.PARTY_DJ)
        val sadRgb = resolveMoodRgbProfile(MusicMood.SAD_HEARTBREAK)
        val romanticRgb = resolveMoodRgbProfile(MusicMood.ROMANTIC_LOVE)
        assertTrue(partyRgb.shimmerDurationMs < sadRgb.shimmerDurationMs)
        assertTrue(partyRgb.intensityBoost > sadRgb.intensityBoost)
        assertFalse(romanticRgb.primaryGlow == sadRgb.primaryGlow)

        MusicMood.entries.forEach { mood ->
            val profile = resolveMoodRgbProfile(mood)
            assertTrue(profile.tagLabel.isNotBlank())
            assertTrue(profile.shimmerDurationMs > 0)
        }

        val defaultConfig = CarRgbCustomization()
        val (autoPrimary, autoSecondary, autoAccent) = resolveCarRgbBasePalette(defaultConfig)
        assertEquals(defaultConfig.edition.primaryColor, autoPrimary)
        assertEquals(defaultConfig.edition.secondaryColor, autoSecondary)
        assertEquals(defaultConfig.edition.accentColor, autoAccent)
        assertEquals(3, CarEdition.brandEditions.size)
        assertEquals(21, CarEdition.customLogoEditions.size)

        val customPresetConfig = defaultConfig.copy(colorPreset = RgbColorPreset.NEON_CYBER)
        val (cyberPrimary, cyberSecondary, cyberAccent) = resolveCarRgbBasePalette(customPresetConfig)
        val customEdges = resolveCarRgbEdgeColors(
            customPresetConfig,
            cyberPrimary,
            cyberSecondary,
            cyberAccent
        )
        assertTrue(customEdges.size >= 4)
        assertEquals(cyberPrimary, customEdges.first())

        MusicRgbStateHolder.requestOpenCustomizer()
        assertTrue(MusicRgbStateHolder.isRgbShowActive.value)
        assertTrue(MusicRgbStateHolder.openCustomizerRequested.value)
        MusicRgbStateHolder.consumeOpenCustomizerRequest()
        assertFalse(MusicRgbStateHolder.openCustomizerRequested.value)
        MusicRgbStateHolder.setActive(false)
        assertFalse(MusicRgbStateHolder.isRgbShowActive.value)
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

        val json = OfflineMusicManager.serializeTracks(listOf(sampleTrack))
        val restored = OfflineMusicManager.deserializeTracks(json)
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

        assertEquals("0 MB", OfflineMusicManager.formatBytes(0L))
        assertEquals("512.0 KB", OfflineMusicManager.formatBytes(524_288L))
        assertEquals("45.5 MB", OfflineMusicManager.formatBytes(47_710_208L))
        assertEquals("1.25 GB", OfflineMusicManager.formatBytes(1_342_177_280L))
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

        assertTrue(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack()))
        assertTrue(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(title = "Suno Na Sangemarmar", artist = "Arijit Singh")))
        assertTrue(MusicOnlineSearchService.isOriginalFullVocalSong(sampleTrack(title = "Ai Watan", artist = "Arijit Singh")))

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
}
