package com.example.data.local

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object SportsCatalogRepository {

    fun formatMatchCountdown(
        startEpochMillis: Long?,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        if (startEpochMillis == null) return "Scheduled"
        val diffSec = (startEpochMillis - nowMillis) / 1000L
        if (diffSec <= 0L) return "Starting Soon"
        val days = diffSec / 86400L
        val hours = (diffSec % 86400L) / 3600L
        val mins = (diffSec % 3600L) / 60L
        val secs = diffSec % 60L
        return when {
            days > 0L -> "${days}d ${hours}h left"
            hours > 0L -> String.format("%02dh %02dm %02ds", hours, mins, secs)
            else -> String.format("%02dm %02ds left", mins, secs)
        }
    }

    fun formatLocalDateTimeLabel(
        startEpochMillis: Long?,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        if (startEpochMillis == null) return "Live Feed"
        val targetCal = Calendar.getInstance().apply { timeInMillis = startEpochMillis }
        val todayCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val tomorrowCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val timeFmt = SimpleDateFormat("h:mm a", Locale.US)
        val dateFmt = SimpleDateFormat("d MMM", Locale.US)
        val dayPrefix = when {
            isSameDay(targetCal, todayCal) -> "Today"
            isSameDay(targetCal, tomorrowCal) -> "Tomorrow"
            else -> dateFmt.format(Date(startEpochMillis))
        }
        return "$dayPrefix • ${timeFmt.format(Date(startEpochMillis))}"
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }
}
