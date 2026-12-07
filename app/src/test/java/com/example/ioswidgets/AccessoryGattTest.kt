/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessoryGattTest {

    @Test
    fun authenticationStatusesNeedPairing() {
        assertTrue(AccessoryGatt.needsPairing(5))
        assertTrue(AccessoryGatt.needsPairing(15))
        assertTrue(AccessoryGatt.needsPairing(133))
    }

    @Test
    fun otherStatusesDoNotNeedPairing() {
        assertFalse(AccessoryGatt.needsPairing(0))
        assertFalse(AccessoryGatt.needsPairing(6))
        assertFalse(AccessoryGatt.needsPairing(8))
    }

    @Test
    fun advertisedNameWinsOverCachedName() {
        assertEquals("AirPods", AccessoryGatt.displayName(" AirPods ", "Cached", "AA:BB"))
    }

    @Test
    fun cachedNameIsUsedWhenNothingIsAdvertised() {
        assertEquals("Cached", AccessoryGatt.displayName(null, "Cached", "AA:BB"))
    }

    @Test
    fun addressIsTheLastResort() {
        assertEquals("AA:BB", AccessoryGatt.displayName("", null, "AA:BB"))
    }

    @Test
    fun unnamedDevicesAreKeptWhenTheyAdvertiseTheBatteryService() {
        assertTrue(AccessoryGatt.isRelevant(null, advertisesBatteryService = true))
    }

    @Test
    fun unnamedDevicesWithoutTheBatteryServiceAreIgnored() {
        assertFalse(AccessoryGatt.isRelevant("  ", advertisesBatteryService = false))
    }
}
