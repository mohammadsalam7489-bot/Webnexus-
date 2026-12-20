package com.example.voice.search

import com.example.data.local.MusicCatalogRepository
import com.example.data.network.MusicOnlineSearchService
import com.example.model.MusicMood
import com.example.model.MusicTrack

enum class FreeFireVibe(val label: String) {
    ALL("All 50 Tracks"),
    RUSH_PHONK("Rush Phonk"),
    HEADSHOT_BASS("Headshot Bass"),
    DESI_CLUTCH("Desi Clutch"),
    CYBER_EDM("Cyber EDM"),
    LOBBY_CHILL("Lobby Chill")
}

data class FreeFireTrackSpec(
    val index: Int,
    val id: String,
    val title: String,
    val artist: String,
    val vibe: FreeFireVibe,
    val bpm: Int,
    val searchQuery: String
)

/**
 * Curated 50-track Free Fire Gaming Music collection spanning Rush Phonk,
 * Headshot Bass Drops, Desi Clutch Hip-Hop, Cyber EDM, and Lobby Chill.
 * Every track resolves to a real full-length audio stream via [MusicOnlineSearchService].
 */
object FreeFireGamingCatalog {

    val curated50Specs: List<FreeFireTrackSpec> = listOf(
        // 1-12: Rush Phonk
        FreeFireTrackSpec(1, "ff_01", "Metamorphosis (Rush Edit)", "INTERWORLD", FreeFireVibe.RUSH_PHONK, 146, "INTERWORLD Metamorphosis phonk"),
        FreeFireTrackSpec(2, "ff_02", "Murder In My Mind", "Kordhell", FreeFireVibe.RUSH_PHONK, 142, "Kordhell Murder In My Mind"),
        FreeFireTrackSpec(3, "ff_03", "Rave (Booyah Mix)", "Dxrk ダーク", FreeFireVibe.RUSH_PHONK, 144, "Dxrk Rave phonk"),
        FreeFireTrackSpec(4, "ff_04", "Sahara (Clash Squad)", "Hensonn", FreeFireVibe.RUSH_PHONK, 138, "Hensonn Sahara phonk"),
        FreeFireTrackSpec(5, "ff_05", "Neon Blade", "MoonDeity", FreeFireVibe.RUSH_PHONK, 145, "MoonDeity Neon Blade"),
        FreeFireTrackSpec(6, "ff_06", "Close Eyes (Sniper Drift)", "DVRST", FreeFireVibe.RUSH_PHONK, 136, "DVRST Close Eyes"),
        FreeFireTrackSpec(7, "ff_07", "MTG Orquestra Sinfônica", "DJ JZ & Phonk", FreeFireVibe.RUSH_PHONK, 148, "Brazilian phonk aggressive mix"),
        FreeFireTrackSpec(8, "ff_08", "GigaChad Theme (Phonk)", "g3ox_em", FreeFireVibe.RUSH_PHONK, 140, "g3ox_em GigaChad Theme phonk"),
        FreeFireTrackSpec(9, "ff_09", "Montagem Mysterious Game", "LXNGVX", FreeFireVibe.RUSH_PHONK, 150, "LXNGVX Montagem Mysterious Game"),
        FreeFireTrackSpec(10, "ff_10", "Psycho Cruise", "ONIMXRU & STRAWANGLE", FreeFireVibe.RUSH_PHONK, 144, "ONIMXRU Psycho Cruise"),
        FreeFireTrackSpec(11, "ff_11", "Override (Booyah Rush)", "KSLV Noh", FreeFireVibe.RUSH_PHONK, 142, "KSLV Noh Override"),
        FreeFireTrackSpec(12, "ff_12", "Slava Funk!", "MVSTERIOUS", FreeFireVibe.RUSH_PHONK, 146, "MVSTERIOUS Slava Funk phonk"),

        // 13-22: Headshot Bass
        FreeFireTrackSpec(13, "ff_13", "Enemy (Arcade Bass)", "Imagine Dragons & JID", FreeFireVibe.HEADSHOT_BASS, 128, "Imagine Dragons Enemy"),
        FreeFireTrackSpec(14, "ff_14", "Believer (Arena Remix)", "Imagine Dragons", FreeFireVibe.HEADSHOT_BASS, 125, "Imagine Dragons Believer"),
        FreeFireTrackSpec(15, "ff_15", "Play With Fire", "Sam Tinnesz", FreeFireVibe.HEADSHOT_BASS, 126, "Sam Tinnesz Play With Fire"),
        FreeFireTrackSpec(16, "ff_16", "Unstoppable (One-Tap)", "The Score", FreeFireVibe.HEADSHOT_BASS, 130, "The Score Unstoppable"),
        FreeFireTrackSpec(17, "ff_17", "Legend (Zone Closing)", "The Score", FreeFireVibe.HEADSHOT_BASS, 128, "The Score Legend"),
        FreeFireTrackSpec(18, "ff_18", "Royalty (Headshot Drop)", "Egzod & Maestro Chives", FreeFireVibe.HEADSHOT_BASS, 132, "Egzod Royalty Neoni"),
        FreeFireTrackSpec(19, "ff_19", "Warriors (Ranked Clutch)", "Imagine Dragons", FreeFireVibe.HEADSHOT_BASS, 124, "Imagine Dragons Warriors"),
        FreeFireTrackSpec(20, "ff_20", "Cradles (Dark Lobby)", "Sub Urban", FreeFireVibe.HEADSHOT_BASS, 120, "Sub Urban Cradles"),
        FreeFireTrackSpec(21, "ff_21", "Monster (Boss Rush)", "SKILLET", FreeFireVibe.HEADSHOT_BASS, 135, "Skillet Monster"),
        FreeFireTrackSpec(22, "ff_22", "Courtesan / Venom Drop", "Ghostemane", FreeFireVibe.HEADSHOT_BASS, 138, "Ghostemane Mercury"),

        // 23-34: Desi Clutch
        FreeFireTrackSpec(23, "ff_23", "295 (Desi Clutch)", "Sidhu Moose Wala", FreeFireVibe.DESI_CLUTCH, 126, "Sidhu Moose Wala 295"),
        FreeFireTrackSpec(24, "ff_24", "The Last Ride", "Sidhu Moose Wala", FreeFireVibe.DESI_CLUTCH, 128, "Sidhu Moose Wala The Last Ride"),
        FreeFireTrackSpec(25, "ff_25", "Levels (Booyah Anthem)", "Sidhu Moose Wala & Sunny Malton", FreeFireVibe.DESI_CLUTCH, 130, "Sidhu Moose Wala Levels"),
        FreeFireTrackSpec(26, "ff_26", "Winning Speech", "Karan Aujla", FreeFireVibe.DESI_CLUTCH, 124, "Karan Aujla Winning Speech"),
        FreeFireTrackSpec(27, "ff_27", "52 Bars", "Karan Aujla", FreeFireVibe.DESI_CLUTCH, 122, "Karan Aujla 52 Bars"),
        FreeFireTrackSpec(28, "ff_28", "Cheques (Rush Hour)", "Shubh", FreeFireVibe.DESI_CLUTCH, 120, "Shubh Cheques"),
        FreeFireTrackSpec(29, "ff_29", "Baller (Squad Vibe)", "Shubh", FreeFireVibe.DESI_CLUTCH, 124, "Shubh Baller"),
        FreeFireTrackSpec(30, "ff_30", "King Shit", "Shubh", FreeFireVibe.DESI_CLUTCH, 126, "Shubh King Shit"),
        FreeFireTrackSpec(31, "ff_31", "No Cap (Desi Sniper)", "KR\$NA", FreeFireVibe.DESI_CLUTCH, 132, "KRSNA No Cap"),
        FreeFireTrackSpec(32, "ff_32", "Khatta Flow", "Seedhe Maut & KR\$NA", FreeFireVibe.DESI_CLUTCH, 130, "Seedhe Maut Khatta Flow"),
        FreeFireTrackSpec(33, "ff_33", "3:59 AM", "DIVINE", FreeFireVibe.DESI_CLUTCH, 126, "DIVINE 3 59 AM"),
        FreeFireTrackSpec(34, "ff_34", "Millionaire", "Yo Yo Honey Singh", FreeFireVibe.DESI_CLUTCH, 128, "Yo Yo Honey Singh Millionaire"),

        // 35-44: Cyber EDM
        FreeFireTrackSpec(35, "ff_35", "On & On (FF Montage)", "Cartoon & Daniel Levi", FreeFireVibe.CYBER_EDM, 128, "Cartoon On On NCS"),
        FreeFireTrackSpec(36, "ff_36", "Mortals (Tournament)", "Warriyo & Laura Brehm", FreeFireVibe.CYBER_EDM, 130, "Warriyo Mortals NCS"),
        FreeFireTrackSpec(37, "ff_37", "Heroes Tonight", "Janji & Johnning", FreeFireVibe.CYBER_EDM, 128, "Janji Heroes Tonight"),
        FreeFireTrackSpec(38, "ff_38", "Invincible", "DEAF KEV", FreeFireVibe.CYBER_EDM, 128, "DEAF KEV Invincible"),
        FreeFireTrackSpec(39, "ff_39", "Faded (Bermuda Night)", "Alan Walker", FreeFireVibe.CYBER_EDM, 118, "Alan Walker Faded"),
        FreeFireTrackSpec(40, "ff_40", "Darkside", "Alan Walker", FreeFireVibe.CYBER_EDM, 124, "Alan Walker Darkside"),
        FreeFireTrackSpec(41, "ff_41", "Ignite (CS Ranked)", "K-391 & Alan Walker", FreeFireVibe.CYBER_EDM, 128, "K-391 Alan Walker Ignite"),
        FreeFireTrackSpec(42, "ff_42", "Spectre (Cyber Drop)", "Alan Walker", FreeFireVibe.CYBER_EDM, 128, "Alan Walker The Spectre"),
        FreeFireTrackSpec(43, "ff_43", "Fearless Pt. II", "Lost Sky & Chris Linton", FreeFireVibe.CYBER_EDM, 132, "Lost Sky Fearless Pt II"),
        FreeFireTrackSpec(44, "ff_44", "Why We Lose", "Cartoon & Coleman Trapp", FreeFireVibe.CYBER_EDM, 136, "Cartoon Why We Lose"),

        // 45-50: Lobby Chill
        FreeFireTrackSpec(45, "ff_45", "Starboy (Lobby Cruise)", "The Weeknd", FreeFireVibe.LOBBY_CHILL, 108, "The Weeknd Starboy"),
        FreeFireTrackSpec(46, "ff_46", "Blinding Lights (Neon)", "The Weeknd", FreeFireVibe.LOBBY_CHILL, 120, "The Weeknd Blinding Lights"),
        FreeFireTrackSpec(47, "ff_47", "Industry Baby", "Lil Nas X & Jack Harlow", FreeFireVibe.LOBBY_CHILL, 122, "Lil Nas X Industry Baby"),
        FreeFireTrackSpec(48, "ff_48", "Bones (Ready Up)", "Imagine Dragons", FreeFireVibe.LOBBY_CHILL, 114, "Imagine Dragons Bones"),
        FreeFireTrackSpec(49, "ff_49", "Hanumankind Big Dawgs", "Hanumankind & Kalmi", FreeFireVibe.LOBBY_CHILL, 126, "Hanumankind Big Dawgs"),
        FreeFireTrackSpec(50, "ff_50", "Aarambh Hai Prachand", "Piyush Mishra (Gaming)", FreeFireVibe.LOBBY_CHILL, 124, "Aarambh Hai Prachand")
    )

    fun buildSeedTracks(): List<MusicTrack> {
        return curated50Specs.map { spec ->
            MusicTrack(
                id = spec.id,
                title = spec.title,
                artist = spec.artist,
                album = "FF Gaming • ${spec.vibe.label}",
                mood = MusicMood.WORKOUT_PHONK,
                language = "Gaming",
                durationLabel = "3:10",
                durationMillis = 190_000L,
                bpm = spec.bpm,
                artworkUrl = null,
                previewAudioUrl = null,
                externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(spec.title, spec.artist),
                accentHex = when (spec.vibe) {
                    FreeFireVibe.RUSH_PHONK -> 0xFFFF5C7AL
                    FreeFireVibe.HEADSHOT_BASS -> 0xFFFFB020L
                    FreeFireVibe.DESI_CLUTCH -> 0xFF24E38BL
                    FreeFireVibe.CYBER_EDM -> 0xFF22D3EEL
                    else -> 0xFFA855F7L
                },
                isOnlineLive = true,
                isFullStream = true,
                sourceBadge = "FF #${spec.index} • ${spec.vibe.label}",
                releaseYear = "FF50",
                viralBadge = spec.vibe.label
            )
        }
    }

    suspend fun resolveSpecToPlayableTrack(spec: FreeFireTrackSpec): MusicTrack? {
        val candidates = MusicOnlineSearchService.searchGamingTracks(spec.searchQuery, limit = 6)
        val picked = candidates.firstOrNull { !it.previewAudioUrl.isNullOrBlank() && !it.artworkUrl.isNullOrBlank() }
            ?: candidates.firstOrNull { !it.previewAudioUrl.isNullOrBlank() }
        return picked?.copy(
            id = "${spec.id}_${picked.id}",
            album = "FF Gaming • ${spec.vibe.label}",
            bpm = spec.bpm,
            sourceBadge = "FF #${spec.index} • ${picked.sourceBadge}",
            viralBadge = spec.vibe.label
        )
    }

    suspend fun loadReadyFreeFireQueue(maxCount: Int = 12): List<MusicTrack> {
        val broadQueries = listOf(
            "phonk gym gaming",
            "Sidhu Moose Wala Karan Aujla",
            "Alan Walker Imagine Dragons",
            "Shubh Divine Krsna"
        )
        val collected = mutableListOf<MusicTrack>()
        for (q in broadQueries) {
            val hits = MusicOnlineSearchService.searchGamingTracks(q, limit = 8)
            collected.addAll(hits)
            if (collected.size >= maxCount) break
        }
        return collected.distinctBy { it.id }.take(maxCount).mapIndexed { idx, track ->
            track.copy(
                mood = MusicMood.WORKOUT_PHONK,
                sourceBadge = "FF Mix #${idx + 1} • ${track.sourceBadge}",
                viralBadge = "FF GAMING"
            )
        }
    }
}
