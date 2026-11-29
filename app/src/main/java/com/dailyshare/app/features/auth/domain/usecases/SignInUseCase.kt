package com.dailyshare.app.features.auth.domain.usecases

import com.dailyshare.app.features.auth.domain.entities.UserSession
import com.dailyshare.app.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<UserSession> {
        val trimmedEmail = email.trim()
        if (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password cannot be empty."))
        }
        return repository.signIn(trimmedEmail, password)
    }
}
