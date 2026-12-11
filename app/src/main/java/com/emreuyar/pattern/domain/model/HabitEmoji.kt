package com.emreuyar.pattern.domain.model

data class HabitEmoji(
    val value: String,
    val category: EmojiCategory,
    val keywords: List<String> = emptyList()
)

/** The emojis of the [category] that match the [query], which may be blank. */
fun List<HabitEmoji>.search(query: String, category: EmojiCategory): List<HabitEmoji> = filter { emoji ->
    val matchesCategory = category == EmojiCategory.ALL || emoji.category == category
    val matchesQuery = query.isBlank() ||
        emoji.value.contains(query, ignoreCase = true) ||
        emoji.keywords.any { it.contains(query, ignoreCase = true) }
    matchesCategory && matchesQuery
}
