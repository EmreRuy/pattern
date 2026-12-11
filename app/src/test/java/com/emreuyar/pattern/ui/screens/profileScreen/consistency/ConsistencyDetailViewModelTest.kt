package com.emreuyar.pattern.ui.screens.profileScreen.consistency

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.emreuyar.pattern.domain.model.ConsistencyRanking
import com.emreuyar.pattern.domain.model.HabitConsistency
import com.emreuyar.pattern.domain.model.InsightPeriod
import com.emreuyar.pattern.domain.usecase.GetConsistencyRankingUseCase
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ConsistencyDetailViewModelTest {

    private fun habit(id: Int) = HabitConsistency(id, "Habit $id", "📚", "#A6BFE8", completed = 3, scheduled = 6)

    private val rankingByPeriod = mapOf(
        InsightPeriod.WEEK to ConsistencyRanking(mostConsistent = listOf(habit(1))),
        InsightPeriod.MONTH to ConsistencyRanking(
            mostConsistent = listOf(habit(2)),
            needsAttention = listOf(habit(3))
        ),
        InsightPeriod.QUARTER to ConsistencyRanking(mostConsistent = listOf(habit(4)))
    )
    private val getRanking = mockk<GetConsistencyRankingUseCase> {
        every { this@mockk.invoke(any()) } answers { flowOf(rankingByPeriod.getValue(firstArg())) }
    }

    @BeforeEach
    fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `the last 30 days are ranked first`() = runTest {
        val viewModel = ConsistencyDetailViewModel(SavedStateHandle(), getRanking)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(InsightPeriod.MONTH, state.period)
            assertEquals(listOf(2), state.mostConsistent.map { it.habitId })
            assertFalse(state.isLoading)
        }
    }

    @Test
    fun `selecting a period ranks the habits of that period`() = runTest {
        val viewModel = ConsistencyDetailViewModel(SavedStateHandle(), getRanking)

        viewModel.uiState.test {
            awaitItem()
            viewModel.onPeriodSelected(InsightPeriod.WEEK)

            val state = awaitItem()
            assertEquals(InsightPeriod.WEEK, state.period)
            assertEquals(listOf(1), state.mostConsistent.map { it.habitId })
            assertEquals(emptyList<Int>(), state.needsAttention.map { it.habitId })
        }
    }

    @Test
    fun `the selected period is restored after process death`() = runTest {
        val savedState = SavedStateHandle()
        ConsistencyDetailViewModel(savedState, getRanking).onPeriodSelected(InsightPeriod.QUARTER)

        ConsistencyDetailViewModel(savedState, getRanking).uiState.test {
            assertEquals(InsightPeriod.QUARTER, awaitItem().period)
        }
    }

    @Test
    fun `the most consistent habits and those that need attention come from the period`() = runTest {
        val viewModel = ConsistencyDetailViewModel(SavedStateHandle(), getRanking)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(listOf(2), state.mostConsistent.map { it.habitId })
            assertEquals(listOf(3), state.needsAttention.map { it.habitId })
        }
    }
}
