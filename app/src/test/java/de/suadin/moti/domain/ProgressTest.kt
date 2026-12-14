package de.suadin.moti.domain

import de.suadin.moti.data.EntryType
import de.suadin.moti.data.LogEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressTest {

    private fun entry(name: String, kcal: Int, type: EntryType) =
        LogEntry(name = name, kcal = kcal, type = type, timestamp = 0L)

    @Test
    fun `essen zaehlt positiv`() {
        val entries = listOf(entry("Pizza", 1200, EntryType.ESSEN))
        assertEquals(1200, netKcal(entries))
    }

    @Test
    fun `aktivitaet zaehlt negativ`() {
        val entries = listOf(entry("Laufen", 300, EntryType.AKTIVITAET))
        assertEquals(-300, netKcal(entries))
    }

    @Test
    fun `saldo mischt essen und sport`() {
        val entries = listOf(
            entry("Pizza", 1200, EntryType.ESSEN),
            entry("Laufen", 300, EntryType.AKTIVITAET),
            entry("Rudern", 150, EntryType.AKTIVITAET),
        )
        assertEquals(750, netKcal(entries))
    }

    @Test
    fun `nachhaltige kilos aus dem saldo`() {
        assertEquals(-1.0, sustainableKg(-7000), 0.0001)
        assertEquals(0.5, sustainableKg(3500), 0.0001)
    }

    @Test
    fun `nachhaltig relativ zum tagesziel`() {
        // Ziel exakt erreicht → halten
        assertEquals(0.0, sustainableKgVsTarget(2000, 1), 0.0001)
        // 1010 kcal unter Ziel → abnehmen (negativ)
        assertEquals(-1010.0 / 7000.0, sustainableKgVsTarget(990, 1), 0.0001)
        // 800 kcal über Ziel → zunehmen (positiv)
        assertEquals(800.0 / 7000.0, sustainableKgVsTarget(2800, 1), 0.0001)
    }

    @Test
    fun `fluessigkeit zaehlt wie essen, aber ohne sport`() {
        val entries = listOf(
            LogEntry(name = "Monster", kcal = 210, type = EntryType.FLUID, timestamp = 0L, volumeMl = 500),
            LogEntry(name = "Wasser", kcal = 0, type = EntryType.FLUID, timestamp = 0L, volumeMl = 500),
        )
        assertEquals(210, netKcal(entries))
        assertEquals(1000, fluidMl(entries))
    }

    @Test
    fun `bonus erst ab zwei litern`() {
        assertEquals(0, fluidBonusKcal(1999))
        assertEquals(50, fluidBonusKcal(2000))
        assertEquals(50, fluidBonusKcal(3500))
    }

    @Test
    fun `bonus wirkt pro kalendertag`() {
        val day = 86_400_000L
        val now = System.currentTimeMillis()
        val today = startOfTodayMillis(now) + 1_000L
        val entries = listOf(
            LogEntry(name = "Wasser", kcal = 0, type = EntryType.FLUID, timestamp = today, volumeMl = 500),
            LogEntry(name = "Wasser", kcal = 0, type = EntryType.FLUID, timestamp = today, volumeMl = 500),
            LogEntry(name = "Holy", kcal = 0, type = EntryType.FLUID, timestamp = today, volumeMl = 600),
            LogEntry(name = "Wasser", kcal = 0, type = EntryType.FLUID, timestamp = today - day, volumeMl = 500),
        )
        // Heute 1600 ml (kein Bonus), gestern 500 ml (kein Bonus).
        assertEquals(0, balancedKcal(entries, now))
    }

    @Test
    fun `format volumen deutsch`() {
        assertEquals("250 ml", formatVolume(250))
        assertEquals("600 ml", formatVolume(600))
        assertEquals("1,5 l", formatVolume(1500))
    }

    @Test
    fun `intake und burn getrennt`() {
        val entries = listOf(
            LogEntry(name = "Pizza", kcal = 900, type = EntryType.ESSEN, timestamp = 0L),
            LogEntry(name = "Monster", kcal = 210, type = EntryType.FLUID, timestamp = 0L, volumeMl = 500),
            LogEntry(name = "Laufen", kcal = 300, type = EntryType.AKTIVITAET, timestamp = 0L),
        )
        assertEquals(1110, intakeKcal(entries))
        assertEquals(300, burnKcal(entries))
    }

    @Test
    fun `format signiert und deutsch`() {
        assertEquals("-1,20 kg", formatKg(-1.2))
        assertEquals("+0,50 kg", formatKg(0.5))
        assertEquals("0,00 kg", formatKg(0.0))
        assertEquals("+0,07 kg", formatKg(0.0714))
    }
}
