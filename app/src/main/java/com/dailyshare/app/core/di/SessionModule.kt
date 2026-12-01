package com.dailyshare.app.core.di

import com.dailyshare.app.core.session.SessionManager
import com.dailyshare.app.core.session.SharedPrefsSessionManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {
    @Binds
    @Singleton
    abstract fun bindSessionManager(impl: SharedPrefsSessionManager): SessionManager
}
