package com.dailyshare.app.features.onboarding.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateFamilyRequestDto(
    val name: String
)

@Serializable
data class JoinFamilyRequestDto(
    @SerialName("invite_code") val inviteCode: String
)

@Serializable
data class FamilyResponseDto(
    val id: String,
    val name: String,
    @SerialName("my_role") val myRole: String? = null,
    @SerialName("invite_code") val inviteCode: String? = null
)
