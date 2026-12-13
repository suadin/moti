package de.suadin.moti.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import de.suadin.moti.MotiApplication
import de.suadin.moti.R
import de.suadin.moti.data.EntryType
import de.suadin.moti.data.Preset

/**
 * 1×1-Widget: ein Icon, ein Tipp, ein Eintrag. Die App wird dafür nicht geöffnet.
 */
class ShawarmaWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = (context.applicationContext as MotiApplication).repository
        repository.ensureSeeded()
        val preset = repository.allPresets().shawarmaOrFirstFood()
        provideContent { IconContent(preset) }
    }
}

@Composable
private fun IconContent(preset: Preset?) {
    val card = GlanceModifier
        .fillMaxSize()
        .background(
            ColorProvider(
                day = Color(0xFFFFF4E2),
                night = Color(0xFF2A231B),
            ),
        )
        .cornerRadius(18.dp)

    Box(
        modifier = preset?.let { card.clickable(logAction(it.id)) } ?: card,
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(R.drawable.ic_shawarma),
            contentDescription = preset?.name ?: "Shawarma",
            modifier = GlanceModifier.fillMaxSize().padding(7.dp),
        )
    }
}

private fun List<Preset>.shawarmaOrFirstFood(): Preset? =
    firstOrNull { it.name.equals("Shawarma", ignoreCase = true) }
        ?: firstOrNull { it.type == EntryType.ESSEN }
