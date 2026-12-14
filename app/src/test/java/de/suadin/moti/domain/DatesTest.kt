package de.suadin.moti.domain

import de.suadin.moti.data.EntryType
import de.suadin.moti.data.LogEntry
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.TimeUnit

class DatesTest {

    private val day: Long = TimeUnit.DAYS.toMillis(1)

    private fun entry(timestamp: Long, kcal: Int, type: EntryType) =
        LogEntry(name = "x", kcal = kcal, type = type, timestamp = timestamp)

    @Test
    fun `tagesbuckets und kumulation`() {
        val now = 1_800_000_000_000L
        val today = startOfTodayMillis(now) + 1_000L
        val yesterday = today - day
        val threeDaysAgo = today - 3 * day

        val entries = listOf(
            entry(today, 1000, EntryType.ESSEN),
            entry(yesterday, 500, EntryType.AKTIVITAET),
            entry(threeDaysAgo, 2000, EntryType.ESSEN),
        )

        assertEquals(
            listOf(0, 2000, 0, -500, 1000),
            dailyNetKcal(entries, days = 5, now = now),
        )
        assertEquals(
            listOf(0, 2000, 2000, 1500, 2500),
            cumulativeNetKcal(entries, days = 5, now = now),
        )
    }

    @Test
    fun `startOfDayMillis verschiebt um tage`() {
        val now = 1_800_000_000_000L
        val today = startOfTodayMillis(now)
        assertEquals(today, startOfDayMillis(0, now))
        assertEquals(today - day, startOfDayMillis(1, now))
        assertEquals(today - 3 * day, startOfDayMillis(3, now))
    }

    @Test
    fun `eintraege ausserhalb des fensters zaehlen nicht`() {
        val now = 1_800_000_000_000L
        val tooOld = startOfTodayMillis(now) - 10 * day
        val entries = listOf(entry(tooOld, 5000, EntryType.ESSEN))
        assertEquals(listOf(0, 0, 0), dailyNetKcal(entries, days = 3, now = now))
    }

    @Test
    fun `kumulierte nachhaltige kilos relativ zum ziel`() {
        val now = 1_800_000_000_000L
        val today = startOfTodayMillis(now) + 1_000L
        val yesterday = today - day
        val entries = listOf(
            entry(yesterday, 2000, EntryType.ESSEN),
            entry(today, 900, EntryType.ESSEN),
        )
        val kg = cumulativeSustainableKg(entries, days = 2, now = now)
        assertEquals(0.0, kg[0], 0.0001)
        assertEquals(-1100.0 / 7000.0, kg[1], 0.0001)
    }

    @Test
    fun `taeglicher trend nur aktive tage`() {
        val now = 1_800_000_000_000L
        val today = startOfTodayMillis(now) + 1_000L
        val yesterday = today - day
        val entries = listOf(
            entry(yesterday, 2000, EntryType.ESSEN),
            entry(today, 1300, EntryType.ESSEN),
        )
        assertEquals(-700.0 / 2.0 / 7000.0, dailyKgTrend(entries, now, 7), 0.0001)
    }

    @Test
    fun `berechnetes gewicht anker hoch und runter`() {
        val now = 1_800_000_000_000L
        val todayStart = startOfTodayMillis(now)
        val start = todayStart - day + 22 * 3_600_000L // gestern 22 Uhr gewogen
        val entries = listOf(
            entry(todayStart - day + 23 * 3_600_000L, 2700, EntryType.ESSEN), // +700 → +0,1 kg
            entry(todayStart + 1_000L, 1300, EntryType.ESSEN),              // −700 → −0,1 kg
        )
        val series = calculatedWeightSeries(entries, 98.0, start, now)
        assertEquals(3, series.size)
        assertEquals(98.0, series[0].kg, 0.0001) // Anker: Messwert
        assertEquals(98.1, series[1].kg, 0.0001) // hoch, Ende gestern
        assertEquals(98.0, series[2].kg, 0.0001) // runter, heute
        assertEquals(0f, series[0].day, 0.0001f) // gleicher Tagesabstand
        assertEquals(1f, series[1].day, 0.0001f)
        assertEquals(2f, series[2].day, 0.0001f)
        assertEquals(0, series[0].dayIndex)
        assertEquals(0, series[1].dayIndex)
        assertEquals(1, series[2].dayIndex)
    }

    @Test
    fun `fluessigkeitsbonus summiert sich pro tag`() {
        val now = 1_800_000_000_000L
        val today = startOfTodayMillis(now) + 1_000L
        val yesterday = today - day
        val entries = listOf(
            entry(today, 0, EntryType.FLUID).copy(volumeMl = 500),
            entry(today, 0, EntryType.FLUID).copy(volumeMl = 1500),
            entry(yesterday, 0, EntryType.FLUID).copy(volumeMl = 2000),
        )
        assertEquals(100, fluidBonusOverDays(entries, days = 7, now = now))
    }

    @Test
    fun `periodStats null bei zu wenig daten`() {
        val now = 1_800_000_000_000L
        val today = startOfTodayMillis(now) + 1_000L
        val entries = listOf(entry(today, 1000, EntryType.ESSEN))
        assertEquals(null, periodStats(entries, 7, now))
    }

    @Test
    fun `periodStats zaehlt leere tage als straftag`() {
        val now = 1_800_000_000_000L
        val today = startOfTodayMillis(now) + 1_000L
        val sixDaysAgo = today - 6 * day
        val entries = listOf(
            entry(today, 1000, EntryType.ESSEN),
            entry(sixDaysAgo, 500, EntryType.ESSEN),
        )
        val stats = periodStats(entries, 7, now)!!
        assertEquals(1000 + 500 + 5 * MISSED_DAY_KCAL, stats.intake)
        assertEquals(0, stats.burn)
        assertEquals(0, stats.waterBonus)
    }
}
