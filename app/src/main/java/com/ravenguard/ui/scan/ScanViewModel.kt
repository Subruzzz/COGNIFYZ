package com.ravenguard.ui.scan

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ravenguard.ble.BleManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class ScanViewModel(application: Application) : AndroidViewModel(application) {
    val bleManager = BleManager(application)
    val devices = bleManager.scanResults.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun startScan() = bleManager.startScan()

    fun saveMac(mac: String) {
        getApplication<Application>().getSharedPreferences("ravenguard_prefs", Context.MODE_PRIVATE)
            .edit().putString("saved_mac", mac).putBoolean("auto_reconnect", true).apply()
    }
}
