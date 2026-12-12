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
 * (Audius, Internet Archive, Radio Browser 24/7) inside WebNexus's own audio player.
 */
object MusicCatalogRepository {

    fun buildYoutubeMusicSearchUrl(title: String, artist: String): String {
        val raw = listOf(title, artist).filter { it.isNotBlank() }.joinToString(" ")
        val encoded = URLEncoder.encode(raw, "UTF-8")
        return "https://music.youtube.com/search?q=$encoded"
    }

    val radioPresets: List<RadioCategoryPreset> = listOf(
        RadioCategoryPreset("bollywood", "Bollywood Hits", "bollywood"),
        RadioCategoryPreset("hindi", "Hindi Top Mix", "hindi"),
        RadioCategoryPreset("punjabi", "Punjabi Beats", "punjabi"),
        RadioCategoryPreset("lofi", "Lo-Fi Study 24/7", "lofi"),
        RadioCategoryPreset("retro", "90s Retro India", "indian"),
        RadioCategoryPreset("sufi", "Sufi & Devotional", "bhajan"),
        RadioCategoryPreset("pop", "English Top 40", "pop"),
        RadioCategoryPreset("edm", "Workout & Phonk", "electronic")
    )

    val trendingArtistPills: List<String> = listOf(
        "Arijit Singh",
        "Karan Aujla",
        "Diljit Dosanjh",
        "Bollywood Lofi",
        "Punjabi Remix",
        "Anuv Jain",
        "Atif Aslam",
        "90s Hindi"
    )

    /**
     * Full-length open viral queries used in the Viral Carousel (Audius + Internet Archive + Live Radio)
     * so every slide plays 100% full-length audio natively inside WebNexus.
     */
    val fullViralShowcaseQueries: List<Pair<String, String>> = listOf(
        "bollywood lofi" to "VIRAL LO-FI • FULL",
        "punjabi remix" to "PUNJABI FULL • AD-FREE",
        "hindi mashup" to "DESI REEL • FULL",
        "indian chill" to "CHILL FULL • AD-FREE"
    )

    private val itunesQueriesByMood: Map<MusicMood, List<String>> = mapOf(
        MusicMood.ALL to listOf("Arijit Singh 2025", "Karan Aujla", "Anuv Jain", "Shreya Ghoshal", "Diljit Dosanjh"),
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
        MusicMood.BOLLYWOOD to "bollywood",
        MusicMood.PUNJABI to "punjabi",
        MusicMood.LOFI_CHILL to "lofi",
        MusicMood.ENGLISH_POP to "pop",
        MusicMood.WORKOUT_PHONK to "electronic",
        MusicMood.RETRO_90S to "hindi",
        MusicMood.SUFI_BHAKTI to "indian"
    )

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
     * Maps any user song/singer search to a matching 24/7 live radio tag so native
     * live radio fallback always serves relevant nonstop full music in-app.
     */
    fun inferSmartRadioTag(query: String): String {
        val q = query.lowercase()
        return when {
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
            "arijit" in q || "shreya" in q || "atif" in q || "jubin" in q || "hindi" in q || "bollywood" in q ||
                "stree" in q || "kesariya" in q || "tauba" in q || "raanjhan" in q || "sahiba" in q || "aaj ki" in q ->
                "bollywood"
            else -> "pop"
        }
    }
}
