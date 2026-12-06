/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.sin

/** Draws an iOS-style analog clock face into a bitmap. */
object ClockFace {
    private const val SIZE = 512

    fun draw(time: LocalTime, dark: Boolean): Bitmap {
        val bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = SIZE / 2f
        val radius = SIZE / 2f - 10f
        val faceColor = if (dark) 0xFF1C1C1E.toInt() else 0xFFFFFFFF.toInt()
        val ringColor = if (dark) 0xFF3A3A3C.toInt() else 0xFFE5E5EA.toInt()
        val tickColor = 0xFF8E8E93.toInt()
        val handColor = if (dark) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
        val secondColor = 0xFFFF3B30.toInt()

        canvas.drawCircle(center, center, radius, fillPaint(faceColor))
        canvas.drawCircle(center, center, radius, strokePaint(ringColor, 8f))

        for (i in 0 until 60) {
            val angle = Math.toRadians(i * 6.0 - 90.0)
            val major = i % 5 == 0
            val outer = radius - 12f
            val inner = radius - if (major) 40f else 24f
            canvas.drawLine(
                center + (inner * cos(angle)).toFloat(),
                center + (inner * sin(angle)).toFloat(),
                center + (outer * cos(angle)).toFloat(),
                center + (outer * sin(angle)).toFloat(),
                strokePaint(tickColor, if (major) 8f else 4f),
            )
        }

        val hour = time.hour % 12 + time.minute / 60f
        val minute = time.minute + time.second / 60f
        val second = time.second.toFloat()
        drawHand(canvas, center, hour * 30f - 90f, radius * 0.5f, 18f, handColor)
        drawHand(canvas, center, minute * 6f - 90f, radius * 0.72f, 12f, handColor)
        drawHand(canvas, center, second * 6f - 90f, radius * 0.82f, 5f, secondColor)

        canvas.drawCircle(center, center, 16f, fillPaint(handColor))
        canvas.drawCircle(center, center, 8f, fillPaint(secondColor))
        return bitmap
    }

    private fun drawHand(
        canvas: Canvas,
        center: Float,
        angleDegrees: Float,
        length: Float,
        width: Float,
        color: Int,
    ) {
        val angle = Math.toRadians(angleDegrees.toDouble())
        canvas.drawLine(
            center,
            center,
            center + (length * cos(angle)).toFloat(),
            center + (length * sin(angle)).toFloat(),
            strokePaint(color, width),
        )
    }

    private fun fillPaint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.FILL
    }

    private fun strokePaint(color: Int, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeWidth = width
        strokeCap = Paint.Cap.ROUND
    }
}
