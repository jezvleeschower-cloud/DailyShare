package com.dailyshare.app.features.family_group.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FamilyDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("my_role") val myRole: String,
    @SerialName("invite_code") val inviteCode: String? = null,
    @SerialName("members") val members: List<FamilyMemberDto> = emptyList(),
)

@Serializable
data class FamilyMemberDto(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("role") val role: String,
    @SerialName("pending_tasks_count") val pendingTasksCount: Int = 0,
    @SerialName("is_sharing_enabled") val isSharingEnabled: Boolean = true,
)
