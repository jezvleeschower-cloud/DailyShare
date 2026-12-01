package com.dailyshare.app.features.calendar.domain.entities

data class DaySummary(
    val date: String,
    val photosCount: Int = 0,
    val audioCount: Int = 0,
    val notificationsCount: Int = 0,
    val photos: List<DayPhoto> = emptyList(),
    val voiceMemos: List<DayVoiceMemo> = emptyList(),
    val scheduledNotifications: List<DayNotification> = emptyList()
)

data class DayPhoto(
    val id: String,
    val entryId: String,
    val thumbnailUrl: String
)

data class DayVoiceMemo(
    val id: String,
    val entryId: String,
    val title: String,
    val durationSeconds: Int,
    val url: String
)

data class DayNotification(
    val id: String,
    val title: String,
    val notifyTime: String,
    val isEnabled: Boolean
)
