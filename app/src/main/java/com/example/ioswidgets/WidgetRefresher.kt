/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.content.Context
import androidx.glance.appwidget.updateAll

object WidgetRefresher {
    suspend fun refreshAll(context: Context) {
        SmartStackWidget().updateAll(context)
        CalendarWidget().updateAll(context)
        MonthCalendarWidget().updateAll(context)
        BatteryWidget().updateAll(context)
        WeatherWidget().updateAll(context)
        ClockWidget().updateAll(context)
        AnalogClockWidget().updateAll(context)
        CustomWidget().updateAll(context)
        AccessoryWidget().updateAll(context)
    }
}
