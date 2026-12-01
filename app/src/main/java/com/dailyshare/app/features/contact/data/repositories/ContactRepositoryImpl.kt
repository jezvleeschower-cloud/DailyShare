package com.dailyshare.app.features.contact.data.repositories

import com.dailyshare.app.features.contact.data.datasources.remote.api.ContactApi
import com.dailyshare.app.features.contact.data.datasources.remote.models.ContactRequestDto
import com.dailyshare.app.features.contact.domain.repositories.ContactRepository
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
    private val api: ContactApi
) : ContactRepository {
    override suspend fun sendContact(
        name: String,
        email: String,
        subject: String,
        message: String
    ): Result<Unit> = runCatching {
        api.sendContact(ContactRequestDto(name, email, subject, message))
    }
}
