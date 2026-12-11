package com.emreuyar.pattern.domain.repository

interface BackupRepository {
    /** Writes all habits, their history and the settings to the file at [uri]. */
    suspend fun exportTo(uri: String): Result<Unit>

    /** Replaces all data by the backup at [uri]. Nothing changes if it cannot be read. */
    suspend fun importFrom(uri: String): Result<Unit>
}
