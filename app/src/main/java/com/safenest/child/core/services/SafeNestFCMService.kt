package com.safenest.child.core.services
import android.app.Service
import android.content.Intent
import android.os.IBinder
class SafeNestFCMService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
}
