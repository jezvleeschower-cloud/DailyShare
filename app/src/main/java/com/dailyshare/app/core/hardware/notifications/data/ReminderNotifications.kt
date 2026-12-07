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
import com.dailyshare.app.core.navigation.Screen

object ReminderNotifications {
    private const val CHANNEL_ID = "reminders"
    private const val CHANNEL_NAME = "Recordatorios"
    // Must match default_notification_channel_id in the manifest (used by FCM in background).
    const val PUSH_CHANNEL_ID = "family_updates"
    private const val PUSH_CHANNEL_NAME = "Novedades familiares"
    const val EXTRA_TARGET_ROUTE = "extra_target_route"

    /**
     * Creates both channels at app start. Before, they were only created when the first
     * notification was shown, so background FCM pushes fell into a generic "Misc" channel.
     */
    fun createChannels(context: Context) {
        ensureChannel(context, CHANNEL_ID, CHANNEL_NAME)
        ensureChannel(context, PUSH_CHANNEL_ID, PUSH_CHANNEL_NAME)
    }

    /** Screen a push should open, from its data payload (entry_id / task_id / family_id). */
    fun routeForPushData(data: Map<String, String?>): String? {
        val entryId = data["entry_id"]
        if (!entryId.isNullOrBlank()) return Screen.EntryDetail.createRoute(entryId)
        if (!data["task_id"].isNullOrBlank() || !data["family_id"].isNullOrBlank()) return Screen.FamilyHub.route
        return null
    }

    fun show(context: Context, id: String, title: String) {
        displayNotification(
            context = context,
            channelId = CHANNEL_ID,
            channelName = CHANNEL_NAME,
            id = id,
            title = title.ifBlank { "Recordatorio de DailyShare" },
            body = "Toca para ver tu recordatorio",
            // The reminder id is the entry id: tapping opens that post.
            targetRoute = Screen.EntryDetail.createRoute(id),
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
            channelName = PUSH_CHANNEL_NAME,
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
