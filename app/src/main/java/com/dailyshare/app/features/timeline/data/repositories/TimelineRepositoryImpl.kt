package com.dailyshare.app.features.timeline.data.repositories

import com.dailyshare.app.features.timeline.data.datasources.remote.api.TimelineApi
import com.dailyshare.app.features.timeline.data.datasources.remote.mapper.toDomain
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.repositories.TimelineRepository
import javax.inject.Inject

class TimelineRepositoryImpl @Inject constructor(
    private val api: TimelineApi
) : TimelineRepository {
    override suspend fun getEntriesByDate(date: String): Result<List<TimelineEntry>> = runCatching {
        api.getEntries(date).items.map { it.toDomain() }
    }
}
