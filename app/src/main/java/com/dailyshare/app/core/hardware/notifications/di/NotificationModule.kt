package com.dailyshare.app.core.hardware.notifications.di

import com.dailyshare.app.core.hardware.notifications.data.FcmTokenApi
import com.dailyshare.app.core.hardware.notifications.data.FcmTokenRepositoryImpl
import com.dailyshare.app.core.hardware.notifications.data.NotificationRepositoryImpl
import com.dailyshare.app.core.hardware.notifications.domain.FcmTokenRepository
import com.dailyshare.app.core.hardware.notifications.domain.NotificationRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationModule {
    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindFcmTokenRepository(impl: FcmTokenRepositoryImpl): FcmTokenRepository

    companion object {
        @Provides
        @Singleton
        fun provideFcmTokenApi(retrofit: Retrofit): FcmTokenApi =
            retrofit.create(FcmTokenApi::class.java)
    }
}
