package de.suadin.moti.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import de.suadin.moti.MotiApplication
import de.suadin.moti.data.EntryType
import de.suadin.moti.data.Preset
import de.suadin.moti.domain.startOfTodayMillis

class MotiWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as MotiApplication).repository
        repository.ensureSeeded()
        val presets = repository.allPresets()
        val counts = repository.allEntries()
            .filter { it.timestamp >= startOfTodayMillis() }
            .groupingBy { it.name }
            .eachCount()
        provideContent { WidgetContent(presets, counts) }
    }
}

@Composable
private fun WidgetContent(presets: List<Preset>, counts: Map<String, Int>) {
    val food = presets.filter { it.type == EntryType.ESSEN }.take(3)
    val sport = presets.filter { it.type == EntryType.AKTIVITAET }.take(2)

    Column(
        modifier = GlanceModifier.fillMaxSize().padding(8.dp),
        verticalAlignment = Alignment.Vertical.Top,
    ) {
        Text(
            text = "moti",
            style = TextStyle(fontWeight = FontWeight.Bold),
        )
        Spacer(GlanceModifier.height(6.dp))
        food.forEach { preset ->
            Button(
                text = labeled(preset, counts),
                onClick = logAction(preset.id),
                modifier = GlanceModifier.fillMaxWidth(),
            )
        }
        sport.forEach { preset ->
            Button(
                text = labeled(preset, counts),
                onClick = logAction(preset.id),
                modifier = GlanceModifier.fillMaxWidth(),
            )
        }
    }
}

private fun labeled(preset: Preset, counts: Map<String, Int>): String {
    val count = counts[preset.name] ?: 0
    return if (count > 0) "${preset.name} · ${count}×" else preset.name
}

internal fun logAction(id: Long) =
    actionRunCallback<LogActionCallback>(
        actionParametersOf(LogActionCallback.presetIdKey to id),
    )
