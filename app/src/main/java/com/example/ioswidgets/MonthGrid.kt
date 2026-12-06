/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

data class MonthDay(
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
)

/** Builds the 5 or 6 week grid shown by the month calendar widget. */
object MonthGrid {
    fun firstDayOfWeek(locale: Locale): DayOfWeek = WeekFields.of(locale).firstDayOfWeek

    fun weekdayLabels(locale: Locale): List<String> {
        val first = firstDayOfWeek(locale)
        return (0L until 7L).map { offset ->
            first.plus(offset).getDisplayName(TextStyle.NARROW, locale).uppercase(locale)
        }
    }

    fun weeks(today: LocalDate, locale: Locale): List<List<MonthDay>> {
        val firstOfMonth = today.withDayOfMonth(1)
        val firstDay = firstDayOfWeek(locale)
        val leading = Math.floorMod(firstOfMonth.dayOfWeek.value - firstDay.value, 7)
        val lastOfMonth = today.withDayOfMonth(today.lengthOfMonth())
        val trailing = 6 - Math.floorMod(lastOfMonth.dayOfWeek.value - firstDay.value, 7)
        val start = firstOfMonth.minusDays(leading.toLong())
        val total = leading + today.lengthOfMonth() + trailing
        val days = (0 until total).map { index ->
            val date = start.plusDays(index.toLong())
            MonthDay(
                dayOfMonth = date.dayOfMonth,
                isCurrentMonth = date.month == today.month && date.year == today.year,
                isToday = date == today,
            )
        }
        return days.chunked(7)
    }
}
