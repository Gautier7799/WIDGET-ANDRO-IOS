/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import com.example.ioswidgets.SmartStackPage.BATTERY
import com.example.ioswidgets.SmartStackPage.CALENDAR
import com.example.ioswidgets.SmartStackPage.CLOCK
import com.example.ioswidgets.SmartStackPage.WEATHER
import org.junit.Assert.assertEquals
import org.junit.Test

class SmartStackLogicTest {

    @Test
    fun chargingWinsOverEveryOtherContext() {
        assertEquals(BATTERY, SmartStackLogic.contextualPage(8, charging = true, hasWeather = true))
        assertEquals(BATTERY, SmartStackLogic.contextualPage(20, charging = true, hasWeather = false))
    }

    @Test
    fun morningShowsWeather() {
        assertEquals(WEATHER, SmartStackLogic.contextualPage(5, false, true))
        assertEquals(WEATHER, SmartStackLogic.contextualPage(11, false, true))
    }

    @Test
    fun morningWithoutWeatherFallsBackToClock() {
        assertEquals(CLOCK, SmartStackLogic.contextualPage(8, false, false))
    }

    @Test
    fun afternoonShowsClock() {
        assertEquals(CLOCK, SmartStackLogic.contextualPage(15, false, true))
    }

    @Test
    fun eveningShowsCalendar() {
        assertEquals(CALENDAR, SmartStackLogic.contextualPage(18, false, true))
        assertEquals(CALENDAR, SmartStackLogic.contextualPage(22, false, true))
    }

    @Test
    fun nightShowsClock() {
        assertEquals(CLOCK, SmartStackLogic.contextualPage(23, false, true))
        assertEquals(CLOCK, SmartStackLogic.contextualPage(3, false, true))
    }

    @Test
    fun nextPageWrapsAround() {
        assertEquals(WEATHER, SmartStackLogic.nextPage(CLOCK))
        assertEquals(BATTERY, SmartStackLogic.nextPage(WEATHER))
        assertEquals(CALENDAR, SmartStackLogic.nextPage(BATTERY))
        assertEquals(CLOCK, SmartStackLogic.nextPage(CALENDAR))
    }

    @Test
    fun nextPageSkipsWeatherWhenThereIsNoData() {
        val available = SmartStackLogic.availablePages(hasWeather = false)
        assertEquals(BATTERY, SmartStackLogic.nextPage(CLOCK, available))
        assertEquals(CLOCK, SmartStackLogic.nextPage(CALENDAR, available))
    }

    @Test
    fun availablePagesDropWeatherWithoutData() {
        assertEquals(listOf(CLOCK, BATTERY, CALENDAR), SmartStackLogic.availablePages(false))
        assertEquals(listOf(CLOCK, WEATHER, BATTERY, CALENDAR), SmartStackLogic.availablePages(true))
    }

    @Test
    fun pageOutsideTheAvailableListRestartsFromTheFirstOne() {
        assertEquals(WEATHER, SmartStackLogic.nextPage(BATTERY, listOf(CLOCK, WEATHER)))
    }
}
