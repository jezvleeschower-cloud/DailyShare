package com.dailyshare.app.features.timeline.domain.repositories

import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry

interface TimelineRepository {
    suspend fun getEntriesByDate(date: String): Result<List<TimelineEntry>>
    suspend fun getEntryById(entryId: String): Result<TimelineEntry>
    suspend fun updateEntry(entryId: String, title: String, content: String?, visibility: String): Result<Unit>
    suspend fun deleteEntry(entryId: String): Result<Unit>
    suspend fun clearLocalCache()
}
