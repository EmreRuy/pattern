package com.emreuyar.pattern.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.emreuyar.pattern.data.local.converter.Converters
import com.emreuyar.pattern.data.local.dao.HabitDao
import com.emreuyar.pattern.data.local.dao.SettingsDao
import com.emreuyar.pattern.data.local.entity.Habit
import com.emreuyar.pattern.data.local.entity.HabitDailyState
import com.emreuyar.pattern.data.local.entity.SettingsEntity

/**
 * The app's database. Its schema is version 1 until the first release. From then on, every change
 * raises the version and adds an [androidx.room.AutoMigration] from the version before, or a
 * [androidx.room.migration.Migration] where Room cannot infer the change, together with a test in
 * DatabaseMigrationTest, as installed apps must keep their data.
 */
@Database(
    entities = [Habit::class, HabitDailyState::class, SettingsEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDataBase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun settingsDao(): SettingsDao
}
