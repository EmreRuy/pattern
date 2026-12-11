package com.emreuyar.pattern.data.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class LibrariesDtoTest {

    private val licenses = mapOf(
        "apache" to LicenseDto(name = "Apache License 2.0", content = "Full text"),
        "terms" to LicenseDto(name = "SDK Terms", url = "https://example.com", content = "")
    )

    @Test
    fun `libraries are sorted by name ignoring case`() {
        val libraries = LibrariesDto(
            libraries = listOf(
                LibraryDto("b", "Room", licenses = listOf("apache")),
                LibraryDto("a", "collections", licenses = listOf("apache"))
            ),
            licenses = licenses
        ).toDomain()

        assertEquals(listOf("collections", "Room"), libraries.map { it.name })
        assertEquals("Full text", libraries.first().license.text)
    }

    @Test
    fun `license without content keeps only its url`() {
        val library = LibrariesDto(
            libraries = listOf(LibraryDto("a", "review", "2.0.2", listOf("terms"))),
            licenses = licenses
        ).toDomain().single()

        assertNull(library.license.text)
        assertEquals("https://example.com", library.license.url)
    }

    @Test
    fun `library with two licenses is listed once per license with unique ids`() {
        val libraries = LibrariesDto(
            libraries = listOf(LibraryDto("a", "Dual", licenses = listOf("apache", "terms"))),
            licenses = licenses
        ).toDomain()

        assertEquals(2, libraries.distinctBy { it.id }.size)
    }
}
