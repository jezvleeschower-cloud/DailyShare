package com.dailyshare.app.features.contact.domain.repositories

interface ContactRepository {
    suspend fun sendContact(
        name: String,
        email: String,
        subject: String,
        message: String
    ): Result<Unit>
}
