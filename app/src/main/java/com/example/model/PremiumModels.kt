package com.example.model

import androidx.annotation.DrawableRes

enum class PremiumMediaCategory(
    val id: String,
    val label: String
) {
    ALL("all", "All"),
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
    val rating: String,
    val qualityOptions: List<String>,
    @param:DrawableRes val posterResId: Int,
    val synopsis: String,
    val licensedLinkPlaceholder: String,
    val officialTrailerSearchUrl: String,
    val isNewRelease: Boolean = true
)
