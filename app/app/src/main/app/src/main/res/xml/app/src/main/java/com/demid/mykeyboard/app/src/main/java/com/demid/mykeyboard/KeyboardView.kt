package com.demid.mykeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View

class KeyboardView(context: Context) : View(context) {

    var onKey: (String) -> Unit = {}

    private class KeyDef(val label: String, val weight: Float = 1f)
    private class Key(val label: String, val rect: RectF)

    private val rows = listOf(
        "qwertyuiop".map { KeyDef(it.toString()) },
        "asdfghjkl".map { KeyDef(it.toString()) },
        "zxcvbnm".map { KeyDef(it.toString()) } + KeyDef("⌫", 1.5f),
        listOf(KeyDef("␣", 7f), KeyDef("⏎", 3f))
    )

    private val keys = ArrayList<Key>()
    private var pressed: Key? = null

    private val bgPaint = Paint().apply { color = 0xFF1C1C1E.toInt() }
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF3A3A3C.toInt() }
    private val keyPressedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF636366.toInt() }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val height = (rows.size * dp(52f) + dp(8f)).toInt()
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), height)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        keys.clear()
        val gap = dp(5f)
        val rowH = dp(52f)
        val unit = (w - gap * 11) / 10f
        rows.forEachIndexed { r, row ->
            val widths = row.map { it.weight * unit + (it.weight - 1f) * gap }
            val rowW = widths.sum() + gap * (row.size - 1)
            var x = (w - rowW) / 2f
            val top = dp(4f) + r * rowH
            row.forEachIndexed { i, def ->
                keys.add(
                    Key(
                        def.label,
                        RectF(x, top + gap / 2, x + widths[i], top + rowH - gap / 2)
                    )
                )
                x += widths[i] + gap
            }
        }
        textPaint.textSize = dp(22f)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawPaint(bgPaint)
        val radius = dp(8f)
        val fm = textPaint.fontMetrics
        for (k in keys) {
            val paint = if (k === pressed) keyPressedPaint else keyPaint
            canvas.drawRoundRect(k.rect, radius, radius, paint)
            val text = if (k.label == "␣") "" else k.label
            canvas.drawText(
                text,
                k.rect.centerX(),
                k.rect.centerY() - (fm.ascent + fm.descent) / 2f,
                textPaint
            )
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val k = keys.firstOrNull { it.rect.contains(e.x, e.y) } ?: return true
                pressed = k
                invalidate()
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                onKey(k.label)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                pressed = null
                invalidate()
            }
        }
        return true
    }
}
