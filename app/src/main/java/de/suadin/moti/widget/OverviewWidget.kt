package de.suadin.moti.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.actionStartActivity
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
import de.suadin.moti.data.LogEntry
import de.suadin.moti.domain.DAILY_TARGET_KCAL
import de.suadin.moti.domain.burnKcal
import de.suadin.moti.domain.fluidBonusOverDays
import de.suadin.moti.domain.intakeKcal
import de.suadin.moti.domain.periodStats
import de.suadin.moti.ui.MainActivity

/** Übersichts-Widget (2×1, skalierbar bis 4×1): Tacho für Tag, Woche oder Monat. */
class OverviewWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as MotiApplication).repository
        val entries = repository.allEntries()
        val now = System.currentTimeMillis()

        val density = context.resources.displayMetrics.density
        val size = GlanceAppWidgetManager(context).getAppWidgetSizes(id).firstOrNull()
        val widthPx = ((size?.width?.value ?: 120f) * density).toInt()
        val heightPx = ((size?.height?.value ?: 60f) * density).toInt()

        val today = entries.filter { it.timestamp >= de.suadin.moti.domain.startOfTodayMillis(now) }
        val dayGauge = GaugeRenderer.render(
            target = DAILY_TARGET_KCAL,
            intake = intakeKcal(today),
            burn = burnKcal(today),
            waterBonus = fluidBonusOverDays(entries, 1, now),
            widthPx = widthPx,
            heightPx = heightPx,
        )

        provideContent {
            val period = currentState<Preferences>()[periodKey] ?: "day"
            when (period) {
                "week" -> {
                    val stats = periodStats(entries, 7, now)
                    renderPeriod("Woche", 7, stats, widthPx, heightPx)
                }
                "month" -> {
                    val stats = periodStats(entries, 28, now)
                    renderPeriod("Monat", 28, stats, widthPx, heightPx)
                }
                else -> GaugeContent("Tag", dayGauge)
            }
        }
    }

    @Composable
    private fun renderPeriod(
        label: String,
        days: Int,
        stats: de.suadin.moti.domain.PeriodStats?,
        widthPx: Int,
        heightPx: Int,
    ) {
        if (stats == null) {
            InsufficientContent(label)
        } else {
            GaugeContent(
                label,
                GaugeRenderer.render(
                    target = DAILY_TARGET_KCAL * days,
                    intake = stats.intake,
                    burn = stats.burn,
                    waterBonus = stats.waterBonus,
                    widthPx = widthPx,
                    heightPx = heightPx,
                ),
            )
        }
    }

    companion object {
        val periodKey = stringPreferencesKey("moti_overview_period")
    }
}

@Composable
private fun GaugeContent(label: String, gauge: android.graphics.Bitmap) {
    val context = LocalContext.current
    Column(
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
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Horizontal.End,
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 10.sp,
                    color = ColorProvider(
                        day = Color(0xFF8A7F72),
                        night = Color(0xFFB0A69A),
                    ),
                ),
            )
        }
        Image(
            provider = ImageProvider(gauge),
            contentDescription = "Tacho: noch verfügbare Kalorien",
            modifier = GlanceModifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
private fun InsufficientContent(label: String) {
    val context = LocalContext.current
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(
                ColorProvider(
                    day = Color(0xFFFFF4E2),
                    night = Color(0xFF2A231B),
                ),
            )
            .cornerRadius(18.dp)
            .padding(10.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Horizontal.End,
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 10.sp,
                    color = ColorProvider(
                        day = Color(0xFF8A7F72),
                        night = Color(0xFFB0A69A),
                    ),
                ),
            )
        }
        Box(
            modifier = GlanceModifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Noch nicht genügend Daten",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorProvider(
                        day = Color(0xFF3F3326),
                        night = Color(0xFFF0E6D8),
                    ),
                ),
            )
        }
    }
}
