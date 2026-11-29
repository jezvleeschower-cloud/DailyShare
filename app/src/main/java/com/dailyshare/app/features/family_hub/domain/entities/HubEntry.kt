package com.dailyshare.app.features.family_hub.domain.entities

data class HubEntry(
    val id: String,
    val author: HubUser,
    val type: HubEntryType,
    val title: String?,
    val visibility: HubVisibility,
    val occurredAt: String?,
    val mediaUrl: String?,
    val location: PhotoLocation?,
    // True for the authenticated user's own only_me entries (shows the "Only Me" lock).
    val isPrivate: Boolean,
)
