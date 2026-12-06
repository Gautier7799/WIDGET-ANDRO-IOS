/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Refreshes clock widgets every minute while the app process is alive. */
object TimeTicker {
    private var registered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            CoroutineScope(Dispatchers.Default).launch {
                ClockWidget().updateAll(context)
                AnalogClockWidget().updateAll(context)
            }
        }
    }

    fun ensureRegistered(context: Context) {
        if (registered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        registered = runCatching {
            ContextCompat.registerReceiver(
                context.applicationContext,
                receiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }.isSuccess
    }

    fun unregisterIfUnused(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val digital = manager.getAppWidgetIds(ComponentName(context, ClockWidgetReceiver::class.java))
        val analog = manager.getAppWidgetIds(
            ComponentName(context, AnalogClockWidgetReceiver::class.java),
        )
        if (digital.isEmpty() && analog.isEmpty()) unregister(context)
    }

    fun unregister(context: Context) {
        if (!registered) return
        runCatching { context.applicationContext.unregisterReceiver(receiver) }
        registered = false
    }
}
