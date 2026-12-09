plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "app.awaazkavach.companion"
    compileSdk = 35
    buildToolsVersion = "34.0.0"  // the version this Android Gradle plugin expects; preinstalled in the build image

    defaultConfig {
        applicationId = "app.awaazkavach.companion"
        minSdk = 29          // Android 10: CallScreeningService with the call-screening role
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0-finale"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

// The app ships only the Android framework and the Kotlin standard library.

dependencies {
    // Test only, never shipped in the APK: JUnit, and org.json for the JVM (Android's copy is a stub in unit tests).
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
