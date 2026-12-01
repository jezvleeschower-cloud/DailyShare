package com.dailyshare.app.features.timeline.data.datasources.remote.models

import com.google.gson.annotations.SerializedName

data class EntryMediaDto(
    val id: String,
    @SerializedName("media_type") val mediaType: String? = null,
    val url: String? = null,
    @SerializedName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerializedName("duration_seconds") val durationSeconds: Int? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerializedName("location_name") val locationName: String? = null
)

data class EntryDto(
    val id: String,
    @SerializedName("entry_type") val entryType: String?,
    val title: String?,
    val content: String? = null,
    val visibility: String?,
    @SerializedName("occurred_at") val occurredAt: String?,
    val media: EntryMediaDto? = null,
    @SerializedName("media_items") val mediaItems: List<EntryMediaDto>? = null,
    @SerializedName("is_enabled") val isEnabled: Boolean? = null
)

data class TimelineResponseDto(
    val date: String,
    @SerializedName("total_entries") val totalEntries: Int,
    val items: List<EntryDto>? = null
)
