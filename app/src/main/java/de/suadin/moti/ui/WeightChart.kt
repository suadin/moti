package de.suadin.moti.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

/** Ein Punkt im Gewichts-Graph (Tag seit Start, kg, Datum, gemessen/berechnet). */
data class WeightSample(
    val day: Float,
    val kg: Float,
    val dateMillis: Long = 0L,
    val measured: Boolean = false,
)

/**
 * Gewichts-Graph mit Prognose (dunkler Hintergrund):
 * - weiße, dicke Linie = berechnetes Gewicht je Tag, weiße Punkte = Messwerte.
 * - rote No-Go-Linie, grüne Ziele (78 kg solide, 83 kg gestrichelt).
 * - zwei Prognoselinien: 7-Tage-Trend solide, 28-Tage-Trend gestrichelt.
 * - Finger auf den Graphen: Linie und Werte (Datum, kg) werden angezeigt.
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
    val tooltipStyle = TextStyle(fontSize = 11.sp, color = Color.White)
    val prognosisLabelStyle = TextStyle(fontSize = 9.sp, color = prognosisColor)

    val yMax = startKg + 5f
    var touchX by remember { mutableStateOf<Float?>(null) }

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                touchX = down.position.x
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    touchX = change.position.x
                }
                touchX = null
            }
        },
    ) {
        // Dunkler Hintergrund
        drawRect(color = background)

        val labelWidth = 42.dp.toPx()
        val plotLeft = labelWidth
        val plotRight = size.width - 4.dp.toPx()
        val plotWidth = plotRight - plotLeft

        // Verlauf bekommt knapp die Hälfte der Breite, damit Tagesbewegungen sichtbar sind.
        val hasHistory = todayDay > 0.01f
        val historyWidth = if (hasHistory) plotWidth * 0.45f else 0f

        fun xOf(day: Float): Float = when {
            !hasHistory -> plotLeft + ((day - todayDay) / 28f) * plotWidth
            day <= todayDay -> plotLeft + (day / todayDay) * historyWidth
            else -> plotLeft + historyWidth + ((day - todayDay) / 28f) * (plotWidth - historyWidth)
        }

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
                    (x - layout.size.width / 2f).coerceIn(plotLeft, plotRight - layout.size.width),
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

        // Prognose-Linien: 28-Tage-Trend 28 Tage gestrichelt, 7-Tage-Trend 7 Tage solide.
        // Die 28-Tage-Linie wird zuerst gezeichnet, damit die 7-Tage-Linie oben liegt.
        fun prognosis(days: Int, kgPerDay: Float, dashed: Boolean, label: String) {
            val endKg = currentKg + kgPerDay * days
            val endX = xOf(todayDay + days)
            val endY = yOf(endKg)
            val path = Path().apply {
                moveTo(xOf(todayDay), yOf(currentKg))
                lineTo(endX, endY)
            }
            val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 8f)) else null
            drawPath(path, prognosisColor, style = Stroke(width = 3f, pathEffect = effect))
            drawCircle(prognosisColor, radius = 3.dp.toPx(), center = Offset(endX, endY))

            val text = "$label: ${String.format(Locale.GERMANY, "%.2f kg", endKg)}"
            val layout = textMeasurer.measure(AnnotatedString(text), prognosisLabelStyle)
            val lx = (endX - layout.size.width).coerceIn(plotLeft, plotRight - layout.size.width)
            val ly = (endY - layout.size.height - 8.dp.toPx())
                .coerceIn(0f, size.height - layout.size.height - 20.dp.toPx())
            drawText(layout, topLeft = Offset(lx, ly))
        }
        prognosis(days = 28, kgPerDay = trend28, dashed = true, label = "28 T")
        prognosis(days = 7, kgPerDay = trend7, dashed = false, label = "7 T")

        // Berechnete Tageslinie: weiß und dick, beginnt beim Messwert.
        if (calculated.size >= 2) {
            val path = Path()
            calculated.forEachIndexed { index, sample ->
                val x = xOf(sample.day)
                val y = yOf(sample.kg)
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, measuredColor, style = Stroke(width = 7f))
        }
        calculated.forEach { sample ->
            drawCircle(measuredColor, radius = 3.dp.toPx(), center = Offset(xOf(sample.day), yOf(sample.kg)))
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

        // Finger auf dem Graphen: nächstgelegenen Punkt anzeigen
        val tx = touchX
        if (tx != null && tx in plotLeft..plotRight) {
            val selected = (calculated + measured).minByOrNull { abs(xOf(it.day) - tx) }
            if (selected != null) {
                val px = xOf(selected.day).coerceIn(plotLeft, plotRight)
                val py = yOf(selected.kg)
                drawLine(
                    color = Color.White.copy(alpha = 0.5f),
                    start = Offset(px, 0f),
                    end = Offset(px, size.height),
                    strokeWidth = 2f,
                )
                drawCircle(Color(0xFF1E1E1E), radius = 8.dp.toPx(), center = Offset(px, py))
                drawCircle(measuredColor, radius = 6.dp.toPx(), center = Offset(px, py))

                val date = SimpleDateFormat("dd.MM.", Locale.GERMANY).format(selected.dateMillis)
                val kind = if (selected.measured) "gemessen" else "berechnet"
                val text = "$date · ${String.format(Locale.GERMANY, "%.2f kg", selected.kg)} · $kind"
                val layout = textMeasurer.measure(AnnotatedString(text), tooltipStyle)
                val padH = 10.dp.toPx()
                val padV = 6.dp.toPx()
                val bubbleW = layout.size.width + padH * 2
                val bubbleH = layout.size.height + padV * 2
                val bx = (px - bubbleW / 2f).coerceIn(plotLeft, (plotRight - bubbleW).coerceAtLeast(plotLeft))
                val by = 4.dp.toPx()
                drawRoundRect(
                    color = Color(0xF2333333),
                    topLeft = Offset(bx, by),
                    size = Size(bubbleW, bubbleH),
                    cornerRadius = CornerRadius(8.dp.toPx()),
                )
                drawText(layout, topLeft = Offset(bx + padH, by + padV))
            }
        }
    }
}
