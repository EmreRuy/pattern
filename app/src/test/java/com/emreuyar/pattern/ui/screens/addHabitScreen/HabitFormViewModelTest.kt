package com.emreuyar.pattern.ui.screens.addHabitScreen

import androidx.lifecycle.SavedStateHandle
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.EmojiCategory
import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDraft
import com.emreuyar.pattern.domain.model.HabitEmoji
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.repository.EmojiRepository
import com.emreuyar.pattern.domain.model.ProAccess
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.testing.FakeProRepository
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.domain.usecase.CreateHabitResult
import com.emreuyar.pattern.domain.usecase.CreateHabitUseCase
import com.emreuyar.pattern.domain.usecase.UpdateHabitUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException
import java.time.DayOfWeek
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class HabitFormViewModelTest {

    private val water = HabitEmoji("💧", EmojiCategory.entries[1], listOf("water"))
    private val run = HabitEmoji("🏃", EmojiCategory.entries[2], listOf("run"))
    private val draft = HabitDraft(
        name = "Read",
        type = HabitType.BUILD,
        iconCode = "📚",
        accentColorHex = "#264653",
        scheduledDays = listOf(DayOfWeek.TUESDAY),
        durationInMinutes = 90,
        taskCount = 1,
        reminderTime = "07:30",
        motivation = "Grow"
    )

    private val habitRepository = mockk<HabitRepository>()
    private val createHabit = mockk<CreateHabitUseCase> {
        coEvery { this@mockk.invoke(any()) } returns CreateHabitResult.Created
    }
    private val proRepository = FakeProRepository()
    private val updateHabit = mockk<UpdateHabitUseCase>(relaxUnitFun = true)
    private val emojiRepository = mockk<EmojiRepository> {
        every { getAllEmojis() } returns flowOf(listOf(water, run))
        every { getCategories() } returns flowOf(EmojiCategory.entries)
    }

    @BeforeEach
    fun setup() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    private fun savedState(habitId: Int? = null) =
        SavedStateHandle(if (habitId == null) emptyMap() else mapOf("habitId" to habitId))

    private fun viewModel(habitId: Int? = null, savedState: SavedStateHandle = savedState(habitId)) =
        HabitFormViewModel(habitRepository, emojiRepository, createHabit, updateHabit, proRepository, savedState)

    private val HabitFormViewModel.state get() = uiState.value

    @Test
    fun `typed text is available immediately`() = runTest {
        val viewModel = viewModel()
        viewModel.onNameChange("Run")
        assertEquals("Run", viewModel.state.habitName)
    }

    @Test
    fun `text beyond the limits is cut off`() = runTest {
        val viewModel = viewModel()

        viewModel.onNameChange("a".repeat(21))
        viewModel.onMotivationChange("b".repeat(201))

        assertEquals("a".repeat(20), viewModel.state.habitName)
        assertEquals("b".repeat(200), viewModel.state.motivation)
    }

    @Test
    fun `text within the limits is kept whole`() = runTest {
        val viewModel = viewModel()

        viewModel.onMotivationChange("b".repeat(200))

        assertEquals("b".repeat(200), viewModel.state.motivation)
    }

    @Test
    fun `emojis are filtered by query and category`() = runTest {
        val viewModel = viewModel()
        viewModel.onEmojiSearchQueryChange("WAT")
        advanceUntilIdle()
        assertEquals(listOf(water), viewModel.state.filteredEmojis)

        viewModel.onEmojiSearchQueryChange("")
        viewModel.onEmojiCategoryChange(run.category)
        advanceUntilIdle()
        assertEquals(listOf(run), viewModel.state.filteredEmojis)
    }

    @Test
    fun `missing input is reported instead of saved`() = runTest {
        val viewModel = viewModel()
        viewModel.save()
        assertEquals(R.string.add_error_name, viewModel.state.message)

        viewModel.onNameChange("Run")
        DayOfWeek.entries.forEach(viewModel::onDayToggle)
        viewModel.save()
        assertEquals(R.string.add_error_days, viewModel.state.message)

        advanceUntilIdle()
        coVerify(exactly = 0) { createHabit(any()) }
    }

    @Test
    fun `toggled days stay in week order`() = runTest {
        val viewModel = viewModel()
        viewModel.onDayToggle(DayOfWeek.MONDAY)
        assertEquals(DayOfWeek.entries - DayOfWeek.MONDAY, viewModel.state.scheduledDays)

        viewModel.onDayToggle(DayOfWeek.MONDAY)
        assertEquals(DayOfWeek.entries.toList(), viewModel.state.scheduledDays)
    }

    @Test
    fun `saving repeatedly creates one habit`() = runTest {
        val viewModel = viewModel()
        viewModel.onNameChange("Run")
        viewModel.save()
        viewModel.save()
        advanceUntilIdle()
        viewModel.save()
        advanceUntilIdle()

        coVerify(exactly = 1) { createHabit(any()) }
        assertTrue(viewModel.state.isFinished)
    }

    @Test
    fun `saving can be retried after a failure`() = runTest {
        coEvery { createHabit(any()) } throws IOException() andThen CreateHabitResult.Created
        val viewModel = viewModel()
        viewModel.onNameChange("Run")
        viewModel.save()
        advanceUntilIdle()
        assertEquals(R.string.error_generic, viewModel.state.message)
        assertFalse(viewModel.state.isFinished)

        viewModel.save()
        advanceUntilIdle()
        assertTrue(viewModel.state.isFinished)
    }

    @Test
    fun `editing starts with the habit and changes only the input`() = runTest {
        coEvery { habitRepository.getHabitOnce(7) } returns draft.toHabit(7, 0, LocalDate.of(2026, 1, 5))
        val viewModel = viewModel(habitId = 7)
        assertTrue(viewModel.state.isLoading)
        advanceUntilIdle()
        assertFalse(viewModel.state.isLoading)

        viewModel.onNameChange("Read more")
        viewModel.save()
        advanceUntilIdle()

        coVerify { updateHabit(7, draft.copy(name = "Read more")) }
        assertTrue(viewModel.state.isFinished)
    }

    @Test
    fun `the input survives the process being killed`() = runTest {
        val savedState = savedState()
        viewModel(savedState = savedState).apply {
            onNameChange("Run")
            onTypeChange(HabitType.TASK)
            onDayToggle(DayOfWeek.MONDAY)
            onTaskCountChange(3)
            onReminderEnabledChange(enabled = true, canNotify = true)
            onReminderTimeChange("06:45")
            onMotivationChange("Stay fit")
        }
        advanceUntilIdle()

        val restored = viewModel(savedState = savedState).state
        assertEquals("Run", restored.habitName)
        assertEquals(HabitType.TASK, restored.habitType)
        assertEquals(DayOfWeek.entries - DayOfWeek.MONDAY, restored.scheduledDays)
        assertEquals(3, restored.taskCount)
        assertTrue(restored.reminderEnabled)
        assertEquals("06:45", restored.reminderTime)
        assertEquals("Stay fit", restored.motivation)
    }

    @Test
    fun `a restored edit keeps the user's changes instead of the stored habit`() = runTest {
        coEvery { habitRepository.getHabitOnce(7) } returns draft.toHabit(7, 0, LocalDate.of(2026, 1, 5))
        val savedState = savedState(habitId = 7)
        viewModel(habitId = 7, savedState).apply {
            advanceUntilIdle()
            onNameChange("Read more")
        }
        advanceUntilIdle()

        val restored = viewModel(habitId = 7, savedState)
        advanceUntilIdle()

        assertFalse(restored.state.isLoading)
        assertEquals("Read more", restored.state.habitName)
    }

    @Test
    fun `a habit still loading is loaded again, not restored as a blank form`() = runTest {
        val habit = draft.toHabit(7, 0, LocalDate.of(2026, 1, 5))
        val neverRead = CompletableDeferred<Habit>()
        coEvery { habitRepository.getHabitOnce(7) } coAnswers { neverRead.await() } andThen habit
        val savedState = savedState(habitId = 7)
        viewModel(habitId = 7, savedState)
        runCurrent()
        // The process is killed before the habit has been read.

        val restored = viewModel(habitId = 7, savedState)
        advanceUntilIdle()

        assertEquals("Read", restored.state.habitName)
    }

    @Test
    fun `editing a deleted habit closes the page`() = runTest {
        coEvery { habitRepository.getHabitOnce(7) } returns null
        val viewModel = viewModel(habitId = 7)
        advanceUntilIdle()
        assertTrue(viewModel.state.isFinished)
    }

    @Test
    fun `a reminder is turned on once notifications are allowed`() = runTest {
        val viewModel = viewModel()
        viewModel.onReminderEnabledChange(enabled = true, canNotify = false)
        assertFalse(viewModel.state.reminderEnabled)
        assertTrue(viewModel.state.showPermissionDialog)

        viewModel.onResume(canNotify = true)
        assertTrue(viewModel.state.reminderEnabled)
        assertFalse(viewModel.state.showPermissionDialog)
    }

    @Test
    fun `a free color is picked`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onColorSelected(HabitPalette.SAGE)

        assertEquals(HabitPalette.SAGE, viewModel.state.selectedColor)
        assertFalse(viewModel.state.isProRequested)
    }

    @Test
    fun `a Pro color asks for Pro without Pro`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onColorSelected(HabitPalette.MAUVE)

        assertEquals(HabitPalette.DEFAULT, viewModel.state.selectedColor)
        assertTrue(viewModel.state.isProRequested)
        viewModel.onProRequestHandled()
        assertFalse(viewModel.state.isProRequested)
    }

    @Test
    fun `every color can be picked with Pro`() = runTest {
        proRepository.access.value = ProAccess.SUBSCRIPTION
        val viewModel = viewModel()
        advanceUntilIdle()

        assertTrue(viewModel.state.lockedColors.isEmpty())
        viewModel.onColorSelected(HabitPalette.MAUVE)
        assertEquals(HabitPalette.MAUVE, viewModel.state.selectedColor)
    }

    @Test
    fun `colors unlock as soon as Pro is bought`() = runTest {
        val viewModel = viewModel()
        advanceUntilIdle()
        assertTrue(HabitPalette.MAUVE in viewModel.state.lockedColors)

        proRepository.access.value = ProAccess.LIFETIME
        advanceUntilIdle()

        assertTrue(viewModel.state.lockedColors.isEmpty())
    }

    @Test
    fun `a habit keeps its Pro color after Pro has ended`() = runTest {
        val habit = draft.copy(accentColorHex = HabitPalette.MAUVE).toHabit(7, 0, LocalDate.of(2026, 1, 5))
        coEvery { habitRepository.getHabitOnce(7) } returns habit
        val viewModel = viewModel(habitId = 7)
        advanceUntilIdle()

        assertFalse(HabitPalette.MAUVE in viewModel.state.lockedColors)
        assertTrue(HabitPalette.IRIS in viewModel.state.lockedColors)
        viewModel.save()
        advanceUntilIdle()

        coVerify { updateHabit(7, draft.copy(accentColorHex = HabitPalette.MAUVE)) }
        assertTrue(viewModel.state.isFinished)
    }

    @Test
    fun `a full free tier asks for Pro and lets the user save again`() = runTest {
        coEvery { createHabit(any()) } returns CreateHabitResult.LimitReached andThen CreateHabitResult.Created
        val viewModel = viewModel()
        viewModel.onNameChange("Run")

        viewModel.save()
        advanceUntilIdle()
        assertTrue(viewModel.state.isProRequested)
        assertFalse(viewModel.state.isFinished)

        viewModel.onProRequestHandled()
        viewModel.save()
        advanceUntilIdle()
        assertTrue(viewModel.state.isFinished)
    }
}
