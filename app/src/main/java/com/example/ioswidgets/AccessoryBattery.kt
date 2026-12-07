/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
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

data class AccessoryDevice(
    val name: String,
    val address: String,
    val addressType: Int = BluetoothDevice.ADDRESS_TYPE_PUBLIC,
    val bonded: Boolean = false,
)

object AccessoryStore {
    private const val PREFS = "accessory_widget"
    private const val CACHE_MILLIS = 10 * 60 * 1000L
    private const val IMAGE_FILE = "accessory_device.png"

    fun save(context: Context, appWidgetId: Int, device: AccessoryDevice) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("name_$appWidgetId", device.name)
            .putString("address_$appWidgetId", device.address)
            .putInt("addrtype_$appWidgetId", device.addressType)
            .remove("level_$appWidgetId")
            .remove("time_$appWidgetId")
            .apply()
        saveDefault(context, device)
    }

    fun saveDefault(context: Context, device: AccessoryDevice) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("default_name", device.name)
            .putString("default_address", device.address)
            .putInt("default_addrtype", device.addressType)
            .apply()
    }

    fun loadDefault(context: Context): AccessoryDevice? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val address = prefs.getString("default_address", null) ?: return null
        val name = prefs.getString("default_name", null) ?: address
        val type = prefs.getInt("default_addrtype", BluetoothDevice.ADDRESS_TYPE_PUBLIC)
        return AccessoryDevice(name, address, type)
    }

    fun load(context: Context, appWidgetId: Int): AccessoryDevice? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val address = prefs.getString("address_$appWidgetId", null)
            ?: prefs.getString("default_address", null)
            ?: return null
        val name = prefs.getString("name_$appWidgetId", null)
            ?: prefs.getString("default_name", null)
            ?: address
        val type = prefs.getInt(
            "addrtype_$appWidgetId",
            prefs.getInt("default_addrtype", BluetoothDevice.ADDRESS_TYPE_PUBLIC),
        )
        return AccessoryDevice(name, address, type)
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
    val BATTERY_SERVICE: UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb")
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

    @SuppressLint("MissingPermission")
    fun bondedDevices(context: Context): List<AccessoryDevice> = runCatching {
        if (!hasPermission(context)) return@runCatching emptyList()
        val manager = context.getSystemService(BluetoothManager::class.java)
            ?: return@runCatching emptyList()
        val adapter = manager.adapter ?: return@runCatching emptyList()
        adapter.bondedDevices.orEmpty().map {
            AccessoryDevice(it.name ?: it.address, it.address, it.addressType, bonded = true)
        }
    }.getOrDefault(emptyList())

    fun parse(data: ByteArray?): Int? {
        val value = data?.firstOrNull()?.toInt()?.and(0xFF) ?: return null
        return value.takeIf { it in 0..100 }
    }

    suspend fun read(
        context: Context,
        address: String,
        addressType: Int = BluetoothDevice.ADDRESS_TYPE_PUBLIC,
        allowBond: Boolean = false,
    ): Int? {
        lastError = null
        if (!hasPermission(context)) {
            lastError = "permission"
            return null
        }
        // Headphones that report their level through the system (HFP) are answered immediately,
        // without paying for a GATT connection on every widget refresh.
        SystemBatteryCache.level(context, address)?.let { return it }
        val adapter = bluetoothAdapter(context) ?: return null
        val device = runCatching { adapter.getRemoteLeDevice(address, addressType) }
            .recoverCatching { adapter.getRemoteDevice(address) }
            .getOrElse {
                lastError = "connect"
                return null
            }
        var attempt = readWithTransport(context, device, BluetoothDevice.TRANSPORT_LE)
        if (attempt.level == null && attempt.error == ERROR_AUTH && allowBond) {
            attempt = if (pair(device)) {
                readWithTransport(context, device, BluetoothDevice.TRANSPORT_LE)
            } else {
                Attempt(null, ERROR_BOND)
            }
        }
        if (attempt.level == null) {
            val auto = readWithTransport(context, device, BluetoothDevice.TRANSPORT_AUTO)
            if (auto.level != null) attempt = auto
        }
        if (attempt.level == null) {
            SystemBatteryCache.level(context, address)?.let {
                lastError = null
                return it
            }
        }
        lastError = if (attempt.level == null) attempt.error else null
        return attempt.level
    }

    @SuppressLint("MissingPermission")
    private fun bluetoothAdapter(context: Context): BluetoothAdapter? {
        if (!hasPermission(context)) {
            lastError = "permission"
            return null
        }
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
        if (adapter == null || !adapter.isEnabled) {
            lastError = "bluetooth_off"
            return null
        }
        return adapter
    }

    /**
     * A GATT attempt: [level] when the Battery Level was read, otherwise the reason in [error].
     * Headphones that are not paired with the phone usually answer with an authentication error,
     * reported as [ERROR_AUTH] so the caller can start the system pairing flow.
     */
    private data class Attempt(val level: Int?, val error: String?)

    @SuppressLint("MissingPermission")
    private suspend fun readWithTransport(
        context: Context,
        device: BluetoothDevice,
        transport: Int,
    ): Attempt = withContext(Dispatchers.IO) {
        runCatching {
            val deferred = CompletableDeferred<Attempt>()

            fun finish(gatt: BluetoothGatt?, attempt: Attempt) {
                deferred.complete(attempt)
                runCatching { gatt?.close() }
            }

            fun errorFor(status: Int, fallback: String): String =
                if (AccessoryGatt.needsPairing(status)) ERROR_AUTH else fallback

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
                        finish(gatt, Attempt(null, errorFor(status, "connect")))
                    }
                }

                override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                    val characteristic = gatt.getService(BATTERY_SERVICE)
                        ?.getCharacteristic(BATTERY_LEVEL)
                    if (status != BluetoothGatt.GATT_SUCCESS || characteristic == null) {
                        finish(gatt, Attempt(null, errorFor(status, "service")))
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
                        if (status == BluetoothGatt.GATT_SUCCESS) {
                            Attempt(parse(value), "read")
                        } else {
                            Attempt(null, errorFor(status, "read"))
                        },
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
                                Attempt(parse(characteristic.value), "read")
                            } else {
                                Attempt(null, errorFor(status, "read"))
                            },
                        )
                    }
                }
            }

            val gatt = device.connectGatt(context, false, callback, transport)
                ?: return@runCatching Attempt(null, "connect")
            val result = withTimeoutOrNull(TIMEOUT_MS) { deferred.await() }
                ?: Attempt(null, "timeout")
            runCatching { gatt.close() }
            result
        }.getOrElse { Attempt(null, "connect") }
    }

    @SuppressLint("MissingPermission")
    private suspend fun pair(device: BluetoothDevice): Boolean {
        if (device.bondState == BluetoothDevice.BOND_BONDED) return true
        val started = runCatching { device.createBond() }.getOrDefault(false) ||
            device.bondState == BluetoothDevice.BOND_BONDING
        if (!started) return false
        return withTimeoutOrNull(PAIR_TIMEOUT_MS) {
            var bondingSeen = false
            while (device.bondState != BluetoothDevice.BOND_BONDED) {
                val state = device.bondState
                if (state == BluetoothDevice.BOND_BONDING) {
                    bondingSeen = true
                } else if (bondingSeen) {
                    return@withTimeoutOrNull false
                }
                delay(PAIR_POLL_MS)
            }
            true
        } ?: false
    }

    private const val TIMEOUT_MS = 8_000L
    private const val PAIR_TIMEOUT_MS = 25_000L
    private const val PAIR_POLL_MS = 250L
    private const val ERROR_AUTH = "auth"
    private const val ERROR_BOND = "bond"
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
            val bonded = runCatching {
                adapter.bondedDevices.orEmpty().map { it.address }.toSet()
            }.getOrDefault(emptySet())
            val found = LinkedHashMap<String, AccessoryDevice>()

            fun record(result: ScanResult) {
                val device = result.device
                val record = result.scanRecord
                val advertised = record?.deviceName
                val cached = runCatching { device.name }.getOrNull()
                val advertisesBattery = record?.serviceUuids
                    ?.any { it.uuid == AccessoryBatteryReader.BATTERY_SERVICE } == true
                if (!AccessoryGatt.isRelevant(advertised, advertisesBattery)) return
                found[device.address] = AccessoryDevice(
                    name = AccessoryGatt.displayName(advertised, cached, device.address),
                    address = device.address,
                    addressType = device.addressType,
                    bonded = device.address in bonded,
                )
            }

            val callback = object : ScanCallback() {
                override fun onScanResult(callbackType: Int, result: ScanResult) {
                    record(result)
                }

                override fun onBatchScanResults(results: MutableList<ScanResult>) {
                    results.forEach(::record)
                }
            }
            runCatching { scanner.startScan(callback) }
            delay(durationMs)
            runCatching { scanner.stopScan(callback) }
            found.values.toList()
        }
}
