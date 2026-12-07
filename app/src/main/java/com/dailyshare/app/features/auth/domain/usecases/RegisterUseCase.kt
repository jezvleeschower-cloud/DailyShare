package com.dailyshare.app.features.auth.domain.usecases

import com.dailyshare.app.features.auth.domain.entities.UserSession
import com.dailyshare.app.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        displayName: String,
        email: String,
        password: String,
        acceptedTerms: Boolean,
        role: String = "member"
    ): Result<UserSession> {
        val trimmedName = displayName.trim()
        val trimmedEmail = email.trim()

        if (trimmedName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Full name is required."))
        }
        if (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.length < 8 || password.none { it.isDigit() }) {
            return Result.failure(
                IllegalArgumentException("Password must be at least 8 characters and include one number.")
            )
        }
        if (!acceptedTerms) {
            return Result.failure(IllegalArgumentException("You must accept the Terms and Privacy Policy."))
        }
        return repository.register(trimmedEmail, password, trimmedName, role)
    }
}
