package de.suadin.moti.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.lifecycle.lifecycleScope
import de.suadin.moti.MotiApplication
import de.suadin.moti.data.EntryType
import de.suadin.moti.data.Preset
import de.suadin.moti.ui.MotiTheme
import de.suadin.moti.ui.PresetIcons
import kotlinx.coroutines.launch

/** Auswahl beim Platzieren des 1×1-Widgets: welches Icon trägt was ein? */
class PresetWidgetConfigureActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(
            RESULT_CANCELED,
            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
        )
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val repository = (application as MotiApplication).repository
        lifecycleScope.launch { repository.ensureSeeded() }
        setContent {
            MotiTheme {
                val presets by repository.presetFlow.collectAsState(initial = emptyList())
                Surface(Modifier.fillMaxSize()) {
                    PickerContent(
                        presets = presets,
                        onPick = ::saveSelection,
                        onCancel = ::finish,
                    )
                }
            }
        }
    }

    private fun saveSelection(preset: Preset) {
        val appContext = applicationContext
        lifecycleScope.launch {
            val glanceId = GlanceAppWidgetManager(appContext).getGlanceIdBy(appWidgetId)
            updateAppWidgetState(appContext, glanceId) { preferences ->
                preferences[PresetWidget.presetIdKey] = preset.id
            }
            PresetWidget().update(appContext, glanceId)
            setResult(
                RESULT_OK,
                Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
            )
            finish()
        }
    }
}

@Composable
private fun PickerContent(
    presets: List<Preset>,
    onPick: (Preset) -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Was soll der Tipp eintragen?", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Ein Icon, ein Feld. Später im Widget antippen und fertig.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        presetGroup("Essen", presets.filter { it.type == EntryType.ESSEN }, onPick)
        presetGroup("Aktivität", presets.filter { it.type == EntryType.AKTIVITAET }, onPick)
        presetGroup("Flüssigkeit", presets.filter { it.type == EntryType.FLUID }, onPick)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onCancel) { Text("Abbrechen") }
        }
        Spacer(Modifier.size(8.dp))
    }
}

@Composable
private fun presetGroup(title: String, presets: List<Preset>, onPick: (Preset) -> Unit) {
    if (presets.isEmpty()) return
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(top = 6.dp),
    )
    presets.chunked(2).forEach { row ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            row.forEach { preset ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onPick(preset) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(PresetIcons.drawable(preset)),
                            contentDescription = null,
                            modifier = Modifier.size(30.dp),
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                        )
                    }
                }
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}
