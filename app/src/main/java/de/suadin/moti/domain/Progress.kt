package de.suadin.moti.domain

import de.suadin.moti.data.EntryType
import de.suadin.moti.data.LogEntry
import java.util.Locale

/** Ein Kilo Fett entspricht ungefähr 7000 kcal. */
const val KCAL_PER_KG: Double = 7000.0

/** Ab dieser Trinkmenge pro Tag rechnen wir den Verdauungsbonus an. */
const val FLUID_GOAL_ML: Int = 2000

/** Grober Bonus für gute Flüssigkeitszufuhr, bewusst klein und gedeckelt. */
const val FLUID_BONUS_KCAL: Int = 50

/** Ein Tag ohne Eintrag zählt als „Straftag" mit dieser angenommenen Zufuhr. */
const val MISSED_DAY_KCAL: Int = 3000

/**
 * Fester Tagesumsatz als Referenzlinie (Grundumsatz, 98 kg, 182 cm, 40 Jahre).
 * Später einstellbar.
 */
const val DAILY_TARGET_KCAL: Int = 2000

/** Essen und Flüssigkeit zählen positiv, Aktivität negativ. kcal ist positiv gespeichert. */
fun signedKcal(type: EntryType, kcal: Int): Int =
    if (type == EntryType.AKTIVITAET) -kcal else kcal

/** Saldo aus allen Einträgen. Positiv = Überschuss, negativ = Defizit. */
fun netKcal(entries: List<LogEntry>): Int = entries.sumOf { signedKcal(it.type, it.kcal) }

/** Getrunkenene Menge in Millilitern. */
fun fluidMl(entries: List<LogEntry>): Int = entries.sumOf { it.volumeMl }

/** Kalorien aus Essen und Getränken (Aktivität zählt nicht). */
fun intakeKcal(entries: List<LogEntry>): Int =
    entries.filter { it.type != EntryType.AKTIVITAET }.sumOf { it.kcal }

/** Verbrauch durch Aktivität. */
fun burnKcal(entries: List<LogEntry>): Int =
    entries.filter { it.type == EntryType.AKTIVITAET }.sumOf { it.kcal }

/**
 * Verdauungsbonus für einen Tag mit ausreichend Flüssigkeit. Kein Messwert,
 * sondern eine kleine, transparente Anerkennung im Modell.
 */
fun fluidBonusKcal(ml: Int): Int = if (ml >= FLUID_GOAL_ML) FLUID_BONUS_KCAL else 0

/** Saldo eines Zeitraums inklusive Flüssigkeitsbonus je Kalendertag. */
fun balancedKcal(entries: List<LogEntry>, now: Long = System.currentTimeMillis()): Int {
    val perDay = entries.groupBy { startOfTodayMillis(it.timestamp) }
    return perDay.values.sumOf { dayEntries ->
        netKcal(dayEntries) - fluidBonusKcal(fluidMl(dayEntries))
    }
}

/** Nachhaltige Veränderung in kg aus dem Kaloriensaldo. */
fun sustainableKg(netKcal: Int): Double = netKcal / KCAL_PER_KG

fun sustainableKg(netKcal: Long): Double = netKcal.toDouble() / KCAL_PER_KG

/**
 * Nachhaltige kg-Änderung relativ zum Tagesziel über [days] Tage.
 * 0 = gehalten; positiv = zugenommen, negativ = abgenommen.
 */
fun sustainableKgVsTarget(balanceKcal: Int, days: Int = 1): Double =
    (balanceKcal - DAILY_TARGET_KCAL * days) / KCAL_PER_KG

/** Formatiert als "+0,50 kg" bzw. "-1,20 kg" (zwei Nachkommastellen). */
fun formatKg(kg: Double): String {
    val rounded = kotlin.math.round(kg * 100) / 100.0
    val sign = if (rounded > 0) "+" else ""
    return sign + String.format(Locale.GERMANY, "%.2f", rounded) + " kg"
}

/** "500 ml" unter einem Liter, sonst "1,5 l". */
fun formatVolume(ml: Int): String =
    if (ml < 1000) "$ml ml" else String.format(Locale.GERMANY, "%.1f l", ml / 1000.0)
