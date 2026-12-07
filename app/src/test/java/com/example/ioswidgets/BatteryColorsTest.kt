/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import org.junit.Assert.assertEquals
import org.junit.Test

class BatteryColorsTest {
    @Test
    fun normalLevelIsGreen() {
        assertEquals(BatteryColors.GREEN, BatteryColors.ring(80, false))
    }

    @Test
    fun lowLevelIsOrangeThenRed() {
        assertEquals(BatteryColors.ORANGE, BatteryColors.ring(20, false))
        assertEquals(BatteryColors.RED, BatteryColors.ring(10, false))
        assertEquals(BatteryColors.RED, BatteryColors.ring(0, false))
    }

    @Test
    fun chargingIsAlwaysGreen() {
        assertEquals(BatteryColors.GREEN, BatteryColors.ring(5, true))
    }
}
