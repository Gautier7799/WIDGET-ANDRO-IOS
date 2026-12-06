/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import org.junit.Assert.assertEquals
import org.junit.Test

class CustomWidgetDescriptionTest {

    @Test
    fun arabicClockAndBattery() {
        val config = CustomWidgetDescription.parse("ساعة وبطارية داكنة")
        assertEquals(setOf(CustomItem.CLOCK, CustomItem.BATTERY), config.items)
        assertEquals(CustomTheme.DARK, config.theme)
    }

    @Test
    fun batteryOnlyDoesNotAddClock() {
        val config = CustomWidgetDescription.parse("بطارية")
        assertEquals(setOf(CustomItem.BATTERY), config.items)
    }

    @Test
    fun englishWeatherAndClock() {
        val config = CustomWidgetDescription.parse("weather and clock in blue")
        assertEquals(setOf(CustomItem.CLOCK, CustomItem.WEATHER), config.items)
        assertEquals("blue", config.accent)
    }

    @Test
    fun frenchDarkTheme() {
        val config = CustomWidgetDescription.parse("horloge et météo en mode sombre")
        assertEquals(setOf(CustomItem.CLOCK, CustomItem.WEATHER), config.items)
        assertEquals(CustomTheme.DARK, config.theme)
    }

    @Test
    fun emptyDescriptionFallsBackToClockAndDate() {
        val config = CustomWidgetDescription.parse("")
        assertEquals(setOf(CustomItem.CLOCK, CustomItem.DATE), config.items)
        assertEquals(CustomTheme.SYSTEM, config.theme)
    }

    @Test
    fun englishGlassTheme() {
        val config = CustomWidgetDescription.parse("glass clock")
        assertEquals(CustomTheme.GLASS, config.theme)
    }

    @Test
    fun arabicGradientTheme() {
        val config = CustomWidgetDescription.parse("ساعة متدرج")
        assertEquals(CustomTheme.GRADIENT, config.theme)
    }

    @Test
    fun fullTemplateHasAllItems() {
        val config = CustomTemplates.config(CustomTemplate.FULL)
        assertEquals(
            setOf(CustomItem.CLOCK, CustomItem.DATE, CustomItem.BATTERY, CustomItem.WEATHER),
            config.items,
        )
        assertEquals(CustomTheme.GLASS, config.theme)
    }

    @Test
    fun focusTemplateIsClockAndBattery() {
        val config = CustomTemplates.config(CustomTemplate.FOCUS)
        assertEquals(setOf(CustomItem.CLOCK, CustomItem.BATTERY), config.items)
    }

    @Test
    fun accentOnlyUsesDefaultItems() {
        val config = CustomWidgetDescription.parse("أخضر")
        assertEquals(setOf(CustomItem.CLOCK, CustomItem.DATE), config.items)
        assertEquals("green", config.accent)
    }
}
