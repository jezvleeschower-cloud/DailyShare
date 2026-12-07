package com.dailyshare.app.notifications

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dailyshare.app.core.hardware.notifications.data.NotificationRepositoryImpl
import com.dailyshare.app.core.hardware.notifications.data.ReminderNotifications
import com.dailyshare.app.core.hardware.notifications.data.ReminderReceiver
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Runs on a device/emulator and checks that notifications really get posted. */
@RunWith(AndroidJUnit4::class)
class NotificationsInstrumentedTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val manager = context.getSystemService(NotificationManager::class.java)

    @Before
    fun grantPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            InstrumentationRegistry.getInstrumentation().uiAutomation
                .grantRuntimePermission(context.packageName, "android.permission.POST_NOTIFICATIONS")
        }
        manager.cancelAll()
    }

    private fun waitForNotification(id: String) =
        (0 until 20).firstNotNullOfOrNull {
            manager.activeNotifications.firstOrNull { it.id == id.hashCode() }
                ?: run { Thread.sleep(150); null }
        }

    @Test
    fun channelsExistAtStartup() {
        assertNotNull(manager.getNotificationChannel("reminders"))
        assertNotNull(manager.getNotificationChannel(ReminderNotifications.PUSH_CHANNEL_ID))
    }

    @Test
    fun reminderNotificationIsPosted() {
        ReminderNotifications.show(context, "test-reminder", "Tomar agua")
        val posted = waitForNotification("test-reminder")
        assertNotNull("No se publicó la notificación del recordatorio", posted)
        assertEquals("reminders", posted!!.notification.channelId)
    }

    @Test
    fun pushNotificationIsPosted() {
        ReminderNotifications.showPush(context, "test-push", "Elena publicó", "Nueva foto", null)
        val posted = waitForNotification("test-push")
        assertNotNull("No se publicó la notificación push", posted)
        assertEquals(ReminderNotifications.PUSH_CHANNEL_ID, posted!!.notification.channelId)
    }

    @Test
    fun alarmReceiverPostsTheReminder() {
        // What AlarmManager delivers when the reminder time arrives.
        context.sendBroadcast(
            Intent(context, ReminderReceiver::class.java)
                .putExtra(ReminderReceiver.EXTRA_ID, "test-alarm")
                .putExtra(ReminderReceiver.EXTRA_TITLE, "Llamar a mamá")
        )
        assertNotNull("El receptor de la alarma no mostró la notificación", waitForNotification("test-alarm"))
    }

    @Test
    fun scheduleAndCancelReminder() = runBlocking {
        val repo = NotificationRepositoryImpl(context)
        assertTrue(repo.scheduleReminder("test-schedule", "Prueba", "23:59").isSuccess)
        assertTrue(repo.cancelReminder("test-schedule").isSuccess)
    }
}
