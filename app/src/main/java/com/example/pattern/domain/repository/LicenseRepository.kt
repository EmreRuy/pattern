package com.example.pattern.domain.repository

import com.example.pattern.domain.model.OpenSourceLibrary

interface LicenseRepository {
    /** Returns the third-party libraries and assets shipped with the app, sorted by name. */
    suspend fun getLibraries(): List<OpenSourceLibrary>
}
