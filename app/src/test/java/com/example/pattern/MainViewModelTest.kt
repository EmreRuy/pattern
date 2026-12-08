package com.example.pattern

import com.example.pattern.domain.repository.UserPreferencesRepository
import com.example.pattern.domain.model.ThemeConfig
import com.example.pattern.ui.navigation.Destination
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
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

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val isFirstRun = MutableStateFlow(false)
    private val themeConfig = MutableSharedFlow<ThemeConfig>(replay = 1)
    private val userPreferences = mockk<UserPreferencesRepository> {
        every { isFirstRun } returns this@MainViewModelTest.isFirstRun
        every { themeConfig } returns this@MainViewModelTest.themeConfig
    }

    @BeforeEach
    fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `nothing is shown before the theme is known`() = runTest {
        val viewModel = MainViewModel(userPreferences)
        assertNull(viewModel.uiState.value)

        themeConfig.emit(ThemeConfig.DARK)
        assertEquals(MainUiState(Destination.Home, ThemeConfig.DARK), viewModel.uiState.value)
    }

    @Test
    fun `finishing the onboarding does not change the start destination`() = runTest {
        isFirstRun.value = true
        themeConfig.emit(ThemeConfig.LIGHT)
        val viewModel = MainViewModel(userPreferences)

        isFirstRun.value = false

        assertEquals(Destination.Onboarding, viewModel.uiState.value?.startDestination)
    }

    @Test
    fun `only the home page has to load before it is shown`() = runTest {
        themeConfig.emit(ThemeConfig.LIGHT)
        val home = MainViewModel(userPreferences)
        assertFalse(home.isContentReady)
        home.onHomeReady()
        assertTrue(home.isContentReady)

        isFirstRun.value = true
        assertTrue(MainViewModel(userPreferences).isContentReady)
    }
}
