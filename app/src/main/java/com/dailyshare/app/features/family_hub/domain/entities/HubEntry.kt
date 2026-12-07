package com.dailyshare.app.features.family_hub.domain.entities

data class HubEntry(
    val id: String,
    val author: HubUser,
    val type: HubEntryType,
    val title: String?,
    val content: String? = null,
    val visibility: HubVisibility,
    val occurredAt: String?,
    val mediaUrl: String?,
    val location: PhotoLocation?,
    // True for the authenticated user's own only_me entries (shows the "Only Me" lock).
    val isPrivate: Boolean,
    /** Every photo of the post (also for audio posts that carry pictures). */
    val photoUrls: List<String> = emptyList(),
    val hasAudio: Boolean = false,
    val audioDurationSeconds: Int? = null,
)
