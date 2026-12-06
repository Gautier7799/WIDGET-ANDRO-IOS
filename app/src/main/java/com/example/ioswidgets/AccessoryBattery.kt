/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.min

data class AccessoryDevice(val name: String, val address: String)

object AccessoryStore {
    private const val PREFS = "accessory_widget"
    private const val CACHE_MILLIS = 10 * 60 * 1000L
    private const val IMAGE_FILE = "accessory_device.png"

    fun save(context: Context, appWidgetId: Int, device: AccessoryDevice) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("name_$appWidgetId", device.name)
            .putString("address_$appWidgetId", device.address)
            .remove("level_$appWidgetId")
            .remove("time_$appWidgetId")
            .apply()
        saveDefault(context, device)
    }

    fun saveDefault(context: Context, device: AccessoryDevice) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("default_name", device.name)
            .putString("default_address", device.address)
            .apply()
    }

    fun loadDefault(context: Context): AccessoryDevice? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val address = prefs.getString("default_address", null) ?: return null
        val name = prefs.getString("default_name", null) ?: address
        return AccessoryDevice(name, address)
    }

    fun load(context: Context, appWidgetId: Int): AccessoryDevice? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val address = prefs.getString("address_$appWidgetId", null)
            ?: prefs.getString("default_address", null)
            ?: return null
        val name = prefs.getString("name_$appWidgetId", null)
            ?: prefs.getString("default_name", null)
            ?: address
        return AccessoryDevice(name, address)
    }

    fun saveBattery(context: Context, appWidgetId: Int, level: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("level_$appWidgetId", level)
            .putLong("time_$appWidgetId", System.currentTimeMillis())
            .apply()
    }

    fun clearBatteryCache(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        prefs.all.keys
            .filter { it.startsWith("level_") || it.startsWith("time_") }
            .forEach { editor.remove(it) }
        editor.apply()
    }

    fun cachedBattery(context: Context, appWidgetId: Int): Int? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val time = prefs.getLong("time_$appWidgetId", 0L)
        if (System.currentTimeMillis() - time > CACHE_MILLIS) return null
        return prefs.getInt("level_$appWidgetId", -1).takeIf { it in 0..100 }
    }

    fun saveImage(context: Context, uri: Uri): Boolean = runCatching {
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: return@runCatching false
        val scaled = scaleImage(bitmap, 256)
        FileOutputStream(File(context.filesDir, IMAGE_FILE)).use {
            scaled.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        true
    }.getOrDefault(false)

    fun loadImage(context: Context): Bitmap? = runCatching {
        val file = File(context.filesDir, IMAGE_FILE)
        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }.getOrNull()

    fun clearImage(context: Context) {
        File(context.filesDir, IMAGE_FILE).delete()
    }

    private fun scaleImage(bitmap: Bitmap, max: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= max && height <= max) return bitmap
        val ratio = min(max.toFloat() / width, max.toFloat() / height)
        return Bitmap.createScaledBitmap(
            bitmap,
            (width * ratio).toInt().coerceAtLeast(1),
            (height * ratio).toInt().coerceAtLeast(1),
            true,
        )
    }

    fun delete(context: Context, appWidgetId: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("name_$appWidgetId")
            .remove("address_$appWidgetId")
            .remove("level_$appWidgetId")
            .remove("time_$appWidgetId")
            .apply()
    }
}

object AccessoryBatteryReader {
    private val BATTERY_SERVICE: UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb")
    private val BATTERY_LEVEL: UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb")

    @Volatile
    var lastError: String? = null
        private set

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

    fun hasScanPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) ==
            PackageManager.PERMISSION_GRANTED

    fun bondedDevices(context: Context): List<AccessoryDevice> = runCatching {
        if (!hasPermission(context)) return@runCatching emptyList()
        val manager = context.getSystemService(BluetoothManager::class.java)
            ?: return@runCatching emptyList()
        val adapter = manager.adapter ?: return@runCatching emptyList()
        adapter.bondedDevices.orEmpty().map { AccessoryDevice(it.name ?: it.address, it.address) }
    }.getOrDefault(emptyList())

    fun parse(data: ByteArray?): Int? {
        val value = data?.firstOrNull()?.toInt()?.and(0xFF) ?: return null
        return value.takeIf { it in 0..100 }
    }

    suspend fun read(context: Context, address: String): Int? {
        lastError = null
        val le = readWithTransport(context, address, BluetoothDevice.TRANSPORT_LE)
        if (le != null) return le
        return readWithTransport(context, address, BluetoothDevice.TRANSPORT_AUTO)
    }

    private suspend fun readWithTransport(
        context: Context,
        address: String,
        transport: Int,
    ): Int? = withContext(Dispatchers.IO) {
        runCatching {
            if (!hasPermission(context)) {
                lastError = "permission"
                return@runCatching null
            }
            val manager = context.getSystemService(BluetoothManager::class.java)
                ?: run {
                    lastError = "bluetooth_off"
                    return@runCatching null
                }
            val adapter = manager.adapter ?: run {
                lastError = "bluetooth_off"
                return@runCatching null
            }
            if (!adapter.isEnabled) {
                lastError = "bluetooth_off"
                return@runCatching null
            }
            val device = adapter.getRemoteDevice(address)
            val deferred = CompletableDeferred<Int?>()

            fun finish(gatt: BluetoothGatt?, value: Int?, error: String? = null) {
                if (value != null) {
                    lastError = null
                } else if (lastError == null && error != null) {
                    lastError = error
                }
                deferred.complete(value)
                runCatching { gatt?.close() }
            }

            val callback = object : BluetoothGattCallback() {
                override fun onConnectionStateChange(
                    gatt: BluetoothGatt,
                    status: Int,
                    newState: Int,
                ) {
                    if (status == BluetoothGatt.GATT_SUCCESS &&
                        newState == BluetoothProfile.STATE_CONNECTED
                    ) {
                        gatt.discoverServices()
                    } else {
                        finish(gatt, null, "connect")
                    }
                }

                override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                    val characteristic = gatt.getService(BATTERY_SERVICE)
                        ?.getCharacteristic(BATTERY_LEVEL)
                    if (status != BluetoothGatt.GATT_SUCCESS || characteristic == null) {
                        finish(gatt, null, "service")
                    } else {
                        gatt.readCharacteristic(characteristic)
                    }
                }

                override fun onCharacteristicRead(
                    gatt: BluetoothGatt,
                    characteristic: BluetoothGattCharacteristic,
                    value: ByteArray,
                    status: Int,
                ) {
                    finish(
                        gatt,
                        if (status == BluetoothGatt.GATT_SUCCESS) parse(value) else null,
                        "read",
                    )
                }

                @Deprecated("Deprecated in API 33")
                override fun onCharacteristicRead(
                    gatt: BluetoothGatt,
                    characteristic: BluetoothGattCharacteristic,
                    status: Int,
                ) {
                    if (Build.VERSION.SDK_INT < 33) {
                        finish(
                            gatt,
                            if (status == BluetoothGatt.GATT_SUCCESS) {
                                parse(characteristic.value)
                            } else {
                                null
                            },
                            "read",
                        )
                    }
                }
            }

            val gatt = device.connectGatt(context, false, callback, transport)
                ?: run {
                    lastError = "connect"
                    return@runCatching null
                }
            val result = withTimeoutOrNull(8_000) { deferred.await() }
            if (result == null && lastError == null) lastError = "timeout"
            runCatching { gatt.close() }
            result
        }.getOrNull()
    }
}


object AccessoryScanner {
    @SuppressLint("MissingPermission")
    suspend fun scan(context: Context, durationMs: Long = 6_000L): List<AccessoryDevice> =
        withContext(Dispatchers.IO) {
            if (!AccessoryBatteryReader.hasScanPermission(context)) return@withContext emptyList()
            val manager = context.getSystemService(BluetoothManager::class.java)
                ?: return@withContext emptyList()
            val adapter = manager.adapter ?: return@withContext emptyList()
            if (!adapter.isEnabled) return@withContext emptyList()
            val scanner = adapter.bluetoothLeScanner ?: return@withContext emptyList()
            val found = LinkedHashMap<String, AccessoryDevice>()
            val callback = object : ScanCallback() {
                override fun onScanResult(callbackType: Int, result: ScanResult) {
                    val device = result.device
                    val name = runCatching { device.name }.getOrNull()
                    if (!name.isNullOrBlank()) {
                        found[device.address] = AccessoryDevice(name, device.address)
                    }
                }

                override fun onBatchScanResults(results: MutableList<ScanResult>) {
                    results.forEach { result ->
                        val device = result.device
                        val name = runCatching { device.name }.getOrNull()
                        if (!name.isNullOrBlank()) {
                            found[device.address] = AccessoryDevice(name, device.address)
                        }
                    }
                }
            }
            runCatching { scanner.startScan(callback) }
            delay(durationMs)
            runCatching { scanner.stopScan(callback) }
            found.values.toList()
        }
}
