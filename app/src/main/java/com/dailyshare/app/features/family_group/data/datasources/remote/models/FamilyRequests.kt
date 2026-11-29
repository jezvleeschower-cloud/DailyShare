package com.dailyshare.app.features.family_group.data.datasources.remote.models

import com.google.gson.annotations.SerializedName

data class InviteMemberRequest(
    @SerializedName("email") val email: String,
)

// Gson omits null fields, so only the provided field is sent in the PATCH.
data class UpdateMemberRequest(
    @SerializedName("is_sharing_enabled") val isSharingEnabled: Boolean? = null,
    @SerializedName("role") val role: String? = null,
)
