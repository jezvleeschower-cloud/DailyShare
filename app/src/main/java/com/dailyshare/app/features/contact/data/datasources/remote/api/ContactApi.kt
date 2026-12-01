package com.dailyshare.app.features.contact.data.datasources.remote.api

import com.dailyshare.app.features.contact.data.datasources.remote.models.ContactRequestDto
import com.dailyshare.app.features.contact.data.datasources.remote.models.ContactResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface ContactApi {
    @POST("contact")
    suspend fun sendContact(@Body request: ContactRequestDto): ContactResponseDto
}
