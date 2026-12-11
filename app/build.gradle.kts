import java.net.URI
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.hilt)
    alias(libs.plugins.aboutlibraries)
}

// Read before android {}, which signs release builds with it.
val uploadKey: UploadKey = run {
    val file = Properties().apply {
        providers.fileContents(rootProject.layout.projectDirectory.file("keystore.properties"))
            .asText.orNull?.let { load(it.reader()) }
    }
    fun value(key: String, variable: String): String? =
        providers.environmentVariable(variable).orNull?.takeIf { it.isNotBlank() }
            ?: file.getProperty(key)?.takeIf { it.isNotBlank() }

    val storeFile = value("storeFile", "PATTERN_UPLOAD_STORE_FILE")
    UploadKey(
        storeFile = storeFile,
        storePassword = value("storePassword", "PATTERN_UPLOAD_STORE_PASSWORD"),
        keyAlias = value("keyAlias", "PATTERN_UPLOAD_KEY_ALIAS"),
        keyPassword = value("keyPassword", "PATTERN_UPLOAD_KEY_PASSWORD"),
        storeFileExists = storeFile != null && rootProject.file(storeFile).isFile
    )
}

android {
    namespace = "com.emreuyar.pattern"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.emreuyar.pattern"
        minSdk = 26
        targetSdk = 36
        // Both are set in gradle.properties.
        versionCode = providers.gradleProperty("pattern.versionCode").get().toInt()
        versionName = providers.gradleProperty("pattern.versionName").get()
        testInstrumentationRunner = "com.emreuyar.pattern.runner.HiltTestRunner"

        buildConfigField("String", "PRIVACY_POLICY_URL", gradleString("pattern.privacyPolicyUrl"))
        buildConfigField("String", "TERMS_URL", gradleString("pattern.termsUrl"))
    }

    signingConfigs {
        create("release") {
            uploadKey.storeFile?.let { storeFile = rootProject.file(it) }
            storePassword = uploadKey.storePassword
            keyAlias = uploadKey.keyAlias
            keyPassword = uploadKey.keyPassword
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Unsigned until the upload key is set; checkReleaseSigning then stops the build.
            signingConfig = if (uploadKey.isComplete) signingConfigs.getByName("release") else null
        }
    }

    bundle {
        language {
            // The app has its own language picker, so every language must be on the device: with
            // split APKs, Play would install only the languages of the device's settings.
            enableSplit = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// Generates res/raw/aboutlibraries.json for the open source licenses screen.
aboutLibraries {
    collect {
        // Entries the plugin cannot detect or that need a corrected license text.
        configPath = file("../config/aboutlibraries")
    }
}

// Exports every version of the database schema, which migrations and their tests are made from.
// The plugin also hands the schemas to the instrumented tests.
room {
    schemaDirectory("$projectDir/schemas")
}

ksp {
    arg("room.generateKotlin", "true")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // A test task that discovers zero tests must fail instead of passing silently.
    failOnNoDiscoveredTests.set(true)
    jvmArgs("-XX:+EnableDynamicAgentLoading")
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.collections.immutable)
    implementation(libs.kotlinx.serialization.json)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    implementation(libs.google.play.billing)
    implementation(libs.google.play.review)
    implementation(libs.gson)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.junit.jupiter.params)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
}

// Google Play expects a privacy policy and terms next to a subscription, so that a release build
// without them stops before anything is compiled. Debug builds and tests are not affected.
val checkLegalLinks = tasks.register<CheckLegalLinks>("checkLegalLinks") {
    description = "Fails unless the links shown on the Pro page are https URLs."
    for (name in listOf("pattern.privacyPolicyUrl", "pattern.termsUrl")) {
        links.put(name, providers.gradleProperty(name).orElse(""))
    }
}

// A release build must be signed with the upload key (see README), so that a build without it
// stops with what is missing instead of producing an unsigned app.
val checkReleaseSigning = tasks.register<CheckReleaseSigning>("checkReleaseSigning") {
    description = "Fails unless the upload key and its passwords are set."
    missing.set(uploadKey.missing)
}

tasks.named { it == "assembleRelease" || it == "bundleRelease" }.configureEach {
    dependsOn(checkLegalLinks, checkReleaseSigning)
}
tasks.named { it == "preReleaseBuild" }.configureEach { mustRunAfter(checkLegalLinks, checkReleaseSigning) }

abstract class CheckLegalLinks : DefaultTask() {
    /** Each property name with its value, empty if it is not set. */
    @get:Input
    abstract val links: MapProperty<String, String>

    @TaskAction
    fun check() {
        val invalid = links.get().filterValues { !isHttpsUrl(it) }
        if (invalid.isEmpty()) return
        throw GradleException(
            buildString {
                appendLine("A release build needs the links shown on the Pro page as https URLs:")
                invalid.forEach { (name, value) -> appendLine("  $name = ${value.ifEmpty { "(empty)" }}") }
                appendLine("Set them in gradle.properties, or pass them with -P, for example:")
                append("  ./gradlew assembleRelease -P${invalid.keys.first()}=https://example.com/...")
            }
        )
    }

    private fun isHttpsUrl(value: String): Boolean =
        runCatching { URI(value) }.getOrNull()?.let { it.scheme == "https" && !it.host.isNullOrBlank() } == true
}

abstract class CheckReleaseSigning : DefaultTask() {
    /** What is not set or not found, empty when the upload key can sign. */
    @get:Input
    abstract val missing: ListProperty<String>

    @TaskAction
    fun check() {
        val missing = missing.get()
        if (missing.isEmpty()) return
        throw GradleException(
            buildString {
                appendLine("A release build is signed with the upload key, but this is missing:")
                missing.forEach { appendLine("  $it") }
                appendLine("Set it in keystore.properties in the project root, or as an environment variable.")
                append("See \"Release signing\" in README.md.")
            }
        )
    }
}

/**
 * The upload key that signs release builds. Each value comes from its environment variable, else
 * from keystore.properties in the project root; neither is in git. Null values are not set.
 */
class UploadKey(
    val storeFile: String?,
    val storePassword: String?,
    val keyAlias: String?,
    val keyPassword: String?,
    storeFileExists: Boolean
) {
    val missing: List<String> = buildList {
        if (storeFile == null) add("storeFile / PATTERN_UPLOAD_STORE_FILE")
        else if (!storeFileExists) add("storeFile: no keystore at $storeFile")
        if (storePassword == null) add("storePassword / PATTERN_UPLOAD_STORE_PASSWORD")
        if (keyAlias == null) add("keyAlias / PATTERN_UPLOAD_KEY_ALIAS")
        if (keyPassword == null) add("keyPassword / PATTERN_UPLOAD_KEY_PASSWORD")
    }

    val isComplete: Boolean get() = missing.isEmpty()
}

/** A property from gradle.properties as a Java string literal for BuildConfig, empty if it is not set. */
fun gradleString(name: String): String =
    "\"" + providers.gradleProperty(name).getOrElse("").replace("\"", "\\\"") + "\""
