package de.suadin.moti.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

/** Ein Messpunkt (Tag seit Start, kg). */
data class WeightSample(val day: Float, val kg: Float)

/**
 * Gewichts-Graph mit Prognose:
 * - Y-Achse von [yMin] bis Start +5 kg, Start beim ersten Messwert.
 * - rote No-Go-Linie, grüne Ziellinien (stabil/ultimativ), Prognose in Lila.
 * - alle Referenzlinien solide.
 */
@Composable
fun WeightChart(
    startKg: Float,
    measured: List<WeightSample>,
    todayDay: Float,
    currentKg: Float,
    forecast7: Float,
    forecast28: Float,
    noGoKg: Float,
    stableGoalKg: Float,
    ultimateGoalKg: Float,
    yMin: Float,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val forecastColor = Color(0xFF7B61FF)
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val noGoColor = Color(0xFFD32F2F)
    val goalColor = Color(0xFF2E7D32)
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 10.sp, color = labelColor)

    val yMax = startKg + 5f
    val xMax = (todayDay + 28f).coerceAtLeast(todayDay + 1f)

    Canvas(modifier = modifier.fillMaxWidth().height(240.dp)) {
        val labelWidth = 42.dp.toPx()
        val plotLeft = labelWidth
        val plotRight = size.width - 4.dp.toPx()
        val plotWidth = plotRight - plotLeft

        fun xOf(day: Float): Float = plotLeft + (day / xMax) * plotWidth
        fun yOf(kg: Float): Float =
            size.height - (kg - yMin) / (yMax - yMin) * size.height

        fun yLabel(text: String, y: Float) {
            val layout = textMeasurer.measure(AnnotatedString(text), labelStyle)
            drawText(layout, topLeft = Offset(2f, y - layout.size.height / 2f))
        }

        fun xLabel(text: String, x: Float) {
            val layout = textMeasurer.measure(AnnotatedString(text), labelStyle)
            drawText(
                layout,
                topLeft = Offset(
                    (x - layout.size.width / 2f).coerceAtLeast(plotLeft),
                    size.height - layout.size.height - 2f,
                ),
            )
        }

        fun hLine(kg: Float, color: Color, width: Float) {
            val y = yOf(kg)
            drawLine(color, Offset(plotLeft, y), Offset(plotRight, y), width)
        }

        // Gitterlinien
        hLine(yMax, gridColor, 1f)
        hLine(startKg, gridColor, 1f)
        hLine(yMin, gridColor, 1f)
        yLabel(String.format(Locale.GERMANY, "%.0f", yMax), yOf(yMax))
        yLabel(String.format(Locale.GERMANY, "%.0f", yMin), yOf(yMin))

        // No-Go (rot, solide)
        hLine(noGoKg, noGoColor, 2f)
        yLabel("100", yOf(noGoKg))

        // Ziele (grün, solide)
        hLine(stableGoalKg, goalColor, 1.5f)
        yLabel("83", yOf(stableGoalKg))
        hLine(ultimateGoalKg, goalColor, 1.5f)
        yLabel("78", yOf(ultimateGoalKg))

        // Gemessene Gewichte als Linie + Punkte
        if (measured.size >= 2) {
            val path = Path()
            measured.forEachIndexed { index, sample ->
                val x = xOf(sample.day)
                val y = yOf(sample.kg)
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, lineColor, style = Stroke(width = 4f))
        }
        measured.forEach { sample ->
            drawCircle(lineColor, radius = 4.dp.toPx(), center = Offset(xOf(sample.day), yOf(sample.kg)))
        }

        // Prognose (lila, solide) von heute bis +7 und +28 Tage
        val forecastPath = Path().apply {
            moveTo(xOf(todayDay), yOf(currentKg))
            lineTo(xOf(todayDay + 7f), yOf(forecast7))
            lineTo(xOf(todayDay + 28f), yOf(forecast28))
        }
        drawPath(path = forecastPath, color = forecastColor, style = Stroke(width = 3f))
        drawCircle(forecastColor, radius = 4.dp.toPx(), center = Offset(xOf(todayDay + 7f), yOf(forecast7)))
        drawCircle(forecastColor, radius = 4.dp.toPx(), center = Offset(xOf(todayDay + 28f), yOf(forecast28)))

        // X-Achsen-Beschriftung
        xLabel("Start", xOf(0f))
        xLabel("heute", xOf(todayDay))
        xLabel("+7 T", xOf(todayDay + 7f))
        xLabel("+28 T", xOf(todayDay + 28f))
    }
}
