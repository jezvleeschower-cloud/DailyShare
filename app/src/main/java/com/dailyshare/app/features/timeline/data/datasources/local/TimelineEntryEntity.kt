package com.dailyshare.app.features.timeline.data.datasources.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dailyshare.app.features.timeline.domain.entities.EntryType
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.entities.VisibilityLevel

@Entity(tableName = "timeline_entries")
data class TimelineEntryEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val type: String,
    val title: String,
    val content: String?,
    val visibility: String,
    val occurredAt: String,
    val mediaUrl: String?,
    val durationSeconds: Int?,
    val latitude: Double?,
    val longitude: Double?,
    val locationName: String?,
    val isReminderEnabled: Boolean?
)

fun TimelineEntryEntity.toDomain(): TimelineEntry = TimelineEntry(
    id = id,
    type = runCatching { EntryType.valueOf(type) }.getOrDefault(EntryType.TEXT),
    title = title,
    content = content,
    visibility = runCatching { VisibilityLevel.valueOf(visibility) }.getOrDefault(VisibilityLevel.ONLY_ME),
    occurredAt = occurredAt,
    mediaUrl = mediaUrl,
    durationSeconds = durationSeconds,
    latitude = latitude,
    longitude = longitude,
    locationName = locationName,
    isReminderEnabled = isReminderEnabled
)

fun TimelineEntry.toEntity(dateKey: String): TimelineEntryEntity = TimelineEntryEntity(
    id = id,
    dateKey = dateKey,
    type = type.name,
    title = title,
    content = content,
    visibility = visibility.name,
    occurredAt = occurredAt,
    mediaUrl = mediaUrl,
    durationSeconds = durationSeconds,
    latitude = latitude,
    longitude = longitude,
    locationName = locationName,
    isReminderEnabled = isReminderEnabled
)
