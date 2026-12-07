package com.dailyshare.app.features.family_hub.data.datasources.remote.mapper

import com.dailyshare.app.features.family_hub.data.datasources.remote.models.HubDto
import com.dailyshare.app.features.family_hub.data.datasources.remote.models.HubEntryDto
import com.dailyshare.app.features.family_hub.data.datasources.remote.models.HubMediaDto
import com.dailyshare.app.features.family_hub.data.datasources.remote.models.HubTaskDto
import com.dailyshare.app.features.family_hub.data.datasources.remote.models.HubUserDto
import com.dailyshare.app.features.family_hub.domain.entities.FamilyHub
import com.dailyshare.app.features.family_hub.domain.entities.HubEntry
import com.dailyshare.app.features.family_hub.domain.entities.HubEntryType
import com.dailyshare.app.features.family_hub.domain.entities.HubTask
import com.dailyshare.app.features.family_hub.domain.entities.HubUser
import com.dailyshare.app.features.family_hub.domain.entities.HubVisibility
import com.dailyshare.app.features.family_hub.domain.entities.PhotoLocation

fun String?.toHubEntryType(): HubEntryType = when (this?.lowercase()) {
    "photo" -> HubEntryType.PHOTO
    "audio" -> HubEntryType.AUDIO
    "reminder" -> HubEntryType.REMINDER
    else -> HubEntryType.TEXT
}

// Unknown values fall back to the private option (privacy by default).
fun String?.toHubVisibility(): HubVisibility =
    if (this?.lowercase() == "family_shared") HubVisibility.FAMILY_SHARED else HubVisibility.ONLY_ME

fun HubUserDto.toDomain() = HubUser(id = id, displayName = displayName)

fun HubTaskDto.toDomain() = HubTask(
    id = id,
    title = title,
    assignedTo = assignedTo?.toDomain() ?: HubUser(id = "", displayName = "Sin asignar"),
    dueAt = dueAt,
    isCompleted = isCompleted ?: false,
)

private fun HubMediaDto.toLocation(): PhotoLocation? =
    if (latitude == null && longitude == null && locationName == null) {
        null
    } else {
        PhotoLocation(latitude = latitude, longitude = longitude, name = locationName)
    }

fun HubEntryDto.toDomain(): HubEntry {
    val parsedVisibility = visibility.toHubVisibility()
    return HubEntry(
        id = id,
        author = author.toDomain(),
        type = entryType.toHubEntryType(),
        title = title,
        visibility = parsedVisibility,
        occurredAt = occurredAt,
        mediaUrl = media?.url,
        location = media?.toLocation(),
        isPrivate = isPrivate ?: (parsedVisibility == HubVisibility.ONLY_ME),
    )
}

fun HubDto.toDomain(requestedDate: String) = FamilyHub(
    date = date ?: requestedDate,
    updatesCount = updatesCount ?: entries.orEmpty().size,
    privateHiddenNote = privateHiddenNote ?: false,
    tasks = tasks.orEmpty().map { it.toDomain() },
    entries = entries.orEmpty().map { it.toDomain() },
)
