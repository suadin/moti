package de.suadin.moti.data

/**
 * Grobe Startwerte. Bewusst unscharf: Es geht um ein Gefühl für Kalorien,
 * nicht um Nährstoffgenauigkeit. Alles ist später in der App änderbar.
 */
val defaultPresets: List<Preset> = listOf(
    Preset(name = "Shawarma", kcal = 800, type = EntryType.ESSEN, sortOrder = 0),
    Preset(name = "Pizza", kcal = 1200, type = EntryType.ESSEN, sortOrder = 1),
    Preset(name = "Belegtes Brot", kcal = 350, type = EntryType.ESSEN, sortOrder = 2),
    Preset(name = "Pasta", kcal = 700, type = EntryType.ESSEN, sortOrder = 3),
    Preset(name = "Salat mit Hähnchen", kcal = 450, type = EntryType.ESSEN, sortOrder = 4),
    Preset(name = "Frühstück", kcal = 400, type = EntryType.ESSEN, sortOrder = 5),
    Preset(name = "Süßigkeit", kcal = 250, type = EntryType.ESSEN, sortOrder = 6),
    Preset(name = "30 min Laufen", kcal = 300, type = EntryType.AKTIVITAET, sortOrder = 0),
    Preset(name = "15 min Rudern", kcal = 150, type = EntryType.AKTIVITAET, sortOrder = 1),
    Preset(name = "45 min Kraft", kcal = 250, type = EntryType.AKTIVITAET, sortOrder = 2),
    Preset(name = "30 min Rad", kcal = 250, type = EntryType.AKTIVITAET, sortOrder = 3),
)
