package com.dailyshare.app.features.calendar.data.datasources.remote.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- Month ---
@Serializable
data class CalendarDayDto(
    val date: String,
    @SerialName("has_photo") val hasPhoto: Boolean = false,
    @SerialName("has_audio") val hasAudio: Boolean = false,
    @SerialName("has_reminder") val hasReminder: Boolean = false
)

@Serializable
data class CalendarMonthResponseDto(
    val year: Int,
    val month: Int,
    val days: List<CalendarDayDto>? = null
)

// --- Day summary ---
@Serializable
data class DaySummaryDto(
    val date: String,
    val summary: SummaryCountsDto? = null,
    val photos: List<DayPhotoDto>? = null,
    @SerialName("voice_memos") val voiceMemos: List<DayVoiceMemoDto>? = null,
    @SerialName("scheduled_notifications") val scheduledNotifications: List<DayNotificationDto>? = null
)

@Serializable
data class SummaryCountsDto(
    @SerialName("photos_count") val photosCount: Int = 0,
    @SerialName("audio_count") val audioCount: Int = 0,
    @SerialName("notifications_count") val notificationsCount: Int = 0
)

@Serializable
data class DayPhotoDto(
    val id: String,
    @SerialName("entry_id") val entryId: String,
    @SerialName("thumbnail_url") val thumbnailUrl: String
)

@Serializable
data class DayVoiceMemoDto(
    val id: String,
    @SerialName("entry_id") val entryId: String,
    val title: String,
    @SerialName("duration_seconds") val durationSeconds: Int,
    val url: String
)

@Serializable
data class DayNotificationDto(
    val id: String,
    val title: String,
    @SerialName("notify_time") val notifyTime: String,
    @SerialName("is_enabled") val isEnabled: Boolean
)
