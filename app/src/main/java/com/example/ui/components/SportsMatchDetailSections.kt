package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SportsMatchEntry
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LuxuryHairline
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MatchStatsSection(
    match: SportsMatchEntry,
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurfaceElevated,
        border = BorderStroke(0.8.dp, LuxuryHairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            match.cricketScorecard?.let { card ->
                Text("${card.battingTeam} Batting Scorecard (${card.scoreFormatted})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = accent)
                Text("Partnership: ${card.partnershipText} • CRR ${card.currentRunRate}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                HorizontalDivider(thickness = 0.6.dp, color = LuxuryHairline)
                card.batters.forEach { b ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(b.name, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                            Text(b.dismissal, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextMuted)
                        }
                        Text("${b.runs} (${b.balls})", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("${b.fours}x4 • ${b.sixes}x6 • SR ${b.strikeRate}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
            match.ufcBoutDetail?.let { bout ->
                Text("${bout.eventTitle} • Main Event", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ErrorCoral)
                UfcCompareRow("Division", bout.weightClass, "${bout.totalRounds} Rounds")
                UfcCompareRow("Record", bout.redCorner.record, bout.blueCorner.record)
            }
            if (match.cricketScorecard == null && match.ufcBoutDetail == null) {
                Text(match.competition, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                Text("Schedule: ${match.startTimeLabel}", style = MaterialTheme.typography.bodySmall, color = ElectricCyan)
                Text("Venue: ${match.venue}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(match.statusTicker, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            }
        }
    }
}

@Composable
fun UfcCompareRow(label: String, redVal: String, blueVal: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(redVal, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = ErrorCoral)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(blueVal, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = ElectricCyan)
    }
}

@Composable
fun MatchLineupsSection(
    match: SportsMatchEntry,
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MidnightSurfaceElevated,
        border = BorderStroke(0.8.dp, LuxuryHairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            match.cricketScorecard?.let { card ->
                Text("Playing XI Lineups", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(match.teamAFull, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = accent)
                        card.playingXiTeamA.forEachIndexed { i, p -> Text("${i + 1}. $p", style = MaterialTheme.typography.bodySmall, color = TextPrimary) }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(match.teamBFull, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = secondary)
                        card.playingXiTeamB.forEachIndexed { i, p -> Text("${i + 1}. $p", style = MaterialTheme.typography.bodySmall, color = TextPrimary) }
                    }
                }
            }
            match.ufcBoutDetail?.let { bout ->
                Text("${bout.eventTitle} Fight Card", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChampagneGold)
                bout.fightCard.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(row.matchup, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                            Text("${row.slotLabel} • ${row.weightClass}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Text(row.statusNote, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accent)
                    }
                }
            }
            if (match.cricketScorecard == null && match.ufcBoutDetail == null) {
                Text("${match.teamAFull} vs ${match.teamBFull}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                Text("Playing XIs are released at the toss before start (${match.startTimeLabel}).", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
