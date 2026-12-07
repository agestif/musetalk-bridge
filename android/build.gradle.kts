// Top-level build file for Muse Talk (native Android, Kotlin + Jetpack Compose).
plugins {
    id("com.android.application") version "8.5.2" apply false
    // Kotlin 2.0.20: kotlinx.serialization 1.7.1 butuh minimal Kotlin 2.0.0-RC1.
    id("org.jetbrains.kotlin.android") version "2.0.20" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.20" apply false
    // Sejak Kotlin 2.0, Compose Compiler wajib lewat plugin ini (bukan composeOptions).
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
}
