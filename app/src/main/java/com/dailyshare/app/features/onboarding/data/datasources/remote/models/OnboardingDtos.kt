package com.dailyshare.app.features.onboarding.data.datasources.remote.models

import com.google.gson.annotations.SerializedName

data class CreateFamilyRequestDto(
    val name: String
)

data class JoinFamilyRequestDto(
    @SerializedName("invite_code") val inviteCode: String
)

data class FamilyResponseDto(
    val id: String,
    val name: String,
    @SerializedName("my_role") val myRole: String? = null,
    @SerializedName("invite_code") val inviteCode: String? = null
)
