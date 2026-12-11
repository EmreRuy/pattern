package com.emreuyar.pattern.data.repository

import android.content.Context
import androidx.core.net.toUri
import androidx.room.withTransaction
import com.emreuyar.pattern.data.local.dao.HabitDao
import com.emreuyar.pattern.data.local.dao.SettingsDao
import com.emreuyar.pattern.data.local.db.AppDataBase
import com.emreuyar.pattern.data.model.backup.BackupDto
import com.emreuyar.pattern.data.model.backup.RestorableBackup
import com.emreuyar.pattern.data.model.backup.backupOf
import com.emreuyar.pattern.data.model.backup.toRestorable
import com.emreuyar.pattern.di.IoDispatcher
import com.emreuyar.pattern.domain.repository.BackupRepository
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val database: AppDataBase,
    private val habitDao: HabitDao,
    private val settingsDao: SettingsDao,
    private val gson: Gson,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : BackupRepository {

    override suspend fun exportTo(uri: String): Result<Unit> = ioResult {
        val json = gson.toJson(createBackup())
        val stream = context.contentResolver.openOutputStream(uri.toUri())
            ?: throw IOException("Cannot write to the backup file")
        stream.bufferedWriter().use { it.write(json) }
    }

    override suspend fun importFrom(uri: String): Result<Unit> = ioResult {
        val stream = context.contentResolver.openInputStream(uri.toUri())
            ?: throw IOException("Cannot read the backup file")
        val backup = stream.bufferedReader().use { gson.fromJson(it, BackupDto::class.java) }
            ?: throw IOException("The backup file is empty")
        // Before the transaction, so that an invalid backup leaves the current data untouched.
        restore(backup.toRestorable())
    }

    private suspend fun createBackup() = backupOf(
        habits = habitDao.getAllHabitsOnce(),
        dailyStates = habitDao.getAllDailyStates().first(),
        settings = settingsDao.getSettingsOnce()
    )

    private suspend fun restore(backup: RestorableBackup) = database.withTransaction {
        habitDao.deleteAllDailyStates()
        habitDao.deleteAllHabits()
        settingsDao.deleteAllSettings()

        backup.habits.forEach { habitDao.upsertHabit(it) }
        backup.dailyStates.forEach { habitDao.upsertDailyState(it) }
        backup.settings?.let { settingsDao.upsertSettings(it) }
    }

    private suspend fun ioResult(block: suspend () -> Unit): Result<Unit> = withContext(ioDispatcher) {
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
