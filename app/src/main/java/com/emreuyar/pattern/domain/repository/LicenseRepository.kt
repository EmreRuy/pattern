package com.emreuyar.pattern.domain.repository

import com.emreuyar.pattern.domain.model.OpenSourceLibrary

interface LicenseRepository {
    /** Returns the third-party libraries and assets shipped with the app, sorted by name. */
    suspend fun getLibraries(): List<OpenSourceLibrary>
}
