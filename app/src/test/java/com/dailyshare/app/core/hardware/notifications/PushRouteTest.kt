package com.dailyshare.app.core.hardware.notifications

import com.dailyshare.app.core.hardware.notifications.data.ReminderNotifications
import com.dailyshare.app.core.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PushRouteTest {
    @Test
    fun `push data opens the right screen`() {
        assertEquals(Screen.EntryDetail.createRoute("e1"), ReminderNotifications.routeForPushData(mapOf("entry_id" to "e1")))
        assertEquals(Screen.FamilyHub.route, ReminderNotifications.routeForPushData(mapOf("task_id" to "t1")))
        assertEquals(Screen.FamilyHub.route, ReminderNotifications.routeForPushData(mapOf("family_id" to "f1")))
        assertNull(ReminderNotifications.routeForPushData(mapOf("entry_id" to "  ")))
        assertNull(ReminderNotifications.routeForPushData(emptyMap()))
    }
}
