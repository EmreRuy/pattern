package com.example.pattern.ui.screens.homeScreen.components

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.repository.DailyLogRepository
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.usecase.GetHabitListWithStatusUseCase
import com.example.pattern.testing.FakeAppClock
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.ZoneId
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class HabitListViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val defaultLocale = Locale.getDefault()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        Locale.setDefault(Locale.forLanguageTag("tr"))
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        Locale.setDefault(defaultLocale)
    }

    private fun createViewModel(vararg names: String): HabitListViewModel {
        val habitRepository = mockk<HabitRepository> {
            every { getAllHabitsStream() } returns flowOf(names.mapIndexed { index, name -> habit(index, name) })
        }
        val dailyLogRepository = mockk<DailyLogRepository> {
            every { getDailyStatesForDate(any()) } returns flowOf(emptyList())
        }
        return HabitListViewModel(
            getHabitListWithStatusUseCase = GetHabitListWithStatusUseCase(habitRepository, dailyLogRepository),
            clock = FakeAppClock(currentZone = ZoneId.of("UTC")),
            defaultDispatcher = testDispatcher
        )
    }

    private fun habit(id: Int, name: String) = Habit(
        id = id,
        name = name,
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "",
        isCompleted = false,
        createdAt = 0L,
        accentColorHex = "#264653",
        reminderTime = null,
        motivation = null
    )

    private val HabitListUiState.names get() = habits.map { it.habit.name }

    @Test
    fun `habits are sorted alphabetically regardless of case`() = runTest(testDispatcher) {
        val state = createViewModel("Zumba", "çizim", "Dans", "ceviz").uiState.first { !it.isLoading }

        assertEquals(listOf("ceviz", "çizim", "Dans", "Zumba"), state.names)
    }

    @Test
    fun `search filters the list but not the summary`() = runTest(testDispatcher) {
        val viewModel = createViewModel("Kitap oku", "Koşu")
        viewModel.onSearchQueryChange(" kitap ")

        val state = viewModel.uiState.first { !it.isLoading }

        assertEquals(listOf("Kitap oku"), state.names)
        assertEquals(2, state.summary.total)
    }

    @Test
    fun `search without matches still knows that there are habits`() = runTest(testDispatcher) {
        val viewModel = createViewModel("Koşu")
        viewModel.onSearchQueryChange("yüzme")

        val state = viewModel.uiState.first { !it.isLoading }

        assertEquals(emptyList<String>(), state.names)
        assertEquals(1, state.summary.total)
    }
}
