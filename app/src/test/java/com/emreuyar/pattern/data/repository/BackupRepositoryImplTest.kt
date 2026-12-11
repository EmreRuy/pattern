package com.emreuyar.pattern.data.repository

import android.content.Context
import android.net.Uri
import com.emreuyar.pattern.data.local.dao.HabitDao
import com.emreuyar.pattern.data.local.dao.SettingsDao
import com.emreuyar.pattern.data.local.db.AppDataBase
import com.emreuyar.pattern.data.local.entity.Habit
import com.emreuyar.pattern.data.local.entity.HabitDailyState
import com.emreuyar.pattern.data.local.entity.HabitType
import com.emreuyar.pattern.data.local.entity.SettingsEntity
import com.emreuyar.pattern.data.model.backup.BackupDto
import com.emreuyar.pattern.data.model.backup.InvalidBackupException
import com.emreuyar.pattern.data.model.backup.backupOf
import com.emreuyar.pattern.data.model.backup.toRestorable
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
import org.junit.jupiter.api.Assertions.assertEquals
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

    private fun backup(vararg habits: Habit) = backupOf(habits.toList(), emptyList(), null)

    @ParameterizedTest
    @ValueSource(ints = [1, 0b0010101, 0b1111111])
    fun `scheduled days from 1 to 127 are valid`(scheduledDays: Int) {
        assertDoesNotThrow { backup(habit(1, scheduledDays)).toRestorable() }
    }

    @ParameterizedTest
    @ValueSource(ints = [0, 128, 255, -1, Int.MIN_VALUE])
    fun `scheduled days outside 1 to 127 are invalid`(scheduledDays: Int) {
        assertThrows<InvalidBackupException> { backup(habit(1, scheduledDays)).toRestorable() }
    }

    @Test
    fun `one invalid habit makes the whole backup invalid`() {
        assertThrows<InvalidBackupException> {
            backup(habit(1, 0b1111111), habit(2, 0), habit(3, 1)).toRestorable()
        }
    }

    private fun backupWithDay(isCompleted: Boolean, xpEarned: Int) = backupOf(
        habits = listOf(habit(1, 0b1111111)),
        dailyStates = listOf(
            HabitDailyState(habitId = 1, date = "2026-01-05", isCompleted = isCompleted, xpEarned = xpEarned)
        ),
        settings = null
    )

    @Test
    fun `a completed day with its XP is valid`() {
        assertDoesNotThrow { backupWithDay(isCompleted = true, xpEarned = 20).toRestorable() }
        assertDoesNotThrow { backupWithDay(isCompleted = false, xpEarned = 0).toRestorable() }
    }

    @Test
    fun `negative XP is invalid`() {
        assertThrows<InvalidBackupException> { backupWithDay(isCompleted = true, xpEarned = -15).toRestorable() }
    }

    @Test
    fun `XP on a day that is not completed is invalid`() {
        assertThrows<InvalidBackupException> { backupWithDay(isCompleted = false, xpEarned = 15).toRestorable() }
    }

    @Test
    fun `a backup without habits is valid`() {
        assertDoesNotThrow { backup().toRestorable() }
    }

    @Test
    fun `a backup file without scheduled days is invalid`() {
        val oldFormat = """{"habits":[{"id":1,"name":"Read","type":"TASK","iconCode":"⭐"}],"daily_states":[]}"""

        val parsed = gson.fromJson(oldFormat, BackupDto::class.java)

        assertThrows<InvalidBackupException> { parsed.toRestorable() }
    }

    @Test
    fun `a backup file without a habit's name is invalid`() {
        val json = """{"habits":[{"id":1,"type":"TASK","iconCode":"⭐","scheduledDays":127}]}"""

        assertThrows<InvalidBackupException> { gson.fromJson(json, BackupDto::class.java).toRestorable() }
    }

    @Test
    fun `a backup file with an unknown habit type is invalid`() {
        val json = """{"habits":[{"id":1,"name":"Read","type":"SLEEP","iconCode":"⭐","scheduledDays":127}]}"""

        assertThrows<InvalidBackupException> { gson.fromJson(json, BackupDto::class.java).toRestorable() }
    }

    @Test
    fun `values an older backup file leaves out get their defaults`() {
        val json = """{"habits":[{"id":1,"name":"Read","type":"TASK","iconCode":"⭐","scheduledDays":127}],
            "daily_states":[{"habitId":1,"date":"2026-01-05"}]}"""

        val restorable = gson.fromJson(json, BackupDto::class.java).toRestorable()

        val habit = restorable.habits.single()
        assertEquals("2024-01-01", habit.startDate)
        assertEquals("#77DD77", habit.accentColorHex)
        val day = restorable.dailyStates.single()
        assertEquals(false, day.isCompleted)
        assertEquals(0, day.xpEarned)
        assertEquals(null, restorable.settings)
    }

    @Test
    fun `a backup restores exactly what it saved`() {
        val habits = listOf(habit(1, 0b1111111).copy(reminderTime = "09:00", motivation = "Why", taskCount = 3))
        val days = listOf(
            HabitDailyState(habitId = 1, date = "2026-01-05", accumulatedTimeMs = 60_000, isCompleted = true,
                completedCount = 3, completedAtMs = 1_000L, xpEarned = 20)
        )
        val settings = SettingsEntity(quietHoursEnabled = true, startTime = "23:00", endTime = "07:00")

        val json = gson.toJson(backupOf(habits, days, settings))
        val restorable = gson.fromJson(json, BackupDto::class.java).toRestorable()

        assertEquals(habits, restorable.habits)
        assertEquals(days, restorable.dailyStates)
        assertEquals(settings, restorable.settings)
    }

    @Test
    fun `the JSON names of a backup do not change`() {
        val json = gson.toJsonTree(
            backupOf(
                habits = listOf(habit(1, 0b1111111).copy(reminderTime = "09:00", motivation = "Why", taskCount = 3, durationInMinutes = 30)),
                dailyStates = listOf(HabitDailyState(habitId = 1, date = "2026-01-05", activeSessionStartMs = 5L, completedAtMs = 1L)),
                settings = SettingsEntity()
            )
        ).asJsonObject

        assertEquals(setOf("habits", "daily_states", "settings"), json.keySet())
        assertEquals(
            setOf("id", "name", "type", "durationInMinutes", "scheduledDays", "iconCode", "createdAt",
                "accentColorHex", "reminderTime", "motivation", "taskCount", "startDate"),
            json["habits"].asJsonArray[0].asJsonObject.keySet()
        )
        assertEquals(
            setOf("habitId", "date", "accumulatedTimeMs", "activeSessionStartMs", "isCompleted", "completedCount",
                "completedAtMs", "xpEarned"),
            json["daily_states"].asJsonArray[0].asJsonObject.keySet()
        )
        assertEquals(setOf("id", "quietHoursEnabled", "startTime", "endTime"), json["settings"].asJsonObject.keySet())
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
