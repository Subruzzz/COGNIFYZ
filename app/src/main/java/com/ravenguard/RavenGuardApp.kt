package com.ravenguard

import android.app.Application
import com.ravenguard.data.local.AppDatabase

class RavenGuardApp : Application() {
    val db by lazy { AppDatabase.getInstance(this) }
}
