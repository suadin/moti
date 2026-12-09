package de.suadin.moti.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import de.suadin.moti.MotiApplication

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
        MotiWidget().updateAll(context)
    }

    companion object {
        val presetIdKey = ActionParameters.Key<Long>("moti_preset_id")
    }
}
