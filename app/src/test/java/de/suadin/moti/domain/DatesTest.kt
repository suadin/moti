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
    fun `eintraege ausserhalb des fensters zaehlen nicht`() {
        val now = 1_800_000_000_000L
        val tooOld = startOfTodayMillis(now) - 10 * day
        val entries = listOf(entry(tooOld, 5000, EntryType.ESSEN))
        assertEquals(listOf(0, 0, 0), dailyNetKcal(entries, days = 3, now = now))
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
}
