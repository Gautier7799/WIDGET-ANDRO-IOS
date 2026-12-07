/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat

/**
 * Battery levels the Bluetooth stack reports for connected accessories. Many headphones (especially
 * TWS earbuds) never expose the GATT Battery Service but do report their level over HFP, which the
 * system turns into [ACTION_BATTERY_LEVEL_CHANGED]. The action is a system API, so it is used as an
 * opportunistic fallback: when it never arrives, the GATT reader is still the primary source.
 */
object SystemBatteryCache {
    private const val PREFS = "accessory_widget"
    private const val CACHE_MILLIS = 10 * 60 * 1000L

    fun record(context: Context, address: String, level: Int) {
        if (level !in 0..100) return
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("system_level_$address", level)
            .putLong("system_time_$address", System.currentTimeMillis())
            .apply()
    }

    fun level(context: Context, address: String): Int? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val time = prefs.getLong("system_time_$address", 0L)
        if (System.currentTimeMillis() - time > CACHE_MILLIS) return null
        return prefs.getInt("system_level_$address", -1).takeIf { it in 0..100 }
    }
}

object SystemBatteryReceiver {
    private const val ACTION = "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED"
    private const val EXTRA_LEVEL = "android.bluetooth.device.extra.BATTERY_LEVEL"

    fun register(context: Context) {
        runCatching {
            ContextCompat.registerReceiver(
                context,
                object : BroadcastReceiver() {
                    override fun onReceive(context: Context, intent: Intent) {
                        @Suppress("DEPRECATION")
                        val device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                            as? BluetoothDevice ?: return
                        SystemBatteryCache.record(
                            context,
                            device.address,
                            intent.getIntExtra(EXTRA_LEVEL, -1),
                        )
                    }
                },
                IntentFilter(ACTION),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }
    }
}
