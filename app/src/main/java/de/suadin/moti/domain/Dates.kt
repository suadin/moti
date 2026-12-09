package de.suadin.moti.domain

import de.suadin.moti.data.LogEntry
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

private val DAY_MS: Long = TimeUnit.DAYS.toMillis(1)

/** Beginn des heutigen Tages in lokaler Zeit. */
fun startOfTodayMillis(now: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply {
        timeInMillis = now
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}

/** Summe der Kalorien je Tag für die letzten [days] Tage, ältester Tag zuerst. */
fun dailyNetKcal(
    entries: List<LogEntry>,
    days: Int,
    now: Long = System.currentTimeMillis(),
): List<Int> {
    val todayStart = startOfTodayMillis(now)
    val start = todayStart - (days - 1) * DAY_MS
    val buckets = IntArray(days)
    entries.forEach { entry ->
        if (entry.timestamp >= start) {
            val index = ((entry.timestamp - start) / DAY_MS).toInt()
            if (index in 0 until days) {
                buckets[index] += signedKcal(entry.type, entry.kcal)
            }
        }
    }
    return buckets.toList()
}

/** Kumulierter Kaloriensaldo je Tag, für den Verlaufsgraphen. */
fun cumulativeNetKcal(
    entries: List<LogEntry>,
    days: Int,
    now: Long = System.currentTimeMillis(),
): List<Int> {
    var running = 0
    return dailyNetKcal(entries, days, now).map { daily ->
        running += daily
        running
    }
}

fun formatDayLabel(timestamp: Long): String =
    java.text.SimpleDateFormat("dd.MM.", Locale.GERMANY).format(timestamp)
