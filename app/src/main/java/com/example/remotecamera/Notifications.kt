package com.example.remotecamera

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

const val CHANNEL_ID = "remote_capture_requests"
const val NOTIFICATION_ID = 4101

fun createNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "촬영 요청",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "등록된 번호에서 전화가 왔을 때 촬영 요청을 알립니다."
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }
}

fun showCaptureNotification(context: Context) {
    createNotificationChannel(context)

    val openCamera = Intent(context, CameraActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("from_call_request", true)
    }
    val pendingIntent = PendingIntent.getActivity(
        context,
        4101,
        openCamera,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_menu_camera)
        .setContentTitle("촬영 요청")
        .setContentText("등록된 번호에서 전화가 왔습니다. 눌러서 촬영을 확인하세요.")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()

    NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
}
