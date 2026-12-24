package com.example.remotecamera

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class CameraWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { updateWidget(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_STOP) {
            context.stopService(Intent(context, CaptureService::class.java))
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, CameraWidgetProvider::class.java)
            )
            ids.forEach { updateWidget(context, manager, it) }
        }
    }

    companion object {
        const val ACTION_STOP = "com.example.remotecamera.WIDGET_STOP"

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.camera_widget)

            val startIntent = Intent(context, CameraActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(CameraActivity.EXTRA_START_SERVICE, true)
                putExtra(CameraActivity.EXTRA_AUTO_CAPTURE, true)
            }
            val startPendingIntent = PendingIntent.getActivity(
                context, 4201, startIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_start, startPendingIntent)

            val stopIntent = Intent(context, CameraWidgetProvider::class.java).apply {
                action = ACTION_STOP
            }
            val stopPendingIntent = PendingIntent.getBroadcast(
                context, 4202, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_stop, stopPendingIntent)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
