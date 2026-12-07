/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Locale-aware labels shown by the widget and by the in-app preview. */
object CalendarText {
    fun weekday(date: LocalDate, locale: Locale): String =
        date.dayOfWeek.getDisplayName(TextStyle.FULL, locale).uppercase(locale)

    fun month(date: LocalDate, locale: Locale): String =
        date.month.getDisplayName(TextStyle.FULL, locale)
}
