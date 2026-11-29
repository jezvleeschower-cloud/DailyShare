package com.dailyshare.app.features.family_group.di

import com.dailyshare.app.features.family_group.data.datasources.remote.api.FamilyGroupApi
import com.dailyshare.app.features.family_group.data.repositories.FamilyGroupRepositoryImpl
import com.dailyshare.app.features.family_group.domain.repositories.FamilyGroupRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FamilyGroupModule {

    @Binds
    @Singleton
    abstract fun bindFamilyGroupRepository(
        impl: FamilyGroupRepositoryImpl,
    ): FamilyGroupRepository

    companion object {
        @Provides
        @Singleton
        fun provideFamilyGroupApi(retrofit: Retrofit): FamilyGroupApi =
            retrofit.create(FamilyGroupApi::class.java)
    }
}
