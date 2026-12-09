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
    fun `format signiert und deutsch`() {
        assertEquals("-1,2 kg", formatKg(-1.2))
        assertEquals("+0,5 kg", formatKg(0.5))
        assertEquals("0,0 kg", formatKg(0.0))
    }
}
