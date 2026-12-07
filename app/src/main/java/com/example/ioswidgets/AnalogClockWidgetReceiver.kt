/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class AnalogClockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AnalogClockWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        TimeTicker.ensureRegistered(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        TimeTicker.unregisterIfUnused(context)
    }
}
