/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class BatteryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BatteryWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        BatteryMonitor.ensureRegistered(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        BatteryMonitor.unregister(context)
    }
}
