/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import java.time.LocalTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmartStackWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SmartStackWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_NEXT -> advance(
                context,
                intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID,
                ),
            )

            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED,
            Intent.ACTION_POWER_CONNECTED,
            Intent.ACTION_POWER_DISCONNECTED,
            -> refresh(context)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach { SmartStackStore.delete(context, it) }
    }

    private fun advance(context: Context, appWidgetId: Int) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val weather = WeatherRepository.cached(context)
        val current = SmartStackStore.manualPage(context, appWidgetId)
            ?: SmartStackLogic.contextualPage(
                LocalTime.now().hour,
                BatteryReader.read(context).charging,
                weather != null,
            )
        val next = SmartStackLogic.nextPage(
            current,
            SmartStackLogic.availablePages(weather != null),
        )
        SmartStackStore.saveManualPage(context, appWidgetId, next)
        refresh(context)
    }

    private fun refresh(context: Context) {
        CoroutineScope(Dispatchers.Default).launch { SmartStackWidget().updateAll(context) }
    }

    companion object {
        const val ACTION_NEXT = "com.example.ioswidgets.action.SMART_STACK_NEXT"
    }
}
