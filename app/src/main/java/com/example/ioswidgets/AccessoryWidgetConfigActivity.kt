/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import kotlinx.coroutines.launch

private val AccessoryRed = Color(0xFFFF3B30)
private val AccessoryRedDark = Color(0xFFFF453A)
private val AccessoryBackground = Color(0xFFF2F2F7)
private val AccessoryBackgroundDark = Color(0xFF000000)
private val AccessoryGray = Color(0xFF8E8E93)
private val AccessoryGrayDark = Color(0xFF98989F)

class AccessoryWidgetConfigActivity : ComponentActivity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        appWidgetId = intent?.extras
            ?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            val darkTheme = isSystemInDarkTheme()
            MaterialTheme(
                colorScheme = if (darkTheme) {
                    darkColorScheme(primary = AccessoryRedDark)
                } else {
                    lightColorScheme(primary = AccessoryRed)
                },
            ) {
                AccessoryConfigScreen(
                    darkTheme = darkTheme,
                    existing = AccessoryStore.load(this, appWidgetId),
                    onAdd = { device ->
                        AccessoryStore.save(this, appWidgetId, device)
                        setResult(
                            RESULT_OK,
                            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
                        )
                        finish()
                    },
                    onCancel = { finish() },
                )
            }
        }
    }
}

@Composable
private fun AccessoryConfigScreen(
    darkTheme: Boolean,
    existing: AccessoryDevice?,
    onAdd: (AccessoryDevice) -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(AccessoryBatteryReader.hasPermission(context)) }
    var canScan by remember { mutableStateOf(AccessoryBatteryReader.hasScanPermission(context)) }
    var devices by remember {
        mutableStateOf(
            if (granted) {
                AccessoryBatteryReader.bondedDevices(context)
            } else {
                emptyList()
            },
        )
    }
    var selected by remember { mutableStateOf<AccessoryDevice?>(null) }
    var scanning by remember { mutableStateOf(false) }
    var pairing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        granted = permissions[Manifest.permission.BLUETOOTH_CONNECT] == true
        canScan = permissions[Manifest.permission.BLUETOOTH_SCAN] == true
        devices = if (granted) {
            AccessoryBatteryReader.bondedDevices(context)
        } else {
            emptyList()
        }
    }
    LaunchedEffect(devices) {
        if (selected == null) {
            selected = devices.firstOrNull { it.address == existing?.address }
                ?: devices.firstOrNull()
        }
    }

    val background = if (darkTheme) AccessoryBackgroundDark else AccessoryBackground
    val primary = if (darkTheme) Color.White else Color.Black
    val secondary = if (darkTheme) AccessoryGrayDark else AccessoryGray
    val accent = if (darkTheme) AccessoryRedDark else AccessoryRed

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.accessory_title),
            color = primary,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.accessory_subtitle),
            color = secondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )

        if (!granted) {
            Text(
                text = stringResource(R.string.accessory_permission_denied),
                color = secondary,
                fontSize = 13.sp,
            )
            IosButton(stringResource(R.string.accessory_permission), accent) {
                launcher.launch(
                    arrayOf(
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN,
                    ),
                )
            }
        } else {
            if (devices.isEmpty()) {
                Text(
                    text = stringResource(R.string.accessory_no_devices),
                    color = secondary,
                    fontSize = 13.sp,
                )
            } else {
                Text(
                    text = stringResource(R.string.accessory_pick),
                    color = primary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                devices.forEach { device ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = device }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selected?.address == device.address,
                            onClick = { selected = device },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = device.name, color = primary, fontSize = 15.sp)
                            Text(
                                text = device.address + " · " + stringResource(
                                    if (device.bonded) {
                                        R.string.accessory_paired
                                    } else {
                                        R.string.accessory_not_paired
                                    },
                                ),
                                color = secondary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
            if (!canScan) {
                IosButton(stringResource(R.string.accessory_allow_scan), accent) {
                    launcher.launch(arrayOf(Manifest.permission.BLUETOOTH_SCAN))
                }
            } else {
                IosButton(
                    stringResource(
                        if (scanning) R.string.accessory_scanning else R.string.accessory_scan,
                    ),
                    accent,
                ) {
                    if (!scanning) {
                        scanning = true
                        scope.launch {
                            val found = AccessoryScanner.scan(context)
                            devices = (devices + found).distinctBy { it.address }
                            if (selected == null) selected = devices.firstOrNull()
                            scanning = false
                        }
                    }
                }
            }
            if (devices.isNotEmpty()) {
                IosButton(
                    stringResource(
                        if (pairing) R.string.accessory_pairing else R.string.accessory_add,
                    ),
                    accent,
                ) {
                    val device = selected
                    if (device != null && !pairing) {
                        pairing = true
                        scope.launch {
                            AccessoryBatteryReader.read(
                                context,
                                device.address,
                                device.addressType,
                                allowBond = true,
                            )
                            pairing = false
                            onAdd(device)
                        }
                    }
                }
            }
        }

        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.custom_cancel), color = secondary)
        }
    }
}
