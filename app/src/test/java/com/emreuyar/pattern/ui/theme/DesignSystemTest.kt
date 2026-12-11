package com.emreuyar.pattern.ui.theme

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/** Keeps spacing, shapes and text styles in the theme, so that all pages look alike. */
class DesignSystemTest {

    private val root = File("src/main/java/com/emreuyar/pattern/ui")

    private fun assertOnlyInTheme(pattern: Regex) {
        val files = root.walk().filter { it.extension == "kt" && it.parentFile?.name != "theme" }.toList()
        assertTrue(files.isNotEmpty(), "No sources found")
        val violations = files.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                "${file.name}:${index + 1}: ${line.trim()}".takeIf { pattern.containsMatchIn(line) }
            }
        }
        assertEquals(emptyList<String>(), violations)
    }

    @Test
    fun `distances come from Spacing`() = assertOnlyInTheme(
        Regex("""((padding|PaddingValues|spacedBy|Spacer)\(.*|\b(start|top|end|bottom|horizontal|vertical) = )\b\d+(\.\d+)?\.dp""")
    )

    @Test
    fun `corners come from the theme's shapes`() = assertOnlyInTheme(Regex("""RoundedCornerShape"""))

    @Test
    fun `text styles come from the theme's typography`() =
        assertOnlyInTheme(Regex("""FontWeight\.|\b\d+(\.\d+)?\)?\.sp\b|letterSpacing"""))
}
