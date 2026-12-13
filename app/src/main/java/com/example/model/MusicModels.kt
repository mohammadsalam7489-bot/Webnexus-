package com.example.model

enum class MusicMood(val label: String) {
    ALL("All Vibes"),
    META_REELS("Meta Reels 🔥"),
    BHOJPURI("Bhojpuri"),
    SOUTH("South Hits"),
    BOLLYWOOD("Bollywood"),
    PUNJABI("Punjabi"),
    LOFI_CHILL("Lo-Fi Chill"),
    ENGLISH_POP("English Pop"),
    WORKOUT_PHONK("Workout & Phonk"),
    RETRO_90S("90s Retro"),
    SUFI_BHAKTI("Sufi & Soul"),
    WEDDING_SHAADI("Shaadi & Wedding 💍"),
    ROMANTIC_LOVE("Romantic ❤️"),
    PARTY_DJ("Party & DJ 🎧"),
    SAD_HEARTBREAK("Sad & Soul 💔")
}

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val mood: MusicMood,
    val language: String,
    val durationLabel: String,
    val durationMillis: Long,
    val bpm: Int,
    val artworkUrl: String? = null,
    val previewAudioUrl: String? = null,
    val externalListenUrl: String,
    val accentHex: Long,
    val isOnlineLive: Boolean = false,
    val isFullStream: Boolean = false,
    val sourceBadge: String = if (isFullStream) "Full • Ad-Free" else "Live Preview",
    val releaseYear: String = "2026",
    val viralBadge: String? = null,
    val isLiveRadio: Boolean = false
)
