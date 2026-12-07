/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import androidx.glance.appwidget.GlanceAppWidget

class CalendarWidgetReceiver : DateRefreshingWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CalendarWidget()
}
