package com.dailyshare.app.features.timeline.domain.repositories

import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry

interface TimelineRepository {
    suspend fun getEntriesByDate(date: String): Result<List<TimelineEntry>>
}
