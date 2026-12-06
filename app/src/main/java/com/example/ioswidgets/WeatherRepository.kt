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
import java.util.TimeZone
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
    private const val KEY_IP_CITY = "ip_city"
    private const val KEY_IP_LAT = "ip_lat"
    private const val KEY_IP_LON = "ip_lon"
    private const val KEY_IP_TIME = "ip_time"
    private const val MAX_AGE_MS = 30 * 60 * 1000L
    private const val IP_MAX_AGE_MS = 6 * 60 * 60 * 1000L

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

    fun invalidate(context: Context) {
        prefs(context).edit().remove(KEY_CACHE_TIME).apply()
    }

    fun cached(context: Context): WeatherSnapshot? {
        val prefs = prefs(context)
        val city = prefs.getString(KEY_CITY, null)
            ?: prefs.getString(KEY_IP_CITY, null)
            ?: return null
        return parse(prefs.getString(KEY_CACHE, null), city)
    }

    suspend fun load(context: Context): WeatherSnapshot? = withContext(Dispatchers.IO) {
        val place = resolvePlace(context) ?: return@withContext null
        val prefs = prefs(context)
        val now = System.currentTimeMillis()
        val cachedAt = prefs.getLong(KEY_CACHE_TIME, 0L)
        val raw = prefs.getString(KEY_CACHE, null)
        if (now - cachedAt in 0 until MAX_AGE_MS) {
            parse(raw, place.name)?.let { return@withContext it }
        }
        runCatching { fetch(place.latitude, place.longitude, place.name) }
            .getOrNull()
            ?.let { fetched ->
                prefs.edit()
                    .putString(KEY_CACHE, fetched.raw)
                    .putLong(KEY_CACHE_TIME, now)
                    .apply()
                return@withContext fetched.snapshot
            }
        parse(raw, place.name)
    }

    /** Uses the city saved in the app, otherwise an approximate IP-based location. */
    private suspend fun resolvePlace(context: Context): Place? {
        val prefs = prefs(context)
        val latitude = prefs.getFloat(KEY_LAT, Float.NaN)
        val longitude = prefs.getFloat(KEY_LON, Float.NaN)
        val city = prefs.getString(KEY_CITY, null)
        if (!latitude.isNaN() && !longitude.isNaN() && !city.isNullOrBlank()) {
            return Place(city, latitude.toDouble(), longitude.toDouble())
        }
        return approximatePlace(context)
    }

    private suspend fun approximatePlace(context: Context): Place? {
        val prefs = prefs(context)
        val now = System.currentTimeMillis()
        val savedAt = prefs.getLong(KEY_IP_TIME, 0L)
        val latitude = prefs.getFloat(KEY_IP_LAT, Float.NaN)
        val longitude = prefs.getFloat(KEY_IP_LON, Float.NaN)
        val city = prefs.getString(KEY_IP_CITY, null)
        if (!city.isNullOrBlank() && !latitude.isNaN() && !longitude.isNaN() &&
            now - savedAt < IP_MAX_AGE_MS
        ) {
            return Place(city, latitude.toDouble(), longitude.toDouble())
        }
        val place = runCatching { lookupByIp() }.getOrNull()
            ?: timezonePlace()
            ?: return null
        prefs.edit()
            .putString(KEY_IP_CITY, place.name)
            .putFloat(KEY_IP_LAT, place.latitude.toFloat())
            .putFloat(KEY_IP_LON, place.longitude.toFloat())
            .putLong(KEY_IP_TIME, now)
            .apply()
        return place
    }

    private fun lookupByIp(): Place? =
        runCatching { lookupIpApi() }.getOrNull()
            ?: runCatching { lookupIpInfo() }.getOrNull()
            ?: runCatching { lookupIpWho() }.getOrNull()

    private fun lookupIpApi(): Place? {
        val connection = (URL("https://ipapi.co/json/").openConnection() as HttpURLConnection).apply {
            connectTimeout = 3_000
            readTimeout = 3_000
        }
        try {
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val latitude = json.optDouble("latitude", Double.NaN)
            val longitude = json.optDouble("longitude", Double.NaN)
            if (latitude.isNaN() || longitude.isNaN()) return null
            val city = json.optString("city").takeIf { it.isNotBlank() }
                ?: json.optString("region").takeIf { it.isNotBlank() }
                ?: "—"
            return Place(city, latitude, longitude)
        } finally {
            connection.disconnect()
        }
    }

    private fun lookupIpInfo(): Place? {
        val connection = (URL("https://ipinfo.io/json").openConnection() as HttpURLConnection).apply {
            connectTimeout = 3_000
            readTimeout = 3_000
        }
        try {
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val parts = json.optString("loc").split(',')
            if (parts.size != 2) return null
            val latitude = parts[0].toDoubleOrNull() ?: return null
            val longitude = parts[1].toDoubleOrNull() ?: return null
            val city = json.optString("city").takeIf { it.isNotBlank() } ?: "—"
            return Place(city, latitude, longitude)
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun timezonePlace(): Place? {
        val city = TimeZone.getDefault().id.substringAfterLast('/').replace('_', ' ')
        if (city.isBlank()) return null
        return geocode(city)
    }

    private fun lookupIpWho(): Place? {
        val connection = (URL("https://ipwho.is/").openConnection() as HttpURLConnection).apply {
            connectTimeout = 3_000
            readTimeout = 3_000
        }
        try {
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            if (!json.optBoolean("success", false)) return null
            val latitude = json.optDouble("latitude", Double.NaN)
            val longitude = json.optDouble("longitude", Double.NaN)
            if (latitude.isNaN() || longitude.isNaN()) return null
            val city = json.optString("city").takeIf { it.isNotBlank() } ?: "—"
            return Place(city, latitude, longitude)
        } finally {
            connection.disconnect()
        }
    }

    suspend fun geocode(query: String): Place? {
        WeatherCities.search(query).firstOrNull()?.let { city ->
            return Place("${city.name}, ${city.country}", city.latitude, city.longitude)
        }
        return geocodeAll(query, "ar").firstOrNull()
            ?: geocodeAll(query, "en").firstOrNull()
    }

    suspend fun geocodeAll(query: String, language: String = "en"): List<Place> =
        withContext(Dispatchers.IO) {
            if (query.isBlank()) return@withContext emptyList()
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = URL(
                "https://geocoding-api.open-meteo.com/v1/search" +
                    "?name=$encoded&count=5&language=$language&format=json",
            )
            val connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4_000
                readTimeout = 4_000
            }
            try {
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val results = JSONObject(body).optJSONArray("results") ?: return@withContext emptyList()
                buildList {
                    for (index in 0 until results.length()) {
                        val result = results.optJSONObject(index) ?: continue
                        val name = result.optString("name").takeIf { it.isNotBlank() } ?: continue
                        val country = result.optString("country").takeIf { it.isNotBlank() }
                        val latitude = result.optDouble("latitude", Double.NaN)
                        val longitude = result.optDouble("longitude", Double.NaN)
                        if (latitude.isNaN() || longitude.isNaN()) continue
                        add(
                            Place(
                                name = listOfNotNull(name, country).joinToString(", "),
                                latitude = latitude,
                                longitude = longitude,
                            ),
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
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
            connectTimeout = 3_000
            readTimeout = 3_000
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
