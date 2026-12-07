package com.dailyshare.app.core.hardware.notifications.domain.usecases

import com.dailyshare.app.core.hardware.notifications.domain.FcmTokenRepository
import javax.inject.Inject

class UnregisterFcmTokenUseCase @Inject constructor(
    private val repository: FcmTokenRepository
) {
    suspend operator fun invoke() = repository.unregisterCurrentToken()
}
