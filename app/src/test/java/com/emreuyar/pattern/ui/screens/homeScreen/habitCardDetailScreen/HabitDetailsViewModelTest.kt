package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.model.HabitWithHistory
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.streak.StreakCalculatorImpl
import com.emreuyar.pattern.domain.usecase.DeleteHabitUseCase
import com.emreuyar.pattern.testing.FakeAppClock
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException
import java.time.DayOfWeek
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class HabitDetailsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val today = LocalDate.of(2026, 1, 5)

    private val habit = Habit(
        id = 7,
        name = "Read",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "📚",
        createdAt = 0L,
        accentColorHex = "#A6BFE8",
        reminderTime = null,
        motivation = null,
        startDate = today.minusDays(10)
    )

    /** What the database holds for the habit: null once it is deleted. */
    private val stored = MutableStateFlow<HabitWithHistory?>(HabitWithHistory(habit, emptyList()))

    private val repository = mockk<HabitRepository>()
    private val deleteHabit = mockk<DeleteHabitUseCase>()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { repository.getHabitWithHistoryStream(7) } returns stored
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = HabitDetailsViewModel(
        repository = repository,
        deleteHabit = deleteHabit,
        streakCalculator = StreakCalculatorImpl(),
        clock = FakeAppClock().apply { setLocal(today) },
        defaultDispatcher = testDispatcher,
        savedStateHandle = SavedStateHandle(mapOf("habitId" to 7))
    )

    private val HabitDetailsViewModel.success: HabitDetailsUiState.Success
        get() = assertInstanceOf(HabitDetailsUiState.Success::class.java, uiState.value)

    @Test
    fun `the page closes only once the habit is deleted, and shows it until then`() = runTest {
        val deletion = CompletableDeferred<Unit>()
        coEvery { deleteHabit(7) } coAnswers {
            stored.value = null
            deletion.await()
        }
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertFalse(viewModel.success.isDeleted)

            viewModel.onDelete()
            // The habit is gone from the database, but the deletion has not finished yet.
            assertEquals("Read", viewModel.success.habit.name)
            assertFalse(viewModel.success.isDeleted)

            deletion.complete(Unit)
            assertTrue(viewModel.success.isDeleted)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a failed deletion keeps the page open and says so`() = runTest {
        coEvery { deleteHabit(7) } throws IOException("disk full")
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onDelete()

            assertFalse(viewModel.success.isDeleted)
            assertEquals(R.string.error_generic, viewModel.success.message)

            viewModel.onMessageShown()
            assertNull(viewModel.success.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `the deletion can be tried again after it failed`() = runTest {
        coEvery { deleteHabit(7) } throws IOException("disk full") andThen Unit
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onDelete()
            viewModel.onDelete()

            assertTrue(viewModel.success.isDeleted)
            coVerify(exactly = 2) { deleteHabit(7) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a second tap while deleting does not delete twice`() = runTest {
        val deletion = CompletableDeferred<Unit>()
        coEvery { deleteHabit(7) } coAnswers { deletion.await() }
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onDelete()
            viewModel.onDelete()
            deletion.complete(Unit)

            coVerify(exactly = 1) { deleteHabit(7) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a habit that is gone without being deleted here is an error`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            stored.value = null

            assertEquals(HabitDetailsUiState.Error, viewModel.uiState.value)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
