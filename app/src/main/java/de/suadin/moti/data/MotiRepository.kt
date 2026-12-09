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

    suspend fun ensureSeeded() {
        if (presets.count() == 0) presets.insertAll(defaultPresets)
    }

    suspend fun allPresets(): List<Preset> = presets.getAll()

    suspend fun logPreset(preset: Preset, at: Long = System.currentTimeMillis()) {
        log.insert(
            LogEntry(
                name = preset.name,
                kcal = preset.kcal,
                type = preset.type,
                timestamp = at,
            ),
        )
    }

    suspend fun logPresetById(id: Long, at: Long = System.currentTimeMillis()) {
        presets.getAll().firstOrNull { it.id == id }?.let { logPreset(it, at) }
    }

    suspend fun deleteEntry(id: Long) = log.deleteById(id)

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
