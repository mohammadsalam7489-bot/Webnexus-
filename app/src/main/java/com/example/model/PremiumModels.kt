package com.example.model

import androidx.annotation.DrawableRes

enum class PremiumMediaCategory(
    val id: String,
    val label: String
) {
    ALL("all", "All"),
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
    val isTrending: Boolean = false
)
