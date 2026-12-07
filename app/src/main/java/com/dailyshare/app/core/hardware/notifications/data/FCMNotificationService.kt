package com.dailyshare.app.core.hardware.notifications.data

import com.dailyshare.app.core.hardware.notifications.domain.FcmTokenRepository
import com.dailyshare.app.core.navigation.Screen
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FCMNotificationService : FirebaseMessagingService() {

    @Inject
    lateinit var fcmTokenRepository: FcmTokenRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        serviceScope.launch {
            fcmTokenRepository.registerToken(token)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "DailyShare"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: ""
        val id = message.messageId ?: System.currentTimeMillis().toString()
        val targetRoute = resolveTargetRoute(message.data)

        ReminderNotifications.showPush(
            context = applicationContext,
            id = id,
            title = title,
            body = body,
            targetRoute = targetRoute
        )
    }

    private fun resolveTargetRoute(data: Map<String, String>): String =
        ReminderNotifications.routeForPushData(data) ?: Screen.Timeline.route

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
