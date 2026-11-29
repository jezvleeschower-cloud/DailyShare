package com.dailyshare.app.features.family_group.data.datasources.remote.models

import com.google.gson.annotations.SerializedName

data class FamilyDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("my_role") val myRole: String,
    @SerializedName("members") val members: List<FamilyMemberDto>,
)

data class FamilyMemberDto(
    @SerializedName("user_id") val userId: String,
    @SerializedName("display_name") val displayName: String,
    @SerializedName("role") val role: String,
    @SerializedName("pending_tasks_count") val pendingTasksCount: Int,
    @SerializedName("is_sharing_enabled") val isSharingEnabled: Boolean,
)
