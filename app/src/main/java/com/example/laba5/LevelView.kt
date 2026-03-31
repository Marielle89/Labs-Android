package com.example.laba5

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.*

class LevelView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val ballPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
    }

    private val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(60, 255, 255, 255)
        style = Paint.Style.STROKE
        strokeWidth = 7f
    }

    private var pitch: Float = 0f
    private var roll: Float = 0f

    fun updateData(p: Float, r: Float) {
        pitch = p
        roll = r
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        val centerX = w / 2f
        val centerY = h / 2f

        canvas.drawColor(Color.parseColor("#000000"))

        val nX = (roll / 45f).coerceIn(-1f, 1f)
        val nY = (pitch / 45f).coerceIn(-1f, 1f)
        val magnitude = min(sqrt(nX * nX + nY * nY), 1f)

        val lightX = centerX + nX * centerX
        val lightY = centerY + nY * centerY
        val rCol = (255 * magnitude).toInt()
        val gCol = (255 * (1 - magnitude)).toInt()

        val glow = RadialGradient(
            lightX, lightY, max(w, h) * 0.8f,
            intArrayOf(Color.argb(130, rCol, gCol, 50), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, Paint().apply { shader = glow })

        canvas.drawCircle(centerX, centerY, 100f, guidePaint)
        canvas.drawLine(centerX, 0f, centerX, h, guidePaint)
        canvas.drawLine(0f, centerY, w, centerY, guidePaint)


        val saveCount = canvas.saveLayer(0f, 0f, w, h, null)

        val ballX = centerX + (nX * centerX * 0.8f)
        val ballY = centerY + (nY * centerY * 0.8f)
        val ballRadius = 60f

        canvas.drawCircle(ballX, ballY, ballRadius, ballPaint)

        val cutThickness = 12f
        val cutLength = ballRadius * 2.2f

        canvas.drawRect(
            ballX - cutLength / 2, ballY - cutThickness / 2,
            ballX + cutLength / 2, ballY + cutThickness / 2,
            maskPaint
        )
        canvas.drawRect(
            ballX - cutThickness / 2, ballY - cutLength / 2,
            ballX + cutThickness / 2, ballY + cutLength / 2,
            maskPaint
        )

        canvas.restoreToCount(saveCount)
    }
}