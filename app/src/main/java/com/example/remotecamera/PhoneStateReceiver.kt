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

        // Android/통신사/권한 정책에 따라 번호가 null일 수 있습니다.
        val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)
        val allowedNumber = context.getSharedPreferences(
            MainActivity.PREFS, Context.MODE_PRIVATE
        ).getString(MainActivity.KEY_ALLOWED_NUMBER, null)

        if (allowedNumber.isNullOrBlank() || incomingNumber.isNullOrBlank()) return

        val incoming = incomingNumber.filter { it.isDigit() }
        val allowed = allowedNumber.filter { it.isDigit() }

        if (incoming.isNotEmpty() && incoming == allowed) {
            showCaptureNotification(context)
        }
    }
}
