package com.dailyshare.app.core.navigation

import androidx.lifecycle.ViewModel
import com.dailyshare.app.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject

@HiltViewModel
class AppSessionViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {
    val startDestination: String =
        if (sessionManager.isLoggedIn()) Screen.Timeline.route else Screen.Welcome.route

    val unauthorizedEvents: SharedFlow<Unit> = sessionManager.unauthorizedEvents
}
