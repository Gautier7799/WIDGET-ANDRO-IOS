/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

/**
 * Pure GATT helpers, kept free of Android imports so they run in JVM unit tests.
 */
object AccessoryGatt {
    // BluetoothGatt.GATT_INSUFFICIENT_AUTHENTICATION (5), GATT_INSUFFICIENT_ENCRYPTION (15) and
    // the generic GATT_ERROR (133) that several stacks return when a bonded link is required.
    private val PAIRING_STATUSES = setOf(5, 15, 133)

    fun needsPairing(status: Int): Boolean = status in PAIRING_STATUSES

    fun displayName(advertised: String?, cached: String?, address: String): String =
        advertised?.trim()?.takeIf { it.isNotEmpty() }
            ?: cached?.trim()?.takeIf { it.isNotEmpty() }
            ?: address

    fun isRelevant(advertisedName: String?, advertisesBatteryService: Boolean): Boolean =
        !advertisedName.isNullOrBlank() || advertisesBatteryService
}
