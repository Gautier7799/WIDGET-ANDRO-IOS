/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

enum class WeatherKind { CLEAR, PARTLY, CLOUDY, FOG, DRIZZLE, RAIN, SNOW, STORM }

/** Maps WMO weather codes from Open-Meteo to icons and labels. */
object WeatherCode {
    fun kind(code: Int): WeatherKind = when (code) {
        0 -> WeatherKind.CLEAR
        1, 2 -> WeatherKind.PARTLY
        3 -> WeatherKind.CLOUDY
        45, 48 -> WeatherKind.FOG
        51, 53, 55, 56, 57 -> WeatherKind.DRIZZLE
        61, 63, 65, 66, 67, 80, 81, 82 -> WeatherKind.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherKind.SNOW
        95, 96, 99 -> WeatherKind.STORM
        else -> WeatherKind.CLOUDY
    }

    @StringRes
    fun labelRes(kind: WeatherKind): Int = when (kind) {
        WeatherKind.CLEAR -> R.string.weather_clear
        WeatherKind.PARTLY -> R.string.weather_partly
        WeatherKind.CLOUDY -> R.string.weather_cloudy
        WeatherKind.FOG -> R.string.weather_fog
        WeatherKind.DRIZZLE -> R.string.weather_drizzle
        WeatherKind.RAIN -> R.string.weather_rain
        WeatherKind.SNOW -> R.string.weather_snow
        WeatherKind.STORM -> R.string.weather_storm
    }

    @DrawableRes
    fun iconRes(kind: WeatherKind, isDay: Boolean): Int = when (kind) {
        WeatherKind.CLEAR -> if (isDay) R.drawable.ic_weather_sunny else R.drawable.ic_weather_clear_night
        WeatherKind.PARTLY -> if (isDay) R.drawable.ic_weather_partly else R.drawable.ic_weather_partly_night
        WeatherKind.CLOUDY -> R.drawable.ic_weather_cloudy
        WeatherKind.FOG -> R.drawable.ic_weather_fog
        WeatherKind.DRIZZLE, WeatherKind.RAIN -> R.drawable.ic_weather_rain
        WeatherKind.SNOW -> R.drawable.ic_weather_snow
        WeatherKind.STORM -> R.drawable.ic_weather_storm
    }
}
