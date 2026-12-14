package com.example.model

enum class SportsCategory(val displayName: String) {
    CRICKET("Cricket"),
    UFC("UFC & MMA")
}

enum class SportsDiscipline(val label: String) {
    CRICKET("CRICKET"),
    UFC("UFC • MMA")
}

enum class MatchStatus(val label: String) {
    LIVE("LIVE"),
    UPCOMING("UPCOMING"),
    FINAL("RESULT")
}

data class CricketBatterStat(
    val name: String,
    val runs: Int,
    val balls: Int,
    val fours: Int,
    val sixes: Int,
    val isOnStrike: Boolean = false,
    val dismissal: String = "not out"
) {
    val strikeRate: String
        get() = if (balls == 0) "0.0" else String.format("%.1f", (runs * 100.0) / balls)
}

data class CricketBowlerStat(
    val name: String,
    val overs: String,
    val maidens: Int,
    val runsConceded: Int,
    val wickets: Int,
    val economy: String,
    val isCurrentBowler: Boolean = false
)

data class CricketScorecard(
    val battingTeam: String,
    val bowlingTeam: String,
    val runs: Int,
    val wickets: Int,
    val oversCompleted: Int,
    val ballsInCurrentOver: Int,
    val targetRuns: Int?,
    val currentRunRate: String,
    val requiredRunRate: String?,
    val partnershipText: String,
    val recentBalls: List<String>,
    val batters: List<CricketBatterStat>,
    val bowlers: List<CricketBowlerStat>,
    val playingXiTeamA: List<String>,
    val playingXiTeamB: List<String>
) {
    val oversFormatted: String get() = "$oversCompleted.$ballsInCurrentOver"
    val scoreFormatted: String get() = "$runs/$wickets ($oversFormatted ov)"
}

data class FighterProfile(
    val name: String,
    val nickname: String,
    val countryCode: String,
    val record: String,
    val height: String,
    val reach: String,
    val stance: String,
    val significantStrikesLanded: Int,
    val significantStrikesAttempted: Int,
    val takedownsLanded: Int,
    val controlTimeLabel: String,
    val headStrikePct: Int,
    val bodyStrikePct: Int,
    val legStrikePct: Int
)

data class UfcFightCardRow(
    val slotLabel: String,
    val matchup: String,
    val weightClass: String,
    val statusNote: String
)

data class UfcBoutDetail(
    val eventTitle: String,
    val weightClass: String,
    val roundCurrent: Int,
    val totalRounds: Int,
    val clockSecondsRemaining: Int,
    val isTitleBout: Boolean,
    val redCorner: FighterProfile,
    val blueCorner: FighterProfile,
    val fightCard: List<UfcFightCardRow>
) {
    val formattedClock: String
        get() {
            val m = (clockSecondsRemaining / 60).coerceAtLeast(0)
            val s = (clockSecondsRemaining % 60).coerceAtLeast(0)
            return String.format("R%d • %02d:%02d", roundCurrent, m, s)
        }
}

data class SportsCommentaryItem(
    val id: String,
    val timestampLabel: String,
    val headline: String,
    val detail: String,
    val isHighlight: Boolean = false
)

data class SportsMatchEntry(
    val id: String,
    val title: String,
    val competition: String,
    val discipline: SportsDiscipline,
    val status: MatchStatus,
    val venue: String,
    val startTimeLabel: String,
    val startEpochMillis: Long? = null,
    val teamAShort: String,
    val teamAFull: String,
    val teamAScore: String,
    val teamALogoUrl: String = "",
    val teamBShort: String,
    val teamBFull: String,
    val teamBScore: String,
    val teamBLogoUrl: String = "",
    val bannerImageUrl: String = "",
    val broadcasterName: String,
    val surfaceOrFormatLabel: String = "",
    val isLiveFromApi: Boolean = true,
    val statusTicker: String,
    val viewersLabel: String = "",
    val accentHex: Long,
    val secondaryHex: Long,
    val isHeroFeatured: Boolean = false,
    val highlightTags: List<String> = emptyList(),
    val officialLegalUrl: String,
    val inAppStreamUrl: String? = null,
    val cricketScorecard: CricketScorecard? = null,
    val ufcBoutDetail: UfcBoutDetail? = null,
    val commentary: List<SportsCommentaryItem> = emptyList()
)

data class LiveSportsChannel(
    val id: String,
    val name: String,
    val subtitle: String,
    val discipline: SportsDiscipline,
    val launchUrl: String,
    val badge: String,
    val isFree: Boolean = true,
    val accentHex: Long = 0xFF2CE6FF,
    val streamM3u8Url: String? = null,
    val logoUrl: String = ""
)
