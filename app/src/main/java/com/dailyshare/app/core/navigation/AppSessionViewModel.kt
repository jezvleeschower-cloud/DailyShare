package com.dailyshare.app.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.core.hardware.notifications.domain.usecases.SyncFcmTokenUseCase
import com.dailyshare.app.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppSessionViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val syncFcmToken: SyncFcmTokenUseCase
) : ViewModel() {
    val startDestination: String =
        if (sessionManager.isLoggedIn()) {
            destinationForRole(sessionManager.getRole())
        } else {
            Screen.Welcome.route
        }

    val unauthorizedEvents: SharedFlow<Unit> = sessionManager.unauthorizedEvents

    init {
        viewModelScope.launch {
            syncFcmToken()
        }
    }

    companion object {
        fun destinationForRole(role: String?): String =
            if (role.equals("leader", ignoreCase = true) || role.equals("FAMILY_ADMIN", ignoreCase = true)) {
                Screen.FamilyGroup.route
            } else {
                Screen.Timeline.route
            }
    }
}
