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
import androidx.compose.ui.unit.dp

/**
 * Ein schlichter Liniengraph ohne Fremdbibliothek. Werte werden auf die
 * eigene Spannweite normiert, die Nulllinie wird hervorgehoben.
 */
@Composable
fun ProgressChart(values: List<Float>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val zeroColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier.fillMaxWidth().height(180.dp)) {
        if (values.size < 2) return@Canvas

        var minValue = 0f
        var maxValue = 0f
        values.forEach { value ->
            if (value < minValue) minValue = value
            if (value > maxValue) maxValue = value
        }

        val range = (maxValue - minValue).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (values.size - 1)

        fun yOf(value: Float): Float =
            size.height - (value - minValue) / range * size.height

        val zeroY = yOf(0f)
        drawLine(
            color = zeroColor,
            start = Offset(0f, zeroY),
            end = Offset(size.width, zeroY),
            strokeWidth = 2f,
        )

        val path = Path()
        values.forEachIndexed { index, value ->
            val x = index * stepX
            val y = yOf(value)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 4f))
    }
}
