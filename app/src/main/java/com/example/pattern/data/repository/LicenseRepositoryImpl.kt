package com.example.pattern.data.repository

import android.content.Context
import com.example.pattern.R
import com.example.pattern.data.model.LibrariesDto
import com.example.pattern.data.model.toDomain
import com.example.pattern.di.IoDispatcher
import com.example.pattern.domain.model.OpenSourceLibrary
import com.example.pattern.domain.repository.LicenseRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

class LicenseRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : LicenseRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getLibraries(): List<OpenSourceLibrary> = withContext(ioDispatcher) {
        val content = context.resources.openRawResource(R.raw.aboutlibraries)
            .bufferedReader()
            .use { it.readText() }
        json.decodeFromString<LibrariesDto>(content).toDomain()
    }
}
