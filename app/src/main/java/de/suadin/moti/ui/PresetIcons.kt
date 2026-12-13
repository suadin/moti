package de.suadin.moti.ui

import androidx.annotation.DrawableRes
import de.suadin.moti.R
import de.suadin.moti.data.EntryType
import de.suadin.moti.data.LogEntry
import de.suadin.moti.data.Preset

/** Bildet gespeicherte Icon-Namen auf die Vector-Drawables ab. */
object PresetIcons {

    private val byName: Map<String, Int> = mapOf(
        "shawarma" to R.drawable.ic_shawarma,
        "pizza" to R.drawable.ic_pizza,
        "brot" to R.drawable.ic_brot,
        "pasta" to R.drawable.ic_pasta,
        "salat" to R.drawable.ic_salat,
        "fruehstueck" to R.drawable.ic_fruehstueck,
        "suessigkeit" to R.drawable.ic_suessigkeit,
        "yogurt" to R.drawable.ic_yogurt,
        "abendessen" to R.drawable.ic_abendessen,
        "chips" to R.drawable.ic_chips,
        "falafel" to R.drawable.ic_falafel,
        "laufen" to R.drawable.ic_laufen,
        "rudern" to R.drawable.ic_rudern,
        "kraft" to R.drawable.ic_kraft,
        "rad" to R.drawable.ic_rad,
        "gartenarbeit" to R.drawable.ic_gartenarbeit,
        "haushalt" to R.drawable.ic_haushalt,
        "wasser" to R.drawable.ic_wasser,
        "holy" to R.drawable.ic_holy,
        "monster" to R.drawable.ic_monster,
        "chiciatto" to R.drawable.ic_chiciatto,
    )

    @DrawableRes
    fun drawable(preset: Preset): Int = byName[preset.icon] ?: fallback(preset.type)

    @DrawableRes
    fun drawable(entry: LogEntry): Int = byName[entry.icon] ?: fallback(entry.type)

    @DrawableRes
    fun fallback(type: EntryType): Int = when (type) {
        EntryType.ESSEN -> R.drawable.ic_shawarma
        EntryType.AKTIVITAET -> R.drawable.ic_laufen
        EntryType.FLUID -> R.drawable.ic_wasser
    }
}
