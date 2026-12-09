package com.example.data.local

import com.example.R
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry

object PremiumCatalogData {

    val newReleases: List<PremiumMovieEntry> = listOf(
        // === HOLLYWOOD ===
        PremiumMovieEntry(
            id = "hollywood_neon_horizon",
            title = "Neon Horizon: Zero Orbit",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW RELEASE",
            genre = "Sci-Fi • Action",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "2h 28m",
            rating = "8.7",
            qualityOptions = listOf("4K HDR", "1080p", "720p"),
            posterResId = R.drawable.img_poster_hollywood_1796808458506,
            synopsis = "A rogue orbital pilot uncovers a hidden AI defense grid above New Neo-City and races against time to save humanity.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/hollywood/neon-horizon-2026",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+hollywood+sci+fi+action+movie+2026+official+trailer"
        ),
        PremiumMovieEntry(
            id = "hollywood_apex_protocol",
            title = "Apex Protocol: Extraction",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW RELEASE",
            genre = "Thriller • Espionage",
            languages = listOf("English", "Hindi", "Tamil"),
            durationOrSeasons = "2h 14m",
            rating = "8.4",
            qualityOptions = listOf("4K HDR", "1080p", "720p"),
            posterResId = R.drawable.img_poster_hollywood_1796808458506,
            synopsis = "When a high-level cyber vault is breached, an ex-intelligence specialist must execute a blind extraction across three continents.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/hollywood/apex-protocol-2026",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+hollywood+action+thriller+movie+2026+trailer"
        ),
        PremiumMovieEntry(
            id = "hollywood_starfall_odyssey",
            title = "Starfall: Beyond Titan",
            category = PremiumMediaCategory.HOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "PREMIERE",
            genre = "Adventure • Sci-Fi",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "2h 41m",
            rating = "8.9",
            qualityOptions = listOf("4K IMAX", "1080p", "720p"),
            posterResId = R.drawable.img_poster_hollywood_1796808458506,
            synopsis = "Deep-space explorers answer a mysterious distress beacon from Saturn's moon and discover an ancient megastructure.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/hollywood/starfall-beyond-titan-2026",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+hollywood+space+adventure+movie+2026+trailer"
        ),

        // === BOLLYWOOD ===
        PremiumMovieEntry(
            id = "bollywood_mumbai_monsoon",
            title = "Toofan Ki Raat",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW RELEASE",
            genre = "Action • Crime Drama",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 34m",
            rating = "8.6",
            qualityOptions = listOf("4K HDR", "1080p", "720p"),
            posterResId = R.drawable.img_poster_bollywood_1796808458804,
            synopsis = "During Mumbai's fiercest monsoon night, an undercover officer and a fearless journalist expose an underworld syndicate.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/bollywood/toofan-ki-raat-2026",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+bollywood+action+movie+2026+official+trailer"
        ),
        PremiumMovieEntry(
            id = "bollywood_shershah_return",
            title = "Mission Border: Operation Surya",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "BLOCKBUSTER",
            genre = "Patriotic • Action",
            languages = listOf("Hindi", "Punjabi"),
            durationOrSeasons = "2h 26m",
            rating = "9.0",
            qualityOptions = listOf("4K UHD", "1080p", "720p"),
            posterResId = R.drawable.img_poster_bollywood_1796808458804,
            synopsis = "An elite special forces unit embarks on a daring high-altitude covert rescue mission against impossible odds.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/bollywood/operation-surya-2026",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+bollywood+hindi+movie+2026+official+trailer"
        ),
        PremiumMovieEntry(
            id = "bollywood_ishq_safar",
            title = "Dastaan-e-Safar",
            category = PremiumMediaCategory.BOLLYWOOD,
            releaseYear = "2026",
            releaseBadge = "NEW RELEASE",
            genre = "Romance • Musical",
            languages = listOf("Hindi"),
            durationOrSeasons = "2h 18m",
            rating = "8.2",
            qualityOptions = listOf("4K", "1080p", "720p"),
            posterResId = R.drawable.img_poster_bollywood_1796808458804,
            synopsis = "Two strangers meet on a cross-country heritage train journey and discover a timeless connection through music and letters.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/bollywood/dastaan-e-safar-2026",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+bollywood+romantic+movie+2026+trailer"
        ),

        // === SOUTH ===
        PremiumMovieEntry(
            id = "south_garuda_reign",
            title = "Garuda: The Fire Kingdom",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "PAN-INDIA NEW",
            genre = "Epic Action • Mythology",
            languages = listOf("Telugu", "Hindi Dubbed", "Tamil", "Kannada"),
            durationOrSeasons = "2h 52m",
            rating = "9.2",
            qualityOptions = listOf("4K Dolby", "1080p", "720p"),
            posterResId = R.drawable.img_poster_south_1796808459787,
            synopsis = "A lone warrior rises from a forgotten temple dynasty to reclaim his kingdom and protect a sacred ancient secret.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/south/garuda-fire-kingdom-2026",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+south+indian+hindi+dubbed+action+movie+2026+trailer"
        ),
        PremiumMovieEntry(
            id = "south_vikramaditya_storm",
            title = "Agni Rudra: Storm Rising",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "NEW RELEASE",
            genre = "Mass Action • Drama",
            languages = listOf("Tamil", "Hindi Dubbed", "Malayalam"),
            durationOrSeasons = "2h 44m",
            rating = "8.8",
            qualityOptions = listOf("4K HDR", "1080p", "720p"),
            posterResId = R.drawable.img_poster_south_1796808459787,
            synopsis = "When a corrupt cartel threatens his coastal town, a quiet dockyard leader unleashes a storm of justice.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/south/agni-rudra-2026",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+tamil+telugu+pan+india+movie+2026+trailer"
        ),
        PremiumMovieEntry(
            id = "south_devara_chronicles",
            title = "Kaala Chakra: The Awakening",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "2026",
            releaseBadge = "NEW RELEASE",
            genre = "Mystery • Action",
            languages = listOf("Kannada", "Hindi Dubbed", "Telugu"),
            durationOrSeasons = "2h 31m",
            rating = "8.5",
            qualityOptions = listOf("4K", "1080p", "720p"),
            posterResId = R.drawable.img_poster_south_1796808459787,
            synopsis = "An archaeologist decodes an ancient stone inscription that awakens a century-old rivalry in the Western Ghats.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/south/kaala-chakra-2026",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+south+mystery+action+movie+2026+trailer"
        ),

        // === SERIES ===
        PremiumMovieEntry(
            id = "series_midnight_syndicate",
            title = "Midnight Syndicate — Season 2",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "ALL EPISODES NEW",
            genre = "Crime • Noir Thriller",
            languages = listOf("Hindi", "English"),
            durationOrSeasons = "8 Episodes • S2",
            rating = "9.1",
            qualityOptions = listOf("4K HDR", "1080p", "720p"),
            posterResId = R.drawable.img_poster_series_1796808461146,
            synopsis = "A sharp detective follows encrypted dark-web clues through rain-soaked alleys to dismantle a powerful crime empire.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/series/midnight-syndicate-s2",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+hindi+crime+thriller+web+series+2026+trailer"
        ),
        PremiumMovieEntry(
            id = "series_cipher_city",
            title = "Cipher City — Season 1",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "NEW SERIES",
            genre = "Cyber Thriller • Mystery",
            languages = listOf("English", "Hindi Dubbed"),
            durationOrSeasons = "10 Episodes • S1",
            rating = "8.7",
            qualityOptions = listOf("4K", "1080p", "720p"),
            posterResId = R.drawable.img_poster_series_1796808461146,
            synopsis = "A young cybersecurity prodigy uncovers a covert financial algorithm manipulating global markets overnight.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/series/cipher-city-s1",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+english+thriller+web+series+2026+trailer"
        ),
        PremiumMovieEntry(
            id = "series_kaali_gali",
            title = "Kaali Gali: The Reckoning",
            category = PremiumMediaCategory.SERIES,
            releaseYear = "2026",
            releaseBadge = "TRENDING SERIES",
            genre = "Suspense • Drama",
            languages = listOf("Hindi", "Tamil", "Telugu"),
            durationOrSeasons = "9 Episodes • S1",
            rating = "8.9",
            qualityOptions = listOf("4K HDR", "1080p", "720p"),
            posterResId = R.drawable.img_poster_series_1796808461146,
            synopsis = "Power, betrayal, and family secrets collide when a small-town empire faces a ruthless new rival.",
            licensedLinkPlaceholder = "https://licensed-cdn.webnexus.example/series/kaali-gali-s1",
            officialTrailerSearchUrl = "https://www.youtube.com/results?search_query=new+indian+web+series+2026+official+trailer"
        )
    )
}
