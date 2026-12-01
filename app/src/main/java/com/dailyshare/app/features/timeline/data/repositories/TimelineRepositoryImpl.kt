package com.dailyshare.app.features.timeline.data.repositories

import com.dailyshare.app.features.timeline.data.datasources.local.TimelineDao
import com.dailyshare.app.features.timeline.data.datasources.local.toDomain
import com.dailyshare.app.features.timeline.data.datasources.local.toEntity
import com.dailyshare.app.features.timeline.data.datasources.remote.api.TimelineApi
import com.dailyshare.app.features.timeline.data.datasources.remote.mapper.toDomain
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.repositories.TimelineRepository
import javax.inject.Inject

class TimelineRepositoryImpl @Inject constructor(
    private val api: TimelineApi,
    private val dao: TimelineDao
) : TimelineRepository {
    override suspend fun getEntriesByDate(date: String): Result<List<TimelineEntry>> {
        return try {
            val remote = api.getEntries(date).items.map { it.toDomain() }
            dao.deleteByDate(date)
            dao.insertAll(remote.map { it.toEntity(date) })
            Result.success(remote)
        } catch (e: Exception) {
            val cached = dao.getEntriesByDate(date).map { it.toDomain() }
            if (cached.isNotEmpty()) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        }
    }
}
