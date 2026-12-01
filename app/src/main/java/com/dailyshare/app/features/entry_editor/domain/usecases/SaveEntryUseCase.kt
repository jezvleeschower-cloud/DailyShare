package com.dailyshare.app.features.entry_editor.domain.usecases

import com.dailyshare.app.core.hardware.notifications.domain.NotificationRepository
import com.dailyshare.app.features.entry_editor.domain.entities.EntryDraft
import com.dailyshare.app.features.entry_editor.domain.entities.EntryType
import com.dailyshare.app.features.entry_editor.domain.entities.EntryVisibility
import com.dailyshare.app.features.entry_editor.domain.repositories.EntryEditorRepository
import javax.inject.Inject

class SaveEntryUseCase @Inject constructor(
    private val repository: EntryEditorRepository,
    private val notificationRepository: NotificationRepository,
) {
    suspend operator fun invoke(draft: EntryDraft): Result<String> {
        validate(draft)?.let { return Result.failure(IllegalArgumentException(it)) }

        val allAttachments = listOfNotNull(draft.media) + draft.extraMedia
        val uploadedIds = mutableListOf<String>()
        for (attachment in allAttachments) {
            val uploaded = repository.uploadMedia(attachment).getOrElse { return Result.failure(it) }
            uploadedIds += uploaded.id
        }
        val primaryMediaId = uploadedIds.firstOrNull()
        val entryId = repository.createEntry(draft, primaryMediaId, uploadedIds)
            .getOrElse { return Result.failure(it) }

        if (draft.type == EntryType.REMINDER && draft.reminderEnabled && draft.reminderTime != null) {
            // Best effort: the entry already exists on the server at this point.
            notificationRepository.scheduleReminder(entryId, draft.title, draft.reminderTime)
        }
        return Result.success(entryId)
    }

    private fun validate(draft: EntryDraft): String? = when {
        draft.visibility == EntryVisibility.FAMILY_SHARED && draft.familyId == null ->
            "Join or create a family group to share entries"
        draft.type == EntryType.TEXT && draft.title.isBlank() && draft.content.isNullOrBlank() ->
            "Write something first"
        (draft.type == EntryType.AUDIO || draft.type == EntryType.REMINDER) && draft.title.isBlank() ->
            "Add a title"
        (draft.type == EntryType.PHOTO || draft.type == EntryType.AUDIO) &&
            draft.media?.localUri.isNullOrBlank() ->
            "No ${draft.type.name.lowercase()} attached yet"
        draft.type == EntryType.REMINDER && draft.reminderTime == null ->
            "Invalid reminder time (use HH:mm)"
        else -> null
    }
}
