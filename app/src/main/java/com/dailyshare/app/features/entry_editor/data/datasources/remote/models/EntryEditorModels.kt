package com.dailyshare.app.features.entry_editor.data.datasources.remote.models

import com.google.gson.annotations.SerializedName

data class CreateEntryRequest(
    @SerializedName("entry_type") val entryType: String,
    @SerializedName("title") val title: String?,
    @SerializedName("content") val content: String?,
    @SerializedName("visibility") val visibility: String,
    @SerializedName("family_id") val familyId: String?,
    @SerializedName("occurred_at") val occurredAt: String,
    @SerializedName("media_id") val mediaId: String?,
    @SerializedName("media_ids") val mediaIds: List<String>? = null,
    // PATCH /entries documents is_enabled for reminders; confirm POST accepts it too.
    @SerializedName("is_enabled") val isEnabled: Boolean?,
)

data class CreateEntryResponseDto(
    @SerializedName("id") val id: String?,
)

data class MediaUploadResponseDto(
    @SerializedName("id") val id: String?,
    @SerializedName("url") val url: String?,
)
