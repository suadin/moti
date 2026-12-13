package de.suadin.moti.widget

import android.content.Context
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import de.suadin.moti.MotiApplication
import de.suadin.moti.domain.formatVolume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Eintrag direkt aus dem Widget heraus, ohne die App zu öffnen.
 */
class LogActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val presetId = parameters[presetIdKey] ?: return
        val repository = (context.applicationContext as MotiApplication).repository
        repository.logPresetById(presetId)

        val preset = repository.allPresets().firstOrNull { it.id == presetId }
        if (preset != null) {
            val detail = if (preset.type == de.suadin.moti.data.EntryType.FLUID && preset.kcal == 0) {
                formatVolume(preset.volumeMl)
            } else {
                "+${preset.kcal} kcal"
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    "${preset.name} · $detail",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }

        MotiWidget().updateAll(context)
        PresetWidget().updateAll(context)
        OverviewWidget().updateAll(context)
    }

    companion object {
        val presetIdKey = ActionParameters.Key<Long>("moti_preset_id")
    }
}
