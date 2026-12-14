package de.suadin.moti.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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
 * Gewichts-Graph mit Prognose (dunkler Hintergrund):
 * - weiße, dicke Linie = tatsächliche Messwerte (weiße Punkte).
 * - rote No-Go-Linie, grüne Ziele (78 kg solide, 83 kg gestrichelt).
 * - zwei Prognoselinien: 7-Tage-Trend solide, 28-Tage-Trend gestrichelt.
 */
@Composable
fun WeightChart(
    startKg: Float,
    measured: List<WeightSample>,
    calculated: List<WeightSample>,
    todayDay: Float,
    currentKg: Float,
    trend7: Float,
    trend28: Float,
    noGoKg: Float,
    stableGoalKg: Float,
    ultimateGoalKg: Float,
    yMin: Float,
    modifier: Modifier = Modifier,
) {
    val background = Color(0xFF1E1E1E)
    val gridColor = Color(0xFF3A3A3A)
    val labelColor = Color(0xFFAAAAAA)
    val measuredColor = Color.White
    val noGoColor = Color(0xFFE53935)
    val goalColor = Color(0xFF4CAF50)
    val prognosisColor = Color(0xFFBB86FC)

    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 10.sp, color = labelColor)

    val yMax = startKg + 5f
    val xMax = (todayDay + 28f).coerceAtLeast(todayDay + 1f)

    Canvas(modifier = modifier) {
        // Dunkler Hintergrund
        drawRect(color = background)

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

        fun hLine(kg: Float, color: Color, width: Float, dashed: Boolean = false) {
            val y = yOf(kg)
            if (dashed) {
                drawLine(
                    color = color,
                    start = Offset(plotLeft, y),
                    end = Offset(plotRight, y),
                    strokeWidth = width,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                )
            } else {
                drawLine(color, Offset(plotLeft, y), Offset(plotRight, y), width)
            }
        }

        // Gitter
        hLine(yMax, gridColor, 1f)
        hLine(startKg, gridColor, 1f)
        hLine(yMin, gridColor, 1f)
        yLabel(String.format(Locale.GERMANY, "%.0f", yMax), yOf(yMax))
        yLabel(String.format(Locale.GERMANY, "%.0f", yMin), yOf(yMin))

        // No-Go (rot, solide)
        hLine(noGoKg, noGoColor, 3f)
        yLabel("100", yOf(noGoKg))

        // Ziele: 78 kg solide, 83 kg gestrichelt
        hLine(ultimateGoalKg, goalColor, 3f, dashed = false)
        yLabel("78", yOf(ultimateGoalKg))
        hLine(stableGoalKg, goalColor, 2f, dashed = true)
        yLabel("83", yOf(stableGoalKg))

        // Prognose-Linien: 7-Tage-Trend solide, 28-Tage-Trend gestrichelt
        fun prognosis(kgPerDay: Float, dashed: Boolean) {
            val endKg = currentKg + kgPerDay * 28f
            val path = Path().apply {
                moveTo(xOf(todayDay), yOf(currentKg))
                lineTo(xOf(todayDay + 28f), yOf(endKg))
            }
            val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 8f)) else null
            drawPath(path, prognosisColor, style = Stroke(width = 3f, pathEffect = effect))
        }
        prognosis(trend7, dashed = false)
        prognosis(trend28, dashed = true)

        // Berechnete Tageslinie: weiß und dick, beginnt beim Startgewicht
        if (calculated.size >= 2) {
            val path = Path()
            calculated.forEachIndexed { index, sample ->
                val x = xOf(sample.day)
                val y = yOf(sample.kg)
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, measuredColor, style = Stroke(width = 7f))
        }

        // Tatsächliche Messpunkte: weiße Punkte
        measured.forEach { sample ->
            drawCircle(measuredColor, radius = 5.dp.toPx(), center = Offset(xOf(sample.day), yOf(sample.kg)))
        }

        // X-Achsen-Beschriftung
        xLabel("Start", xOf(0f))
        xLabel("heute", xOf(todayDay))
        xLabel("+7 T", xOf(todayDay + 7f))
        xLabel("+28 T", xOf(todayDay + 28f))
    }
}
