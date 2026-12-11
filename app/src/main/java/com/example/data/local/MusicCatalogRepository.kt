package com.example.data.local

import com.example.model.MusicMood
import java.net.URLEncoder

/**
 * Real-song query definitions for live internet streaming (Audius, Internet Archive, iTunes)
 * and viral reel chart lookups. Zero dummy/fake generated tracks.
 */
object MusicCatalogRepository {

    fun buildYoutubeMusicSearchUrl(title: String, artist: String): String {
        val raw = listOf(title, artist).filter { it.isNotBlank() }.joinToString(" ")
        val encoded = URLEncoder.encode(raw, "UTF-8")
        return "https://music.youtube.com/search?q=$encoded"
    }

    /**
     * Real viral reel songs currently trending across India & Global short-video charts.
     * Used exclusively as search queries to fetch real cover art + playable streams online.
     */
    val viralReelQueries: List<Pair<String, String>> = listOf(
        "Aaj Ki Raat Tamannaah Sachin Jigar" to "REEL VIRAL #1",
        "Tauba Tauba Karan Aujla" to "REEL VIRAL #2",
        "Jo Tum Mere Ho Anuv Jain" to "INSTA TRENDING",
        "Millionaire Yo Yo Honey Singh" to "CHART TOPPER",
        "Winning Speech Karan Aujla" to "PUNJABI REEL",
        "Raanjhan Sachet Parampara" to "EMOTIONAL HIT",
        "APT Rose Bruno Mars" to "GLOBAL VIRAL",
        "Sahiba Jasleen Royal" to "TRENDING INDIA"
    )

    val trendingArtistPills: List<String> = listOf(
        "Arijit Singh",
        "Karan Aujla",
        "Diljit Dosanjh",
        "Anuv Jain",
        "Shreya Ghoshal",
        "Lofi Chill",
        "Atif Aslam",
        "Kumar Sanu"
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
        MusicMood.ALL to listOf("", "indian", "electronic", "lofi"),
        MusicMood.BOLLYWOOD to listOf("bollywood", "hindi", "desi"),
        MusicMood.PUNJABI to listOf("punjabi", "bhangra", "desi hip hop"),
        MusicMood.LOFI_CHILL to listOf("lofi", "chillhop", "ambient study"),
        MusicMood.ENGLISH_POP to listOf("pop", "synthwave", "dance"),
        MusicMood.WORKOUT_PHONK to listOf("phonk", "gym bass", "trap"),
        MusicMood.RETRO_90S to listOf("retro 90s", "classic synth", "old school"),
        MusicMood.SUFI_BHAKTI to listOf("sufi", "meditation flute", "acoustic soul")
    )

    fun getMoodQueryPair(mood: MusicMood, page: Int): Pair<String, String> {
        val itunesList = itunesQueriesByMood[mood] ?: itunesQueriesByMood[MusicMood.ALL]!!
        val audiusList = audiusQueriesByMood[mood] ?: audiusQueriesByMood[MusicMood.ALL]!!
        val idx = page.coerceAtLeast(0)
        return itunesList[idx % itunesList.size] to audiusList[idx % audiusList.size]
    }
}
