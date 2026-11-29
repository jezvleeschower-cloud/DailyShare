package com.dailyshare.app.features.timeline.data.datasources.remote.mapper

import com.dailyshare.app.features.timeline.data.datasources.remote.models.EntryDto
import com.dailyshare.app.features.timeline.domain.entities.EntryType
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.entities.VisibilityLevel

fun EntryDto.toDomain(): TimelineEntry = TimelineEntry(
    id = id,
    type = when (entryType.lowercase()) {
        "photo" -> EntryType.PHOTO
        "audio" -> EntryType.AUDIO
        "reminder" -> EntryType.REMINDER
        else -> EntryType.TEXT
    },
    title = title,
    content = content,
    visibility = if (visibility == "family_shared") VisibilityLevel.FAMILY_SHARED else VisibilityLevel.ONLY_ME,
    occurredAt = occurredAt,
    mediaUrl = media?.url,
    durationSeconds = media?.durationSeconds,
    latitude = media?.latitude,
    longitude = media?.longitude,
    locationName = media?.locationName,
    isReminderEnabled = isEnabled
)
