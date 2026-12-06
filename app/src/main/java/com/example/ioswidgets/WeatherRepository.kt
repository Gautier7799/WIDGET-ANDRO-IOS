/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.roundToInt

data class WeatherSnapshot(
    val city: String,
    val temperature: Int,
    val code: Int,
    val isDay: Boolean,
)

data class Place(val name: String, val latitude: Double, val longitude: Double)

/** Fetches current weather from Open-Meteo (no API key) and caches it for 30 minutes. */
object WeatherRepository {
    private const val PREFS = "ios_widgets_weather"
    private const val KEY_CITY = "city"
    private const val KEY_LAT = "lat"
    private const val KEY_LON = "lon"
    private const val KEY_CACHE = "cache"
    private const val KEY_CACHE_TIME = "cache_time"
    private const val MAX_AGE_MS = 30 * 60 * 1000L

    private data class Fetched(val raw: String, val snapshot: WeatherSnapshot)

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun savePlace(context: Context, name: String, latitude: Double, longitude: Double) {
        prefs(context).edit()
            .putString(KEY_CITY, name)
            .putFloat(KEY_LAT, latitude.toFloat())
            .putFloat(KEY_LON, longitude.toFloat())
            .remove(KEY_CACHE)
            .remove(KEY_CACHE_TIME)
            .apply()
    }

    fun cached(context: Context): WeatherSnapshot? {
        val prefs = prefs(context)
        val city = prefs.getString(KEY_CITY, null) ?: return null
        return parse(prefs.getString(KEY_CACHE, null), city)
    }

    suspend fun load(context: Context): WeatherSnapshot? = withContext(Dispatchers.IO) {
        val prefs = prefs(context)
        val city = prefs.getString(KEY_CITY, null) ?: return@withContext null
        val latitude = prefs.getFloat(KEY_LAT, Float.NaN)
        val longitude = prefs.getFloat(KEY_LON, Float.NaN)
        if (latitude.isNaN() || longitude.isNaN()) return@withContext null

        val now = System.currentTimeMillis()
        val cachedAt = prefs.getLong(KEY_CACHE_TIME, 0L)
        val raw = prefs.getString(KEY_CACHE, null)
        if (now - cachedAt in 0 until MAX_AGE_MS) {
            parse(raw, city)?.let { return@withContext it }
        }
        runCatching { fetch(latitude.toDouble(), longitude.toDouble(), city) }
            .getOrNull()
            ?.let { fetched ->
                prefs.edit()
                    .putString(KEY_CACHE, fetched.raw)
                    .putLong(KEY_CACHE_TIME, now)
                    .apply()
                return@withContext fetched.snapshot
            }
        parse(raw, city)
    }

    suspend fun geocode(query: String): Place? = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext null
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = URL(
            "https://geocoding-api.open-meteo.com/v1/search" +
                "?name=$encoded&count=1&language=en&format=json",
        )
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 5_000
            readTimeout = 5_000
        }
        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val result = JSONObject(body).optJSONArray("results")?.optJSONObject(0)
                ?: return@withContext null
            val name = result.getString("name")
            val country = result.optString("country").takeIf { it.isNotBlank() }
            Place(
                name = listOfNotNull(name, country).joinToString(", "),
                latitude = result.getDouble("latitude"),
                longitude = result.getDouble("longitude"),
            )
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }

    private fun fetch(latitude: Double, longitude: Double, city: String): Fetched {
        val url = URL(
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,weather_code,is_day&timezone=auto",
        )
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 5_000
            readTimeout = 5_000
        }
        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val snapshot = parse(body, city) ?: error("Invalid weather response")
            return Fetched(body, snapshot)
        } finally {
            connection.disconnect()
        }
    }

    fun parse(raw: String?, city: String): WeatherSnapshot? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val current = JSONObject(raw).getJSONObject("current")
            WeatherSnapshot(
                city = city,
                temperature = current.getDouble("temperature_2m").roundToInt(),
                code = current.getInt("weather_code"),
                isDay = current.optInt("is_day", 1) == 1,
            )
        }.getOrNull()
    }
}
