package com.dailyshare.app.features.family_group.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MeDto(
    @SerialName("families") val families: List<MeFamilyDto>? = null,
)

@Serializable
data class MeFamilyDto(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null,
)
