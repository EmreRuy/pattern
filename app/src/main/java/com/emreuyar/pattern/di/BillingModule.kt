package com.emreuyar.pattern.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.emreuyar.pattern.data.billing.BillingGateway
import com.emreuyar.pattern.data.billing.PlayBillingGateway
import com.emreuyar.pattern.data.billing.ProDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** ProRepository is bound per build type, by ProRepositoryModule in src/debug and src/release. */
@Module
@InstallIn(SingletonComponent::class)
abstract class BillingModule {

    @Binds
    @Singleton
    abstract fun bindBillingGateway(impl: PlayBillingGateway): BillingGateway

    companion object {
        @Provides
        @Singleton
        @ProDataStore
        fun provideProDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("pro_access") }
    }
}
