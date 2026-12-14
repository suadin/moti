package de.suadin.moti.domain

import de.suadin.moti.data.LogEntry
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

private val DAY_MS: Long = TimeUnit.DAYS.toMillis(1)

/** Millisekunden pro Tag, für die Oberfläche. */
val DAY_MILLIS: Long = DAY_MS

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

/** Beginn des Tages vor [offsetDays] Tagen (0 = heute). */
fun startOfDayMillis(offsetDays: Int, now: Long = System.currentTimeMillis()): Long =
    startOfTodayMillis(now) - offsetDays * DAY_MS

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

/** Kumulierte nachhaltige kg-Änderung je Tag, relativ zum Tagesziel. */
fun cumulativeSustainableKg(
    entries: List<LogEntry>,
    days: Int,
    now: Long = System.currentTimeMillis(),
): List<Double> {
    var runningKcal = 0
    return dailyNetKcal(entries, days, now).map { dayKcal ->
        runningKcal += dayKcal - DAILY_TARGET_KCAL
        runningKcal / KCAL_PER_KG
    }
}

/**
 * Berechnetes Gewicht je Tag seit [startTimestamp], startend bei [startKg].
 * An Tagen mit Einträgen bewegt es sich je nach Saldo, leere Tage bleiben flach.
 */
fun calculatedWeightSeries(
    entries: List<LogEntry>,
    startKg: Double,
    startTimestamp: Long,
    now: Long = System.currentTimeMillis(),
): List<Double> {
    val startDay = startOfTodayMillis(startTimestamp)
    val todayDay = startOfTodayMillis(now)
    val dayCount = ((todayDay - startDay) / DAY_MS).toInt() + 1
    val byDay = entries.groupBy { startOfTodayMillis(it.timestamp) }
    fun change(dayEntries: List<LogEntry>): Double =
        (netKcal(dayEntries) - fluidBonusKcal(fluidMl(dayEntries)) - DAILY_TARGET_KCAL) / KCAL_PER_KG

    var weight = startKg
    return List(dayCount) { i ->
        if (i > 0) {
            val prev = byDay[startDay + (i - 1) * DAY_MS].orEmpty()
            if (prev.isNotEmpty()) weight += change(prev)
        }
        weight
    }
}

/**
 * Prognose-Rate: durchschnittliche nachhaltige kg-Änderung pro aktivem Tag
 * über die letzten [windowDays] Tage (Tage mit Einträgen). Leere Tage werden
 * nicht als Defizit gewertet.
 */
fun dailyKgTrend(
    entries: List<LogEntry>,
    now: Long = System.currentTimeMillis(),
    windowDays: Int,
): Double {
    val windowStart = startOfTodayMillis(now) - (windowDays - 1L) * DAY_MS
    val activeDays = entries
        .filter { it.timestamp >= windowStart }
        .groupBy { startOfTodayMillis(it.timestamp) }
        .values
        .filter { it.isNotEmpty() }
    if (activeDays.isEmpty()) return 0.0
    val totalKcal = activeDays.sumOf { dayEntries ->
        netKcal(dayEntries) - fluidBonusKcal(fluidMl(dayEntries)) - DAILY_TARGET_KCAL
    }
    return totalKcal / activeDays.size / KCAL_PER_KG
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

/** Zufuhr, Verbrauch und Wasserbonus über ein Fenster von [days] Tagen. */
data class PeriodStats(val intake: Int, val burn: Int, val waterBonus: Int)

/**
 * Statistik für die letzten [days] Tage, mit „Straftag" für Tage ohne Eintrag.
 * Liefert null, wenn noch nicht genügend Daten vorliegen (Datenhistorie kürzer
 * als [days] Tage).
 */
fun periodStats(
    entries: List<LogEntry>,
    days: Int,
    now: Long = System.currentTimeMillis(),
): PeriodStats? {
    if (entries.isEmpty()) return null
    val todayStart = startOfTodayMillis(now)
    val earliest = startOfTodayMillis(entries.minOf { it.timestamp })
    val dataDays = ((todayStart - earliest) / DAY_MS).toInt() + 1
    if (dataDays < days) return null

    val start = todayStart - (days - 1) * DAY_MS
    val byDay = entries
        .filter { it.timestamp >= start }
        .groupBy { startOfTodayMillis(it.timestamp) }

    var intake = 0
    var burn = 0
    var bonus = 0
    for (i in 0 until days) {
        val dayEntries = byDay[start + i * DAY_MS].orEmpty()
        if (dayEntries.isEmpty()) {
            intake += MISSED_DAY_KCAL
        } else {
            intake += intakeKcal(dayEntries)
            burn += burnKcal(dayEntries)
            bonus += fluidBonusKcal(fluidMl(dayEntries))
        }
    }
    return PeriodStats(intake, burn, bonus)
}

fun formatDayLabel(timestamp: Long): String =
    java.text.SimpleDateFormat("dd.MM.", Locale.GERMANY).format(timestamp)
