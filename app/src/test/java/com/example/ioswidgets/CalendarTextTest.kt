/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class CalendarTextTest {
    private val date = LocalDate.of(2026, 6, 9) // Monday

    @Test
    fun weekdayIsUppercase() {
        assertEquals("MONDAY", CalendarText.weekday(date, Locale.ENGLISH))
    }

    @Test
    fun weekdayFollowsLocale() {
        assertEquals("LUNDI", CalendarText.weekday(date, Locale.FRENCH))
    }

    @Test
    fun monthFollowsLocale() {
        assertEquals("June", CalendarText.month(date, Locale.ENGLISH))
        assertEquals("juin", CalendarText.month(date, Locale.FRENCH))
    }
}
