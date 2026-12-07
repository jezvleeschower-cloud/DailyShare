package com.dailyshare.app.features.auth.domain.usecases

import com.dailyshare.app.core.hardware.notifications.domain.usecases.UnregisterFcmTokenUseCase
import com.dailyshare.app.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val unregisterFcmToken: UnregisterFcmTokenUseCase
) {
    suspend operator fun invoke() {
        unregisterFcmToken()
        repository.logout()
    }
}
