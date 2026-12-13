package de.suadin.moti.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import androidx.glance.layout.Alignment
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import de.suadin.moti.MotiApplication
import de.suadin.moti.data.EntryType
import de.suadin.moti.data.LogEntry
import de.suadin.moti.domain.DAILY_TARGET_KCAL
import de.suadin.moti.domain.fluidBonusKcal
import de.suadin.moti.domain.fluidMl
import de.suadin.moti.domain.formatVolume
import de.suadin.moti.domain.netKcal
import de.suadin.moti.domain.startOfTodayMillis
import de.suadin.moti.ui.MainActivity

/** Übersichts-Widget: Tacho für Zufuhr, Verbrauch, Wasser und Saldo. */
class OverviewWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as MotiApplication).repository
        val today = repository.allEntries().filter { it.timestamp >= startOfTodayMillis() }
        val intake = today.filter { it.type != EntryType.AKTIVITAET }.sumOf { it.kcal }
        val burn = today.filter { it.type == EntryType.AKTIVITAET }.sumOf { it.kcal }
        val water = fluidMl(today)
        val bonus = fluidBonusKcal(water)
        val net = netKcal(today) - bonus
        val gauge = GaugeRenderer.render(intake = intake, burn = burn, waterBonus = bonus)
        provideContent { OverviewContent(intake, burn, water, bonus, net, gauge) }
    }
}

@Composable
private fun OverviewContent(
    intake: Int,
    burn: Int,
    water: Int,
    bonus: Int,
    net: Int,
    gauge: android.graphics.Bitmap,
) {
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
            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold),
        )
        Image(
            provider = ImageProvider(gauge),
            contentDescription = "Tacho mit Saldo",
            modifier = GlanceModifier.fillMaxWidth().height(62.dp),
            contentScale = ContentScale.Fit,
        )
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Legend(DAILY_TARGET_KCAL.toString(), Color(0xFF4CAF50))
            Spacer(GlanceModifier.width(6.dp))
            Legend("+$bonus", Color(0xFF2196F3))
            Spacer(GlanceModifier.width(6.dp))
            Legend(if (burn > 0) "−$burn" else "0", Color(0xFFE0A400))
        }
        Spacer(GlanceModifier.height(2.dp))
        Text(
            text = "Zufuhr $intake · Saldo ${signed(net)}",
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ColorProvider(
                    day = Color(0xFF3F3326),
                    night = Color(0xFFF0E6D8),
                ),
            ),
        )
        Text(
            text = "Wasser ${formatVolume(water)}" + if (bonus > 0) " · Bonus aktiv" else "",
            style = TextStyle(
                fontSize = 11.sp,
                color = ColorProvider(day = Color(0xFF6B6259), night = Color(0xFFC9BDAE)),
            ),
        )
    }
}

@Composable
private fun Legend(text: String, color: Color) {
    Text(
        text = text,
        style = TextStyle(fontSize = 11.sp, color = ColorProvider(day = color, night = color)),
    )
}

private fun signed(net: Int): String = if (net >= 0) "+$net" else "−${-net}"
