package de.suadin.moti.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.suadin.moti.MotiApplication
import de.suadin.moti.data.LogEntry
import de.suadin.moti.data.Preset
import de.suadin.moti.data.RealWeight
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MotiViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = (app as MotiApplication).repository

    val presets: StateFlow<List<Preset>> = repository.presetFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val entries: StateFlow<List<LogEntry>> = repository.logFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val weights: StateFlow<List<RealWeight>> = repository.weightFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val latestWeight: StateFlow<RealWeight?> = repository.latestWeightFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch { repository.ensureSeeded() }
    }

    fun log(preset: Preset) {
        viewModelScope.launch { repository.logPreset(preset) }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch { repository.deleteEntry(id) }
    }

    fun addWeight(kg: Double) {
        viewModelScope.launch { repository.addWeight(kg) }
    }

    fun deleteWeight(id: Long) {
        viewModelScope.launch { repository.deleteWeight(id) }
    }

    fun savePreset(preset: Preset) {
        viewModelScope.launch { repository.savePreset(preset) }
    }

    fun deletePreset(preset: Preset) {
        viewModelScope.launch { repository.deletePreset(preset) }
    }
}
