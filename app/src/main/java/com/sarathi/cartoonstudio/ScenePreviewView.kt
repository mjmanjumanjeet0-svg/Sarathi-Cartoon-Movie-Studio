package com.sarathi.cartoonstudio

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.abs
import kotlin.math.sin

/**
 * Lightweight, local animated scene thumbnail for storyboard review.
 * It is a procedural 2D preview, not an AI-generated video.
 */
class ScenePreviewView(context: Context, private val description: String) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var playing = true
    private var frame = 0
    private val rabbit = listOf("खरगोश", "rabbit", "hare").any { description.contains(it, true) }
    private val water = listOf("नदी", "तालाब", "समुद्र", "river", "pond", "sea").any { description.contains(it, true) }
    private val city = listOf("शहर", "बाजार", "city", "market").any { description.contains(it, true) }
    private val home = listOf("घर", "कमरा", "house", "room").any { description.contains(it, true) }
    private val forest = listOf("जंगल", "वन", "forest", "पेड़").any { description.contains(it, true) }

    init {
        setBackgroundColor(Color.rgb(232, 242, 235))
        contentDescription = "चलने वाला 2D कार्टून सीन प्रीव्यू"
        isClickable = true
        setOnClickListener { togglePlayback() }
    }

    fun togglePlayback() {
        playing = !playing
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val scale = w / 640f
        canvas.save()
        canvas.scale(scale, scale)
        val hh = h / scale
        fun color(c: Int) { paint.color = c; paint.style = Paint.Style.FILL }
        color(if (frame % 160 < 80) Color.rgb(139, 204, 238) else Color.rgb(126, 190, 228))
        canvas.drawRect(0f, 0f, 640f, hh, paint)
        color(Color.rgb(255, 218, 110))
        canvas.drawCircle(540f - (frame % 100) * 0.35f, 48f, 25f, paint)
        if (forest) {
            for (i in 0..5) {
                val x = 25f + i * 112f
                color(Color.rgb(105, 75, 48)); canvas.drawRect(x + 32, 85f, x + 48, hh - 34f, paint)
                color(if (i % 2 == 0) Color.rgb(54, 143, 83) else Color.rgb(68, 157, 92))
                canvas.drawCircle(x + 40, 92f, 48f, paint)
            }
        } else if (city) {
            for (i in 0..5) {
                val x = i * 112f
                color(Color.rgb(125, 151, 172)); canvas.drawRect(x, 100f + (i % 2) * 18f, x + 88f, hh - 34f, paint)
                color(Color.rgb(255, 226, 150))
                canvas.drawRect(x + 18, 125f, x + 32, 145f, paint)
                canvas.drawRect(x + 52, 125f, x + 66, 145f, paint)
            }
        } else if (home) {
            color(Color.rgb(225, 195, 154)); canvas.drawRect(150f, 100f, 490f, hh - 34f, paint)
            color(Color.rgb(157, 77, 61))
            val roof = android.graphics.Path().apply { moveTo(125f, 105f); lineTo(320f, 12f); lineTo(515f, 105f); close() }
            canvas.drawPath(roof, paint)
            color(Color.rgb(111, 75, 52)); canvas.drawRect(290f, 185f, 350f, hh - 34f, paint)
        }
        color(if (water) Color.rgb(62, 158, 205) else Color.rgb(83, 164, 87))
        canvas.drawRect(0f, hh - 42f, 640f, hh, paint)
        val bob = if (playing) sin(frame * 0.18f) * 5f else 0f
        val walk = if (playing) sin(frame * 0.10f) * 26f else 0f
        drawPerson(canvas, 290f + walk, hh - 42f + bob)
        if (rabbit) drawRabbit(canvas, 440f - walk * 0.3f, hh - 42f, bob)
        color(Color.argb(190, 20, 35, 30))
        canvas.drawRoundRect(RectF(12f, 10f, 628f, 44f), 9f, 9f, paint)
        paint.color = Color.WHITE; paint.textSize = 17f
        canvas.drawText(if (playing) "▶ प्रीव्यू चल रहा है  •  टैप करें रोकने के लिए" else "⏸ प्रीव्यू रुका है  •  टैप करें चलाने के लिए", 25f, 33f, paint)
        canvas.restore()
        if (playing) {
            frame++
            postInvalidateDelayed(42L)
        }
    }

    private fun drawPerson(c: Canvas, x: Float, floor: Float) {
        paint.color = Color.rgb(48, 63, 103); paint.strokeWidth = 10f
        c.drawLine(x - 9f, floor - 28f, x - 15f, floor, paint)
        c.drawLine(x + 9f, floor - 28f, x + 15f, floor, paint)
        paint.color = Color.rgb(221, 70, 61)
        c.drawRoundRect(x - 25f, floor - 95f, x + 25f, floor - 25f, 10f, 10f, paint)
        paint.color = Color.rgb(220, 157, 112)
        c.drawCircle(x, floor - 112f, 23f, paint)
        paint.color = Color.rgb(48, 37, 31)
        c.drawOval(x - 23f, floor - 137f, x + 23f, floor - 112f, paint)
        paint.color = Color.BLACK
        c.drawCircle(x - 8f, floor - 112f, 2.5f, paint)
        c.drawCircle(x + 8f, floor - 112f, 2.5f, paint)
    }

    private fun drawRabbit(c: Canvas, x: Float, floor: Float, bob: Float) {
        val hop = abs(bob) * 1.8f
        paint.color = Color.rgb(242, 240, 229)
        c.drawOval(x - 29f, floor - 55f - hop, x + 29f, floor - 8f - hop, paint)
        c.drawOval(x - 20f, floor - 95f - hop, x + 20f, floor - 55f - hop, paint)
        c.drawOval(x - 18f, floor - 145f - hop, x - 5f, floor - 83f - hop, paint)
        c.drawOval(x + 5f, floor - 145f - hop, x + 18f, floor - 83f - hop, paint)
        paint.color = Color.rgb(25, 25, 25)
        c.drawCircle(x - 7f, floor - 78f - hop, 2.5f, paint)
        c.drawCircle(x + 7f, floor - 78f - hop, 2.5f, paint)
    }
}
