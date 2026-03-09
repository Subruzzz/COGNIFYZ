package com.ravenguard.util

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object LocationHelper {
    @SuppressLint("MissingPermission")
    suspend fun getLastLocation(context: Context): Pair<Double, Double> = suspendCancellableCoroutine { cont ->
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) cont.resume(loc.latitude to loc.longitude) else cont.resume(0.0 to 0.0)
        }.addOnFailureListener { cont.resume(0.0 to 0.0) }
    }
}
