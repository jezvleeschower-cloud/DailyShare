package com.dailyshare.app.features.family_hub.di

import com.dailyshare.app.features.family_hub.data.datasources.remote.api.FamilyHubApi
import com.dailyshare.app.features.family_hub.data.repositories.FamilyHubRepositoryImpl
import com.dailyshare.app.features.family_hub.domain.repositories.FamilyHubRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FamilyHubModule {

    @Binds
    @Singleton
    abstract fun bindFamilyHubRepository(
        impl: FamilyHubRepositoryImpl,
    ): FamilyHubRepository

    companion object {
        @Provides
        @Singleton
        fun provideFamilyHubApi(retrofit: Retrofit): FamilyHubApi =
            retrofit.create(FamilyHubApi::class.java)
    }
}
