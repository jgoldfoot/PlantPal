package com.plantpal.app.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.*

data class MiFloraDevice(
    val name: String?,
    val macAddress: String,
    val rssi: Int
)

data class MiFloraReading(
    val temperature: Float,
    val lightLux: Int,
    val soilMoisture: Int,
    val soilConductivity: Int,
    val batteryLevel: Int? = null
)

@SuppressLint("MissingPermission")
class MiFloraService(private val context: Context) {

    companion object {
        private const val TAG = "MiFloraService"

        // Xiaomi Mi Flora GATT UUIDs
        private val SERVICE_UUID = UUID.fromString("00001204-0000-1000-8000-00805f9b34fb")
        private val DATA_CHARACTERISTIC_UUID = UUID.fromString("00001a01-0000-1000-8000-00805f9b34fb")
        private val FIRMWARE_CHARACTERISTIC_UUID = UUID.fromString("00001a02-0000-1000-8000-00805f9b34fb")
        private val REALTIME_META_VALUE_CHARACTERISTIC_UUID = UUID.fromString("00001a00-0000-1000-8000-00805f9b34fb")

        // Battery service
        private val BATTERY_SERVICE_UUID = UUID.fromString("00001800-0000-1000-8000-00805f9b34fb")
        private val BATTERY_CHARACTERISTIC_UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb")

        // Command to enable real-time data mode
        private val REALTIME_META_VALUE = byteArrayOf(0xA0.toByte(), 0x1F)
    }

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    private val bluetoothLeScanner: BluetoothLeScanner? = bluetoothAdapter?.bluetoothLeScanner

    private val _discoveredDevices = MutableStateFlow<List<MiFloraDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<MiFloraDevice>> = _discoveredDevices

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning

    private var bluetoothGatt: BluetoothGatt? = null

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val deviceName = device.name ?: "Unknown"

            // Filter for Mi Flora devices (they typically have "Flower care" or "Flower mate" in the name)
            if (deviceName.contains("Flower", ignoreCase = true) ||
                deviceName.contains("Flora", ignoreCase = true)) {

                val miFloraDevice = MiFloraDevice(
                    name = deviceName,
                    macAddress = device.address,
                    rssi = result.rssi
                )

                val currentDevices = _discoveredDevices.value.toMutableList()
                if (!currentDevices.any { it.macAddress == miFloraDevice.macAddress }) {
                    currentDevices.add(miFloraDevice)
                    _discoveredDevices.value = currentDevices
                }
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "BLE scan failed with error: $errorCode")
            _isScanning.value = false
        }
    }

    fun startScanning() {
        if (bluetoothAdapter == null || bluetoothLeScanner == null) {
            Log.e(TAG, "Bluetooth not available")
            return
        }

        if (_isScanning.value) {
            Log.d(TAG, "Already scanning")
            return
        }

        _discoveredDevices.value = emptyList()

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        bluetoothLeScanner.startScan(null, settings, scanCallback)
        _isScanning.value = true

        Log.d(TAG, "Started BLE scanning")
    }

    fun stopScanning() {
        if (bluetoothLeScanner == null || !_isScanning.value) {
            return
        }

        bluetoothLeScanner.stopScan(scanCallback)
        _isScanning.value = false
        Log.d(TAG, "Stopped BLE scanning")
    }

    suspend fun readSensorData(macAddress: String): Result<MiFloraReading> {
        return try {
            val device = bluetoothAdapter?.getRemoteDevice(macAddress)
                ?: return Result.failure(Exception("Device not found"))

            var reading: MiFloraReading? = null
            var error: Exception? = null

            val gattCallback = object : BluetoothGattCallback() {
                override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                    when (newState) {
                        BluetoothProfile.STATE_CONNECTED -> {
                            Log.d(TAG, "Connected to GATT server")
                            gatt.discoverServices()
                        }
                        BluetoothProfile.STATE_DISCONNECTED -> {
                            Log.d(TAG, "Disconnected from GATT server")
                        }
                    }
                }

                override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                    if (status == BluetoothGatt.GATT_SUCCESS) {
                        // Enable realtime mode first
                        val service = gatt.getService(SERVICE_UUID)
                        val realtimeChar = service?.getCharacteristic(REALTIME_META_VALUE_CHARACTERISTIC_UUID)
                        realtimeChar?.let {
                            it.value = REALTIME_META_VALUE
                            gatt.writeCharacteristic(it)
                        }
                    }
                }

                override fun onCharacteristicWrite(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
                    if (status == BluetoothGatt.GATT_SUCCESS) {
                        // Now read the sensor data
                        val service = gatt.getService(SERVICE_UUID)
                        val dataChar = service?.getCharacteristic(DATA_CHARACTERISTIC_UUID)
                        dataChar?.let {
                            gatt.readCharacteristic(it)
                        }
                    }
                }

                override fun onCharacteristicRead(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
                    if (status == BluetoothGatt.GATT_SUCCESS) {
                        try {
                            reading = parseSensorData(characteristic.value)
                        } catch (e: Exception) {
                            error = e
                        } finally {
                            gatt.disconnect()
                            gatt.close()
                        }
                    }
                }
            }

            bluetoothGatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            } else {
                device.connectGatt(context, false, gattCallback)
            }

            // In a real implementation, you'd use coroutines with suspendCancellableCoroutine
            // For now, this is a simplified version
            Thread.sleep(5000) // Wait for operations to complete

            reading?.let { Result.success(it) }
                ?: error?.let { Result.failure(it) }
                ?: Result.failure(Exception("Failed to read sensor data"))

        } catch (e: Exception) {
            Log.e(TAG, "Error reading sensor data", e)
            Result.failure(e)
        }
    }

    private fun parseSensorData(data: ByteArray): MiFloraReading {
        // Mi Flora data format (9 bytes):
        // Bytes 0-1: Temperature (little-endian, divided by 10)
        // Bytes 2: Unknown
        // Bytes 3-6: Light (little-endian, in lux)
        // Bytes 7: Soil moisture (percentage)
        // Bytes 8-9: Soil conductivity (little-endian, µS/cm)

        if (data.size < 7) {
            throw IllegalArgumentException("Invalid data length")
        }

        val temperature = ((data[1].toInt() shl 8) or (data[0].toInt() and 0xFF)) / 10.0f
        val light = ((data[4].toInt() and 0xFF shl 16) or
                (data[3].toInt() and 0xFF shl 8) or
                (data[2].toInt() and 0xFF))
        val moisture = data[7].toInt() and 0xFF
        val conductivity = ((data[9].toInt() and 0xFF shl 8) or (data[8].toInt() and 0xFF))

        return MiFloraReading(
            temperature = temperature,
            lightLux = light,
            soilMoisture = moisture,
            soilConductivity = conductivity
        )
    }

    fun disconnect() {
        bluetoothGatt?.let {
            it.disconnect()
            it.close()
        }
        bluetoothGatt = null
    }

    // Mock data for testing without physical sensor
    fun generateMockReading(): MiFloraReading {
        return MiFloraReading(
            temperature = (15.0f + Math.random() * 10).toFloat(),
            lightLux = (500 + Math.random() * 10000).toInt(),
            soilMoisture = (20 + Math.random() * 50).toInt(),
            soilConductivity = (100 + Math.random() * 1000).toInt(),
            batteryLevel = (60 + Math.random() * 40).toInt()
        )
    }
}
