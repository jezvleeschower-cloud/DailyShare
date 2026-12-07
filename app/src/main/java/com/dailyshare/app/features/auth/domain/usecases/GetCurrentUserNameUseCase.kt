package com.dailyshare.app.features.auth.domain.usecases

import com.dailyshare.app.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class GetCurrentUserNameUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    operator fun invoke(): String =
        repository.currentDisplayName()?.trim().orEmpty().ifBlank { "Tú" }
}
