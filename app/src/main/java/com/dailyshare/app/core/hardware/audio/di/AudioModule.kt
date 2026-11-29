package com.dailyshare.app.core.hardware.audio.di

import com.dailyshare.app.core.hardware.audio.data.AudioRepositoryImpl
import com.dailyshare.app.core.hardware.audio.domain.AudioRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AudioModule {
    @Binds
    @Singleton
    abstract fun bindAudioRepository(impl: AudioRepositoryImpl): AudioRepository
}
