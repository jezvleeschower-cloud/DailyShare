package com.dailyshare.app.features.calendar.di

import com.dailyshare.app.features.calendar.data.datasources.remote.api.CalendarApi
import com.dailyshare.app.features.calendar.data.repositories.CalendarRepositoryImpl
import com.dailyshare.app.features.calendar.domain.repositories.CalendarRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CalendarNetworkModule {
    @Provides
    @Singleton
    fun provideCalendarApi(retrofit: Retrofit): CalendarApi =
        retrofit.create(CalendarApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class CalendarRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindCalendarRepository(impl: CalendarRepositoryImpl): CalendarRepository
}
