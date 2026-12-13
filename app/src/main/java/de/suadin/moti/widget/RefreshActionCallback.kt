package de.suadin.moti.widget

import android.content.Context
import android.widget.Toast
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Aktualisiert alle moti-Widgets auf den aktuellen Stand. */
class RefreshActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val app = context.applicationContext
        MotiWidget().updateAll(app)
        PresetWidget().updateAll(app)
        OverviewWidget().updateAll(app)
        withContext(Dispatchers.Main) {
            Toast.makeText(app, "moti aktualisiert", Toast.LENGTH_SHORT).show()
        }
    }
}
