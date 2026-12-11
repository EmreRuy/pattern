package com.emreuyar.pattern.di

import com.emreuyar.pattern.data.repository.BackupRepositoryImpl
import com.emreuyar.pattern.data.repository.DailyLogRepositoryImpl
import com.emreuyar.pattern.data.repository.EmojiRepositoryImpl
import com.emreuyar.pattern.data.repository.HabitRepositoryImpl
import com.emreuyar.pattern.data.repository.LicenseRepositoryImpl
import com.emreuyar.pattern.data.repository.UserPreferencesRepositoryImpl
import com.emreuyar.pattern.domain.repository.BackupRepository
import com.emreuyar.pattern.domain.repository.DailyLogRepository
import com.emreuyar.pattern.domain.repository.EmojiRepository
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.repository.LicenseRepository
import com.emreuyar.pattern.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHabitRepository(
        habitRepositoryImpl: HabitRepositoryImpl
    ): HabitRepository

    @Binds
    @Singleton
    abstract fun bindDailyLogRepository(
        dailyLogRepositoryImpl: DailyLogRepositoryImpl
    ): DailyLogRepository

    @Binds
    @Singleton
    abstract fun bindEmojiRepository(
        emojiRepositoryImpl: EmojiRepositoryImpl
    ): EmojiRepository

    @Binds
    @Singleton
    abstract fun bindLicenseRepository(
        licenseRepositoryImpl: LicenseRepositoryImpl
    ): LicenseRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        userPreferencesRepositoryImpl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindBackupRepository(
        backupRepositoryImpl: BackupRepositoryImpl
    ): BackupRepository
}
