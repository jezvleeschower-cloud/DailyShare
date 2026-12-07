package com.dailyshare.app.features.timeline.data.datasources.remote.mapper

import com.dailyshare.app.features.timeline.data.datasources.remote.models.EntryDto
import com.dailyshare.app.features.timeline.domain.entities.EntryType
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.entities.TimelineMediaItem
import com.dailyshare.app.features.timeline.domain.entities.VisibilityLevel
import com.dailyshare.app.core.util.guessMediaType

fun EntryDto.toDomain(): TimelineEntry {
    val mappedItems = (mediaItems ?: emptyList()).map {
        TimelineMediaItem(
            id = it.id,
            mediaType = it.mediaType ?: guessMediaType(it.url, fallback = entryType.orEmpty().lowercase()),
            url = it.url,
            thumbnailUrl = it.thumbnailUrl ?: it.url,
            durationSeconds = it.durationSeconds,
            locationName = it.locationName
        )
    }
    return TimelineEntry(
        id = id,
        type = when (entryType.orEmpty().lowercase()) {
            "photo" -> EntryType.PHOTO
            "audio" -> EntryType.AUDIO
            "reminder" -> EntryType.REMINDER
            else -> EntryType.TEXT
        },
        title = title.orEmpty(),
        content = content,
        visibility = if (visibility == "family_shared") VisibilityLevel.FAMILY_SHARED else VisibilityLevel.ONLY_ME,
        occurredAt = occurredAt.orEmpty(),
        mediaUrl = media?.url ?: mappedItems.firstOrNull()?.url,
        mediaItems = mappedItems,
        durationSeconds = media?.durationSeconds ?: mappedItems.firstOrNull { it.durationSeconds != null }?.durationSeconds,
        latitude = media?.latitude,
        longitude = media?.longitude,
        locationName = media?.locationName ?: mappedItems.firstOrNull { !it.locationName.isNullOrBlank() }?.locationName,
        isReminderEnabled = isEnabled
    )
}
