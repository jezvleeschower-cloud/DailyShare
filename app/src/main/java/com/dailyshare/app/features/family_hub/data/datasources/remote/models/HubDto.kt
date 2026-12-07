package com.dailyshare.app.features.family_hub.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HubDto(
    @SerialName("date") val date: String? = null,
    @SerialName("updates_count") val updatesCount: Int? = null,
    @SerialName("private_hidden_note") val privateHiddenNote: Boolean? = null,
    @SerialName("tasks") val tasks: List<HubTaskDto>? = null,
    @SerialName("entries") val entries: List<HubEntryDto>? = null,
)

@Serializable
data class HubUserDto(
    @SerialName("id") val id: String,
    @SerialName("display_name") val displayName: String,
)

@Serializable
data class HubTaskDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("assigned_to") val assignedTo: HubUserDto? = null,
    @SerialName("due_at") val dueAt: String? = null,
    @SerialName("is_completed") val isCompleted: Boolean? = null,
)

@Serializable
data class HubEntryDto(
    @SerialName("id") val id: String,
    @SerialName("author") val author: HubUserDto,
    @SerialName("entry_type") val entryType: String? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("visibility") val visibility: String? = null,
    @SerialName("occurred_at") val occurredAt: String? = null,
    @SerialName("content") val content: String? = null,
    @SerialName("media") val media: HubMediaDto? = null,
    // Optional: when the API sends every attachment, photos of audio posts can be shown too.
    @SerialName("media_items") val mediaItems: List<HubMediaDto>? = null,
    @SerialName("is_private") val isPrivate: Boolean? = null,
)

@Serializable
data class HubMediaDto(
    @SerialName("media_type") val mediaType: String? = null,
    @SerialName("url") val url: String? = null,
    @SerialName("duration_seconds") val durationSeconds: Int? = null,
    @SerialName("latitude") val latitude: Double? = null,
    @SerialName("longitude") val longitude: Double? = null,
    @SerialName("location_name") val locationName: String? = null,
)
