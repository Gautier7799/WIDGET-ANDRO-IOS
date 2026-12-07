/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * Periodic background refresh (the Android counterpart of a WidgetKit timeline).
 *
 * Unlike the in-process broadcast receivers, WorkManager survives process death, so widgets keep
 * updating even when the app has not been opened for days. It does nothing when no widget is placed.
 */
class WidgetUpdateWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!hasPlacedWidgets(applicationContext)) return Result.success()
        return try {
            WidgetRefresher.refreshAll(applicationContext)
            Result.success()
        } catch (_: Exception) {
            // Transient failures (network, Bluetooth) are retried a couple of times, then the
            // next periodic run takes over.
            if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.success()
        }
    }

    companion object {
        private const val UNIQUE_NAME = "ios_widgets_periodic_refresh"
        private const val MAX_RETRIES = 2
        private const val INTERVAL_MINUTES = 15L // WorkManager's minimum periodic interval.

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(
                INTERVAL_MINUTES,
                TimeUnit.MINUTES,
            ).build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }

        private val receivers = listOf(
            SmartStackWidgetReceiver::class.java,
            CalendarWidgetReceiver::class.java,
            MonthCalendarWidgetReceiver::class.java,
            BatteryWidgetReceiver::class.java,
            WeatherWidgetReceiver::class.java,
            ClockWidgetReceiver::class.java,
            AnalogClockWidgetReceiver::class.java,
            CustomWidgetReceiver::class.java,
            AccessoryWidgetReceiver::class.java,
        )

        fun hasPlacedWidgets(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context)
            return receivers.any { receiver ->
                manager.getAppWidgetIds(ComponentName(context, receiver)).isNotEmpty()
            }
        }
    }
}
