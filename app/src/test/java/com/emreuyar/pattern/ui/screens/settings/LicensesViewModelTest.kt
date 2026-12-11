package com.emreuyar.pattern.ui.screens.settings

import com.emreuyar.pattern.domain.model.LibraryLicense
import com.emreuyar.pattern.domain.model.OpenSourceLibrary
import com.emreuyar.pattern.domain.repository.LicenseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LicensesViewModelTest {

    private val library = OpenSourceLibrary(
        id = "figtree",
        name = "Figtree",
        version = null,
        license = LibraryLicense(name = "SIL Open Font License 1.1", url = null, text = "Text")
    )
    private val repository = object : LicenseRepository {
        override suspend fun getLibraries() = listOf(library)
    }

    @BeforeEach
    fun setup() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `libraries are loaded on creation`() {
        val viewModel = LicensesViewModel(repository)

        assertEquals(listOf(library), viewModel.uiState.value.libraries)
        assertNull(viewModel.uiState.value.selectedLibrary)
    }

    @Test
    fun `clicked library stays selected until dismissed`() {
        val viewModel = LicensesViewModel(repository)

        viewModel.onLibraryClick(library)
        assertEquals(library, viewModel.uiState.value.selectedLibrary)

        viewModel.onLicenseDismiss()
        assertNull(viewModel.uiState.value.selectedLibrary)
    }
}
