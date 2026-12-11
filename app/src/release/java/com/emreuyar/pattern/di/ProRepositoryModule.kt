package com.emreuyar.pattern.di

import com.emreuyar.pattern.data.repository.ProRepositoryImpl
import com.emreuyar.pattern.domain.repository.ProRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Release builds ask only the store; the debug build can pretend otherwise. */
@Module
@InstallIn(SingletonComponent::class)
abstract class ProRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindProRepository(impl: ProRepositoryImpl): ProRepository
}
