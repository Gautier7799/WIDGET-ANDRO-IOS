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
import java.time.LocalDate
import java.util.Locale

class MonthGridTest {
    private val today = LocalDate.of(2026, 6, 9)

    @Test
    fun ukGridStartsOnMonday() {
        val weeks = MonthGrid.weeks(today, Locale.UK)
        assertEquals("M", MonthGrid.weekdayLabels(Locale.UK).first())
        assertEquals(1, weeks.first().first().dayOfMonth)
        assertTrue(weeks.first().first().isCurrentMonth)
        assertEquals(5, weeks.last().last().dayOfMonth) // July 5
        assertFalse(weeks.last().last().isCurrentMonth)
        assertEquals(30, weeks.flatten().count { it.isCurrentMonth })
        assertTrue(weeks.all { it.size == 7 })
    }

    @Test
    fun usGridStartsOnSunday() {
        val weeks = MonthGrid.weeks(today, Locale.US)
        assertEquals("S", MonthGrid.weekdayLabels(Locale.US).first())
        assertEquals(31, weeks.first().first().dayOfMonth) // May 31
        assertFalse(weeks.first().first().isCurrentMonth)
        assertEquals(4, weeks.last().last().dayOfMonth) // July 4
        assertFalse(weeks.last().last().isCurrentMonth)
        assertEquals(30, weeks.flatten().count { it.isCurrentMonth })
    }

    @Test
    fun todayIsFlagged() {
        val todayCell = MonthGrid.weeks(today, Locale.UK)
            .flatten()
            .single { it.isToday }
        assertEquals(9, todayCell.dayOfMonth)
        assertTrue(todayCell.isCurrentMonth)
    }

    @Test
    fun neighbouringDaysAreMarkedOutside() {
        val days = MonthGrid.weeks(today, Locale.UK).flatten()
        assertTrue(days.any { it.dayOfMonth == 1 && !it.isCurrentMonth })
        assertTrue(days.any { it.dayOfMonth == 30 && it.isCurrentMonth })
    }
}
