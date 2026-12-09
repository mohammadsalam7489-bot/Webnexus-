package com.example.data.local

import com.example.R
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry

object PremiumCatalogData {

    val newReleases: List<PremiumMovieEntry> = listOf(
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
            hasOriginalPosterArtwork = true
        ),

        // === NEWLY ADDED MOVIES & SERIES ===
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
            directRedirectUrl = "https://new8.filesdl.top/drive/ZFIjaAnMBQ?d=1"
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
            directRedirectUrl = "https://new8.filesdl.top/drive/AhA6kXo4P1"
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
            directRedirectUrl = "https://linkmake.in/view/ab52Jl1LAU"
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
            directRedirectUrl = "https://linkmake.in/view/jEudqmszYk"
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
            directRedirectUrl = "https://new6.filesdl.top/cloud/YSW99Hb11l"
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
            directRedirectUrl = "https://new6.filesdl.top/cloud/CzxCfdihtB"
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
            directRedirectUrl = "https://new8.filesdl.top/drive/AZFt8TdR1w?d=1"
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
}
