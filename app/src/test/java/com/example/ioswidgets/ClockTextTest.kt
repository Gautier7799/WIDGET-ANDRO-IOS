/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

class ClockTextTest {
    @Test
    fun timeUsesTwentyFourHourClock() {
        assertEquals("9:41", ClockText.time(LocalTime.of(9, 41), is24Hour = true, Locale.UK))
        assertEquals("21:41", ClockText.time(LocalTime.of(21, 41), is24Hour = true, Locale.UK))
    }

    @Test
    fun timeUsesTwelveHourClock() {
        assertEquals("9:41", ClockText.time(LocalTime.of(21, 41), is24Hour = false, Locale.UK))
    }

    @Test
    fun dateIsLocalized() {
        assertEquals(
            "Tuesday, June 9",
            ClockText.date(LocalDate.of(2026, 6, 9), Locale.UK),
        )
    }
}
