package com.dailyshare.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.dailyshare.app.core.hardware.notifications.data.ReminderNotifications
import com.dailyshare.app.core.navigation.AppSessionViewModel
import com.dailyshare.app.core.navigation.MainAppScreen
import com.dailyshare.app.ui.theme.DailyShareTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val sessionViewModel: AppSessionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        forwardDeepLink(intent)
        enableEdgeToEdge()
        setContent {
            DailyShareTheme {
                MainAppScreen(sessionViewModel = sessionViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        forwardDeepLink(intent)
    }

    private fun forwardDeepLink(intent: Intent?) {
        intent ?: return
        // Our own notifications carry the route; FCM pushes shown by the system while the app
        // was in background only carry their data payload (entry_id / task_id / family_id).
        val route = intent.getStringExtra(ReminderNotifications.EXTRA_TARGET_ROUTE)
            ?: ReminderNotifications.routeForPushData(PUSH_KEYS.associateWith { intent.getStringExtra(it) })
            ?: return
        sessionViewModel.handleDeepLinkRoute(route)
        intent.removeExtra(ReminderNotifications.EXTRA_TARGET_ROUTE)
        PUSH_KEYS.forEach(intent::removeExtra)
    }

    private companion object {
        val PUSH_KEYS = listOf("entry_id", "task_id", "family_id")
    }
}
