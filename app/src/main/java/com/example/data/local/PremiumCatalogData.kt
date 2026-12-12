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
        )
    )

    // === UPCOMING DECEMBER 2026 RELEASES (DOWNLOAD LOCKED UNTIL THEATRE/OTT RELEASE) ===
    val upcomingDecemberReleases: List<PremiumMovieEntry> = listOf(
        PremiumMovieEntry(
            id = "upcoming_ghar_no_666",
            title = "Ghar No. 666",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 11",
            genre = "Horror • Mystery Thriller",
            languages = listOf("Hindi"),
            durationOrSeasons = "Releasing Dec 11, 2026",
            qualityOptions = listOf("Theatrical Soon", "HD Pending"),
            posterResId = R.drawable.cinema_mystery_bg_1796833253652,
            features = listOf(
                "Release Date: December 11, 2026 (Theatrical)",
                "Supernatural Haunted House Horror Thriller",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 11, 2026"
        ),
        PremiumMovieEntry(
            id = "upcoming_avengers_doomsday",
            title = "Avengers: Doomsday",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "UPCOMING • DEC 17",
            genre = "Superhero • Sci-Fi Action",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "Releasing Dec 17, 2026",
            qualityOptions = listOf("IMAX / 3D Soon", "HD Pending"),
            posterResId = R.drawable.cinema_action_bg_1796833255250,
            features = listOf(
                "Release Date: December 17, 2026 (Global Release)",
                "Marvel Studios Multiverse Event Film",
                "Download locked until official release"
            ),
            directRedirectUrl = "",
            isNewRelease = false,
            isUpcoming = true,
            upcomingReleaseDate = "Dec 17, 2026"
        ),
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

    val newReleases: List<PremiumMovieEntry> = releasedMovies + upcomingDecemberReleases
}
