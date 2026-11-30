package com.dailyshare.app.features.entry_editor.di

import com.dailyshare.app.features.entry_editor.data.datasources.remote.api.EntryEditorApi
import com.dailyshare.app.features.entry_editor.data.repositories.EntryEditorRepositoryImpl
import com.dailyshare.app.features.entry_editor.domain.repositories.EntryEditorRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class EntryEditorModule {

    @Binds
    @Singleton
    abstract fun bindEntryEditorRepository(
        impl: EntryEditorRepositoryImpl,
    ): EntryEditorRepository

    companion object {
        @Provides
        @Singleton
        fun provideEntryEditorApi(retrofit: Retrofit): EntryEditorApi =
            retrofit.create(EntryEditorApi::class.java)
    }
}
