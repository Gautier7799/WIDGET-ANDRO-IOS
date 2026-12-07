/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherCodeTest {
    @Test
    fun mapsWmoCodesToKinds() {
        assertEquals(WeatherKind.CLEAR, WeatherCode.kind(0))
        assertEquals(WeatherKind.PARTLY, WeatherCode.kind(2))
        assertEquals(WeatherKind.CLOUDY, WeatherCode.kind(3))
        assertEquals(WeatherKind.FOG, WeatherCode.kind(45))
        assertEquals(WeatherKind.DRIZZLE, WeatherCode.kind(51))
        assertEquals(WeatherKind.RAIN, WeatherCode.kind(63))
        assertEquals(WeatherKind.SNOW, WeatherCode.kind(73))
        assertEquals(WeatherKind.STORM, WeatherCode.kind(95))
        assertEquals(WeatherKind.CLOUDY, WeatherCode.kind(999))
    }
}
