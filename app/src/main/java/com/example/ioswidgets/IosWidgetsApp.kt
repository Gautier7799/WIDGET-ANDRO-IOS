/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.app.Application

/**
 * Application entry point. The process is started whenever a widget receiver fires, so scheduling
 * here guarantees the background refresh keeps running even after the system kills the process.
 */
class IosWidgetsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        WidgetUpdateWorker.schedule(this)
        SystemBatteryReceiver.register(this)
    }
}
