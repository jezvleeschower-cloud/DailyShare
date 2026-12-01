package com.dailyshare.app.features.calendar.data.datasources.remote.mapper

import com.dailyshare.app.features.calendar.data.datasources.remote.models.CalendarDayDto
import com.dailyshare.app.features.calendar.data.datasources.remote.models.CalendarMonthResponseDto
import com.dailyshare.app.features.calendar.data.datasources.remote.models.DaySummaryDto
import com.dailyshare.app.features.calendar.domain.entities.CalendarDay
import com.dailyshare.app.features.calendar.domain.entities.CalendarMonth
import com.dailyshare.app.features.calendar.domain.entities.DayNotification
import com.dailyshare.app.features.calendar.domain.entities.DayPhoto
import com.dailyshare.app.features.calendar.domain.entities.DaySummary
import com.dailyshare.app.features.calendar.domain.entities.DayVoiceMemo

fun CalendarDayDto.toDomain() = CalendarDay(
    date = date,
    hasPhoto = hasPhoto,
    hasAudio = hasAudio,
    hasReminder = hasReminder
)

fun CalendarMonthResponseDto.toDomain() = CalendarMonth(
    year = year,
    month = month,
    days = days.orEmpty().map { it.toDomain() }
)

fun DaySummaryDto.toDomain() = DaySummary(
    date = date,
    photosCount = summary?.photosCount ?: 0,
    audioCount = summary?.audioCount ?: 0,
    notificationsCount = summary?.notificationsCount ?: 0,
    photos = photos.orEmpty().map { DayPhoto(it.id, it.entryId, it.thumbnailUrl) },
    voiceMemos = voiceMemos.orEmpty().map { DayVoiceMemo(it.id, it.entryId, it.title, it.durationSeconds, it.url) },
    scheduledNotifications = scheduledNotifications.orEmpty().map { DayNotification(it.id, it.title, it.notifyTime, it.isEnabled) }
)
