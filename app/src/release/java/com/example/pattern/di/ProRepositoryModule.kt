package com.example.pattern.di

import com.example.pattern.data.repository.ProRepositoryImpl
import com.example.pattern.domain.repository.ProRepository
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
