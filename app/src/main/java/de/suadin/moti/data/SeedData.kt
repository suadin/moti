package de.suadin.moti.data

/**
 * Grobe, aber realistische Startwerte. Es geht um ein Gefühl für Kalorien,
 * nicht um Nährstoffgenauigkeit. Alles ist später in der App änderbar.
 */
val defaultPresets: List<Preset> = listOf(
    Preset(name = "Shawarma", kcal = 650, type = EntryType.ESSEN, sortOrder = 0, icon = "shawarma"),
    Preset(name = "Pizza", kcal = 900, type = EntryType.ESSEN, sortOrder = 1, icon = "pizza"),
    Preset(name = "Belegtes Brot", kcal = 250, type = EntryType.ESSEN, sortOrder = 2, icon = "brot"),
    Preset(name = "Pasta", kcal = 700, type = EntryType.ESSEN, sortOrder = 3, icon = "pasta"),
    Preset(
        name = "Yogurt mit der Ecke", kcal = 220, type = EntryType.ESSEN,
        sortOrder = 4, icon = "yogurt",
    ),
    Preset(
        name = "Abendessen", kcal = 1200, type = EntryType.ESSEN,
        sortOrder = 5, icon = "abendessen",
    ),
    Preset(name = "Chips, Tüte", kcal = 800, type = EntryType.ESSEN, sortOrder = 6, icon = "chips"),
    Preset(name = "30 min Laufen", kcal = 300, type = EntryType.AKTIVITAET, sortOrder = 0, icon = "laufen"),
    Preset(name = "15 min Rudern", kcal = 50, type = EntryType.AKTIVITAET, sortOrder = 1, icon = "rudern"),
    Preset(
        name = "Gartenarbeit 1 h", kcal = 400, type = EntryType.AKTIVITAET,
        sortOrder = 2, icon = "gartenarbeit",
    ),
    Preset(
        name = "Haushalt 1 h", kcal = 300, type = EntryType.AKTIVITAET,
        sortOrder = 3, icon = "haushalt",
    ),
    Preset(
        name = "Wasser 0,5 l", kcal = 0, type = EntryType.FLUID,
        sortOrder = 0, icon = "wasser", volumeMl = 500,
    ),
    Preset(
        name = "Holy Energy 0,6 l", kcal = 0, type = EntryType.FLUID,
        sortOrder = 1, icon = "holy", volumeMl = 600,
    ),
    Preset(
        name = "Monster Energy 0,5 l", kcal = 210, type = EntryType.FLUID,
        sortOrder = 2, icon = "monster", volumeMl = 500,
    ),
    Preset(
        name = "Chiciatto 0,25 l", kcal = 90, type = EntryType.FLUID,
        sortOrder = 3, icon = "chiciatto", volumeMl = 250,
    ),
)
