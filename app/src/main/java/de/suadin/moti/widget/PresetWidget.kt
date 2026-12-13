package de.suadin.moti.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import de.suadin.moti.MotiApplication
import de.suadin.moti.R
import de.suadin.moti.data.Preset
import de.suadin.moti.domain.startOfTodayMillis
import de.suadin.moti.ui.PresetIcons

/**
 * 1×1-Widget: ein Icon, ein Tipp, ein Eintrag. Welche Vorlage gebucht wird,
 * wird beim Platzieren einmal gewählt. Die Zahl unten zeigt die heutige Anzahl.
 */
class PresetWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as MotiApplication).repository
        repository.ensureSeeded()
        val presets = repository.allPresets()
        val counts = repository.allEntries()
            .filter { it.timestamp >= startOfTodayMillis() }
            .groupingBy { it.name }
            .eachCount()
        provideContent {
            val presetId = currentState<Preferences>()[presetIdKey]
            val preset = presets.firstOrNull { it.id == presetId }
                ?: presets.firstOrNull { it.name.equals("Shawarma", ignoreCase = true) }
                ?: presets.firstOrNull()
            IconContent(preset, counts[preset?.name].orZero())
        }
    }

    companion object {
        val presetIdKey = longPreferencesKey("moti_preset_id")
    }
}

private fun Int?.orZero(): Int = this ?: 0

@Composable
private fun IconContent(preset: Preset?, count: Int) {
    val card = GlanceModifier
        .fillMaxSize()
        .background(
            ColorProvider(
                day = Color(0xFFFFF4E2),
                night = Color(0xFF2A231B),
            ),
        )
        .cornerRadius(18.dp)

    Column(
        modifier = preset?.let { card.clickable(logAction(it.id)) } ?: card,
    ) {
        Box(
            modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(preset?.let { PresetIcons.drawable(it) } ?: R.drawable.ic_shawarma),
                contentDescription = preset?.name ?: "moti",
                modifier = GlanceModifier.fillMaxSize().padding(6.dp),
                contentScale = ContentScale.Fit,
            )
        }
        if (count > 0) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Horizontal.End,
            ) {
                Text(
                    text = "${count}×",
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorProvider(day = Color(0xFF2E7D32), night = Color(0xFF81C784)),
                    ),
                    modifier = GlanceModifier.padding(end = 4.dp),
                )
            }
        }
    }
}
