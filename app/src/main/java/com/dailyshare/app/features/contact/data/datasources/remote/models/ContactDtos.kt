package com.dailyshare.app.features.contact.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class ContactRequestDto(
    val name: String,
    val email: String,
    val subject: String,
    val message: String
)

@Serializable
data class ContactResponseDto(
    val id: String,
    val status: String
)
