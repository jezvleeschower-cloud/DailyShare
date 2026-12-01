package com.dailyshare.app.features.timeline.domain.usecases

import com.dailyshare.app.features.timeline.domain.repositories.TimelineRepository
import javax.inject.Inject

class DeleteEntryUseCase @Inject constructor(
    private val repository: TimelineRepository
) {
    suspend operator fun invoke(entryId: String): Result<Unit> =
        repository.deleteEntry(entryId)
}
