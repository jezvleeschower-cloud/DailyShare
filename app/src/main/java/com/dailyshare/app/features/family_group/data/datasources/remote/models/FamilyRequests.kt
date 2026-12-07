package com.dailyshare.app.features.family_group.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InviteMemberRequest(
    @SerialName("email") val email: String,
)

// Json { explicitNulls = false } omits null fields, so only the provided field is sent in PATCH.
@Serializable
data class UpdateMemberRequest(
    @SerialName("is_sharing_enabled") val isSharingEnabled: Boolean? = null,
    @SerialName("role") val role: String? = null,
)
