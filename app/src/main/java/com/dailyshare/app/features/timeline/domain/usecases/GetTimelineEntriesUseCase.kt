package com.dailyshare.app.features.timeline.domain.usecases

import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.repositories.TimelineRepository
import javax.inject.Inject

class GetTimelineEntriesUseCase @Inject constructor(
    private val repository: TimelineRepository
) {
    suspend operator fun invoke(date: String): Result<List<TimelineEntry>> {
        return repository.getEntriesByDate(date)
    }
}
