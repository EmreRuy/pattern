package com.emreuyar.pattern.di

import com.emreuyar.pattern.domain.time.AppClock
import com.emreuyar.pattern.platform.SystemAppClock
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
