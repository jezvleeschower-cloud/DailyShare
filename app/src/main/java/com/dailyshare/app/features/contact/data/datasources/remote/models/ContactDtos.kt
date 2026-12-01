package com.dailyshare.app.features.contact.data.datasources.remote.models

data class ContactRequestDto(
    val name: String,
    val email: String,
    val subject: String,
    val message: String
)

data class ContactResponseDto(
    val id: String,
    val status: String
)
