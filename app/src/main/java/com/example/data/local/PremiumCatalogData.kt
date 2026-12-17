package com.example.data.local

import com.example.R
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry

object PremiumCatalogData {

    private val releasedMovies: List<PremiumMovieEntry> = listOf(
        // === FEATURED SOUTH MOVIE (USER PROVIDED ARTWORK) ===
        PremiumMovieEntry(
            id = "south_scene_movie",
            title = "Scene",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH MOVIE",
            genre = "Crime • Mystery • Thriller",
            languages = listOf("Hindi Dubbed", "Malayalam", "Tamil"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "480p"),
            posterResId = R.drawable.img_south_scene_movie,
            features = listOf(
                "South Indian Crime & Mystery Thriller",
                "100% Free — No Payment Required",
                "HD / Full HD Direct Redirect"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/LdraUCQelV",
            hasOriginalPosterArtwork = true,
            isTrending = true
        ),

        // === LATEST DECEMBER 2026 ADDITIONS ===
        PremiumMovieEntry(
            id = "avengers_doomsday_2026",
            title = "Avengers: Doomsday",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NOW AVAILABLE • 2026",
            genre = "Superhero • Multiverse Action",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • 4K / HD",
            qualityOptions = listOf("1080p Full HD", "720p HD", "Transfer.it High Speed"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Marvel Studios Multiverse Event Film (2026)",
                "Direct Transfer.it Cloud Fast Download",
                "1080p / 720p Full HD Instant Watch & Download"
            ),
            directRedirectUrl = "https://transfer.it/t/advBjK4HTTZD",
            isNewRelease = true,
            isTrending = true,
            isUpcoming = false,
            upcomingReleaseDate = ""
        ),
        PremiumMovieEntry(
            id = "hollywood_fall_2_deadpoint_2026",
            title = "Fall 2 - Deadpoint",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HOLLYWOOD • 2026",
            genre = "Survival • Action Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 High-Altitude Survival Thriller Sequel",
                "100% Free • Direct Cloud Link",
                "Dual Audio HD Support"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/mltTMzWBIQ",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_proxies_2026",
            title = "Proxies",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "SCI-FI • 2026",
            genre = "Sci-Fi • Mystery Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Sci-Fi & Cyber Thriller",
                "100% Free • Direct Cloud Link",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/kZ1tvwDmyF"
        ),
        PremiumMovieEntry(
            id = "bollywood_om_operation_mole_2026",
            title = "O.M - Operation Mole",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "ACTION • 2026",
            genre = "Spy • Espionage Thriller",
            languages = listOf("Hindi", "English"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Undercover Spy Action Feature",
                "100% Free • Direct Cloud Link",
                "HD Clear Audio & Print"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/5X0v7SfKOU",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_secret_of_kalinga_2026",
            title = "Secret of Kalinga",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "Mystery • Historical Action",
            languages = listOf("Hindi Dubbed", "South Audio"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Historical Mystery Adventure",
                "100% Free • Direct Cloud Link",
                "HD Playback Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/YoyX9kUQNZ"
        ),
        PremiumMovieEntry(
            id = "south_bhogi_2026",
            title = "Bhogi",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "Action • Intense Drama",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 South Action Drama Release",
                "100% Free • Direct Cloud Link",
                "Full HD Print"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/xCkhYYxoDd"
        ),
        PremiumMovieEntry(
            id = "bollywood_dnk_2026",
            title = "DNK",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "THRILLER • 2026",
            genre = "Action • Suspense Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Action & Suspense Release",
                "100% Free • Direct Cloud Link",
                "HD Quality Available"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/7y5sjQGefj"
        ),
        PremiumMovieEntry(
            id = "south_itllu_arjuna_2026",
            title = "Itllu Arjuna",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "Romantic • Family Drama",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 South Romantic Action Entertainer",
                "100% Free • Direct Cloud Link",
                "HD Video & Audio"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/qgtovwnPTe"
        ),
        PremiumMovieEntry(
            id = "hollywood_how_to_make_a_killing_2026",
            title = "How to Make a Killing",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HOLLYWOOD • 2026",
            genre = "Crime • Dark Comedy Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Hollywood Dark Comedy Heist Thriller",
                "100% Free • Direct Cloud Link",
                "Crisp HD Playback"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/bpvYJ5SccP",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "bollywood_aaram_2026",
            title = "Aaram",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "BOLLYWOOD • 2026",
            genre = "Drama • Storytelling",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Hindi Feature Film",
                "100% Free • Direct Cloud Link",
                "HD Print Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/T9blRdU0Id"
        ),
        PremiumMovieEntry(
            id = "bollywood_kheti_2026",
            title = "Kheti",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HINDI • 2026",
            genre = "Rural • Social Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • 1080p HDTC",
            qualityOptions = listOf("1080p HDTC", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Hindi Movie (1080p HDTC)",
                "100% Free • Direct Server Link",
                "Clean Hindi Audio"
            ),
            directRedirectUrl = "https://www.filmyzilla97.com/server/40572/Kheti-(2026)-Hindi-Movie-1080p-HDTC.mkv.html",
            isTrending = true
        ),

        // === NEWLY ADDED MOVIES & SERIES ===
        PremiumMovieEntry(
            id = "series_lotr_rings_of_power_s03",
            title = "The Lord of the Rings - The Rings of Power S03",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S03",
            genre = "Fantasy • Epic Adventure",
            languages = listOf("Hindi", "English"),
            durationOrSeasons = "Season 3 • Complete",
            qualityOptions = listOf("1080p HEVC", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Season 3 Complete Dual Audio (Hindi + English)",
                "100% Free • Direct Episode Link",
                "HEVC HD with ESub"
            ),
            directRedirectUrl = "https://linkmake.in/view/au4iJT1vt5",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "series_blade_runner_2099_s01",
            title = "Blade Runner 2099 S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SCI-FI • S01",
            genre = "Sci-Fi • Cyberpunk Thriller",
            languages = listOf("Hindi", "English"),
            durationOrSeasons = "Season 1 • Complete",
            qualityOptions = listOf("1080p HEVC", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Season 1 Completed Dual Audio (Hindi + English)",
                "100% Free • Direct Series Redirect",
                "HEVC HD with ESub"
            ),
            directRedirectUrl = "https://linkmake.in/view/c9bqkgdZ5D",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_garividi_lakshmi_2026",
            title = "Garividi Lakshmi",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "South • Drama",
            languages = listOf("Hindi", "Telugu"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "UnCut South Movie (Hindi DD5.1 + Telugu)",
                "100% Free • Direct Cloud Link",
                "HD 1080p with ESub"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/v2LIWk0td5",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_mayookha_2026",
            title = "Mayookha",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "South • Drama",
            languages = listOf("Hindi", "Telugu"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "UnCut South Movie (Hindi DD5.1 + Telugu)",
                "100% Free • Direct Cloud Link",
                "HD 1080p with ESub"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/vZpJGtsCph",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_jailer_2",
            title = "Jailer 2",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH • 2026",
            genre = "Mass Action • Thriller",
            languages = listOf("Tamil", "Hindi Dubbed", "Telugu"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "High-Octane South Action Sequel (2026)",
                "100% Free • Direct Safe Drive Link",
                "Multi-Audio HD Support"
            ),
            directRedirectUrl = "https://new8.filesdl.top/drive/ZFIjaAnMBQ?d=1",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "bollywood_drishyam_3",
            title = "Drishyam 3 - The Conclusion",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "THRILLER • 2026",
            genre = "Crime • Mystery • Suspense",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Final Chapter Crime Suspense Thriller (2026)",
                "100% Free • Direct Drive Redirect",
                "Crisp HD Playback & Download"
            ),
            directRedirectUrl = "https://new8.filesdl.top/drive/AhA6kXo4P1",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "series_panchayat_s05",
            title = "Panchayat S05",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S05",
            genre = "Comedy • Village Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 5 • Complete",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Season 5 Full Hindi Web Series (2026)",
                "100% Free • All Episodes Direct Link",
                "Family Comedy & Drama"
            ),
            directRedirectUrl = "https://linkmake.in/view/ab52Jl1LAU",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "series_kapil_show_s05",
            title = "The Great Indian Kapil Show S05",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "COMEDY • S05",
            genre = "Stand-up • Variety Comedy",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 5 • Episodes",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Comedy & Celebrity Talk Show Season 5",
                "100% Free • Direct Episode Access",
                "HD Audio & Video"
            ),
            directRedirectUrl = "https://linkmake.in/view/jEudqmszYk",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "series_chaalchitra_s01",
            title = "Chaalchitra - The Sacred Frame S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "HINDI WEB • S01",
            genre = "Mystery • Thriller Series",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 1 • Completed",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Hindi Completed Web Series",
                "100% Free • Direct Link Redirect",
                "Gripping Mystery Drama"
            ),
            directRedirectUrl = "https://linkmake.in/view/q8DcyMt0vA"
        ),
        PremiumMovieEntry(
            id = "series_bhedh_s01",
            title = "Bhedh - Sach Ki Keemat S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S01",
            genre = "Suspense • Crime Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Season 1 • 2026",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Hindi Investigative Thriller Series (2026)",
                "100% Free • Safe Direct Link",
                "Full Season HD"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/Z78NBd2eKI"
        ),
        PremiumMovieEntry(
            id = "south_adrakhsa_kutumban",
            title = "Adrakhsa Kutumban",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH MOVIE",
            genre = "Family • Action Drama",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "South Family & Action Entertainer",
                "100% Free • Direct Cloud Link",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/WRe89humeT"
        ),
        PremiumMovieEntry(
            id = "bollywood_hanuman_ansh",
            title = "Hanuman Ansh",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "EPIC ACTION",
            genre = "Mythology • Devotional Action",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Epic Mythological Action Feature",
                "100% Free • Direct Drive Link",
                "Crisp HD Audio & Visuals"
            ),
            directRedirectUrl = "https://new8.filesdl.top/drive/7NLmvNpVSH?d=1"
        ),
        PremiumMovieEntry(
            id = "south_mookuthi_amman_2",
            title = "Mookuthi Amman 2",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH SEQUEL",
            genre = "Fantasy • Devotional Comedy",
            languages = listOf("Tamil", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "South Fantasy & Family Comedy Sequel",
                "100% Free • Direct Cloud Link",
                "HD Clear Print"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/YSW99Hb11l",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "south_pradhama_drishtiya",
            title = "Pradhama Drishtiya Kuttakkar",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "SOUTH THRILLER",
            genre = "Crime • Investigation",
            languages = listOf("Malayalam", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "South Investigative Crime Drama",
                "100% Free • Direct Safe Redirect",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/0sgsRy9D0G"
        ),
        PremiumMovieEntry(
            id = "bollywood_eetha_2026",
            title = "Eetha",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "BOLLYWOOD • 2026",
            genre = "Hindi • Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Bollywood Hindi Release",
                "100% Free • Direct Cloud Link",
                "HD Video & Clean Audio"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/CzxCfdihtB",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "bollywood_sahan",
            title = "Sahan",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HINDI DRAMA",
            genre = "Action • Emotional Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Intense Hindi Drama & Action",
                "100% Free • Direct Safe Link",
                "Full HD Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/ZVJOHkcA26"
        ),
        PremiumMovieEntry(
            id = "bollywood_maatrbhoomi",
            title = "Maatrbhoomi",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "PATRIOTIC",
            genre = "Patriotic • Action Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Patriotic Hindi Action Drama",
                "100% Free • Direct Cloud Link",
                "HD Quality Available"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/HHvv1AyoxP"
        ),
        PremiumMovieEntry(
            id = "bollywood_gunmaaster_g9",
            title = "Gunmaaster G9",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "ACTION • 2026",
            genre = "Mass Action • Spy Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Bollywood Action Thriller (2026)",
                "100% Free • Direct Safe Link",
                "High-Definition Playback"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/vOqul5Ij9r"
        ),
        PremiumMovieEntry(
            id = "bollywood_narmada_story",
            title = "The Narmada Story",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "DRAMA • 2026",
            genre = "Mystery • Social Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Indian Mystery & Drama Story",
                "100% Free • Direct Cloud Link",
                "HD Audio & Print"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/0D9cd6LmcT"
        ),
        PremiumMovieEntry(
            id = "bollywood_orijinal_2026",
            title = "Orijinal",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW • 2026",
            genre = "Thriller • Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 New Release Thriller",
                "100% Free • Direct Cloud Link",
                "HD Print Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/Ih7AkWEx5A"
        ),
        PremiumMovieEntry(
            id = "bollywood_dalimb_2026",
            title = "Dalimb",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW • 2026",
            genre = "Drama • Storytelling",
            languages = listOf("Hindi", "Marathi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Indian Drama Feature",
                "100% Free • Direct Safe Redirect",
                "Clean HD Quality"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/MSKiH5Iq3f"
        ),
        PremiumMovieEntry(
            id = "bollywood_jeevan_bheema_con",
            title = "Jeevan Ya Bheema Con",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "COMEDY • 2026",
            genre = "Comedy • Heist Con",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Hindi Comedy Con Entertainer",
                "100% Free • Direct Cloud Link",
                "HD Video Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/7AEs3UegoW"
        ),
        PremiumMovieEntry(
            id = "south_cult_2026",
            title = "Cult",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "THRILLER • 2026",
            genre = "Mystery • Dark Thriller",
            languages = listOf("Hindi", "South Audio"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Edge-of-Seat Dark Thriller",
                "100% Free • Direct Cloud Link",
                "HD Quality Playback"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/hubKXvo1dy"
        ),
        PremiumMovieEntry(
            id = "hollywood_street_fighter_2026",
            title = "Street Fighter",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HOLLYWOOD • 2026",
            genre = "Martial Arts • Action",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Hollywood Martial Arts Action",
                "100% Free • Direct Drive Link",
                "Dual Audio HD Support"
            ),
            directRedirectUrl = "https://new8.filesdl.top/drive/AZFt8TdR1w?d=1",
            isTrending = true
        ),
        PremiumMovieEntry(
            id = "hollywood_7_dogs_2026",
            title = "7 Dogs",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HOLLYWOOD • 2026",
            genre = "Crime • Action Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "2026 Crime Action Feature",
                "100% Free • Direct Safe Redirect",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/qKp37PtTuv"
        ),
        PremiumMovieEntry(
            id = "hollywood_ice_cream_man_2026",
            title = "Ice Cream Man",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "THRILLER • 2026",
            genre = "Horror • Mystery Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "2026 Suspense & Horror Thriller",
                "100% Free • Direct Cloud Link",
                "HD Audio & Visuals"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/L2OlCD6Gsy"
        ),
        PremiumMovieEntry(
            id = "hollywood_sense_sensibility_2026",
            title = "Sense and Sensibility",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "ROMANCE • 2026",
            genre = "Period Romance • Classic Drama",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "2026 Period Romance Adaptation",
                "100% Free • Direct Cloud Link",
                "Full HD Print"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/VfTdw2qWSb"
        ),
        PremiumMovieEntry(
            id = "hollywood_hope_2026",
            title = "Hope",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "DRAMA • 2026",
            genre = "Sci-Fi • Emotional Drama",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "2026 Feature Drama Release",
                "100% Free • Direct Safe Redirect",
                "HD Playback Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/umrqIQa1BO"
        ),
        PremiumMovieEntry(
            id = "hollywood_in_a_holidays",
            title = "In a Holidays",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "HOLIDAY COMEDY",
            genre = "Romance • Comedy",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Feel-Good Holiday Rom-Com",
                "100% Free • Direct Cloud Link",
                "HD Quality Ready"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/6t3AsUPY0R"
        ),
        PremiumMovieEntry(
            id = "hollywood_summer_holidays",
            title = "Summer Holidays",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "FAMILY COMEDY",
            genre = "Adventure • Family Comedy",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Family Adventure & Summer Comedy",
                "100% Free • Direct Cloud Link",
                "Crisp HD Stream & Download"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/gEVo0OFHa2"
        ),
        PremiumMovieEntry(
            id = "series_trinity_s01",
            title = "Trinity S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S01",
            genre = "Sci-Fi • Action Thriller",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Season 1 • Complete",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Season 1 Sci-Fi Thriller Web Series",
                "100% Free • Direct Series Link",
                "HD Episodes Ready"
            ),
            directRedirectUrl = "https://linkmake.in/view/aGuvwk2zm1"
        ),
        PremiumMovieEntry(
            id = "series_melbourne_mates_s01",
            title = "Melbourne Mates S01",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "SERIES • S01",
            genre = "Comedy • Friendship Drama",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Season 1 • Complete",
            qualityOptions = listOf("1080p", "720p HD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Season 1 Comedy Web Series",
                "100% Free • Direct Episode Redirect",
                "HD Playback Support"
            ),
            directRedirectUrl = "https://linkmake.in/view/2Mp3zaoak6"
        ),
        PremiumMovieEntry(
            id = "upcoming_ghar_no_666",
            title = "Ghar No. 666",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NOW AVAILABLE • 2026",
            genre = "Horror • Mystery Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "BollyDrive Cloud"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Supernatural Haunted House Horror Thriller (2026)",
                "Direct Fast BollyDrive Cloud Server",
                "1080p / 720p Full HD Instant Watch & Download"
            ),
            directRedirectUrl = "https://bollydrive.bond/file/77221814",
            isNewRelease = true,
            isTrending = true,
            isUpcoming = false,
            upcomingReleaseDate = ""
        )
    )

    // === UPCOMING DECEMBER 2026 RELEASES (DOWNLOAD LOCKED UNTIL THEATRE/OTT RELEASE) ===
    val upcomingDecemberReleases: List<PremiumMovieEntry> = listOf(
        PremiumMovieEntry(
            id = "upcoming_dune_part_three",
            title = "Dune: Part Three",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 18",
            genre = "Sci-Fi • Epic Adventure",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 18, 2026",
            qualityOptions = listOf("IMAX / 4K Soon", "HD Pending"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Release Date: December 18, 2026 (Worldwide)",
                "Sci-Fi Saga Conclusion by Denis Villeneuve",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 18, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_king_2026",
            title = "King",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 24",
            genre = "Action • Crime Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Releasing Dec 24, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Release Date: December 24, 2026 (Christmas Eve)",
                "High-Stakes Bollywood Action Thriller",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 24, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_king_100",
            title = "King 100",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 24",
            genre = "Mass Action • Drama",
            languages = listOf("Telugu", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 24, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "Release Date: December 24, 2026 (Cinemas)",
                "Landmark South Indian Mass Action Feature",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 24, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_athimanoharam",
            title = "Athimanoharam",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 24",
            genre = "Family • Drama",
            languages = listOf("Malayalam", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 24, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: December 24, 2026 (Christmas Release)",
                "South Indian Warm Family Drama",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 24, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_jumanji_open_world",
            title = "Jumanji: Open World",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 25",
            genre = "Action • Fantasy Adventure",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 25, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "Release Date: December 25, 2026 (Christmas Day)",
                "Hollywood Jungle Adventure Comedy Sequel",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 25, 2026"
        )
    )

    // === PRE-2026 LEGAL PUBLIC DOMAIN & GOLDEN-ERA CLASSIC MOVIES & SERIES ===
    // Indian films released in/before 1965 have passed India's 60-year cinematograph copyright term (Section 26),
    // and Hollywood / Series entries are verified Public Domain releases hosted legally on Internet Archive.
    val classicMovies: List<PremiumMovieEntry> = listOf(
        // --- BOLLYWOOD GOLDEN-ERA LEGAL CLASSICS ---
        PremiumMovieEntry(
            id = "classic_mughal_e_azam_1960",
            title = "Mughal-e-Azam",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1960",
            releaseBadge = "BOLLYWOOD CLASSIC • 1960",
            genre = "Historical Epic • Musical Drama",
            languages = listOf("Hindi", "Urdu"),
            durationOrSeasons = "3h 17m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD", "Direct MP4"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1960 Golden Era Hindi Classic (Dilip Kumar & Madhubala)",
                "Non-Pirated Public Domain Archive Release",
                "Watch Online in In-App MX Player (No Download Needed)"
            ),
            directRedirectUrl = "https://archive.org/search?query=Mughal-e-Azam+1960&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isTrending = true,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_awaara_1951",
            title = "Awaara",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1951",
            releaseBadge = "BOLLYWOOD CLASSIC • 1951",
            genre = "Musical • Social Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 51m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD", "Direct MP4"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1951 Raj Kapoor & Nargis Timeless Classic",
                "100% Legal Public Domain Heritage Cinema",
                "Stream Directly Online or Save MP4"
            ),
            directRedirectUrl = "https://archive.org/search?query=Awaara+1951+Raj+Kapoor&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isTrending = true,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_shree_420_1955",
            title = "Shree 420",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1955",
            releaseBadge = "BOLLYWOOD CLASSIC • 1955",
            genre = "Comedy • Musical Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 48m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1955 Raj Kapoor Classic ('Mera Joota Hai Japani')",
                "Copyright-Safe Golden Era Hindi Cinema",
                "Instant Online MX Player Stream"
            ),
            directRedirectUrl = "https://archive.org/search?query=Shree+420+1955&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_mother_india_1957",
            title = "Mother India",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1957",
            releaseBadge = "BOLLYWOOD CLASSIC • 1957",
            genre = "Epic • Family Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 52m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1957 Oscar-Nominated Hindi Masterpiece (Nargis & Sunil Dutt)",
                "Legal Pre-1966 Public Domain Heritage Film",
                "Watch Online with Graphics & Speed Controls"
            ),
            directRedirectUrl = "https://archive.org/search?query=Mother+India+1957&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_pyaasa_1957",
            title = "Pyaasa",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1957",
            releaseBadge = "BOLLYWOOD CLASSIC • 1957",
            genre = "Poetic • Romantic Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 26m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1957 Guru Dutt & Waheeda Rehman Cult Classic",
                "Legal Golden Era Hindi Cinema",
                "Watch Online or Download MP4"
            ),
            directRedirectUrl = "https://archive.org/search?query=Pyaasa+1957+Guru+Dutt&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_naya_daur_1957",
            title = "Naya Daur",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1957",
            releaseBadge = "BOLLYWOOD CLASSIC • 1957",
            genre = "Social Drama • Musical",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 53m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1957 Dilip Kumar & Vyjayanthimala Classic",
                "Copyright-Free Pre-1966 Indian Film",
                "Free Legal Online Stream"
            ),
            directRedirectUrl = "https://archive.org/search?query=Naya+Daur+1957&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_chalti_ka_naam_gaadi_1958",
            title = "Chalti Ka Naam Gaadi",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1958",
            releaseBadge = "BOLLYWOOD COMEDY • 1958",
            genre = "Musical • Family Comedy",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 53m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1958 Kishore Kumar & Madhubala Evergreen Comedy",
                "100% Legal Public Domain Classic",
                "Stream Directly Online"
            ),
            directRedirectUrl = "https://archive.org/search?query=Chalti+Ka+Naam+Gaadi+1958&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_do_bigha_zamin_1953",
            title = "Do Bigha Zamin",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1953",
            releaseBadge = "BOLLYWOOD CLASSIC • 1953",
            genre = "Social • Classic Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 11m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "480p SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1953 Bimal Roy & Balraj Sahni Cannes Award Classic",
                "Non-Pirated Open Heritage Film",
                "Watch Online in MX Player"
            ),
            directRedirectUrl = "https://archive.org/search?query=Do+Bigha+Zamin+1953&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_sahib_bibi_aur_ghulam_1962",
            title = "Sahib Bibi Aur Ghulam",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1962",
            releaseBadge = "BOLLYWOOD CLASSIC • 1962",
            genre = "Period • Classic Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 32m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1962 Meena Kumari & Guru Dutt Iconic Drama",
                "Legal Pre-1966 Indian Heritage Cinema",
                "Online Stream Ready"
            ),
            directRedirectUrl = "https://archive.org/search?query=Sahib+Bibi+Aur+Ghulam+1962&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_guide_1965",
            title = "Guide",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1965",
            releaseBadge = "BOLLYWOOD CLASSIC • 1965",
            genre = "Musical • Romantic Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "3h 03m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1965 Dev Anand & Waheeda Rehman Classic",
                "Evergreen Soundtrack & Storyline",
                "Free Open Archive Streaming"
            ),
            directRedirectUrl = "https://archive.org/search?query=Guide+1965+Dev+Anand&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_mahal_1949",
            title = "Mahal",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1949",
            releaseBadge = "HINDI MYSTERY • 1949",
            genre = "Suspense • Gothic Mystery",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 25m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1949 Ashok Kumar & Madhubala Suspense Classic",
                "India's First Reincarnation Mystery Film",
                "100% Legal Public Domain Archive"
            ),
            directRedirectUrl = "https://archive.org/search?query=Mahal+1949+Ashok+Kumar&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_achhut_kannya_1936",
            title = "Achhut Kannya",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "1936",
            releaseBadge = "HINDI HERITAGE • 1936",
            genre = "Heritage • Social Classic",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 16m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "Restored"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1936 Bombay Talkies Classic (Devika Rani & Ashok Kumar)",
                "Landmark Early Hindi Cinema (Public Domain)",
                "Free Open Archive Streaming"
            ),
            directRedirectUrl = "https://archive.org/search?query=Achhut+Kannya+1936&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),

        // --- SOUTH INDIAN LEGAL GOLDEN-ERA CLASSICS (PRE-1966) ---
        PremiumMovieEntry(
            id = "classic_south_mayabazar_1957",
            title = "Mayabazar",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "1957",
            releaseBadge = "SOUTH CLASSIC • 1957",
            genre = "Mythological • Fantasy Epic",
            languages = listOf("Telugu", "Tamil"),
            durationOrSeasons = "3h 12m • Legal Stream",
            qualityOptions = listOf("HD Archive", "480p SD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1957 N.T. Rama Rao, ANR & Savitri Iconic Classic",
                "Legal Pre-1966 Indian Heritage Film",
                "Watch Online in In-App MX Player"
            ),
            directRedirectUrl = "https://archive.org/search?query=Mayabazar+1957&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isTrending = true,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_south_pathala_bhairavi_1951",
            title = "Pathala Bhairavi",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "1951",
            releaseBadge = "SOUTH CLASSIC • 1951",
            genre = "Fantasy • Adventure Folklore",
            languages = listOf("Telugu", "Tamil"),
            durationOrSeasons = "3h 12m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "SD / HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "1951 NTR & K.V. Reddy Fantasy Adventure Classic",
                "Copyright-Free Pre-1966 South Cinema",
                "Direct Online Streaming Ready"
            ),
            directRedirectUrl = "https://archive.org/search?query=Pathala+Bhairavi+1951&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_south_parasakthi_1952",
            title = "Parasakthi",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "1952",
            releaseBadge = "TAMIL CLASSIC • 1952",
            genre = "Social Drama • Classic",
            languages = listOf("Tamil"),
            durationOrSeasons = "2h 55m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "SD"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1952 Sivaji Ganesan Landmark Tamil Debut",
                "Legal Pre-1966 Tamil Public Domain Film",
                "Watch Online in MX Player"
            ),
            directRedirectUrl = "https://archive.org/search?query=Parasakthi+1952&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_south_chemmeen_1965",
            title = "Chemmeen",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "1965",
            releaseBadge = "MALAYALAM CLASSIC • 1965",
            genre = "Romantic Drama • National Award",
            languages = listOf("Malayalam"),
            durationOrSeasons = "2h 20m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "HD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1965 Ramu Kariat National Award Winner",
                "Legal Pre-1966 Malayalam Heritage Classic",
                "Direct In-App Streaming"
            ),
            directRedirectUrl = "https://archive.org/search?query=Chemmeen+1965&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_south_chandralekha_1948",
            title = "Chandralekha",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "1948",
            releaseBadge = "SOUTH & HINDI • 1948",
            genre = "Action • Musical Spectacle",
            languages = listOf("Tamil", "Hindi"),
            durationOrSeasons = "3h 27m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "SD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "1948 Gemini Studios Drum Dance Epic",
                "100% Legal Public Domain Classic",
                "Watch Online Without Download"
            ),
            directRedirectUrl = "https://archive.org/search?query=Chandralekha+1948&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),

        // --- HOLLYWOOD LEGAL PUBLIC DOMAIN CLASSICS ---
        PremiumMovieEntry(
            id = "classic_hollywood_charade_1963",
            title = "Charade",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1963",
            releaseBadge = "HOLLYWOOD CLASSIC • 1963",
            genre = "Mystery • Romantic Thriller",
            languages = listOf("English", "Multi-Subtitles"),
            durationOrSeasons = "1h 53m • Legal Stream",
            qualityOptions = listOf("1080p HD", "720p MP4", "480p SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1963 Audrey Hepburn & Cary Grant Thriller Classic",
                "100% Legal Public Domain Full HD Stream",
                "Instant In-App MX Player Streaming"
            ),
            directRedirectUrl = "https://archive.org/details/Charade_1963",
            isNewRelease = false,
            isTrending = true,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_night_of_the_living_dead_1968",
            title = "Night of the Living Dead",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1968",
            releaseBadge = "HOLLYWOOD CLASSIC • 1968",
            genre = "Horror • Cult Classic",
            languages = listOf("English"),
            durationOrSeasons = "1h 36m • Legal Stream",
            qualityOptions = listOf("HD MP4", "480p SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1968 George A. Romero Public Domain Horror Classic",
                "100% Free & Legal Full HD Stream",
                "Direct In-App MX Player Support"
            ),
            directRedirectUrl = "https://archive.org/details/night_of_the_living_dead",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_his_girl_friday_1940",
            title = "His Girl Friday",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1940",
            releaseBadge = "HOLLYWOOD CLASSIC • 1940",
            genre = "Screwball • Comedy Drama",
            languages = listOf("English"),
            durationOrSeasons = "1h 32m • Legal Stream",
            qualityOptions = listOf("HD MP4", "480p SD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1940 Cary Grant Classic Public Domain Comedy",
                "100% Free & Legal Online Streaming",
                "Direct Internet Archive Stream"
            ),
            directRedirectUrl = "https://archive.org/details/his_girl_friday",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_house_on_haunted_hill_1959",
            title = "House on Haunted Hill",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1959",
            releaseBadge = "HOLLYWOOD THRILLER • 1959",
            genre = "Horror • Mystery Thriller",
            languages = listOf("English"),
            durationOrSeasons = "1h 15m • Legal Stream",
            qualityOptions = listOf("HD MP4", "480p SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1959 Vincent Price Haunted Mansion Thriller",
                "100% Public Domain Hollywood Classic",
                "Stream Directly Online"
            ),
            directRedirectUrl = "https://archive.org/details/HouseOnHauntedHill_1959",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_the_general_1926",
            title = "The General",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1926",
            releaseBadge = "HOLLYWOOD ACTION • 1926",
            genre = "Action • Silent Comedy",
            languages = listOf("Music Score / English"),
            durationOrSeasons = "1h 18m • Legal Stream",
            qualityOptions = listOf("HD MP4", "Archive SD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "1926 Buster Keaton Action Adventure Masterpiece",
                "100% Free & Legal Full Movie Stream",
                "Direct Internet Archive Item"
            ),
            directRedirectUrl = "https://archive.org/details/TheGeneral",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_the_gold_rush_1925",
            title = "The Gold Rush",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "1925",
            releaseBadge = "CHAPLIN CLASSIC • 1925",
            genre = "Adventure • Classic Comedy",
            languages = listOf("English Intertitles"),
            durationOrSeasons = "1h 35m • Legal Stream",
            qualityOptions = listOf("Archive MP4", "Restored"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1925 Charlie Chaplin Iconic Comedy Classic",
                "100% Legal Public Domain World Cinema",
                "Instant Online MX Player Streaming"
            ),
            directRedirectUrl = "https://archive.org/search?query=The+Gold+Rush+1925+Charlie+Chaplin&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),

        // --- LEGAL PUBLIC DOMAIN CLASSIC TV SERIES (MULTI-EPISODE IN-APP STREAMING) ---
        PremiumMovieEntry(
            id = "classic_series_sherlock_holmes_1954",
            title = "Sherlock Holmes (1954 TV Series)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "1954",
            releaseBadge = "CLASSIC SERIES • 1954",
            genre = "Mystery • Detective Series",
            languages = listOf("English"),
            durationOrSeasons = "Classic Episodes • Legal",
            qualityOptions = listOf("Archive MP4", "HD / SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1954 Ronald Howard Classic Detective TV Series",
                "Public Domain Multi-Episode Online Streaming",
                "Switch Episodes Inside In-App MX Player"
            ),
            directRedirectUrl = "https://archive.org/search?query=Sherlock+Holmes+1954+Ronald+Howard&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isTrending = true,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_series_flash_gordon_1936",
            title = "Flash Gordon (1936 Sci-Fi Serial)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "1936",
            releaseBadge = "CLASSIC SERIES • 13 EPISODES",
            genre = "Sci-Fi • Space Adventure Serial",
            languages = listOf("English"),
            durationOrSeasons = "13 Chapters • Public Domain",
            qualityOptions = listOf("Archive MP4", "SD / HD"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "1936 Buster Crabbe Sci-Fi Adventure Serial",
                "100% Public Domain Multi-Chapter Series",
                "Watch Online Episode-by-Episode"
            ),
            directRedirectUrl = "https://archive.org/details/FlashGordon1936",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_series_the_lucy_show_1962",
            title = "The Lucy Show (Classic Sitcom)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "1962",
            releaseBadge = "COMEDY SERIES • 1962",
            genre = "Sitcom • Family Comedy",
            languages = listOf("English"),
            durationOrSeasons = "Public Domain Episodes",
            qualityOptions = listOf("Archive MP4", "SD"),
            posterResId = R.drawable.cinema_comedy_bg_1796833255398,
            features = listOf(
                "1962 Lucille Ball Evergreen Comedy Episodes",
                "Verified Public Domain TV Broadcasts",
                "Instant Online MX Player Stream"
            ),
            directRedirectUrl = "https://archive.org/search?query=The+Lucy+Show+public+domain&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_series_dragnet_1951",
            title = "Dragnet (Classic Crime Series)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "1951",
            releaseBadge = "CRIME SERIES • 1951",
            genre = "Crime • Police Procedural",
            languages = listOf("English"),
            durationOrSeasons = "Public Domain Episodes",
            qualityOptions = listOf("Archive MP4", "SD"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "1951 Jack Webb Iconic Detective TV Episodes",
                "100% Legal Public Domain Television",
                "Multi-Episode Streaming Supported"
            ),
            directRedirectUrl = "https://archive.org/search?query=Dragnet+1951+Jack+Webb&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        ),
        PremiumMovieEntry(
            id = "classic_series_bonanza_1959",
            title = "Bonanza (Classic Western Series)",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "1959",
            releaseBadge = "WESTERN SERIES • 1959",
            genre = "Western • Family Drama Series",
            languages = listOf("English"),
            durationOrSeasons = "Public Domain Episodes",
            qualityOptions = listOf("Archive MP4", "HD Color"),
            posterResId = R.drawable.cinema_epic_bg_1796833255423,
            features = listOf(
                "1959 Classic Color Western Television Series",
                "Public Domain Full-Length Episodes",
                "Watch Online in MX Player"
            ),
            directRedirectUrl = "https://archive.org/search?query=Bonanza+public+domain+episode&and%5B%5D=mediatype%3A%22movies%22",
            isNewRelease = false,
            isClassicPublicDomain = true
        )
    )

    val newReleases: List<PremiumMovieEntry> = releasedMovies + upcomingDecemberReleases
    val allCatalogMovies: List<PremiumMovieEntry> = releasedMovies + classicMovies + upcomingDecemberReleases
}
