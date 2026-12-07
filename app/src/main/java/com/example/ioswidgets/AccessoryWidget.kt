/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.LocalContext
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

class AccessoryWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val device = AccessoryStore.load(context, appWidgetId)
        val level = device?.let {
            AccessoryStore.cachedBattery(context, appWidgetId)
                ?: AccessoryBatteryReader.read(context, it.address, it.addressType)?.also { value ->
                    AccessoryStore.saveBattery(context, appWidgetId, value)
                }
        }
        val customImage = AccessoryStore.loadImage(context)
        provideContent { Content(device, level, customImage) }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent { Content(AccessoryDevice("AirPods", ""), 80, null) }
    }

    override val previewSizeMode: PreviewSizeMode =
        SizeMode.Responsive(setOf(DpSize(160.dp, 160.dp)))

    @Composable
    private fun Content(device: AccessoryDevice?, level: Int?, customImage: Bitmap?) {
        val none = LocalContext.current.getString(R.string.accessory_none)
        val unknown = LocalContext.current.getString(R.string.accessory_unknown)
        val imageProvider = customImage?.let { ImageProvider(it) }
            ?: ImageProvider(R.drawable.ic_headphones)
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .clickable(actionStartActivity<MainActivity>())
                .background(ColorProvider(R.color.calendar_card_background))
                .cornerRadius(22.dp)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                provider = imageProvider,
                contentDescription = device?.name ?: none,
                modifier = GlanceModifier.size(if (customImage != null) 28.dp else 22.dp),
            )
            Text(
                text = device?.name ?: none,
                style = TextStyle(
                    color = ColorProvider(R.color.calendar_month),
                    fontSize = 12.sp,
                ),
                maxLines = 1,
            )
            Image(
                provider = ImageProvider(BatteryRing.draw(level ?: 0, false)),
                contentDescription = level?.let { "$it%" } ?: unknown,
                modifier = GlanceModifier.size(64.dp),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = level?.let { "$it%" } ?: unknown,
                    style = TextStyle(
                        color = ColorProvider(R.color.calendar_day),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Image(
                    provider = ImageProvider(R.drawable.ic_refresh),
                    contentDescription = LocalContext.current.getString(R.string.widget_refresh),
                    modifier = GlanceModifier
                        .size(16.dp)
                        .padding(start = 4.dp)
                        .clickable(actionRunCallback<RefreshAccessoryAction>()),
                )
            }
        }
    }
}
