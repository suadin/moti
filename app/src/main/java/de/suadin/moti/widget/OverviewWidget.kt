package de.suadin.moti.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import de.suadin.moti.MotiApplication
import de.suadin.moti.data.EntryType
import de.suadin.moti.domain.fluidBonusKcal
import de.suadin.moti.domain.fluidMl
import de.suadin.moti.domain.startOfTodayMillis
import de.suadin.moti.ui.MainActivity

/** Übersichts-Widget (2×1): nur der Halbkreis-Tacho mit „noch X" in der Mitte. */
class OverviewWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as MotiApplication).repository
        val today = repository.allEntries().filter { it.timestamp >= startOfTodayMillis() }
        val intake = today.filter { it.type != EntryType.AKTIVITAET }.sumOf { it.kcal }
        val burn = today.filter { it.type == EntryType.AKTIVITAET }.sumOf { it.kcal }
        val water = fluidMl(today)
        val bonus = fluidBonusKcal(water)
        val gauge = GaugeRenderer.render(intake = intake, burn = burn, waterBonus = bonus)
        provideContent { GaugeOnly(gauge) }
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
