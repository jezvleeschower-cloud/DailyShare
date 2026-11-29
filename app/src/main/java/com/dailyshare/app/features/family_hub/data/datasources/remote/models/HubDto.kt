package com.dailyshare.app.features.family_hub.data.datasources.remote.models

import com.google.gson.annotations.SerializedName

// Gson bypasses Kotlin constructors, so anything the server may omit is nullable.
data class HubDto(
    @SerializedName("date") val date: String?,
    @SerializedName("updates_count") val updatesCount: Int?,
    @SerializedName("private_hidden_note") val privateHiddenNote: Boolean?,
    @SerializedName("tasks") val tasks: List<HubTaskDto>?,
    @SerializedName("entries") val entries: List<HubEntryDto>?,
)

data class HubUserDto(
    @SerializedName("id") val id: String,
    @SerializedName("display_name") val displayName: String,
)

data class HubTaskDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("assigned_to") val assignedTo: HubUserDto,
    @SerializedName("due_at") val dueAt: String?,
    @SerializedName("is_completed") val isCompleted: Boolean?,
)

data class HubEntryDto(
    @SerializedName("id") val id: String,
    @SerializedName("author") val author: HubUserDto,
    @SerializedName("entry_type") val entryType: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("visibility") val visibility: String?,
    @SerializedName("occurred_at") val occurredAt: String?,
    @SerializedName("media") val media: HubMediaDto?,
    @SerializedName("is_private") val isPrivate: Boolean?,
)

// latitude / longitude / location_name come from the team GPS contract;
// confirm with the backend whether they live in media or in the entry.
data class HubMediaDto(
    @SerializedName("url") val url: String?,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("location_name") val locationName: String?,
)
