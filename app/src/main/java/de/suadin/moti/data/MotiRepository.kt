package de.suadin.moti.data

import kotlinx.coroutines.flow.Flow

class MotiRepository(
    private val presets: PresetDao,
    private val log: LogDao,
    private val weights: RealWeightDao,
) {
    val presetFlow: Flow<List<Preset>> = presets.observeAll()
    val logFlow: Flow<List<LogEntry>> = log.observeAll()
    val weightFlow: Flow<List<RealWeight>> = weights.observeAll()
    val latestWeightFlow: Flow<RealWeight?> = weights.observeLatest()

    /**
     * Hält die Startwerte aktuell: fehlende Vorlagen kommen dazu, vorhandene
     * bekommen die gepflegten Kalorien und Icons, nicht mehr gewünschte
     * Startwerte werden entfernt.
     */
    suspend fun ensureSeeded() {
        val all = presets.getAll()
        val defaultNames = defaultPresets.map { it.name }.toSet()
        all.filter { it.name !in defaultNames }.forEach { presets.delete(it) }

        val byName = all.associateBy { it.name }
        defaultPresets.forEach { default ->
            val current = byName[default.name]
            if (current == null) {
                presets.upsert(default)
            } else if (
                current.kcal != default.kcal ||
                current.icon != default.icon ||
                current.volumeMl != default.volumeMl ||
                current.sortOrder != default.sortOrder
            ) {
                presets.upsert(
                    current.copy(
                        kcal = default.kcal,
                        icon = default.icon,
                        volumeMl = default.volumeMl,
                        sortOrder = default.sortOrder,
                    ),
                )
            }
        }
    }

    suspend fun allPresets(): List<Preset> = presets.getAll()

    suspend fun logPreset(preset: Preset, at: Long = System.currentTimeMillis()) {
        log.insert(
            LogEntry(
                name = preset.name,
                kcal = preset.kcal,
                type = preset.type,
                timestamp = at,
                volumeMl = preset.volumeMl,
                icon = preset.icon,
            ),
        )
    }

    suspend fun logPresetById(id: Long, at: Long = System.currentTimeMillis()) {
        presets.getAll().firstOrNull { it.id == id }?.let { logPreset(it, at) }
    }

    suspend fun deleteEntry(id: Long) = log.deleteById(id)

    /** Nimmt den jüngsten Eintrag mit diesem Namen in [from, to) zurück. */
    suspend fun undoLatestByName(name: String, from: Long, to: Long) {
        log.latestIdByNameBetween(name, from, to)?.let { log.deleteById(it) }
    }

    suspend fun addWeight(kg: Double, at: Long = System.currentTimeMillis()) {
        weights.insert(RealWeight(kg = kg, timestamp = at))
    }

    suspend fun deleteWeight(id: Long) = weights.deleteById(id)

    suspend fun savePreset(preset: Preset) {
        presets.upsert(preset)
    }

    suspend fun deletePreset(preset: Preset) = presets.delete(preset)

    suspend fun allEntries(): List<LogEntry> = log.all()

    suspend fun allWeights(): List<RealWeight> = weights.all()
}
