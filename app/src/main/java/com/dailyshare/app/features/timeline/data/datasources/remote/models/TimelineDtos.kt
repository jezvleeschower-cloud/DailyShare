package com.dailyshare.app.features.timeline.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EntryMediaDto(
    val id: String,
    @SerialName("media_type") val mediaType: String? = null,
    val url: String? = null,
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("duration_seconds") val durationSeconds: Int? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("location_name") val locationName: String? = null
)

@Serializable
data class EntryDto(
    val id: String,
    @SerialName("entry_type") val entryType: String? = null,
    val title: String? = null,
    val content: String? = null,
    val visibility: String? = null,
    @SerialName("occurred_at") val occurredAt: String? = null,
    val media: EntryMediaDto? = null,
    @SerialName("media_items") val mediaItems: List<EntryMediaDto>? = null,
    @SerialName("is_enabled") val isEnabled: Boolean? = null
)

@Serializable
data class TimelineResponseDto(
    val date: String,
    @SerialName("total_entries") val totalEntries: Int,
    val items: List<EntryDto>? = null
)
