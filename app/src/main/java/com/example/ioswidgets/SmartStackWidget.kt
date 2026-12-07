/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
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
import java.time.LocalTime
import java.util.Locale

/** The page a Smart Stack shows last, so the next tap continues from there. */
object SmartStackStore {
    private const val PREFS = "smart_stack"
    private const val MANUAL_TTL_MS = 3 * 60 * 60 * 1000L

    fun saveManualPage(context: Context, appWidgetId: Int, page: SmartStackPage) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("page_$appWidgetId", page.name)
            .putLong("time_$appWidgetId", System.currentTimeMillis())
            .apply()
    }

    fun manualPage(context: Context, appWidgetId: Int): SmartStackPage? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val name = prefs.getString("page_$appWidgetId", null) ?: return null
        val age = System.currentTimeMillis() - prefs.getLong("time_$appWidgetId", 0L)
        if (age > MANUAL_TTL_MS) return null
        return runCatching { SmartStackPage.valueOf(name) }.getOrNull()
    }

    fun delete(context: Context, appWidgetId: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("page_$appWidgetId")
            .remove("time_$appWidgetId")
            .apply()
    }
}

/**
 * One 4x2 card that rotates between the clock, weather, battery and calendar, like an iOS Smart
 * Stack. Pages are plain RemoteViews toggled by visibility, so any launcher can render them.
 */
class SmartStackWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val battery = BatteryReader.read(context)
        val weather = WeatherRepository.cached(context) ?: WeatherRepository.load(context)
        val page = SmartStackStore.manualPage(context, appWidgetId)
            ?: SmartStackLogic.contextualPage(
                LocalTime.now().hour,
                battery.charging,
                weather != null,
            )
        val views = build(context, appWidgetId, page, battery, weather)
        provideContent {
            AndroidRemoteViews(remoteViews = views, modifier = GlanceModifier.fillMaxSize())
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val views = build(
            context,
            0,
            SmartStackPage.CLOCK,
            BatteryReader.read(context),
            WeatherRepository.cached(context),
        )
        provideContent {
            AndroidRemoteViews(remoteViews = views, modifier = GlanceModifier.fillMaxSize())
        }
    }

    override val previewSizeMode: PreviewSizeMode =
        SizeMode.Responsive(setOf(DpSize(250.dp, 110.dp), DpSize(250.dp, 250.dp)))

    private fun build(
        context: Context,
        appWidgetId: Int,
        page: SmartStackPage,
        battery: BatteryState,
        weather: WeatherSnapshot?,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_smart_stack)
        val locale = Locale.getDefault()
        val today = LocalDate.now()

        views.setTextViewText(R.id.smart_clock_date, ClockText.date(today, locale))

        if (weather != null) {
            val kind = WeatherCode.kind(weather.code)
            views.setTextViewText(R.id.smart_weather_temp, "${weather.temperature}°")
            views.setTextViewText(
                R.id.smart_weather_label,
                context.getString(WeatherCode.labelRes(kind)),
            )
            views.setTextViewText(R.id.smart_weather_city, weather.city)
            views.setImageViewResource(
                R.id.smart_weather_icon,
                WeatherCode.iconRes(kind, weather.isDay),
            )
        } else {
            views.setTextViewText(R.id.smart_weather_temp, "—")
            views.setTextViewText(R.id.smart_weather_label, "")
            views.setTextViewText(R.id.smart_weather_city, context.getString(R.string.weather_set_city))
            views.setImageViewResource(R.id.smart_weather_icon, R.drawable.ic_weather_cloudy)
        }

        views.setTextViewText(R.id.smart_battery_value, "${battery.level}%")
        views.setTextViewText(
            R.id.smart_battery_label,
            context.getString(if (battery.charging) R.string.battery_charging else R.string.battery_label),
        )
        views.setImageViewBitmap(R.id.smart_battery_ring, BatteryRing.draw(battery.level, battery.charging))

        views.setTextViewText(R.id.smart_calendar_weekday, CalendarText.weekday(today, locale))
        views.setTextViewText(R.id.smart_calendar_day, today.dayOfMonth.toString())
        views.setTextViewText(
            R.id.smart_calendar_month,
            "${CalendarText.month(today, locale)} ${today.year}",
        )

        val pages = SmartStackLogic.ALL
        val index = pages.indexOf(page).coerceAtLeast(0)
        val containers = intArrayOf(
            R.id.smart_page_clock,
            R.id.smart_page_weather,
            R.id.smart_page_battery,
            R.id.smart_page_calendar,
        )
        containers.forEachIndexed { i, id ->
            views.setViewVisibility(id, if (i == index) View.VISIBLE else View.GONE)
        }
        val dots = intArrayOf(R.id.smart_dot_0, R.id.smart_dot_1, R.id.smart_dot_2, R.id.smart_dot_3)
        dots.forEachIndexed { i, id ->
            views.setImageViewResource(
                id,
                if (i == index) R.drawable.smart_stack_dot_on else R.drawable.smart_stack_dot_off,
            )
        }

        val next = Intent(context, SmartStackWidgetReceiver::class.java).apply {
            action = SmartStackWidgetReceiver.ACTION_NEXT
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        views.setOnClickPendingIntent(
            R.id.smart_stack_root,
            PendingIntent.getBroadcast(
                context,
                appWidgetId,
                next,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )
        return views
    }
}
