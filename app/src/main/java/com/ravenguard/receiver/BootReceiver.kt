package com.ravenguard.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ravenguard.service.BleForegroundService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (Intent.ACTION_BOOT_COMPLETED == intent?.action) {
            val prefs = context.getSharedPreferences("ravenguard_prefs", Context.MODE_PRIVATE)
            val mac = prefs.getString("saved_mac", null) ?: return
            context.startForegroundService(Intent(context, BleForegroundService::class.java).putExtra(BleForegroundService.EXTRA_MAC, mac))
        }
    }
}
