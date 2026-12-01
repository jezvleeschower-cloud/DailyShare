package com.dailyshare.app.features.timeline.domain.usecases

import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.repositories.TimelineRepository
import javax.inject.Inject

class GetEntryDetailUseCase @Inject constructor(
    private val repository: TimelineRepository
) {
    suspend operator fun invoke(entryId: String): Result<TimelineEntry> =
        repository.getEntryById(entryId)
}
