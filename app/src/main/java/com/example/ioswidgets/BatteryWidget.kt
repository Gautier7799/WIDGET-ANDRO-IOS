/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.BatteryManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

data class BatteryState(val level: Int, val charging: Boolean)

object BatteryReader {
    fun percent(level: Int, scale: Int): Int =
        if (scale > 0) (level * 100 / scale).coerceIn(0, 100) else 0

    fun read(context: Context): BatteryState {
        val manager = context.getSystemService(BatteryManager::class.java)
        val sticky = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()

        val rawLevel = sticky?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = sticky?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val stickyLevel = percent(rawLevel, scale)
        val propertyLevel = manager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        val level = when {
            propertyLevel in 1..100 -> propertyLevel
            stickyLevel in 0..100 -> stickyLevel
            else -> 0
        }

        val charging = manager?.isCharging ?: run {
            val status = sticky?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        }
        return BatteryState(level.coerceIn(0, 100), charging)
    }
}

class BatteryWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        BatteryMonitor.ensureRegistered(context)
        val state = BatteryReader.read(context)
        provideContent { Content(state) }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent { Content(BatteryReader.read(context)) }
    }

    override val sizeMode: SizeMode = SizeMode.Responsive(SIZES)

    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(160.dp, 160.dp)))

    @Composable
    private fun Content(state: BatteryState) {
        val chargingLabel = LocalContext.current.getString(R.string.battery_charging)
        val label = LocalContext.current.getString(R.string.battery_label)
        val size = LocalSize.current
        val wide = size.width >= WIDE_THRESHOLD && size.height < size.width
        val ringSize = (minOf(size.width.value, size.height.value) * 0.5f).coerceIn(48f, 110f).dp
        val ring = ImageProvider(BatteryRing.draw(state.level, state.charging))
        val subtitle = if (state.charging) chargingLabel else label
        val subtitleColor = if (state.charging) {
            ColorProvider(R.color.battery_ring_progress)
        } else {
            ColorProvider(R.color.battery_text)
        }
        val container = GlanceModifier
            .fillMaxSize()
            .clickable(actionStartActivity<MainActivity>())
            .background(ColorProvider(R.color.battery_card_background))
            .cornerRadius(22.dp)
            .padding(12.dp)

        if (wide) {
            Row(
                modifier = container,
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    provider = ring,
                    contentDescription = null,
                    modifier = GlanceModifier.size(ringSize),
                )
                Spacer(modifier = GlanceModifier.width(16.dp))
                Column(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${state.level}%",
                        style = TextStyle(
                            color = ColorProvider(R.color.battery_text),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = subtitle,
                        style = TextStyle(color = subtitleColor, fontSize = 12.sp),
                    )
                }
            }
        } else {
            Column(
                modifier = container,
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    provider = ring,
                    contentDescription = null,
                    modifier = GlanceModifier.size(ringSize),
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = "${state.level}%",
                    style = TextStyle(
                        color = ColorProvider(R.color.battery_text),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = subtitle,
                    style = TextStyle(color = subtitleColor, fontSize = 10.sp),
                )
            }
        }
    }

    private companion object {
        val SIZES = setOf(DpSize(110.dp, 110.dp), DpSize(160.dp, 160.dp), DpSize(250.dp, 110.dp))
        val WIDE_THRESHOLD = 200.dp
    }
}

/** iOS-style ring colors: green normally, orange at 20% or less, red at 10% or less. */
object BatteryColors {
    const val GREEN = 0xFF30D158.toInt()
    const val ORANGE = 0xFFFF9F0A.toInt()
    const val RED = 0xFFFF3B30.toInt()

    fun ring(level: Int, charging: Boolean): Int = when {
        charging -> GREEN
        level <= 10 -> RED
        level <= 20 -> ORANGE
        else -> GREEN
    }
}

object BatteryRing {
    private const val SIZE = 256

    fun draw(level: Int, charging: Boolean): Bitmap {
        val bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val stroke = 24f
        val inset = stroke / 2f + 2f
        val rect = RectF(inset, inset, SIZE - inset, SIZE - inset)

        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            color = 0xFF6C6C70.toInt()
            strokeCap = Paint.Cap.ROUND
        }
        val progress = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            color = BatteryColors.ring(level, charging)
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(rect, 0f, 360f, false, track)
        canvas.drawArc(rect, -90f, 360f * level.coerceIn(0, 100) / 100f, false, progress)

        drawBattery(canvas, level.coerceIn(0, 100), charging)
        return bitmap
    }

    private fun drawBattery(canvas: Canvas, level: Int, charging: Boolean) {
        val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            color = 0xFFFFFFFF.toInt()
            strokeCap = Paint.Cap.ROUND
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = 0xFFFFFFFF.toInt()
        }
        val centerX = SIZE / 2f
        val centerY = SIZE / 2f
        val bodyWidth = 92f
        val bodyHeight = 44f
        val body = RectF(
            centerX - bodyWidth / 2f,
            centerY - bodyHeight / 2f,
            centerX + bodyWidth / 2f,
            centerY + bodyHeight / 2f,
        )
        canvas.drawRoundRect(body, 10f, 10f, outline)
        canvas.drawRoundRect(
            RectF(body.right + 4f, centerY - 9f, body.right + 14f, centerY + 9f),
            3f,
            3f,
            fill,
        )
        val inner = RectF(body.left + 8f, body.top + 8f, body.right - 8f, body.bottom - 8f)
        val filled = inner.width() * level / 100f
        if (filled > 0f) {
            canvas.drawRoundRect(
                RectF(inner.left, inner.top, inner.left + filled, inner.bottom),
                4f,
                4f,
                fill,
            )
        }
        if (charging) {
            val bolt = Path().apply {
                moveTo(centerX - 4f, centerY - 24f)
                lineTo(centerX - 18f, centerY + 4f)
                lineTo(centerX - 2f, centerY + 4f)
                lineTo(centerX - 8f, centerY + 26f)
                lineTo(centerX + 20f, centerY - 6f)
                lineTo(centerX + 4f, centerY - 6f)
                close()
            }
            val boltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = 0xFF30D158.toInt()
            }
            canvas.drawPath(bolt, boltPaint)
        }
    }
}
