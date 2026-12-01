package com.dailyshare.app.features.timeline.data.datasources.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TimelineDao {
    @Query("SELECT * FROM timeline_entries WHERE dateKey = :date ORDER BY occurredAt DESC")
    suspend fun getEntriesByDate(date: String): List<TimelineEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<TimelineEntryEntity>)

    @Query("DELETE FROM timeline_entries WHERE dateKey = :date")
    suspend fun deleteByDate(date: String)

    @Query("DELETE FROM timeline_entries")
    suspend fun clearAll()
}