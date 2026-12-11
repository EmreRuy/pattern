package com.emreuyar.pattern.data.scheduler

import com.emreuyar.pattern.domain.usecase.RescheduleRemindersUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.IOException

class RemindersOnThisDeviceTest {

    @TempDir
    lateinit var noBackupDir: File

    private val marker get() = File(noBackupDir, "reminders_set")
    private val rescheduleReminders = mockk<RescheduleRemindersUseCase>(relaxed = true)

    private fun TestScope.reminders() = RemindersOnThisDevice(marker, rescheduleReminders, this)

    @Test
    fun `the first launch on a device sets every reminder`() = runTest {
        reminders().setUpOnFirstLaunch()
        advanceUntilIdle()

        coVerify(exactly = 1) { rescheduleReminders() }
        assertTrue(marker.exists())
    }

    @Test
    fun `later launches leave the reminders alone`() = runTest {
        reminders().setUpOnFirstLaunch()
        advanceUntilIdle()
        reminders().setUpOnFirstLaunch()
        advanceUntilIdle()

        coVerify(exactly = 1) { rescheduleReminders() }
    }

    @Test
    fun `a restore from Android's backup, which leaves out the marker, sets them again`() = runTest {
        reminders().setUpOnFirstLaunch()
        advanceUntilIdle()
        marker.delete()

        reminders().setUpOnFirstLaunch()
        advanceUntilIdle()

        coVerify(exactly = 2) { rescheduleReminders() }
    }

    @Test
    fun `a failure tries again at the next launch`() = runTest {
        coEvery { rescheduleReminders() } throws IOException("Database unavailable")
        reminders().setUpOnFirstLaunch()
        advanceUntilIdle()
        assertFalse(marker.exists())

        coEvery { rescheduleReminders() } returns Unit
        reminders().setUpOnFirstLaunch()
        advanceUntilIdle()

        assertTrue(marker.exists())
    }
}
