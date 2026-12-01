package com.dailyshare.app.features.entry_editor.domain.entities

data class EntryDraft(
    val type: EntryType,
    val title: String,
    val content: String?,
    // Privacy by default: every new entry starts as only_me.
    val visibility: EntryVisibility = EntryVisibility.ONLY_ME,
    val familyId: String?,
    val occurredAtIso: String,
    val media: MediaAttachment? = null,
    val extraMedia: List<MediaAttachment> = emptyList(),
    val reminderEnabled: Boolean = false,
    // ISO local time ("20:00:00"), only for reminders.
    val reminderTime: String? = null,
)
