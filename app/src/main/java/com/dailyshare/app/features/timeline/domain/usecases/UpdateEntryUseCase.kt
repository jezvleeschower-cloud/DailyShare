package com.dailyshare.app.features.timeline.domain.usecases

import com.dailyshare.app.features.timeline.domain.repositories.TimelineRepository
import javax.inject.Inject

class UpdateEntryUseCase @Inject constructor(
    private val repository: TimelineRepository
) {
    suspend operator fun invoke(
        entryId: String,
        title: String,
        content: String?,
        visibility: String
    ): Result<Unit> {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("El título no puede estar vacío."))
        }
        return repository.updateEntry(entryId, trimmed, content?.trim(), visibility)
    }
}
