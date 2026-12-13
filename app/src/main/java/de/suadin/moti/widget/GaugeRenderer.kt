package de.suadin.moti.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import de.suadin.moti.domain.DAILY_TARGET_KCAL

/**
 * Zeichnet den Halbkreis-Tacho des Übersichts-Widgets.
 *
 * Der Kreis ist das Tagesbudget: Grün = Ziel (2.300), Blau = Wasserbonus,
 * Gelb = Aktivitätsbonus. Die Nadel zeigt die heutige Zufuhr. Übersteigt die
 * Zufuhr das Budget, läuft der Kreis rot über und die Mitte zeigt „über".
 */
object GaugeRenderer {

    private val GREEN = Color.parseColor("#4CAF50")
    private val BLUE = Color.parseColor("#2196F3")
    private val YELLOW = Color.parseColor("#FFC107")
    private val RED = Color.parseColor("#E53935")
    private val TRACK = Color.parseColor("#E4DCCC")

    fun render(intake: Int, burn: Int, waterBonus: Int): Bitmap {
        val w = 512
        val h = 256
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val cx = w / 2f
        val cy = h.toFloat()
        val radius = 236f
        val stroke = 44f
        val rect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        val budget = DAILY_TARGET_KCAL + waterBonus + burn
        val scale = maxOf(DAILY_TARGET_KCAL, budget, intake).toFloat()
        fun sweep(kcal: Int) = kcal / scale * 180f

        // Hintergrund-Track
        canvas.drawArc(rect, 180f, 180f, false, strokePaint(TRACK, stroke))

        var start = 180f
        fun segment(kcal: Int, color: Int, overlap: Float) {
            if (kcal <= 0) return
            canvas.drawArc(rect, start - overlap, sweep(kcal) + overlap, false, strokePaint(color, stroke))
            start += sweep(kcal)
        }
        segment(DAILY_TARGET_KCAL, GREEN, 1.2f)
        segment(waterBonus, BLUE, 1.2f)
        segment(burn, YELLOW, 1.2f)
        val over = intake - budget
        if (over > 0) {
            segment(over, RED, 0f)
        }

        // Nadel
        val frac = (intake / scale).coerceIn(0f, 1.15f)
        val angleRad = Math.toRadians((180f + frac * 180f).toDouble())
        val needleLen = radius - stroke / 2f - 8f
        val nx = cx + Math.cos(angleRad) * needleLen
        val ny = cy + Math.sin(angleRad) * needleLen
        val needle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5D4037")
            strokeWidth = 10f
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(cx, cy, nx.toFloat(), ny.toFloat(), needle)
        canvas.drawCircle(cx, cy, stroke * 0.32f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5D4037")
        })

        // Mitte: „noch X" oder „X über"
        val remaining = budget - intake
        val (text, chip) = if (remaining >= 0) {
            "noch $remaining" to Color.argb(150, 74, 63, 53)
        } else {
            "${-remaining} über" to RED
        }
        drawCenterLabel(canvas, cx, cy - radius * 0.34f, text, chip)

        return bmp
    }

    private fun strokePaint(color: Int, stroke: Float) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.strokeWidth = stroke
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.BUTT
        }

    private fun drawCenterLabel(canvas: Canvas, cx: Float, cy: Float, text: String, chipColor: Int) {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 46f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val textW = textPaint.measureText(text)
        val padX = 22f
        val padY = 12f
        val chip = RectF(
            cx - textW / 2f - padX,
            cy - 30f - padY,
            cx + textW / 2f + padX,
            cy + 30f + padY,
        )
        val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = chipColor }
        canvas.drawRoundRect(chip, 26f, 26f, chipPaint)
        // Baseline zentrieren
        val fm = textPaint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2f
        canvas.drawText(text, cx, baseline, textPaint)
    }
}
