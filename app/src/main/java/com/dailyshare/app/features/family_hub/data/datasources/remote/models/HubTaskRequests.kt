package com.dailyshare.app.features.family_hub.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateTaskRequest(
    @SerialName("title") val title: String,
    @SerialName("assigned_to_user_id") val assignedToUserId: String,
    @SerialName("due_at") val dueAt: String? = null,
)

// Json { explicitNulls = false } omits null fields, so only the provided field is sent in PATCH.
@Serializable
data class UpdateTaskRequest(
    @SerialName("is_completed") val isCompleted: Boolean? = null,
    @SerialName("assigned_to_user_id") val assignedToUserId: String? = null,
)
