plugins {
    id("com.android.application") version "8.1.0" apply false
    id("org.jetbrains.kotlin.android") version "1.8.20" apply false
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

// The Android/Gradle plugins already provide a built-in `clean` task
// that deletes the build directory, so no custom registration is needed.

