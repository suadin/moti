package de.suadin.moti.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

/**
 * Ein schlichter Liniengraph ohne Fremdbibliothek. Werte werden auf die eigene
 * Spannweite normiert, die Nulllinie wird hervorgehoben und die Y-Achse mit
 * Beschriftung (Einheit) versehen.
 */
@Composable
fun ProgressChart(values: List<Float>, unit: String, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 11.sp, color = labelColor)

    Canvas(modifier = modifier.fillMaxWidth().height(200.dp)) {
        if (values.size < 2) return@Canvas

        val labelWidth = 46.dp.toPx()
        val plotLeft = labelWidth
        val plotWidth = size.width - labelWidth

        var minValue = 0f
        var maxValue = 0f
        values.forEach { value ->
            if (value < minValue) minValue = value
            if (value > maxValue) maxValue = value
        }
        val range = (maxValue - minValue).takeIf { it > 0f } ?: 1f
        val stepX = plotWidth / (values.size - 1)

        fun yOf(value: Float): Float =
            size.height - (value - minValue) / range * size.height

        // Y-Achsen-Beschriftung für min, 0, max
        val ticks = listOf(minValue, 0f, maxValue).distinct()
        ticks.forEach { tick ->
            val y = yOf(tick)
            drawLine(
                color = gridColor,
                start = Offset(plotLeft, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
            )
            val label = String.format(Locale.GERMANY, "%.1f%s", tick, unit)
            val layout = textMeasurer.measure(AnnotatedString(label), labelStyle)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(2f, y - layout.size.height / 2f),
            )
        }

        // Nulllinie hervorheben
        val zeroY = yOf(0f)
        drawLine(
            color = gridColor,
            start = Offset(plotLeft, zeroY),
            end = Offset(size.width, zeroY),
            strokeWidth = 2f,
        )

        val path = Path()
        values.forEachIndexed { index, value ->
            val x = plotLeft + index * stepX
            val y = yOf(value)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 4f))
    }
}
