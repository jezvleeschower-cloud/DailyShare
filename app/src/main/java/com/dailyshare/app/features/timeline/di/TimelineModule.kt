package com.dailyshare.app.features.timeline.di

import com.dailyshare.app.features.timeline.data.datasources.remote.api.TimelineApi
import com.dailyshare.app.features.timeline.data.repositories.TimelineRepositoryImpl
import com.dailyshare.app.features.timeline.domain.repositories.TimelineRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TimelineNetworkModule {
    @Provides
    @Singleton
    fun provideTimelineApi(retrofit: Retrofit): TimelineApi = retrofit.create(TimelineApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class TimelineRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindTimelineRepository(impl: TimelineRepositoryImpl): TimelineRepository
}
