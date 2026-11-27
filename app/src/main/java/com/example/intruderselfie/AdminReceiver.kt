package com.example.intruderselfie

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class AdminReceiver : DeviceAdminReceiver() {
    // Called by Android each time a wrong PIN/pattern/password is entered.
    override fun onPasswordFailed(context: Context, intent: Intent) {
        try {
            ContextCompat.startForegroundService(context, Intent(context, CaptureService::class.java))
        } catch (e: Exception) {
            android.util.Log.e("IntruderSelfie", "Could not start capture", e)
        }
    }
}
