/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object ClockText {
    fun time(time: LocalTime, is24Hour: Boolean, locale: Locale = Locale.getDefault()): String =
        time.format(DateTimeFormatter.ofPattern(if (is24Hour) "H:mm" else "h:mm", locale))

    fun date(date: LocalDate, locale: Locale): String =
        date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", locale))
}
