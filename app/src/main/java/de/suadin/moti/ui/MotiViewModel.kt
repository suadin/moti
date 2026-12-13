package de.suadin.moti.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.glance.appwidget.updateAll
import de.suadin.moti.MotiApplication
import de.suadin.moti.data.LogEntry
import de.suadin.moti.data.Preset
import de.suadin.moti.data.RealWeight
import de.suadin.moti.domain.startOfTodayMillis
import de.suadin.moti.widget.MotiWidget
import de.suadin.moti.widget.OverviewWidget
import de.suadin.moti.widget.PresetWidget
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
        viewModelScope.launch {
            repository.logPreset(preset)
            refreshWidgets()
        }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteEntry(id)
            refreshWidgets()
        }
    }

    /** Langes Drücken auf ein Feld: nimmt den letzten heutigen Eintrag zurück. */
    fun undoByName(name: String) {
        viewModelScope.launch {
            repository.undoLatestByName(name, startOfTodayMillis())
            refreshWidgets()
        }
    }

    private suspend fun refreshWidgets() {
        val context = getApplication<Application>()
        MotiWidget().updateAll(context)
        PresetWidget().updateAll(context)
        OverviewWidget().updateAll(context)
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
