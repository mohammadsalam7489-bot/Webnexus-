package com.example.model

import androidx.annotation.DrawableRes

enum class PremiumMediaCategory(
    val id: String,
    val label: String
) {
    ALL("all", "All"),
    CLASSICS("classics", "Classics (Pre-2026)"),
    UPCOMING("upcoming", "Upcoming"),
    HOLLYWOOD("hollywood", "Hollywood"),
    BOLLYWOOD("bollywood", "Bollywood"),
    SOUTH("south", "South"),
    SERIES("series", "Series")
}

data class PremiumMovieEntry(
    val id: String,
    val title: String,
    val category: PremiumMediaCategory,
    val releaseYear: String,
    val releaseBadge: String,
    val genre: String,
    val languages: List<String>,
    val durationOrSeasons: String,
    val qualityOptions: List<String>,
    @param:DrawableRes val posterResId: Int,
    val features: List<String>,
    val directRedirectUrl: String,
    val hasOriginalPosterArtwork: Boolean = false,
    val isNewRelease: Boolean = true,
    val isUpcoming: Boolean = false,
    val upcomingReleaseDate: String = "",
    val isTrending: Boolean = false,
    val isClassicPublicDomain: Boolean = false
)

data class OnlineMovieSearchResult(
    val id: String,
    val title: String,
    val year: String,
    val creatorOrDirector: String,
    val description: String,
    val posterUrl: String,
    val archiveDetailsUrl: String,
    val directMp4DownloadUrl: String? = null,
    val fileSizeLabel: String? = null,
    val durationLabel: String? = null,
    val formatLabel: String = "MP4",
    val downloadsCount: Int = 0,
    val isExternalPosterVerified: Boolean = false,
    val qualityLabel: String = "HD",
    val languageTag: String = ""
)

data class StreamQualityVariant(
    val label: String,
    val streamUrl: String,
    val formatLabel: String = "MP4",
    val sizeLabel: String? = null,
    val heightPx: Int = 0,
    val languageLabel: String? = null
)

data class StreamSubtitleTrack(
    val label: String,
    val languageCode: String,
    val subtitleUrl: String,
    val mimeType: String
)

data class StreamEpisodeItem(
    val index: Int,
    val title: String,
    val durationLabel: String? = null,
    val variants: List<StreamQualityVariant>
)

data class CinemaPlayerLaunchData(
    val title: String,
    val subtitleMeta: String,
    val archiveDetailsUrl: String,
    val episodes: List<StreamEpisodeItem>,
    val initialEpisodeIndex: Int = 0,
    val subtitles: List<StreamSubtitleTrack> = emptyList(),
    val fallbackDirectUrl: String? = null,
    val autoLandscape: Boolean = false,
    val isLiveStream: Boolean = false
)
