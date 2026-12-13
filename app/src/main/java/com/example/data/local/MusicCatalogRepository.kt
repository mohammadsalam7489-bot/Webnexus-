package com.example.data.local

import com.example.model.MusicMood
import java.net.URLEncoder

data class RadioCategoryPreset(
    val id: String,
    val label: String,
    val searchTag: String
)

/**
 * Real-song query definitions for 100% native full-length live streaming
 * (JioSaavn mirrors, YouTube Music Audio via Piped/Invidious, Audius, Internet Archive,
 * and Radio Browser 24/7) inside WebNexus's own audio player.
 */
object MusicCatalogRepository {

    fun buildYoutubeMusicSearchUrl(title: String, artist: String): String {
        val raw = listOf(title, artist).filter { it.isNotBlank() }.joinToString(" ")
        val encoded = URLEncoder.encode(raw, "UTF-8")
        return "https://music.youtube.com/search?q=$encoded"
    }

    private val defaultRadioPresets: List<RadioCategoryPreset> = listOf(
        RadioCategoryPreset("bollywood", "Bollywood Hits", "bollywood"),
        RadioCategoryPreset("bhojpuri", "Bhojpuri DJ", "bhojpuri"),
        RadioCategoryPreset("wedding", "Shaadi & Baraat", "bollywood"),
        RadioCategoryPreset("south", "South India", "tamil"),
        RadioCategoryPreset("hindi", "Hindi Top Mix", "hindi"),
        RadioCategoryPreset("punjabi", "Punjabi Beats", "punjabi"),
        RadioCategoryPreset("lofi", "Lo-Fi Study 24/7", "lofi"),
        RadioCategoryPreset("retro", "90s Retro India", "indian"),
        RadioCategoryPreset("sufi", "Sufi & Devotional", "bhajan"),
        RadioCategoryPreset("pop", "English Top 40", "pop"),
        RadioCategoryPreset("edm", "Workout & Phonk", "electronic")
    )

    private val defaultTrendingArtistPills: List<String> = listOf(
        "Instagram Trending Reels",
        "Shaadi & Wedding DJ",
        "Pawan Singh",
        "Khesari Lal Yadav",
        "Shilpi Raj",
        "Bhojpuri Vivah Geet",
        "Pushpa 2",
        "Anirudh Ravichander",
        "Arijit Singh",
        "Karan Aujla",
        "Diljit Dosanjh",
        "Yo Yo Honey Singh",
        "Bollywood Lofi",
        "Atif Aslam",
        "90s Hindi"
    )

    /**
     * Full-length open viral queries used in the Viral Carousel (JioSaavn + YT Audio + Audius + Live Radio)
     * so every slide plays 100% full-length audio natively inside WebNexus.
     */
    private val defaultFullViralShowcaseQueries: List<Pair<String, String>> = listOf(
        "instagram viral hindi reels trending song" to "META REELS 🔥 • FULL",
        "pawan singh bhojpuri trending dj" to "BHOJPURI VIRAL • FULL",
        "indian wedding sangeet shaadi dance hit" to "SHAADI HITS 💍 • FULL",
        "pushpa 2 kissik south viral hit" to "SOUTH VIRAL • FULL",
        "aaj ki raat stree 2 trending" to "BOLLYWOOD HIT • FULL",
        "karan aujla tauba tauba punjabi" to "PUNJABI HIT • FULL"
    )

    @Volatile
    private var otaExtraRadioPresets: List<RadioCategoryPreset> = emptyList()

    @Volatile
    private var otaTrendingPills: List<String> = emptyList()

    @Volatile
    private var otaViralQueries: List<Pair<String, String>> = emptyList()

    val radioPresets: List<RadioCategoryPreset>
        get() = (otaExtraRadioPresets + defaultRadioPresets).distinctBy { it.id }

    val trendingArtistPills: List<String>
        get() = (otaTrendingPills + defaultTrendingArtistPills).distinct()

    val fullViralShowcaseQueries: List<Pair<String, String>>
        get() = if (otaViralQueries.isNotEmpty()) {
            (otaViralQueries + defaultFullViralShowcaseQueries).distinctBy { it.first }
        } else {
            defaultFullViralShowcaseQueries
        }

    fun applyOtaMusicOverrides(
        trendingPills: List<String> = emptyList(),
        viralQueries: List<Pair<String, String>> = emptyList(),
        extraRadioPresets: List<RadioCategoryPreset> = emptyList()
    ) {
        otaTrendingPills = trendingPills
        otaViralQueries = viralQueries
        otaExtraRadioPresets = extraRadioPresets
    }

    private val saavnQueriesByMood: Map<MusicMood, List<String>> = mapOf(
        MusicMood.ALL to listOf(
            "hindi trending 2025",
            "pawan singh bhojpuri hit",
            "pushpa 2 hindi telugu",
            "karan aujla bollywood hit"
        ),
        MusicMood.META_REELS to listOf(
            "instagram reels viral hindi",
            "trending reels song 2025",
            "viral phonk remix hindi",
            "sahiba jo tum mere ho viral"
        ),
        MusicMood.BHOJPURI to listOf(
            "pawan singh",
            "khesari lal yadav",
            "shilpi raj bhojpuri",
            "neelkamal singh bhojpuri"
        ),
        MusicMood.WEDDING_SHAADI to listOf(
            "indian wedding sangeet dance songs hindi",
            "shaadi baraat dj bollywood hits",
            "haldi mehndi wedding songs hindi",
            "bhojpuri vivah shaadi geet dj"
        ),
        MusicMood.ROMANTIC_LOVE to listOf(
            "arijit singh romantic love hits",
            "jubin nautiyal romantic hindi",
            "shreya ghoshal love songs",
            "atif aslam romantic hindi"
        ),
        MusicMood.PARTY_DJ to listOf(
            "bollywood party dj dance hits",
            "yo yo honey singh badshah party",
            "dj remix bollywood nonstop",
            "bhojpuri dj dance party"
        ),
        MusicMood.SAD_HEARTBREAK to listOf(
            "arijit singh sad songs hindi",
            "sad heartbreak songs bollywood",
            "bhojpuri sad bewafa songs",
            "darshan raval b praak sad"
        ),
        MusicMood.SOUTH to listOf(
            "anirudh ravichander",
            "pushpa 2 devi sri prasad",
            "sid sriram telugu tamil",
            "devara thaman s"
        ),
        MusicMood.BOLLYWOOD to listOf(
            "arijit singh",
            "stree 2 sachin jigar",
            "vishal mishra hindi",
            "shreya ghoshal jubin nautiyal"
        ),
        MusicMood.PUNJABI to listOf(
            "diljit dosanjh",
            "karan aujla",
            "sidhu moose wala",
            "shubh ap dhillon"
        ),
        MusicMood.LOFI_CHILL to listOf(
            "hindi lofi",
            "arijit singh lofi",
            "anuv jain acoustic",
            "bollywood slowed reverb"
        ),
        MusicMood.ENGLISH_POP to listOf(
            "bruno mars lady gaga",
            "the weeknd",
            "dua lipa billie eilish",
            "sabrina carpenter"
        ),
        MusicMood.WORKOUT_PHONK to listOf(
            "brazilian phonk",
            "gym workout hindi punjabi",
            "karan aujla bass",
            "sigma phonk workout"
        ),
        MusicMood.RETRO_90S to listOf(
            "kumar sanu 90s hits",
            "udit narayan alka yagnik",
            "kishore kumar",
            "lata mangeshkar rafi"
        ),
        MusicMood.SUFI_BHAKTI to listOf(
            "nusrat fateh ali khan",
            "rahat fateh ali khan sufi",
            "hansraj raghuwanshi bhajan",
            "kailash kher"
        )
    )

    private val itunesQueriesByMood: Map<MusicMood, List<String>> = mapOf(
        MusicMood.ALL to listOf("Arijit Singh 2025", "Karan Aujla", "Anuv Jain", "Shreya Ghoshal", "Diljit Dosanjh"),
        MusicMood.META_REELS to listOf("Instagram Viral Reels Hindi", "Trending Reels 2025", "Jo Tum Mere Ho", "Tauba Tauba"),
        MusicMood.BHOJPURI to listOf("Pawan Singh Bhojpuri", "Khesari Lal Yadav", "Shilpi Raj", "Neelkamal Singh"),
        MusicMood.WEDDING_SHAADI to listOf("Bollywood Wedding Sangeet", "Shaadi Dance Hits Hindi", "Mehndi Hai Rachne Wali", "Bhojpuri Vivah Geet"),
        MusicMood.ROMANTIC_LOVE to listOf("Arijit Singh Love", "Atif Aslam Romantic", "Shreya Ghoshal Romantic", "Jubin Nautiyal Love"),
        MusicMood.PARTY_DJ to listOf("Bollywood Party Hits", "Badshah Honey Singh", "Neha Kakkar Dance", "DJ Remix Hindi"),
        MusicMood.SAD_HEARTBREAK to listOf("Arijit Singh Sad", "B Praak Sad", "Darshan Raval Sad", "Bollywood Sad Hits"),
        MusicMood.SOUTH to listOf("Anirudh Ravichander", "Devi Sri Prasad Pushpa", "Sid Sriram", "A R Rahman Tamil Telugu"),
        MusicMood.BOLLYWOOD to listOf("Arijit Singh Pritam", "Vishal Mishra Bollywood", "Sachin Jigar Stree", "Jubin Nautiyal"),
        MusicMood.PUNJABI to listOf("Diljit Dosanjh", "Karan Aujla", "Sidhu Moose Wala", "AP Dhillon", "Shubh"),
        MusicMood.LOFI_CHILL to listOf("Hindi Lofi", "Arijit Lofi", "Chillhop Beats", "Anuv Jain Acoustic"),
        MusicMood.ENGLISH_POP to listOf("Bruno Mars Lady Gaga", "The Weeknd", "Dua Lipa", "Billie Eilish"),
        MusicMood.WORKOUT_PHONK to listOf("Phonk Gym", "Brazilian Phonk", "Workout Bass Mix", "Karan Aujla Workout"),
        MusicMood.RETRO_90S to listOf("Kumar Sanu 90s", "Udit Narayan Alka Yagnik", "Sonu Nigam Classic", "Kishore Kumar"),
        MusicMood.SUFI_BHAKTI to listOf("Nusrat Fateh Ali Khan", "Rahat Fateh Ali Khan Sufi", "Hansraj Raghuwanshi Bhajan", "Kailash Kher")
    )

    private val audiusQueriesByMood: Map<MusicMood, List<String>> = mapOf(
        MusicMood.ALL to listOf("", "bollywood", "punjabi", "lofi"),
        MusicMood.META_REELS to listOf("viral remix", "reels mashup", "bollywood", "phonk"),
        MusicMood.BHOJPURI to listOf("bhojpuri dj", "desi dj", "indian remix", "bollywood"),
        MusicMood.WEDDING_SHAADI to listOf("shaadi dj", "bollywood wedding", "bhangra dhol", "sangeet"),
        MusicMood.ROMANTIC_LOVE to listOf("hindi romantic", "bollywood love", "acoustic love", "indian chill"),
        MusicMood.PARTY_DJ to listOf("bollywood dj", "desi party", "club remix", "edm india"),
        MusicMood.SAD_HEARTBREAK to listOf("hindi sad", "sad lofi", "emotional piano", "bollywood acoustic"),
        MusicMood.SOUTH to listOf("tamil remix", "telugu dj", "south indian", "indian"),
        MusicMood.BOLLYWOOD to listOf("bollywood", "hindi", "desi remix", "indian"),
        MusicMood.PUNJABI to listOf("punjabi", "bhangra", "desi hip hop", "punjabi remix"),
        MusicMood.LOFI_CHILL to listOf("lofi", "hindi lofi", "chillhop", "ambient study"),
        MusicMood.ENGLISH_POP to listOf("pop", "synthwave", "dance", "vocal pop"),
        MusicMood.WORKOUT_PHONK to listOf("phonk", "gym bass", "trap", "brazilian phonk"),
        MusicMood.RETRO_90S to listOf("retro 90s", "classic synth", "old school", "90s hindi"),
        MusicMood.SUFI_BHAKTI to listOf("sufi", "meditation flute", "acoustic soul", "qawwali")
    )

    private val archiveQueriesByMood: Map<MusicMood, List<String>> = mapOf(
        MusicMood.ALL to listOf("hindi film song", "bollywood classical", "indian instrumental", "ghazal"),
        MusicMood.META_REELS to listOf("hindi remix", "bollywood mashup", "indian dance", "lofi beat"),
        MusicMood.BHOJPURI to listOf("bhojpuri", "bhojpuri folk", "maithili", "purbi geet"),
        MusicMood.WEDDING_SHAADI to listOf("wedding shehnai", "vivah geet", "indian wedding", "bhangra"),
        MusicMood.ROMANTIC_LOVE to listOf("hindi romantic song", "ghazal", "kishore lata duet", "love song"),
        MusicMood.PARTY_DJ to listOf("indian dance", "bollywood disco", "bhangra dj", "remix"),
        MusicMood.SAD_HEARTBREAK to listOf("sad ghazal", "mukesh sad", "jagjit singh", "emotional"),
        MusicMood.SOUTH to listOf("tamil song", "telugu film", "carnatic fusion", "malayalam"),
        MusicMood.BOLLYWOOD to listOf("hindi song", "bollywood", "lata mangeshkar", "mohammed rafi"),
        MusicMood.PUNJABI to listOf("punjabi folk", "punjabi song", "bhangra", "sufi punjabi"),
        MusicMood.LOFI_CHILL to listOf("lofi chill", "ambient instrumental", "relaxing flute", "piano chill"),
        MusicMood.ENGLISH_POP to listOf("indie pop", "electronic music", "acoustic song", "synthpop"),
        MusicMood.WORKOUT_PHONK to listOf("electronic bass", "workout mix", "hip hop beat", "drum bass"),
        MusicMood.RETRO_90S to listOf("90s hindi", "kishore kumar", "kumar sanu", "old hindi"),
        MusicMood.SUFI_BHAKTI to listOf("sufi qawwali", "bhajan", "nusrat fateh ali", "devotional")
    )

    private val radioTagByMood: Map<MusicMood, String> = mapOf(
        MusicMood.ALL to "bollywood",
        MusicMood.META_REELS to "bollywood",
        MusicMood.BHOJPURI to "bhojpuri",
        MusicMood.WEDDING_SHAADI to "bollywood",
        MusicMood.ROMANTIC_LOVE to "hindi",
        MusicMood.PARTY_DJ to "electronic",
        MusicMood.SAD_HEARTBREAK to "hindi",
        MusicMood.SOUTH to "tamil",
        MusicMood.BOLLYWOOD to "bollywood",
        MusicMood.PUNJABI to "punjabi",
        MusicMood.LOFI_CHILL to "lofi",
        MusicMood.ENGLISH_POP to "pop",
        MusicMood.WORKOUT_PHONK to "electronic",
        MusicMood.RETRO_90S to "hindi",
        MusicMood.SUFI_BHAKTI to "indian"
    )

    fun getSaavnMoodQuery(mood: MusicMood, page: Int): String {
        val list = saavnQueriesByMood[mood] ?: saavnQueriesByMood[MusicMood.ALL]!!
        return list[page.coerceAtLeast(0) % list.size]
    }

    fun getYtMusicMoodQuery(mood: MusicMood, page: Int): String {
        val base = getSaavnMoodQuery(mood, page)
        return when (mood) {
            MusicMood.META_REELS -> "$base trending reels audio"
            MusicMood.BHOJPURI -> "$base bhojpuri song"
            MusicMood.WEDDING_SHAADI -> "$base wedding shaadi song"
            MusicMood.ROMANTIC_LOVE -> "$base romantic song"
            MusicMood.PARTY_DJ -> "$base dj party song"
            MusicMood.SAD_HEARTBREAK -> "$base sad song"
            MusicMood.SOUTH -> "$base south hit song"
            else -> "$base full song"
        }
    }

    fun getMoodQueryPair(mood: MusicMood, page: Int): Pair<String, String> {
        val itunesList = itunesQueriesByMood[mood] ?: itunesQueriesByMood[MusicMood.ALL]!!
        val audiusList = audiusQueriesByMood[mood] ?: audiusQueriesByMood[MusicMood.ALL]!!
        val idx = page.coerceAtLeast(0)
        return itunesList[idx % itunesList.size] to audiusList[idx % audiusList.size]
    }

    fun getArchiveMoodQuery(mood: MusicMood, page: Int): String {
        val list = archiveQueriesByMood[mood] ?: archiveQueriesByMood[MusicMood.ALL]!!
        return list[page.coerceAtLeast(0) % list.size]
    }

    fun getRadioTagForMood(mood: MusicMood): String {
        return radioTagByMood[mood] ?: "bollywood"
    }

    /**
     * Detects the Spotify-style continuous group vibe of a track or search query
     * so playing a Bhojpuri, Shaadi/Wedding, Romantic, Sad, Party, or South song
     * automatically keeps playing songs from that exact group.
     */
    fun detectGroupFromTrackOrQuery(
        trackTitle: String,
        trackArtist: String,
        trackLanguage: String,
        trackMood: MusicMood,
        queryHint: String? = null
    ): MusicMood {
        val combined = "$trackTitle $trackArtist $trackLanguage ${queryHint.orEmpty()}".lowercase()
        return when {
            "shaadi" in combined || "wedding" in combined || "vivah" in combined ||
                "haldi" in combined || "mehndi" in combined || "baraat" in combined ||
                "barat" in combined || "sangeet" in combined || "dulhan" in combined ||
                "bidai" in combined ->
                MusicMood.WEDDING_SHAADI
            "bhojpuri" in combined || "pawan singh" in combined || "khesari" in combined ||
                "shilpi" in combined || "neelkamal" in combined || "ritesh pandey" in combined ||
                "arvind akela" in combined || "samar singh" in combined || "amrapali" in combined ->
                MusicMood.BHOJPURI
            "tamil" in combined || "telugu" in combined || "kannada" in combined || "malayalam" in combined ||
                "anirudh" in combined || "pushpa" in combined || "devara" in combined || "thaman" in combined ||
                "sid sriram" in combined || "devi sri prasad" in combined ->
                MusicMood.SOUTH
            "punjabi" in combined || "diljit" in combined || "aujla" in combined || "moose" in combined ||
                "bhangra" in combined || "shubh" in combined || "dhillon" in combined ->
                MusicMood.PUNJABI
            "bhajan" in combined || "sufi" in combined || "qawwali" in combined || "nusrat" in combined ||
                "hansraj" in combined || "aarti" in combined || "shiv" in combined ->
                MusicMood.SUFI_BHAKTI
            "lofi" in combined || "lo-fi" in combined || "slowed" in combined || "reverb" in combined ||
                "chill" in combined || "anuv" in combined ->
                MusicMood.LOFI_CHILL
            "sad" in combined || "bewafa" in combined || "dard" in combined || "heartbreak" in combined ||
                "judai" in combined || "b praak" in combined ->
                MusicMood.SAD_HEARTBREAK
            "party" in combined || "dj" in combined || "club" in combined || "honey singh" in combined ||
                "badshah" in combined || "dance" in combined ->
                MusicMood.PARTY_DJ
            "romantic" in combined || "love" in combined || "ishq" in combined || "pyaar" in combined ||
                "mohabbat" in combined ->
                MusicMood.ROMANTIC_LOVE
            "phonk" in combined || "workout" in combined || "gym" in combined ->
                MusicMood.WORKOUT_PHONK
            "90s" in combined || "kumar sanu" in combined || "kishore" in combined || "udit narayan" in combined ||
                "rafi" in combined || "lata" in combined ->
                MusicMood.RETRO_90S
            trackMood != MusicMood.ALL -> trackMood
            else -> MusicMood.BOLLYWOOD
        }
    }

    /**
     * Maps any user song/singer search to a matching 24/7 live radio tag so native
     * live radio fallback always serves relevant nonstop full music in-app.
     */
    fun inferSmartRadioTag(query: String): String {
        val q = query.lowercase()
        return when {
            "bhojpuri" in q || "pawan singh" in q || "khesari" in q || "shilpi" in q ||
                "neelkamal" in q || "ritesh" in q || "akansha" in q || "amrapali" in q ->
                "bhojpuri"
            "south" in q || "tamil" in q || "telugu" in q || "kannada" in q || "malayalam" in q ||
                "anirudh" in q || "pushpa" in q || "allu" in q || "devara" in q || "thaman" in q ||
                "sid sriram" in q || "rahman" in q || "vijay" in q || "rrr" in q ->
                "tamil"
            "punjabi" in q || "diljit" in q || "aujla" in q || "moose" in q || "bhangra" in q || "shubh" in q || "dhillon" in q ->
                "punjabi"
            "lofi" in q || "lo-fi" in q || "chill" in q || "study" in q || "anuv" in q ->
                "lofi"
            "sufi" in q || "bhajan" in q || "qawwali" in q || "nusrat" in q || "rahat" in q || "aarti" in q ->
                "indian"
            "phonk" in q || "gym" in q || "workout" in q || "edm" in q || "remix" in q || "dj" in q ->
                "electronic"
            "90s" in q || "retro" in q || "sanu" in q || "kishore" in q || "rafi" in q || "lata" in q || "old" in q ->
                "hindi"
            "shaadi" in q || "wedding" in q || "vivah" in q || "mehndi" in q || "haldi" in q || "sangeet" in q ||
                "arijit" in q || "shreya" in q || "atif" in q || "jubin" in q || "hindi" in q || "bollywood" in q ||
                "stree" in q || "kesariya" in q || "tauba" in q || "raanjhan" in q || "sahiba" in q || "aaj ki" in q ||
                "meta" in q || "reel" in q || "instagram" in q ->
                "bollywood"
            else -> "pop"
        }
    }
}
