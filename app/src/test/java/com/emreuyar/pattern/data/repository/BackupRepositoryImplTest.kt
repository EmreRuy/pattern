package com.emreuyar.pattern.data.repository

import android.content.Context
import android.net.Uri
import com.emreuyar.pattern.data.local.dao.HabitDao
import com.emreuyar.pattern.data.local.dao.SettingsDao
import com.emreuyar.pattern.data.local.db.AppDataBase
import com.emreuyar.pattern.data.local.entity.Habit
import com.emreuyar.pattern.data.local.entity.HabitDailyState
import com.emreuyar.pattern.data.local.entity.HabitType
import com.emreuyar.pattern.data.model.BackupDto
import com.emreuyar.pattern.data.model.InvalidBackupException
import com.emreuyar.pattern.data.model.requireValid
import com.emreuyar.pattern.domain.pro.FreeTier
import com.google.gson.Gson
import io.mockk.Called
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import androidx.room.withTransaction
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.io.ByteArrayInputStream

class BackupRepositoryImplTest {

    private val gson = Gson()

    private fun habit(id: Int, scheduledDays: Int) = Habit(
        id = id,
        name = "Habit $id",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = scheduledDays,
        iconCode = "⭐",
        startDate = "2026-01-05"
    )

    private fun backup(vararg habits: Habit) = BackupDto(habits.toList(), emptyList(), null)

    @ParameterizedTest
    @ValueSource(ints = [1, 0b0010101, 0b1111111])
    fun `scheduled days from 1 to 127 are valid`(scheduledDays: Int) {
        assertDoesNotThrow { backup(habit(1, scheduledDays)).requireValid() }
    }

    @ParameterizedTest
    @ValueSource(ints = [0, 128, 255, -1, Int.MIN_VALUE])
    fun `scheduled days outside 1 to 127 are invalid`(scheduledDays: Int) {
        assertThrows<InvalidBackupException> { backup(habit(1, scheduledDays)).requireValid() }
    }

    @Test
    fun `one invalid habit makes the whole backup invalid`() {
        assertThrows<InvalidBackupException> {
            backup(habit(1, 0b1111111), habit(2, 0), habit(3, 1)).requireValid()
        }
    }

    private fun backupWithDay(isCompleted: Boolean, xpEarned: Int) = BackupDto(
        habits = listOf(habit(1, 0b1111111)),
        dailyStates = listOf(
            HabitDailyState(habitId = 1, date = "2026-01-05", isCompleted = isCompleted, xpEarned = xpEarned)
        ),
        settings = null
    )

    @Test
    fun `a completed day with its XP is valid`() {
        assertDoesNotThrow { backupWithDay(isCompleted = true, xpEarned = 20).requireValid() }
        assertDoesNotThrow { backupWithDay(isCompleted = false, xpEarned = 0).requireValid() }
    }

    @Test
    fun `negative XP is invalid`() {
        assertThrows<InvalidBackupException> { backupWithDay(isCompleted = true, xpEarned = -15).requireValid() }
    }

    @Test
    fun `XP on a day that is not completed is invalid`() {
        assertThrows<InvalidBackupException> { backupWithDay(isCompleted = false, xpEarned = 15).requireValid() }
    }

    @Test
    fun `a backup without habits is valid`() {
        assertDoesNotThrow { backup().requireValid() }
    }

    @Test
    fun `a backup file without scheduled days is invalid`() {
        val oldFormat = """{"habits":[{"id":1,"name":"Read","type":"TASK","iconCode":"⭐"}],"daily_states":[]}"""

        val parsed = gson.fromJson(oldFormat, BackupDto::class.java)

        assertThrows<InvalidBackupException> { parsed.requireValid() }
    }

    // importFrom

    private val database = mockk<AppDataBase>()
    private val habitDao = mockk<HabitDao>()
    private val settingsDao = mockk<SettingsDao>()

    @BeforeEach
    fun mockUri() {
        mockkStatic(Uri::class)
        every { Uri.parse(any()) } returns mockk()
    }

    @AfterEach
    fun unmockUri() = unmockkStatic(Uri::class)

    private fun repositoryReading(json: String, dispatcher: CoroutineDispatcher): BackupRepositoryImpl {
        val context = mockk<Context> {
            every { contentResolver.openInputStream(any()) } returns ByteArrayInputStream(json.toByteArray())
        }
        return BackupRepositoryImpl(context, database, habitDao, settingsDao, gson, dispatcher)
    }

    @Test
    fun `an invalid backup fails the import and leaves the current data untouched`() = runTest {
        val json = gson.toJson(backup(habit(1, 0b1111111), habit(2, 200)))
        val repository = repositoryReading(json, StandardTestDispatcher(testScheduler))

        val result = repository.importFrom("content://backup.json")

        assertTrue(result.isFailure)
        assertInstanceOf(InvalidBackupException::class.java, result.exceptionOrNull())
        // No transaction was started and nothing was deleted or written.
        verify { listOf(database, habitDao, settingsDao) wasNot Called }
    }

    @Test
    fun `a backup with more habits than the free tier is imported in full`() = runTest {
        val habits = (1..FreeTier.MAX_HABITS + 3).map { habit(it, 0b1111111) }
        val repository = repositoryReading(gson.toJson(backup(*habits.toTypedArray())), StandardTestDispatcher(testScheduler))
        mockkStatic(RoomTransactions) {
            coEvery { database.withTransaction(captureLambda<suspend () -> Any?>()) } coAnswers {
                lambda<suspend () -> Any?>().captured.invoke()
            }
            coEvery { habitDao.deleteAllHabits() } returns Unit
            coEvery { habitDao.deleteAllDailyStates() } returns Unit
            coEvery { settingsDao.deleteAllSettings() } returns Unit
            coEvery { habitDao.upsertHabit(any()) } returns 0L

            val result = repository.importFrom("content://backup.json")

            assertTrue(result.isSuccess)
            // The free tier is only checked when adding a habit, never when importing.
            coVerify(exactly = habits.size) { habitDao.upsertHabit(any()) }
        }
    }

    private companion object {
        /** Where Room's withTransaction is declared. */
        const val RoomTransactions = "androidx.room.RoomDatabaseKt"
    }
}
