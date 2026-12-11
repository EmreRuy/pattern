package com.emreuyar.pattern.data.model

import com.emreuyar.pattern.domain.model.LibraryLicense
import com.emreuyar.pattern.domain.model.OpenSourceLibrary
import kotlinx.serialization.Serializable

/** The parts of the AboutLibraries plugin's output that the app displays. */
@Serializable
data class LibrariesDto(
    val libraries: List<LibraryDto>,
    val licenses: Map<String, LicenseDto>
)

@Serializable
data class LibraryDto(
    val uniqueId: String,
    val name: String,
    val artifactVersion: String? = null,
    val licenses: List<String> = emptyList()
)

@Serializable
data class LicenseDto(
    val name: String,
    val url: String? = null,
    val content: String? = null
)

fun LibrariesDto.toDomain(): List<OpenSourceLibrary> = libraries
    .flatMap { library ->
        library.licenses.mapNotNull(licenses::get).map { license ->
            OpenSourceLibrary(
                id = "${library.uniqueId}/${license.name}",
                name = library.name,
                version = library.artifactVersion?.takeIf { it.isNotBlank() },
                license = LibraryLicense(
                    name = license.name,
                    url = license.url,
                    text = license.content?.takeIf { it.isNotBlank() }
                )
            )
        }
    }
    .sortedBy { it.name.lowercase() }
