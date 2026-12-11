package com.emreuyar.pattern.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.emreuyar.pattern.debug.OverridingProRepository
import com.emreuyar.pattern.debug.ProOverrideDataStore
import com.emreuyar.pattern.domain.repository.ProRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** The debug build asks the store too, but can pretend to have Pro or not; see the developer settings. */
@Module
@InstallIn(SingletonComponent::class)
abstract class ProRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProRepository(impl: OverridingProRepository): ProRepository

    companion object {
        @Provides
        @Singleton
        @ProOverrideDataStore
        fun provideProOverrideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("pro_override") }
    }
}
