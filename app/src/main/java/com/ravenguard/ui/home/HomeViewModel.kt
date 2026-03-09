package com.ravenguard.ui.home

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ravenguard.ble.BleManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val ble = BleManager(application)
    private val prefs = application.getSharedPreferences("ravenguard_prefs", Context.MODE_PRIVATE)

    val connectionState = ble.connectionState.stateIn(viewModelScope, SharingStarted.Eagerly, "Disconnected")
    val batteryLevel = ble.batteryLevel.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val rssi = ble.lastRssi.stateIn(viewModelScope, SharingStarted.Eagerly, -120)
    val distance = rssi.map { calculateDistance(-59, it, 2.0) }.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    init {
        prefs.getString("saved_mac", null)?.let { ble.connectToDevice(it) }
    }

    fun sendStartBuzzer() = ble.sendCommand("START_BUZZER")
    fun sendStopBuzzer() = ble.sendCommand("STOP_BUZZER")
    fun stopPanic() = ble.sendCommand("STOP_PANIC")

    private fun calculateDistance(txPower: Int, rssi: Int, n: Double): Double {
        return Math.pow(10.0, ((txPower - rssi) / (10 * n)))
    }
}
