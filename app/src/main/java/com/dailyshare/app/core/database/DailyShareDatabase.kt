package com.dailyshare.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.dailyshare.app.features.timeline.data.datasources.local.TimelineDao
import com.dailyshare.app.features.timeline.data.datasources.local.TimelineEntryEntity

@Database(
    entities = [TimelineEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DailyShareDatabase : RoomDatabase() {
    abstract fun timelineDao(): TimelineDao
}
