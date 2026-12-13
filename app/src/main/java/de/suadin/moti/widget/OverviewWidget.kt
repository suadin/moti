package de.suadin.moti.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import de.suadin.moti.MotiApplication
import de.suadin.moti.data.LogEntry
import de.suadin.moti.domain.DAILY_TARGET_KCAL
import de.suadin.moti.domain.burnKcal
import de.suadin.moti.domain.fluidBonusOverDays
import de.suadin.moti.domain.intakeKcal
import de.suadin.moti.ui.MainActivity

/**
 * Übersichts-Widget (2×1): Halbkreis-Tacho für Tag, Woche oder Monat.
 * Der Zeitraum wird beim Platzieren gewählt.
 */
class OverviewWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as MotiApplication).repository
        val entries = repository.allEntries()
        val now = System.currentTimeMillis()

        val day = gaugeFor(entries, days = 1, now)
        val week = gaugeFor(entries, days = 7, now)
        val month = gaugeFor(entries, days = 30, now)

        provideContent {
            val period = currentState<Preferences>()[periodKey] ?: "day"
            val gauge = when (period) {
                "week" -> week
                "month" -> month
                else -> day
            }
            GaugeOnly(gauge)
        }
    }

    private fun gaugeFor(entries: List<LogEntry>, days: Int, now: Long): android.graphics.Bitmap {
        val inWindow = entries.filter {
            it.timestamp >= now - days * 86_400_000L
        }
        return GaugeRenderer.render(
            target = DAILY_TARGET_KCAL * days,
            intake = intakeKcal(inWindow),
            burn = burnKcal(inWindow),
            waterBonus = fluidBonusOverDays(entries, days, now),
        )
    }

    companion object {
        val periodKey = stringPreferencesKey("moti_overview_period")
    }
}

@Composable
private fun GaugeOnly(gauge: android.graphics.Bitmap) {
    val context = LocalContext.current
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(
                ColorProvider(
                    day = Color(0xFFFFF4E2),
                    night = Color(0xFF2A231B),
                ),
            )
            .cornerRadius(18.dp)
            .padding(8.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(gauge),
            contentDescription = "Tacho: noch verfügbare Kalorien",
            modifier = GlanceModifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}
