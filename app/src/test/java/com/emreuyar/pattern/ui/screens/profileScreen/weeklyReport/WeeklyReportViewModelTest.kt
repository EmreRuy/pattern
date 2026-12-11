package com.emreuyar.pattern.ui.screens.profileScreen.weeklyReport

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.emreuyar.pattern.domain.model.Focus
import com.emreuyar.pattern.domain.model.HabitConsistency
import com.emreuyar.pattern.domain.model.KeystoneAnalysis
import com.emreuyar.pattern.domain.model.KeystoneHabit
import com.emreuyar.pattern.domain.model.TimePeriod
import com.emreuyar.pattern.domain.model.WeeklyReport
import com.emreuyar.pattern.domain.usecase.GetFocusUseCase
import com.emreuyar.pattern.domain.usecase.GetKeystoneHabitUseCase
import com.emreuyar.pattern.domain.usecase.GetWeeklyReportUseCase
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.KeystoneUiState
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class WeeklyReportViewModelTest {

    private val currentWeek = LocalDate.of(2026, 12, 7)

    /** Habits exist from three weeks ago on. */
    private val getWeeklyReport = mockk<GetWeeklyReportUseCase> {
        every { this@mockk.invoke(any()) } answers {
            val weeksAgo = firstArg<Int>()
            flowOf(WeeklyReport(weekStart = currentWeek.minusWeeks(weeksAgo.toLong()), hasEarlierWeek = weeksAgo < 3))
        }
    }

    private val getFocus = mockk<GetFocusUseCase> {
        every { this@mockk.invoke() } returns flowOf(
            Focus(HabitConsistency(4, "Journal", "✍️", "#F2C6A0", completed = 9, scheduled = 30), weakDay = null, bestTime = TimePeriod.MORNING)
        )
    }

    private val getKeystoneHabit = mockk<GetKeystoneHabitUseCase> {
        every { this@mockk.invoke() } returns flowOf(
            KeystoneAnalysis.Found(KeystoneHabit(5, "Walk", "🚶", "#A6BDA0", rateWith = 0.8f, rateWithout = 0.5f))
        )
    }

    private fun viewModel() = WeeklyReportViewModel(SavedStateHandle(), getWeeklyReport, getFocus, getKeystoneHabit)

    @BeforeEach
    fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `the last full week is reported first`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.weeksAgo)
            assertEquals(currentWeek.minusWeeks(1), state.weekStart)
            assertFalse(state.isLoading)
        }
    }

    @Test
    fun `going back stops at the first week`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onPreviousWeek()
            assertEquals(2, awaitItem().weeksAgo)
            viewModel.onPreviousWeek()
            assertEquals(3, awaitItem().weeksAgo)
            viewModel.onPreviousWeek()
            expectNoEvents()
        }
    }

    @Test
    fun `going forward stops at the current week`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onNextWeek()
            assertEquals(0, awaitItem().weeksAgo)
            viewModel.onNextWeek()
            expectNoEvents()
        }
    }

    @Test
    fun `the focus of this week follows the last week, not older ones`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            assertEquals("Journal", awaitItem().focus?.name)
            viewModel.onPreviousWeek()
            assertNull(awaitItem().focus)
        }
    }

    @Test
    fun `the keystone habit follows the last week, not older ones`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            val keystone = awaitItem().keystone
            assertTrue(keystone is KeystoneUiState.Found)
            assertEquals("Walk", (keystone as KeystoneUiState.Found).name)
            viewModel.onPreviousWeek()
            assertNull(awaitItem().keystone)
        }
    }

    @Test
    fun `browsing the weeks does not compute the advice again`() = runTest {
        val viewModel = viewModel()

        viewModel.uiState.test {
            awaitItem()
            viewModel.onPreviousWeek()
            awaitItem()
            viewModel.onNextWeek()
            awaitItem()
        }
        verify(exactly = 1) { getFocus() }
        verify(exactly = 1) { getKeystoneHabit() }
    }
}
