package com.ravenguard.ble

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class BleManager(private val context: Context) {
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    private val scanner: BluetoothLeScanner? get() = bluetoothAdapter?.bluetoothLeScanner

    private var gatt: BluetoothGatt? = null

    private val _scanResults = MutableStateFlow<List<ScanResult>>(emptyList())
    val scanResults: StateFlow<List<ScanResult>> = _scanResults

    val connectionState = MutableStateFlow("Disconnected")
    val batteryLevel = MutableStateFlow(0)
    val lastRssi = MutableStateFlow(-120)
    val panicSignal = MutableStateFlow(false)

    val serviceUuid: UUID = UUID.fromString("0000ffe0-0000-1000-8000-00805f9b34fb")
    val commandCharUuid: UUID = UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb")

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (!hasBlePermission()) return
        val devices = mutableListOf<ScanResult>()
        scanner?.startScan(object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                if (devices.none { it.device.address == result.device.address }) {
                    devices.add(result)
                    _scanResults.value = devices
                }
            }
        })
    }

    @SuppressLint("MissingPermission")
    fun connectToDevice(mac: String) {
        if (!hasBlePermission()) return
        val device = bluetoothAdapter?.getRemoteDevice(mac) ?: return
        gatt = device.connectGatt(context, false, callback)
    }

    fun autoReconnect(mac: String) = connectToDevice(mac)

    @SuppressLint("MissingPermission")
    fun sendCommand(command: String) {
        val characteristic = gatt?.getService(serviceUuid)?.getCharacteristic(commandCharUuid) ?: return
        characteristic.value = command.toByteArray()
        gatt?.writeCharacteristic(characteristic)
    }

    fun readBattery() = sendCommand("GET_BATTERY")

    fun monitorRssi() {
        gatt?.readRemoteRssi()
    }

    private fun hasBlePermission(): Boolean {
        return ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
    }

    private val callback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            connectionState.value = if (newState == BluetoothProfile.STATE_CONNECTED) "Connected" else "Disconnected"
            if (newState == BluetoothProfile.STATE_CONNECTED) gatt.discoverServices()
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            val ch = gatt.getService(serviceUuid)?.getCharacteristic(commandCharUuid) ?: return
            gatt.setCharacteristicNotification(ch, true)
            val descriptor = ch.getDescriptor(UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"))
            descriptor?.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            descriptor?.let { gatt.writeDescriptor(it) }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            val payload = characteristic.value.decodeToString()
            when {
                payload.startsWith("BATTERY:") -> batteryLevel.value = payload.removePrefix("BATTERY:").trim().toIntOrNull() ?: 0
                payload.contains("PANIC_TRIGGERED") -> panicSignal.value = true
            }
        }

        override fun onReadRemoteRssi(gatt: BluetoothGatt, rssi: Int, status: Int) {
            lastRssi.value = rssi
        }
    }
}
