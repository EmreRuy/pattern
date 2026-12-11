package com.emreuyar.pattern.data.local.converter

import androidx.room.TypeConverter
import com.emreuyar.pattern.data.local.entity.HabitType

/** TypeConverters for Room. */
class Converters {
    @TypeConverter
    fun fromHabitType(type: HabitType): String {
        return type.name
    }

    /** Throws for an unknown type, so that a corrupt row is noticed instead of becoming another type. */
    @TypeConverter
    fun toHabitType(name: String): HabitType = HabitType.valueOf(name)
}
