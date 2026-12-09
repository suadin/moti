package de.suadin.moti.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EntryType { ESSEN, AKTIVITAET }

/** Vorlage aus der Kartei, z. B. "Pizza" oder "30 min Laufen". */
@Entity(tableName = "presets")
data class Preset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kcal: Int,
    val type: EntryType,
    val sortOrder: Int = 0,
)

/** Ein gebuchter Eintrag mit Zeitstempel. kcal ist immer positiv gespeichert. */
@Entity(tableName = "log_entries")
data class LogEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kcal: Int,
    val type: EntryType,
    val timestamp: Long,
)

/** Ein real gewogenes Gewicht, getrennt von der Kalorienrechnung. */
@Entity(tableName = "real_weights")
data class RealWeight(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kg: Double,
    val timestamp: Long,
)
