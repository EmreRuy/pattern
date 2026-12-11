package com.emreuyar.pattern.data.model.backup

import com.google.gson.annotations.SerializedName

/*
 * A backup file, as JSON read and written by Gson. The JSON names are fixed here by @SerializedName,
 * apart from the Kotlin names and the database's columns, so renaming either keeps every backup
 * readable. Each field is nullable: Gson leaves out what a file does not have, whatever a Kotlin type
 * says, so BackupMappers checks what is required before anything is restored.
 */

data class BackupDto(
    @SerializedName("habits") val habits: List<HabitBackup>?,
    @SerializedName("daily_states") val dailyStates: List<DailyStateBackup>?,
    @SerializedName("settings") val settings: SettingsBackup?
)

data class HabitBackup(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    /** The name of a [com.emreuyar.pattern.data.local.entity.HabitType]. */
    @SerializedName("type") val type: String?,
    @SerializedName("durationInMinutes") val durationInMinutes: Int?,
    @SerializedName("scheduledDays") val scheduledDays: Int?,
    @SerializedName("iconCode") val iconCode: String?,
    @SerializedName("createdAt") val createdAt: Long?,
    @SerializedName("accentColorHex") val accentColorHex: String?,
    @SerializedName("reminderTime") val reminderTime: String?,
    @SerializedName("motivation") val motivation: String?,
    @SerializedName("taskCount") val taskCount: Int?,
    @SerializedName("startDate") val startDate: String?
)

data class DailyStateBackup(
    @SerializedName("habitId") val habitId: Int?,
    @SerializedName("date") val date: String?,
    @SerializedName("accumulatedTimeMs") val accumulatedTimeMs: Long?,
    @SerializedName("activeSessionStartMs") val activeSessionStartMs: Long?,
    @SerializedName("isCompleted") val isCompleted: Boolean?,
    @SerializedName("completedCount") val completedCount: Int?,
    @SerializedName("completedAtMs") val completedAtMs: Long?,
    @SerializedName("xpEarned") val xpEarned: Int?
)

data class SettingsBackup(
    @SerializedName("id") val id: Int?,
    @SerializedName("quietHoursEnabled") val quietHoursEnabled: Boolean?,
    @SerializedName("startTime") val startTime: String?,
    @SerializedName("endTime") val endTime: String?
)
