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

/**
 * Summe der Kalorien je Tag für die letzten [days] Tage, ältester Tag zuerst.
 * Je Tag wird der Flüssigkeitsbonus abgezogen, wenn genug getrunken wurde.
 */
fun dailyNetKcal(
    entries: List<LogEntry>,
    days: Int,
    now: Long = System.currentTimeMillis(),
): List<Int> {
    val todayStart = startOfTodayMillis(now)
    val start = todayStart - (days - 1) * DAY_MS
    val kcal = IntArray(days)
    val ml = IntArray(days)
    entries.forEach { entry ->
        if (entry.timestamp >= start) {
            val index = ((entry.timestamp - start) / DAY_MS).toInt()
            if (index in 0 until days) {
                kcal[index] += signedKcal(entry.type, entry.kcal)
                ml[index] += entry.volumeMl
            }
        }
    }
    return List(days) { index -> kcal[index] - fluidBonusKcal(ml[index]) }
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

/** Flüssigkeitsbonus summiert über die letzten [days] Tage. */
fun fluidBonusOverDays(
    entries: List<LogEntry>,
    days: Int,
    now: Long = System.currentTimeMillis(),
): Int {
    val todayStart = startOfTodayMillis(now)
    val start = todayStart - (days - 1) * DAY_MS
    return entries
        .filter { it.timestamp >= start }
        .groupBy { startOfTodayMillis(it.timestamp) }
        .values
        .sumOf { fluidBonusKcal(fluidMl(it)) }
}

fun formatDayLabel(timestamp: Long): String =
    java.text.SimpleDateFormat("dd.MM.", Locale.GERMANY).format(timestamp)
