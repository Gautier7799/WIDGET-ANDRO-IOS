/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.Manifest
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
internal fun AccessorySettingsCard(
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
) {
    val context = LocalContext.current
    val card = if (isSystemInDarkTheme()) Color(0xFF1C1C1E) else Color.White
    var granted by remember { mutableStateOf(AccessoryBatteryReader.hasPermission(context)) }
    var canScan by remember { mutableStateOf(AccessoryBatteryReader.hasScanPermission(context)) }
    var devices by remember {
        mutableStateOf(
            if (granted) AccessoryBatteryReader.bondedDevices(context) else emptyList(),
        )
    }
    var selected by remember { mutableStateOf(AccessoryStore.loadDefault(context)) }
    var result by remember { mutableStateOf<String?>(null) }
    var testing by remember { mutableStateOf(false) }
    var scanning by remember { mutableStateOf(false) }
    var imageVersion by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val customImage = remember(imageVersion) { AccessoryStore.loadImage(context) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        granted = permissions[Manifest.permission.BLUETOOTH_CONNECT] == true
        canScan = permissions[Manifest.permission.BLUETOOTH_SCAN] == true
        devices = if (granted) AccessoryBatteryReader.bondedDevices(context) else emptyList()
    }
    val imageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null && AccessoryStore.saveImage(context, uri)) imageVersion++
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(card, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!granted) {
            Text(
                text = stringResource(R.string.accessory_permission_denied),
                color = secondaryText,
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
            if (!canScan) {
                IosButton(stringResource(R.string.accessory_allow_scan), accent) {
                    launcher.launch(arrayOf(Manifest.permission.BLUETOOTH_SCAN))
                }
            }
            if (devices.isEmpty()) {
                Text(
                    text = stringResource(R.string.accessory_no_devices),
                    color = secondaryText,
                    fontSize = 13.sp,
                )
            } else {
                Text(
                    text = stringResource(R.string.accessory_choose_hint),
                    color = secondaryText,
                    fontSize = 12.sp,
                )
                devices.forEach { device ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selected = device
                                AccessoryStore.saveDefault(context, device)
                                result = null
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selected?.address == device.address,
                            onClick = {
                                selected = device
                                AccessoryStore.saveDefault(context, device)
                                result = null
                            },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = device.name, color = primaryText, fontSize = 14.sp)
                            Text(text = device.address, color = secondaryText, fontSize = 10.sp)
                        }
                    }
                }
            }
            if (canScan) {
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
                            scanning = false
                        }
                    }
                }
            }
            if (devices.isEmpty()) {
                TextButton(onClick = { openBluetoothSettings(context) }) {
                    Text(
                        text = stringResource(R.string.accessory_open_settings),
                        color = secondaryText,
                    )
                }
            }
            if (devices.isNotEmpty()) {
                if (customImage != null) {
                    Image(
                        bitmap = customImage.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                    )
                }
                IosButton(stringResource(R.string.accessory_choose_image), accent) {
                    imageLauncher.launch("image/*")
                }
                if (customImage != null) {
                    TextButton(
                        onClick = {
                            AccessoryStore.clearImage(context)
                            imageVersion++
                        },
                    ) {
                        Text(
                            text = stringResource(R.string.accessory_remove_image),
                            color = secondaryText,
                        )
                    }
                }
                IosButton(stringResource(R.string.accessory_test), accent) {
                    val device = selected
                    if (device != null) {
                        testing = true
                        result = null
                        scope.launch {
                            val level = AccessoryBatteryReader.read(
                                context,
                                device.address,
                                device.addressType,
                                allowBond = true,
                            )
                            testing = false
                            result = level?.let { "$it%" }
                                ?: errorText(context, AccessoryBatteryReader.lastError)
                        }
                    }
                }
                if (testing) {
                    Text(
                        text = stringResource(R.string.accessory_testing),
                        color = secondaryText,
                        fontSize = 12.sp,
                    )
                }
                result?.let {
                    Text(
                        text = stringResource(R.string.accessory_test_result, it),
                        color = primaryText,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

private fun errorText(context: Context, error: String?): String = when (error) {
    "permission" -> context.getString(R.string.accessory_error_permission)
    "bluetooth_off" -> context.getString(R.string.accessory_error_bluetooth_off)
    "connect" -> context.getString(R.string.accessory_error_connect)
    "service" -> context.getString(R.string.accessory_error_service)
    "timeout" -> context.getString(R.string.accessory_error_timeout)
    "read" -> context.getString(R.string.accessory_error_read)
    "auth" -> context.getString(R.string.accessory_error_auth)
    "bond" -> context.getString(R.string.accessory_error_bond)
    else -> context.getString(R.string.accessory_unknown)
}

private fun openBluetoothSettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
