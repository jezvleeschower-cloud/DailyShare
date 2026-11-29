package com.dailyshare.app.core.hardware.camera.di

import com.dailyshare.app.core.hardware.camera.data.CameraRepositoryImpl
import com.dailyshare.app.core.hardware.camera.domain.CameraRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CameraModule {
    @Binds
    @Singleton
    abstract fun bindCameraRepository(impl: CameraRepositoryImpl): CameraRepository
}
