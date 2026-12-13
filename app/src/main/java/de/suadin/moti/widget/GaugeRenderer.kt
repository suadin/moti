package de.suadin.moti.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

/**
 * Zeichnet den Halbkreis-Tacho des Übersichts-Widgets.
 *
 * Der Bogen ist das Budget des Zeitraums: Grün = Ziel, Blau = Wasserbonus,
 * Gelb = Aktivitätsbonus. Der rote Zeiger zeigt die Zufuhr und ragt über den
 * Bogen hinaus. Übersteigt die Zufuhr das Budget, läuft der Bogen rot über
 * und die Mitte zeigt „über".
 *
 * Der Bogen füllt die gesamte Fläche: Bei 2×1 ist er ein Halbkreis, bei
 * breiteren Widgets (z. B. 4×1) wird er zu einem flacheren Bogen gestreckt.
 */
object GaugeRenderer {

    private val GREEN = Color.parseColor("#4CAF50")
    private val BLUE = Color.parseColor("#2196F3")
    private val YELLOW = Color.parseColor("#FFC107")
    private val RED = Color.parseColor("#E53935")
    private val TRACK = Color.parseColor("#E4DCCC")
    private val NEEDLE = Color.parseColor("#D32F2F")

    fun render(
        target: Int,
        intake: Int,
        burn: Int,
        waterBonus: Int,
        widthPx: Int,
        heightPx: Int,
    ): Bitmap {
        val w = widthPx.coerceAtLeast(120)
        val h = heightPx.coerceAtLeast(60)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val pad = (h * 0.08f).coerceAtLeast(3f)
        val stroke = (h * 0.17f).coerceIn(8f, 26f)

        // Ellipse so wählen, dass der obere Halbbogen die ganze Fläche füllt.
        val cx = w / 2f
        val baseY = h - pad
        val rect = RectF(pad, pad, w - pad, baseY + (baseY - pad))

        val budget = target + waterBonus + burn
        val scale = maxOf(target, budget, intake).coerceAtLeast(1).toFloat()
        fun sweep(kcal: Int) = kcal / scale * 180f

        canvas.drawArc(rect, 180f, 180f, false, strokePaint(TRACK, stroke))

        var start = 180f
        fun segment(kcal: Int, color: Int, overlap: Float) {
            if (kcal <= 0) return
            canvas.drawArc(
                rect, start - overlap, sweep(kcal) + overlap, false,
                strokePaint(color, stroke),
            )
            start += sweep(kcal)
        }
        segment(target, GREEN, 1.2f)
        segment(waterBonus, BLUE, 1.2f)
        segment(burn, YELLOW, 1.2f)
        val over = intake - budget
        if (over > 0) segment(over, RED, 0f)

        // Zeiger: ragt über den Bogen hinaus
        val frac = (intake / scale).coerceIn(0f, 1.1f)
        val angleRad = Math.toRadians((180f + frac * 180f).toDouble())
        val inner = (baseY - pad) - stroke
        val needleLen = inner + stroke + stroke * 0.5f
        val nx = cx + Math.cos(angleRad) * needleLen
        val ny = baseY + Math.sin(angleRad) * needleLen
        val needle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = NEEDLE
            strokeWidth = (stroke * 0.3f).coerceAtLeast(3f)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(cx, baseY, nx.toFloat(), ny.toFloat(), needle)
        canvas.drawCircle(cx, baseY, stroke * 0.28f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = NEEDLE
        })

        // Mitte: „noch X" oder „X über"
        val remaining = budget - intake
        val (text, chip) = if (remaining >= 0) {
            "noch $remaining" to Color.argb(150, 74, 63, 53)
        } else {
            "${-remaining} über" to RED
        }
        drawCenterLabel(canvas, cx, baseY - inner * 0.55f, text, chip, h)

        return bmp
    }

    private fun strokePaint(color: Int, stroke: Float) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.strokeWidth = stroke
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.BUTT
        }

    private fun drawCenterLabel(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        text: String,
        chipColor: Int,
        h: Int,
    ) {
        val textSize = (h * 0.20f).coerceIn(16f, 30f)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            this.textSize = textSize
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val textW = textPaint.measureText(text)
        val padX = textSize * 0.5f
        val padY = textSize * 0.22f
        val halfH = textSize * 0.62f
        val chip = RectF(
            cx - textW / 2f - padX,
            cy - halfH - padY,
            cx + textW / 2f + padX,
            cy + halfH + padY,
        )
        val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = chipColor }
        canvas.drawRoundRect(chip, halfH, halfH, chipPaint)
        val fm = textPaint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2f
        canvas.drawText(text, cx, baseline, textPaint)
    }
}
