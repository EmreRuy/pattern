package com.emreuyar.pattern.di

import android.content.Context
import androidx.room.Room
import com.emreuyar.pattern.data.local.dao.HabitDao
import com.emreuyar.pattern.data.local.dao.SettingsDao
import com.emreuyar.pattern.data.local.db.AppDataBase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDataBase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDataBase::class.java,
            "habit_database"
        )
            // No destructive fallback: a version without a migration fails loudly in tests instead
            // of deleting the habits on users' phones (see AppDataBase).
            .build()
    }

    @Provides
    @Singleton
    fun provideHabitDao(database: AppDataBase): HabitDao {
        return database.habitDao()
    }

    @Provides
    @Singleton
    fun provideSettingsDao(db: AppDataBase): SettingsDao {
        return db.settingsDao()
    }
}
