package com.dailyshare.app.features.family_group.data.datasources.remote.models

import com.google.gson.annotations.SerializedName

// GET /users/me is documented only as "profile and associated families".
// The "families" shape is an assumption: confirm it with the backend.
data class MeDto(
    @SerializedName("families") val families: List<MeFamilyDto>?,
)

data class MeFamilyDto(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?,
)
