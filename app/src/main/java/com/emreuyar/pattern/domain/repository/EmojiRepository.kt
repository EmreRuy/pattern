package com.emreuyar.pattern.domain.repository

import com.emreuyar.pattern.domain.model.EmojiCategory
import com.emreuyar.pattern.domain.model.HabitEmoji
import kotlinx.coroutines.flow.Flow

interface EmojiRepository {
    fun getAllEmojis(): Flow<List<HabitEmoji>>
    fun getCategories(): Flow<List<EmojiCategory>>
}
