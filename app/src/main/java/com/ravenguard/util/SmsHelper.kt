package com.ravenguard.util

import android.telephony.SmsManager
import com.ravenguard.data.local.ContactEntity

object SmsHelper {
    private var lastSendAt = 0L

    fun sendEmergency(contactList: List<ContactEntity>, lat: Double, lng: Double) {
        val now = System.currentTimeMillis()
        if (now - lastSendAt < 30_000L) return
        lastSendAt = now
        val maps = "https://maps.google.com/?q=$lat,$lng"
        contactList.forEach {
            SmsManager.getDefault().sendTextMessage(
                it.phoneNumber,
                null,
                if (it.message.isNotBlank()) it.message else "Emergency! I need help.\nMy location: $maps",
                null,
                null
            )
        }
    }
}
