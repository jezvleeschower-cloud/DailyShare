package com.dailyshare.app.core.hardware.notifications.di

import com.dailyshare.app.core.hardware.notifications.data.NotificationRepositoryImpl
import com.dailyshare.app.core.hardware.notifications.domain.NotificationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationModule {
    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository
}
