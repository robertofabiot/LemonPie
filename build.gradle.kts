// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Tienen que coincidir con las versiones que ya tengas ahí
    id("com.android.application") version "9.2.1" apply false
    id("org.jetbrains.kotlin.android") version "1.9.0" apply false
    // Agrega esta línea (asegúrate que la versión coincida con tu Kotlin)
    id("com.google.devtools.ksp") version "1.9.0-1.0.13" apply false
}