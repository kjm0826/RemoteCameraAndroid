package com.example.remotecamera

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager

class PhoneStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
        if (state != TelephonyManager.EXTRA_STATE_RINGING) return

        val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)
        val prefs = context.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE)
        val allowedNumber = prefs.getString(MainActivity.KEY_ALLOWED_NUMBER, null)

        if (allowedNumber.isNullOrBlank() || incomingNumber.isNullOrBlank()) return

        val incoming = incomingNumber.filter { it.isDigit() }
        val allowed = allowedNumber.filter { it.isDigit() }
        if (incoming.isEmpty() || incoming != allowed) return

        val autoCaptureEnabled = prefs.getBoolean(MainActivity.KEY_AUTO_CAPTURE_ENABLED, false)
        if (autoCaptureEnabled && MainActivity.isVisibleToUser) {
            val cameraIntent = Intent(context, CameraActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(CameraActivity.EXTRA_AUTO_CAPTURE, true)
            }
            try {
                context.startActivity(cameraIntent)
                return
            } catch (_: Exception) {
                // If Android blocks activity launch, fall back to the user-visible notification.
            }
        }

        showCaptureNotification(context)
    }
}
