package com.emreuyar.pattern

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/** Keeps the layers apart: ui -> domain <- data. */
class ArchitectureTest {

    private val root = File("src/main/java/com/emreuyar/pattern")

    private fun importsIn(layer: String): List<String> {
        val files = root.resolve(layer).walk().filter { it.extension == "kt" }.toList()
        assertTrue(files.isNotEmpty(), "No sources found in $layer")
        return files.flatMap { file ->
            file.readLines().filter { it.startsWith("import ") }.map { "${file.name}: ${it.removePrefix("import ")}" }
        }
    }

    private fun assertNoImports(layer: String, forbidden: Regex) =
        assertEquals(emptyList<String>(), importsIn(layer).filter { forbidden.containsMatchIn(it) })

    @Test
    fun `domain knows neither the other layers nor Android`() = assertNoImports(
        layer = "domain",
        // Compose annotations only describe the models and need no Android.
        forbidden = Regex(""": (com\.example\.pattern\.(data|ui|notifications|platform|utils|R\b)|android\.|androidx\.(?!compose\.runtime\.Immutable)|com\.google\.)""")
    )

    @Test
    fun `ui reaches data only through domain`() =
        assertNoImports(layer = "ui", forbidden = Regex(""": com\.example\.pattern\.(data|notifications)\."""))

    @Test
    fun `data does not know the ui`() =
        assertNoImports(layer = "data", forbidden = Regex(""": com\.example\.pattern\.ui\."""))
}
