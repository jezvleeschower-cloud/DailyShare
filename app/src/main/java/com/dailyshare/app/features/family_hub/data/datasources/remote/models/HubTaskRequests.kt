package com.dailyshare.app.features.family_hub.data.datasources.remote.models

import com.google.gson.annotations.SerializedName

data class CreateTaskRequest(
    @SerializedName("title") val title: String,
    @SerializedName("assigned_to_user_id") val assignedToUserId: String,
    @SerializedName("due_at") val dueAt: String? = null,
)

// Gson omits null fields, so only the provided field is sent in the PATCH.
data class UpdateTaskRequest(
    @SerializedName("is_completed") val isCompleted: Boolean? = null,
    @SerializedName("assigned_to_user_id") val assignedToUserId: String? = null,
)
