/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

class WeatherWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val weather = WeatherRepository.load(context)
        provideContent { Content(weather) }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val weather = WeatherRepository.cached(context)
            ?: WeatherSnapshot(city = "Cupertino", temperature = 21, code = 2, isDay = true)
        provideContent { Content(weather) }
    }

    override val previewSizeMode: PreviewSizeMode =
        SizeMode.Responsive(setOf(DpSize(250.dp, 110.dp)))

    @Composable
    private fun Content(weather: WeatherSnapshot?) {
        val context = LocalContext.current
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(R.color.calendar_card_background))
                .cornerRadius(22.dp)
                .padding(16.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (weather == null) {
                Text(
                    text = context.getString(R.string.weather_set_city),
                    modifier = GlanceModifier.fillMaxWidth(),
                    style = TextStyle(
                        color = ColorProvider(R.color.calendar_month),
                        fontSize = 14.sp,
                    ),
                )
            } else {
                val kind = WeatherCode.kind(weather.code)
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = weather.city,
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(R.color.calendar_month),
                                fontSize = 12.sp,
                            ),
                        )
                        Text(
                            text = "${weather.temperature}°",
                            style = TextStyle(
                                color = ColorProvider(R.color.calendar_day),
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = context.getString(WeatherCode.labelRes(kind)),
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(R.color.calendar_month),
                                fontSize = 13.sp,
                            ),
                        )
                    }
                    Image(
                        provider = ImageProvider(WeatherCode.iconRes(kind, weather.isDay)),
                        contentDescription = context.getString(WeatherCode.labelRes(kind)),
                        modifier = GlanceModifier.size(64.dp),
                    )
                    Image(
                        provider = ImageProvider(R.drawable.ic_refresh),
                        contentDescription = context.getString(R.string.widget_refresh),
                        modifier = GlanceModifier
                            .size(18.dp)
                            .padding(start = 6.dp)
                            .clickable(actionRunCallback<RefreshWeatherAction>()),
                    )
                }
            }
        }
    }
}
