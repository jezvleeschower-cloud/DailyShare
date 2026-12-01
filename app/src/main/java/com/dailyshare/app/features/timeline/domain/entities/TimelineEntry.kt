package com.dailyshare.app.features.timeline.domain.entities

enum class EntryType {
    TEXT, PHOTO, AUDIO, REMINDER
}

enum class VisibilityLevel {
    ONLY_ME, FAMILY_SHARED
}

data class TimelineMediaItem(
    val id: String,
    val mediaType: String,
    val url: String? = null,
    val thumbnailUrl: String? = null,
    val durationSeconds: Int? = null,
    val locationName: String? = null
)

data class TimelineEntry(
    val id: String,
    val type: EntryType,
    val title: String,
    val content: String? = null,
    val visibility: VisibilityLevel = VisibilityLevel.ONLY_ME,
    val occurredAt: String,
    val mediaUrl: String? = null,
    val mediaItems: List<TimelineMediaItem> = emptyList(),
    val durationSeconds: Int? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val isReminderEnabled: Boolean? = null
)
