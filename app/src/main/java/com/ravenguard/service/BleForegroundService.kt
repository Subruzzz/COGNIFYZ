package com.ravenguard.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.ravenguard.MainActivity
import com.ravenguard.R
import com.ravenguard.RavenGuardApp
import com.ravenguard.ble.BleManager
import com.ravenguard.util.LocationHelper
import com.ravenguard.util.SmsHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

class BleForegroundService : Service() {
    private val serviceJob = Job()
    private val scope = CoroutineScope(Dispatchers.IO + serviceJob)
    private lateinit var bleManager: BleManager

    override fun onCreate() {
        super.onCreate()
        bleManager = BleManager(this)
        startForeground(7, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val mac = intent?.getStringExtra(EXTRA_MAC) ?: return START_STICKY
        bleManager.connectToDevice(mac)
        scope.launch {
            while (true) {
                if (bleManager.connectionState.value != "Connected") {
                    bleManager.autoReconnect(mac)
                    postAlert("Wearable disconnected", "Trying to reconnect...")
                }
                bleManager.monitorRssi()
                bleManager.readBattery()

                if (bleManager.batteryLevel.value in 1..19) {
                    postAlert("RavenGuard battery low", "Recharge wearable")
                }
                if (bleManager.panicSignal.value) {
                    handlePanic()
                    bleManager.panicSignal.value = false
                }
                delay(5_000)
            }
        }
        return START_STICKY
    }

    private suspend fun handlePanic() {
        val (lat, lng) = LocationHelper.getLastLocation(this)
        val contacts = (application as RavenGuardApp).db.contactDao().getAllContacts()
        val cached = contacts.first()
        SmsHelper.sendEmergency(cached, lat, lng)
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 1200, 400), 0))
        MediaPlayer.create(this, R.raw.alert_siren).start()
        postAlert("EMERGENCY ALERT SENT", "Sharing your location with trusted contacts")
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceJob.cancel()
        super.onDestroy()
    }

    private fun buildNotification(): Notification {
        val channelId = "ravenguard_active"
        ensureChannel(channelId)
        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_stat_shield)
            .setContentTitle("RavenGuard Active")
            .setContentText("Monitoring wearable device")
            .setOngoing(true)
            .build()
    }

    private fun postAlert(title: String, text: String) {
        val id = "ravenguard_alerts"
        ensureChannel(id)
        val pi = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(this, id)
            .setSmallIcon(R.drawable.ic_stat_shield)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify((0..9999).random(), n)
    }

    private fun ensureChannel(id: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(NotificationChannel(id, id, NotificationManager.IMPORTANCE_HIGH))
        }
    }

    companion object {
        const val EXTRA_MAC = "extra_mac"
    }
}
