# Pattern

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.20-orange)](https://kotlinlang.org/)  
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.9.0-blueviolet)](https://developer.android.com/jetpack/compose)

**Pattern** is a modern Kotlin based Android app designed to help you manage habits and recurring tasks with a flexible and extensible pattern system.  
It demonstrates clean architecture, reactive programming, and best practices in Android development.

## Features
- ✅ Create, track, and manage habits with different types: **Grow**, **Drop**, and **Task**.  
- 📅 Schedules on any days of the week.  
- 🎨 Clean, modern UI built with **Jetpack Compose**.  
- 🗂️ Local persistence using **Room Database**.  
- ⚡ Dependency injection with **Dagger/Hilt** for scalable architecture.  
- 🔄 Asynchronous data handling using **Coroutines** and **Flows**.  
- 📊 Provides a clear overview of habit streaks and progress.  
- 🚀 Easily extendable for new habit types or features.  

## Tech Stack
- **Language:** Kotlin  
- **UI:** Jetpack Compose  
- **Dependency Injection:** Dagger / Hilt  
- **Local Database:** Room  
- **Concurrency:** Kotlin Coroutines & Flows  
- **Architecture:** MVVM / Clean Architecture  

## Installation
1. Clone the repository:
    ```bash
    git clone https://github.com/yourusername/Pattern.git
    ```
2. Open the project in **Android Studio**.  
3. Sync Gradle and build the project.  

## Release signing
Release builds (`assembleRelease`, `bundleRelease`) are signed with the **upload key**. Google Play
re-signs the app with its own app signing key (Play App Signing), so the upload key only proves to
Play that an upload comes from you. Neither the key nor its passwords are in git: a release build
without them stops and names what is missing. Debug builds and tests do not need them.

### Create the upload key (once)
```bash
keytool -genkeypair -v \
    -keystore ~/keys/pattern-upload.jks \
    -alias pattern-upload \
    -keyalg RSA -keysize 4096 -validity 10000
```
`keytool` comes with the JDK (Android Studio: `<Android Studio>/Contents/jbr/Contents/Home/bin`).
It asks for a password and your name; keep the keystore **outside the project folder**.

### Back it up
Store the `.jks` file and both passwords in a password manager, and keep a second copy somewhere
else (an encrypted drive, for example). If the upload key is lost or leaks, Play can replace it
after you ask (Play Console > Test and release > App integrity), but until then you cannot publish
an update.

### Tell the build where it is
Either create `keystore.properties` in the project root (it is in `.gitignore`):
```properties
storeFile=/Users/<you>/keys/pattern-upload.jks
storePassword=...
keyAlias=pattern-upload
keyPassword=...
```
or set environment variables, which take precedence (CI uses these):
`PATTERN_UPLOAD_STORE_FILE`, `PATTERN_UPLOAD_STORE_PASSWORD`, `PATTERN_UPLOAD_KEY_ALIAS`,
`PATTERN_UPLOAD_KEY_PASSWORD`. A relative `storeFile` is read from the project root.

A release build also needs the privacy policy and terms links as https URLs in `gradle.properties`
(`pattern.privacyPolicyUrl`, `pattern.termsUrl`).

## Usage
- **App:** Launch the app and add a new habit via the HabitCards screen.  
- **Code:** Habits are created through `CreateHabitUseCase` (injected with Hilt), from a `HabitDraft`:
    ```kotlin
    createHabit(
        HabitDraft(
            name = "Read",
            type = HabitType.BUILD,
            iconCode = "📚",
            accentColorHex = "#A6BFE8",
            scheduledDays = DayOfWeek.entries,
            durationInMinutes = 30,
            taskCount = 1,
            reminderTime = "21:00",
            motivation = ""
        )
    )
    ```

## License
This project is licensed under the MIT License.

## Contact
- **Developer:** Emre Uyar  
- **GitHub:** [https://github.com/EmreRuy](https://github.com/EmreRuy)  
- **Email:** uyar.em.eu@gmail.com  
