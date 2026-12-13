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
import de.suadin.moti.domain.DAILY_TARGET_KCAL
import de.suadin.moti.domain.KCAL_PER_KG
import de.suadin.moti.domain.burnKcal
import de.suadin.moti.domain.fluidBonusOverDays
import de.suadin.moti.domain.formatKg
import de.suadin.moti.domain.intakeKcal
import de.suadin.moti.domain.periodStats
import de.suadin.moti.domain.startOfTodayMillis
import de.suadin.moti.ui.MainActivity

/** Übersichts-Widget (2×1 bzw. 4×2): Halbkreis-Tacho für Tag, Woche oder Monat. */
class OverviewWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as MotiApplication).repository
        val entries = repository.allEntries()
        val now = System.currentTimeMillis()

        val today = entries.filter { it.timestamp >= startOfTodayMillis(now) }
        val day = GaugeView(
            gauge = GaugeRenderer.render(
                target = DAILY_TARGET_KCAL,
                intake = intakeKcal(today),
                burn = burnKcal(today),
                waterBonus = fluidBonusOverDays(entries, 1, now),
            ),
            kg = sustainableKg(intakeKcal(today), burnKcal(today), fluidBonusOverDays(entries, 1, now), 1),
        )
        val week = periodView(entries, 7, now)
        val month = periodView(entries, 28, now)

        provideContent {
            val period = currentState<Preferences>()[periodKey] ?: "day"
            when (period) {
                "week" -> week?.let { GaugeContent("Woche", it) } ?: InsufficientContent("Woche")
                "month" -> month?.let { GaugeContent("Monat", it) } ?: InsufficientContent("Monat")
                else -> GaugeContent("Tag", day)
            }
        }
    }

    private fun periodView(
        entries: List<de.suadin.moti.data.LogEntry>,
        days: Int,
        now: Long,
    ): GaugeView? {
        val stats = periodStats(entries, days, now) ?: return null
        return GaugeView(
            gauge = GaugeRenderer.render(
                target = DAILY_TARGET_KCAL * days,
                intake = stats.intake,
                burn = stats.burn,
                waterBonus = stats.waterBonus,
            ),
            kg = sustainableKg(stats.intake, stats.burn, stats.waterBonus, days),
        )
    }

    private fun sustainableKg(intake: Int, burn: Int, waterBonus: Int, days: Int): Double =
        (intake - burn - waterBonus - DAILY_TARGET_KCAL * days) / KCAL_PER_KG

    companion object {
        val periodKey = stringPreferencesKey("moti_overview_period")
    }
}

private class GaugeView(val gauge: android.graphics.Bitmap, val kg: Double)

@Composable
private fun GaugeContent(label: String, view: GaugeView) {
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
            provider = ImageProvider(view.gauge),
            contentDescription = "Tacho: noch verfügbare Kalorien",
            modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
            contentScale = ContentScale.Fit,
        )
        KgLine(view.kg)
    }
}

@Composable
private fun KgLine(kg: Double) {
    val color = when {
        kg > 0.0001 -> ColorProvider(day = Color(0xFFD32F2F), night = Color(0xFFEF5350))
        kg < -0.0001 -> ColorProvider(day = Color(0xFF2E7D32), night = Color(0xFF66BB6A))
        else -> ColorProvider(day = Color(0xFF8A7F72), night = Color(0xFFB0A69A))
    }
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
    ) {
        Text(
            text = formatKg(kg),
            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color),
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
