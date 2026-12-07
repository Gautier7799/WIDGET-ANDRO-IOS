/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.fillMaxSize
import java.time.LocalDate
import java.util.Locale

class CustomWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val config = CustomWidgetStore.load(context, appWidgetId)
        val dark = isDark(context, config.theme)
        val battery = BatteryReader.read(context)
        val weather = WeatherRepository.cached(context) ?: WeatherRepository.load(context)
        val remoteViews = buildRemoteViews(context, config, dark, battery, weather)
        provideContent {
            AndroidRemoteViews(remoteViews = remoteViews, modifier = GlanceModifier.fillMaxSize())
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val config = CustomWidgetConfig()
        val dark = isDark(context, CustomTheme.SYSTEM)
        val battery = BatteryReader.read(context)
        val weather = WeatherRepository.cached(context)
        provideContent {
            AndroidRemoteViews(
                remoteViews = buildRemoteViews(context, config, dark, battery, weather),
                modifier = GlanceModifier.fillMaxSize(),
            )
        }
    }

    override val previewSizeMode: PreviewSizeMode =
        SizeMode.Responsive(setOf(DpSize(250.dp, 110.dp), DpSize(250.dp, 250.dp)))

    private fun buildRemoteViews(
        context: Context,
        config: CustomWidgetConfig,
        dark: Boolean,
        battery: BatteryState,
        weather: WeatherSnapshot?,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_custom)
        val primary = if (dark) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
        val secondary = if (dark) 0xFF98989F.toInt() else 0xFF8E8E93.toInt()
        val accent = CustomAccent.color(config.accent, dark)

        views.setViewVisibility(
            R.id.custom_time,
            if (CustomItem.CLOCK in config.items) View.VISIBLE else View.GONE,
        )
        views.setViewVisibility(
            R.id.custom_date,
            if (CustomItem.DATE in config.items) View.VISIBLE else View.GONE,
        )
        views.setViewVisibility(
            R.id.custom_battery,
            if (CustomItem.BATTERY in config.items) View.VISIBLE else View.GONE,
        )
        views.setViewVisibility(
            R.id.custom_weather,
            if (CustomItem.WEATHER in config.items) View.VISIBLE else View.GONE,
        )

        views.setTextColor(R.id.custom_time, primary)
        views.setTextColor(R.id.custom_date, accent)
        views.setTextColor(R.id.custom_battery, secondary)
        views.setTextColor(R.id.custom_weather, secondary)
        views.setTextViewText(
            R.id.custom_date,
            ClockText.date(LocalDate.now(), Locale.getDefault()),
        )
        views.setTextViewText(
            R.id.custom_battery,
            context.getString(R.string.custom_battery_value, battery.level) +
                if (battery.charging) " · ${context.getString(R.string.battery_charging)}" else "",
        )
        views.setTextViewText(
            R.id.custom_weather,
            if (weather != null) {
                "${weather.temperature}° " +
                    context.getString(WeatherCode.labelRes(WeatherCode.kind(weather.code)))
            } else {
                context.getString(R.string.weather_set_city)
            },
        )
        val background = when (config.theme) {
            CustomTheme.GLASS ->
                if (dark) R.drawable.custom_widget_bg_glass_dark else R.drawable.custom_widget_bg_glass_light
            CustomTheme.GRADIENT ->
                if (dark) R.drawable.custom_widget_bg_gradient_dark else R.drawable.custom_widget_bg_gradient_light
            CustomTheme.LIGHT -> R.drawable.custom_widget_bg_light
            CustomTheme.DARK -> R.drawable.custom_widget_bg_dark
            CustomTheme.SYSTEM ->
                if (dark) R.drawable.custom_widget_bg_dark else R.drawable.custom_widget_bg_light
        }
        views.setInt(R.id.custom_root, "setBackgroundResource", background)

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(R.id.custom_root, openApp)
        return views
    }

    private fun isDark(context: Context, theme: CustomTheme): Boolean = when (theme) {
        CustomTheme.LIGHT -> false
        CustomTheme.DARK -> true
        CustomTheme.SYSTEM, CustomTheme.GLASS, CustomTheme.GRADIENT ->
            context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    }
}
