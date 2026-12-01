package com.dailyshare.app.features.entry_editor.domain.repositories

import com.dailyshare.app.features.entry_editor.domain.entities.EntryDraft
import com.dailyshare.app.features.entry_editor.domain.entities.MediaAttachment
import com.dailyshare.app.features.entry_editor.domain.entities.UploadedMedia

interface EntryEditorRepository {
    suspend fun uploadMedia(media: MediaAttachment): Result<UploadedMedia>

    // Returns the id of the created entry.
    suspend fun createEntry(
        draft: EntryDraft,
        mediaId: String?,
        mediaIds: List<String> = emptyList()
    ): Result<String>
}
