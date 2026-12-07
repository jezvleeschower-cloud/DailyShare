package com.dailyshare.app.features.entry_editor.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateEntryRequest(
    @SerialName("entry_type") val entryType: String,
    @SerialName("title") val title: String? = null,
    @SerialName("content") val content: String? = null,
    @SerialName("visibility") val visibility: String,
    @SerialName("family_id") val familyId: String? = null,
    @SerialName("occurred_at") val occurredAt: String,
    @SerialName("media_id") val mediaId: String? = null,
    @SerialName("media_ids") val mediaIds: List<String>? = null,
    @SerialName("is_enabled") val isEnabled: Boolean? = null,
)

@Serializable
data class CreateEntryResponseDto(
    @SerialName("id") val id: String? = null,
)

@Serializable
data class MediaUploadResponseDto(
    @SerialName("id") val id: String? = null,
    @SerialName("url") val url: String? = null,
)
