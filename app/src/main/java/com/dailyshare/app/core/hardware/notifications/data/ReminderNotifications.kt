package com.dailyshare.app.core.hardware.notifications.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.dailyshare.app.MainActivity

object ReminderNotifications {
    private const val CHANNEL_ID = "reminders"
    private const val PUSH_CHANNEL_ID = "family_updates"
    const val EXTRA_TARGET_ROUTE = "extra_target_route"

    fun show(context: Context, id: String, title: String) {
        displayNotification(
            context = context,
            channelId = CHANNEL_ID,
            channelName = "Recordatorios",
            id = id,
            title = title.ifBlank { "Recordatorio de DailyShare" },
            body = null,
            targetRoute = null,
        )
    }

    fun showPush(
        context: Context,
        id: String,
        title: String,
        body: String,
        targetRoute: String? = null
    ) {
        displayNotification(
            context = context,
            channelId = PUSH_CHANNEL_ID,
            channelName = "Novedades familiares",
            id = id,
            title = title.ifBlank { "DailyShare" },
            body = body.ifBlank { null },
            targetRoute = targetRoute,
        )
    }

    @SuppressLint("MissingPermission")
    private fun displayNotification(
        context: Context,
        channelId: String,
        channelName: String,
        id: String,
        title: String,
        body: String?,
        targetRoute: String?,
    ) {
        ensureChannel(context, channelId, channelName)
        // Android 13+ drops notifications silently without this permission.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!targetRoute.isNullOrBlank()) {
                putExtra(EXTRA_TARGET_ROUTE, targetRoute)
            }
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            id.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        if (body != null) {
            builder.setContentText(body)
        }

        NotificationManagerCompat.from(context).notify(id.hashCode(), builder.build())
    }

    private fun ensureChannel(context: Context, channelId: String, channelName: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            channelId,
            channelName,
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
}
