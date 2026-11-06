package com.example.pattern.di

import com.example.pattern.domain.time.AppClock
import com.example.pattern.platform.SystemAppClock
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class TimeModule {
    @Binds
    abstract fun bindAppClock(impl: SystemAppClock): AppClock
}
