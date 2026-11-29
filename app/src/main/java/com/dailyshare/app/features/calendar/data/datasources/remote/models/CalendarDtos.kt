package com.dailyshare.app.features.calendar.data.datasources.remote.models

import com.google.gson.annotations.SerializedName

// --- Month ---
data class CalendarDayDto(
    val date: String,
    @SerializedName("has_photo") val hasPhoto: Boolean = false,
    @SerializedName("has_audio") val hasAudio: Boolean = false,
    @SerializedName("has_reminder") val hasReminder: Boolean = false
)

data class CalendarMonthResponseDto(
    val year: Int,
    val month: Int,
    val days: List<CalendarDayDto>
)

// --- Day summary ---
data class DaySummaryDto(
    val date: String,
    val summary: SummaryCountsDto,
    val photos: List<DayPhotoDto> = emptyList(),
    @SerializedName("voice_memos") val voiceMemos: List<DayVoiceMemoDto> = emptyList(),
    @SerializedName("scheduled_notifications") val scheduledNotifications: List<DayNotificationDto> = emptyList()
)

data class SummaryCountsDto(
    @SerializedName("photos_count") val photosCount: Int = 0,
    @SerializedName("audio_count") val audioCount: Int = 0,
    @SerializedName("notifications_count") val notificationsCount: Int = 0
)

data class DayPhotoDto(
    val id: String,
    @SerializedName("entry_id") val entryId: String,
    @SerializedName("thumbnail_url") val thumbnailUrl: String
)

data class DayVoiceMemoDto(
    val id: String,
    @SerializedName("entry_id") val entryId: String,
    val title: String,
    @SerializedName("duration_seconds") val durationSeconds: Int,
    val url: String
)

data class DayNotificationDto(
    val id: String,
    val title: String,
    @SerializedName("notify_time") val notifyTime: String,
    @SerializedName("is_enabled") val isEnabled: Boolean
)
