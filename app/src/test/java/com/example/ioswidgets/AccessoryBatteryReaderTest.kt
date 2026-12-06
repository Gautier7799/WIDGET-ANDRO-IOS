/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccessoryBatteryReaderTest {

    @Test
    fun parsesStandardBatteryLevel() {
        assertEquals(85, AccessoryBatteryReader.parse(byteArrayOf(85)))
    }

    @Test
    fun acceptsZeroAndHundred() {
        assertEquals(0, AccessoryBatteryReader.parse(byteArrayOf(0)))
        assertEquals(100, AccessoryBatteryReader.parse(byteArrayOf(100)))
    }

    @Test
    fun rejectsValuesAboveHundred() {
        assertNull(AccessoryBatteryReader.parse(byteArrayOf(101)))
    }

    @Test
    fun rejectsNullAndEmpty() {
        assertNull(AccessoryBatteryReader.parse(null))
        assertNull(AccessoryBatteryReader.parse(byteArrayOf()))
    }

    @Test
    fun usesTheFirstByte() {
        assertEquals(80, AccessoryBatteryReader.parse(byteArrayOf(80, 0, 0)))
    }
}
