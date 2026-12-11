package com.emreuyar.pattern.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** The settings kept in the database: the quiet hours. A single row, with id 0. */
@Entity(tableName = "settings_table")
data class SettingsEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int = 0,

    @ColumnInfo(name = "quiet_hours_enabled")
    val quietHoursEnabled: Boolean = false,

    @ColumnInfo(name = "start_time")
    val startTime: String = "22:00",

    @ColumnInfo(name = "end_time")
    val endTime: String = "08:00"
)
