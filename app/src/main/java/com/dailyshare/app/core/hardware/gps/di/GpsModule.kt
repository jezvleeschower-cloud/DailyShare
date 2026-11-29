package com.dailyshare.app.core.hardware.gps.di

import com.dailyshare.app.core.hardware.gps.data.GpsRepositoryImpl
import com.dailyshare.app.core.hardware.gps.domain.GpsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class GpsModule {
    @Binds
    @Singleton
    abstract fun bindGpsRepository(impl: GpsRepositoryImpl): GpsRepository
}
