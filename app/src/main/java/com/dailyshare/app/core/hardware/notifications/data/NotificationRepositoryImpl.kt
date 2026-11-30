package com.dailyshare.app.core.hardware.notifications.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.dailyshare.app.core.hardware.notifications.domain.NotificationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class NotificationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : NotificationRepository {

    private val alarmManager: AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    // notifyTime is an ISO local time ("20:00" or "20:00:00"). If that time already
    // passed today, the reminder fires tomorrow. It is inexact on purpose: exact alarms
    // need a special permission on Android 12+.
    override suspend fun scheduleReminder(id: String, title: String, notifyTime: String): Result<Unit> =
        safeCall {
            val now = ZonedDateTime.now()
            var trigger = LocalDate.now().atTime(LocalTime.parse(notifyTime)).atZone(ZoneId.systemDefault())
            if (!trigger.isAfter(now)) trigger = trigger.plusDays(1)

            val pendingIntent = buildPendingIntent(id, title, PendingIntent.FLAG_UPDATE_CURRENT)
                ?: error("Could not create the reminder intent")
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                trigger.toInstant().toEpochMilli(),
                pendingIntent,
            )
        }

    override suspend fun cancelReminder(id: String): Result<Unit> = safeCall {
        buildPendingIntent(id, null, PendingIntent.FLAG_NO_CREATE)?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    // The request code identifies the alarm; extras don't take part in PendingIntent matching.
    private fun buildPendingIntent(id: String, title: String?, flags: Int): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_ID, id)
            title?.let { putExtra(ReminderReceiver.EXTRA_TITLE, it) }
        }
        return PendingIntent.getBroadcast(context, id.hashCode(), intent, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    // runCatching would swallow CancellationException and break coroutine cancellation.
    private inline fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
