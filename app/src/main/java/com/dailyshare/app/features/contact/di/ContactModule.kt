package com.dailyshare.app.features.contact.di

import com.dailyshare.app.features.contact.data.datasources.remote.api.ContactApi
import com.dailyshare.app.features.contact.data.repositories.ContactRepositoryImpl
import com.dailyshare.app.features.contact.domain.repositories.ContactRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ContactNetworkModule {
    @Provides
    @Singleton
    fun provideContactApi(retrofit: Retrofit): ContactApi = retrofit.create(ContactApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ContactRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindContactRepository(impl: ContactRepositoryImpl): ContactRepository
}
