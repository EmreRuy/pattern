package com.example.pattern.data.local.converter

import androidx.room.TypeConverter
import com.example.pattern.data.local.entity.HabitType

/** TypeConverters for Room. */
class Converters {
    @TypeConverter
    fun fromHabitType(type: HabitType): String {
        return type.name
    }

    @TypeConverter
    fun toHabitType(name: String): HabitType {
        return try {
            HabitType.valueOf(name)
        } catch (_: Exception) {
            HabitType.BUILD // Default fallback
        }
    }
}
