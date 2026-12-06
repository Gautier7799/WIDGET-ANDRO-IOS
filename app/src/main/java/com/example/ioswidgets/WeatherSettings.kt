/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
    var status by remember { mutableStateOf<String?>(null) }

    fun saveLocation() {
        val manager = context.getSystemService(LocationManager::class.java)
        val location = try {
            manager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: manager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        } catch (_: SecurityException) {
            null
        }
        if (location == null) {
            status = context.getString(R.string.app_location_unavailable)
            return
        }
        WeatherRepository.savePlace(
            context,
            context.getString(R.string.app_my_location),
            location.latitude,
            location.longitude,
        )
        scope.launch { WeatherWidget().updateAll(context) }
        status = context.getString(R.string.app_city_saved)
        onSaved()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            saveLocation()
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
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            label = { Text(stringResource(R.string.app_city_hint)) },
        )
        IosButton(stringResource(R.string.app_city_search), accent) {
            val city = query.trim()
            if (city.isEmpty()) return@IosButton
            scope.launch {
                status = null
                val place = WeatherRepository.geocode(city)
                if (place == null) {
                    status = context.getString(R.string.app_city_not_found)
                } else {
                    WeatherRepository.savePlace(context, place.name, place.latitude, place.longitude)
                    WeatherWidget().updateAll(context)
                    status = context.getString(R.string.app_city_saved)
                    onSaved()
                }
            }
        }
        IosButton(stringResource(R.string.app_use_location), accent) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                saveLocation()
            } else {
                permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
        status?.let { message ->
            Text(text = message, color = secondaryText, fontSize = 13.sp)
        }
    }
}
