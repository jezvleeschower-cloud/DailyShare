package com.dailyshare.app.features.contact.domain.usecases

import com.dailyshare.app.features.contact.domain.repositories.ContactRepository
import javax.inject.Inject

class SendContactUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        subject: String,
        message: String
    ): Result<Unit> {
        if (name.trim().isEmpty()) {
            return Result.failure(IllegalArgumentException("Name is required."))
        }
        if (!email.contains("@") || !email.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid email."))
        }
        if (subject.trim().isEmpty() || message.trim().length < 5) {
            return Result.failure(IllegalArgumentException("Subject and message are required."))
        }
        return repository.sendContact(name.trim(), email.trim(), subject.trim(), message.trim())
    }
}
