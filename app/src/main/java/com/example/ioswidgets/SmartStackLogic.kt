/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

enum class SmartStackPage { CLOCK, WEATHER, BATTERY, CALENDAR }

/**
 * Page order and rotation rules for the Smart Stack. Kept free of Android imports so the rules run
 * in JVM unit tests.
 */
object SmartStackLogic {
    val ALL: List<SmartStackPage> = listOf(
        SmartStackPage.CLOCK,
        SmartStackPage.WEATHER,
        SmartStackPage.BATTERY,
        SmartStackPage.CALENDAR,
    )

    fun availablePages(hasWeather: Boolean): List<SmartStackPage> =
        if (hasWeather) ALL else ALL - SmartStackPage.WEATHER

    /**
     * The page a Smart Stack shows when the user has not chosen one recently: the battery while
     * charging, weather in the morning, the clock during the afternoon and the calendar in the
     * evening.
     */
    fun contextualPage(hour: Int, charging: Boolean, hasWeather: Boolean): SmartStackPage = when {
        charging -> SmartStackPage.BATTERY
        hour in 5..11 && hasWeather -> SmartStackPage.WEATHER
        hour in 18..22 -> SmartStackPage.CALENDAR
        else -> SmartStackPage.CLOCK
    }

    fun nextPage(
        current: SmartStackPage,
        available: List<SmartStackPage> = ALL,
    ): SmartStackPage {
        val pages = available.ifEmpty { listOf(SmartStackPage.CLOCK) }
        val index = pages.indexOf(current).let { if (it < 0) 0 else it }
        return pages[(index + 1) % pages.size]
    }
}
