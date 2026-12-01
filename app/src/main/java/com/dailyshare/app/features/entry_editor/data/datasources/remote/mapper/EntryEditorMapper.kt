package com.dailyshare.app.features.entry_editor.data.datasources.remote.mapper

import com.dailyshare.app.features.entry_editor.data.datasources.remote.models.CreateEntryRequest
import com.dailyshare.app.features.entry_editor.domain.entities.EntryDraft
import com.dailyshare.app.features.entry_editor.domain.entities.EntryType
import com.dailyshare.app.features.entry_editor.domain.entities.EntryVisibility
import com.dailyshare.app.features.entry_editor.domain.entities.MediaKind

fun EntryType.toApiValue(): String = name.lowercase()

fun EntryVisibility.toApiValue(): String = when (this) {
    EntryVisibility.ONLY_ME -> "only_me"
    EntryVisibility.FAMILY_SHARED -> "family_shared"
}

fun MediaKind.toApiValue(): String = name.lowercase()

fun MediaKind.defaultMime(): String = when (this) {
    MediaKind.PHOTO -> "image/jpeg"
    MediaKind.AUDIO -> "audio/m4a"
}

fun EntryDraft.toRequest(mediaId: String?, mediaIds: List<String> = emptyList()) = CreateEntryRequest(
    entryType = type.toApiValue(),
    title = title.ifBlank { null },
    content = content,
    visibility = visibility.toApiValue(),
    familyId = if (visibility == EntryVisibility.FAMILY_SHARED) familyId else null,
    occurredAt = occurredAtIso,
    mediaId = mediaId,
    mediaIds = mediaIds.ifEmpty { null },
    isEnabled = if (type == EntryType.REMINDER) reminderEnabled else null,
)
