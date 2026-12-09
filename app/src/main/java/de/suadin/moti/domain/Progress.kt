package de.suadin.moti.domain

import de.suadin.moti.data.EntryType
import de.suadin.moti.data.LogEntry
import java.util.Locale

/** Ein Kilo Fett entspricht ungefähr 7000 kcal. */
const val KCAL_PER_KG: Double = 7000.0

/** Essen zählt positiv, Aktivität negativ. kcal wird immer positiv gespeichert. */
fun signedKcal(type: EntryType, kcal: Int): Int =
    if (type == EntryType.ESSEN) kcal else -kcal

/** Saldo aus allen Einträgen. Positiv = Überschuss, negativ = Defizit. */
fun netKcal(entries: List<LogEntry>): Int = entries.sumOf { signedKcal(it.type, it.kcal) }

/** Nachhaltige Veränderung in kg aus dem Kaloriensaldo. */
fun sustainableKg(netKcal: Int): Double = netKcal / KCAL_PER_KG

fun sustainableKg(netKcal: Long): Double = netKcal.toDouble() / KCAL_PER_KG

/** Formatiert als "+0,5 kg" bzw. "-1,2 kg". */
fun formatKg(kg: Double): String {
    val rounded = kotlin.math.round(kg * 10) / 10
    val sign = if (rounded > 0) "+" else ""
    return sign + String.format(Locale.GERMANY, "%.1f", rounded) + " kg"
}
