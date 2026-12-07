package com.dailyshare.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailyshare.app.core.hardware.notifications.data.ReminderNotifications
import com.dailyshare.app.core.navigation.MainAppScreen
import com.dailyshare.app.ui.theme.DailyShareTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val pendingDeepLinkRoute = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        extractDeepLink(intent)
        enableEdgeToEdge()
        setContent {
            val deepLinkRoute by pendingDeepLinkRoute.collectAsStateWithLifecycle()
            DailyShareTheme {
                MainAppScreen(
                    deepLinkRoute = deepLinkRoute,
                    onDeepLinkConsumed = { pendingDeepLinkRoute.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDeepLink(intent)
    }

    private fun extractDeepLink(intent: Intent?) {
        val route = intent?.getStringExtra(ReminderNotifications.EXTRA_TARGET_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingDeepLinkRoute.value = route
            intent.removeExtra(ReminderNotifications.EXTRA_TARGET_ROUTE)
        }
    }
}
