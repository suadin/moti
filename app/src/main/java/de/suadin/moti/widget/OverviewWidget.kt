package de.suadin.moti.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Column
import androidx.glance.layout.Row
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
import de.suadin.moti.data.LogEntry
import de.suadin.moti.domain.fluidBonusKcal
import de.suadin.moti.domain.fluidMl
import de.suadin.moti.domain.formatVolume
import de.suadin.moti.domain.netKcal
import de.suadin.moti.domain.startOfTodayMillis
import de.suadin.moti.domain.DAILY_TARGET_KCAL
import de.suadin.moti.ui.MainActivity

/** Übersichts-Widget: Zufuhr, Verbrauch, Wasser und Saldo von heute. */
class OverviewWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as MotiApplication).repository
        val today = repository.allEntries().filter { it.timestamp >= startOfTodayMillis() }
        provideContent { OverviewContent(today) }
    }
}

@Composable
private fun OverviewContent(entries: List<LogEntry>) {
    val intake = entries.filter { it.type != EntryType.AKTIVITAET }.sumOf { it.kcal }
    val burn = entries.filter { it.type == EntryType.AKTIVITAET }.sumOf { it.kcal }
    val water = fluidMl(entries)
    val bonus = fluidBonusKcal(water)
    val net = netKcal(entries) - bonus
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
            .padding(12.dp)
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
    ) {
        Text(
            text = "Heute",
            style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
        )
        Spacer(GlanceModifier.height(8.dp))
        OverviewLine("Zufuhr", "$intake kcal")
        OverviewLine("Verbrauch", if (burn > 0) "−$burn kcal" else "0 kcal")
        OverviewLine(
            "Wasser",
            if (bonus > 0) "${formatVolume(water)} · +$bonus kcal" else formatVolume(water),
        )
        Spacer(GlanceModifier.defaultWeight())
        Text(
            text = if (net >= 0) {
                "Saldo +$net kcal · Ziel $DAILY_TARGET_KCAL"
            } else {
                "Saldo −${-net} kcal · Ziel $DAILY_TARGET_KCAL"
            },
            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun OverviewLine(label: String, value: String) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = androidx.glance.layout.Alignment.Vertical.CenterVertically,
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 13.sp,
                color = ColorProvider(day = Color(0xFF6B6259), night = Color(0xFFC9BDAE)),
            ),
            modifier = GlanceModifier.defaultWeight(),
        )
        Text(text = value, style = TextStyle(fontSize = 13.sp))
    }
}
