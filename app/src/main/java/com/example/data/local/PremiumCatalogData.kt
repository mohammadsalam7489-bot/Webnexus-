package com.example.data.local

import com.example.R
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry

object PremiumCatalogData {

    val newReleases: List<PremiumMovieEntry> = listOf(
        PremiumMovieEntry(
            id = "south_scene_movie",
            title = "Scene",
            category = PremiumMediaCategory.SOUTH,
            releaseYear = "Latest",
            releaseBadge = "SOUTH MOVIE",
            genre = "Crime • Mystery • Thriller",
            languages = listOf("Hindi Dubbed", "Malayalam", "Tamil"),
            durationOrSeasons = "Full Movie • Free",
            qualityOptions = listOf("1080p Full HD", "720p HD", "480p"),
            posterResId = R.drawable.img_south_scene_movie,
            features = listOf(
                "South Indian Crime & Mystery Thriller",
                "100% Free — No Payment or Unlock Required",
                "HD / Full HD Quality Options",
                "Hindi Dubbed & Original South Audio",
                "Tap poster image for direct safe redirect"
            ),
            directRedirectUrl = "https://new6.filesdl.top/cloud/LdraUCQelV"
        )
    )
}
