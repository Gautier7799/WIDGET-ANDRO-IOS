/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.launch

@Composable
internal fun WeatherSettings(darkTheme: Boolean, onSaved: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cardColor = if (darkTheme) Color(0xFF1C1C1E) else Color.White
    val primaryText = if (darkTheme) Color.White else Color.Black
    val secondaryText = if (darkTheme) Color(0xFF98989F) else Color(0xFF8E8E93)
    val accent = if (darkTheme) Color(0xFFFF453A) else Color(0xFFFF3B30)

    var query by remember { mutableStateOf("") }
    var suggestions by remember { mutableStateOf<List<WeatherCity>>(emptyList()) }
    var online by remember { mutableStateOf<List<Place>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    fun updateWidgets() {
        scope.launch {
            WeatherWidget().updateAll(context)
            CustomWidget().updateAll(context)
        }
    }

    fun save(name: String, latitude: Double, longitude: Double) {
        WeatherRepository.savePlace(context, name, latitude, longitude)
        status = context.getString(R.string.app_city_saved)
        suggestions = emptyList()
        online = emptyList()
        onSaved()
        updateWidgets()
    }

    fun saveLocation(location: Location) {
        save(
            context.getString(R.string.app_my_location),
            location.latitude,
            location.longitude,
        )
    }

    fun requestLocation() {
        val manager = context.getSystemService(LocationManager::class.java)
        val last = try {
            manager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: manager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        } catch (_: SecurityException) {
            null
        }
        if (last != null) {
            saveLocation(last)
            return
        }
        val provider = when {
            manager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true ->
                LocationManager.NETWORK_PROVIDER
            manager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ->
                LocationManager.GPS_PROVIDER
            else -> null
        }
        if (provider == null || manager == null) {
            status = context.getString(R.string.app_location_unavailable)
            return
        }
        status = context.getString(R.string.app_location_searching)
        try {
            manager.getCurrentLocation(provider, null, context.mainExecutor) { location ->
                if (location != null) {
                    saveLocation(location)
                } else {
                    status = context.getString(R.string.app_location_unavailable)
                }
            }
        } catch (_: SecurityException) {
            status = context.getString(R.string.app_location_denied)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            requestLocation()
        } else {
            status = context.getString(R.string.app_location_denied)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardColor, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.app_weather_location),
            color = primaryText,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
        )
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                suggestions = WeatherCities.search(it)
                online = emptyList()
                status = null
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            label = { Text(stringResource(R.string.app_city_hint)) },
        )
        suggestions.forEach { city ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { save("${city.name}, ${city.country}", city.latitude, city.longitude) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = city.name, color = primaryText, fontSize = 15.sp)
                Text(
                    text = "  ${city.country}",
                    color = secondaryText,
                    fontSize = 12.sp,
                )
            }
        }
        IosButton(stringResource(R.string.app_city_online_search), accent) {
            val city = query.trim()
            if (city.isEmpty()) return@IosButton
            scope.launch {
                searching = true
                status = null
                var places = WeatherRepository.geocodeAll(city, "ar")
                if (places.isEmpty()) places = WeatherRepository.geocodeAll(city, "en")
                online = places
                searching = false
                if (places.isEmpty()) {
                    status = context.getString(R.string.app_city_online_empty)
                }
            }
        }
        if (searching) {
            Text(
                text = stringResource(R.string.app_location_searching),
                color = secondaryText,
                fontSize = 12.sp,
            )
        }
        online.forEach { place ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { save(place.name, place.latitude, place.longitude) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = place.name, color = primaryText, fontSize = 15.sp)
            }
        }
        IosButton(stringResource(R.string.app_use_location), accent) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                requestLocation()
            } else {
                permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
        status?.let { message ->
            Text(text = message, color = secondaryText, fontSize = 13.sp)
        }
    }
}
