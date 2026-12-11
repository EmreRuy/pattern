package com.emreuyar.pattern.ui.screens.homeScreen

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.model.Settings
import com.emreuyar.pattern.domain.repository.DailyLogRepository
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.streak.StreakCalculatorImpl
import com.emreuyar.pattern.domain.usecase.GetHabitProjectionDataUseCase
import com.emreuyar.pattern.domain.usecase.UpdateHabitProgressUseCase
import com.emreuyar.pattern.testing.FakeAppClock
import com.emreuyar.pattern.ui.screens.homeScreen.mapper.HabitProjectionMapper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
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
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val clock = FakeAppClock(currentZone = ZoneId.of("UTC")).apply {
        setLocal(LocalDate.of(2026, 1, 5))
    }

    private val habitsFlow = MutableStateFlow<List<Habit>>(emptyList())
    private val settingsFlow = MutableStateFlow<Settings?>(Settings())
    private val statesFlow = MutableStateFlow<List<HabitDailyState>>(emptyList())

    private val habitRepository = mockk<HabitRepository>(relaxed = true)
    private val dailyLogRepository = mockk<DailyLogRepository>(relaxed = true)
    private val updateHabitProgress = mockk<UpdateHabitProgressUseCase>(relaxed = true)

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { habitRepository.getAllHabitsStream() } returns habitsFlow
        every { habitRepository.getSettingsStream() } returns settingsFlow
        every { dailyLogRepository.getCompletedDatesStream() } returns MutableStateFlow(emptyMap())
        every { dailyLogRepository.getDailyStatesInRangeStream(any(), any()) } returns statesFlow
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) = HomeViewModel(
        habitRepository = habitRepository,
        getHabitProjectionDataUseCase = GetHabitProjectionDataUseCase(
            habitRepository, dailyLogRepository, StreakCalculatorImpl()
        ),
        updateHabitProgressUseCase = updateHabitProgress,
        projectionMapper = HabitProjectionMapper(),
        savedStateHandle = savedStateHandle,
        clock = clock,
        defaultDispatcher = testDispatcher
    )

    private fun habit(id: Int = 1, name: String = "Read") = Habit(
        id = id,
        name = name,
        type = HabitType.BUILD,
        durationInMinutes = 30,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "🔥",
        createdAt = clock.today().minusDays(10).atStartOfDay(clock.zone()).toInstant().toEpochMilli(),
        accentColorHex = "#264653",
        reminderTime = null,
        motivation = null,
        startDate = clock.today().minusDays(10)
    )

    @Test
    fun `initial state is loading success`() {
        val viewModel = createViewModel()
        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Success && state.isLoading)
    }

    @Test
    fun `projection lists scheduled habits for the selected date`() = runTest {
        habitsFlow.value = listOf(habit())
        val viewModel = createViewModel()

        viewModel.uiState.test {
            var state = awaitItem() as HomeUiState.Success
            while (state.isLoading) state = awaitItem() as HomeUiState.Success

            assertTrue(state.hasAnyHabits)
            val cards = viewModel.project(clock.today())
            assertEquals(1, cards.size)
            assertEquals("Read", cards.first().name)
        }
    }

    @Test
    fun `selecting a date updates selected date`() = runTest {
        val viewModel = createViewModel()
        val tomorrow = clock.today().plusDays(1)

        viewModel.uiState.test {
            var state = awaitItem() as HomeUiState.Success
            viewModel.onEvent(HomeUiEvent.OnDateSelected(tomorrow))
            while (state.selectedDate != tomorrow) state = awaitItem() as HomeUiState.Success
            assertFalse(state.isSelectedDateToday)
        }
    }

    @Test
    fun `resume after midnight moves today selection to the new day`() = runTest {
        val viewModel = createViewModel()
        val start = clock.today()

        viewModel.uiState.test {
            var state = awaitItem() as HomeUiState.Success
            assertEquals(start, state.selectedDate)

            clock.setLocal(start.plusDays(1))
            viewModel.onEvent(HomeUiEvent.OnResume)

            while (state.selectedDate != start.plusDays(1)) state = awaitItem() as HomeUiState.Success
            assertEquals(start.plusDays(1), state.today)
            assertTrue(state.isSelectedDateToday)
        }
    }

    @Test
    fun `progress that cannot be saved is told to the user once`() = runTest {
        coEvery { updateHabitProgress.toggleTask(1, clock.today(), true) } throws IOException("disk full")
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onEvent(HomeUiEvent.OnTaskToggle(habitId = 1, date = clock.today(), completed = true))
            assertEquals(R.string.error_generic, (viewModel.uiState.value as HomeUiState.Success).message)

            viewModel.onEvent(HomeUiEvent.OnMessageShown)
            assertNull((viewModel.uiState.value as HomeUiState.Success).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `saved progress shows no message`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onEvent(HomeUiEvent.OnTaskToggle(habitId = 1, date = clock.today(), completed = true))

            coVerify { updateHabitProgress.toggleTask(1, clock.today(), true) }
            assertNull((viewModel.uiState.value as HomeUiState.Success).message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resume after midnight keeps an explicitly selected past date`() = runTest {
        val past = clock.today().minusDays(3)
        val viewModel = createViewModel(SavedStateHandle(mapOf("selected_date" to past)))

        viewModel.uiState.test {
            var state = awaitItem() as HomeUiState.Success
            while (state.isLoading) state = awaitItem() as HomeUiState.Success

            clock.setLocal(clock.today().plusDays(1))
            viewModel.onEvent(HomeUiEvent.OnResume)

            state = viewModel.uiState.value as HomeUiState.Success
            assertEquals(past, state.selectedDate)
            cancelAndIgnoreRemainingEvents()
            assertFalse(state.isSelectedDateToday)
        }
    }
}
