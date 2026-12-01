package com.dailyshare.app.core.di

import android.content.Context
import androidx.room.Room
import com.dailyshare.app.core.database.DailyShareDatabase
import com.dailyshare.app.features.timeline.data.datasources.local.TimelineDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DailyShareDatabase {
        return Room.databaseBuilder(
            context,
            DailyShareDatabase::class.java,
            "dailyshare.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideTimelineDao(database: DailyShareDatabase): TimelineDao = database.timelineDao()
}
