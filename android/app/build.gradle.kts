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
        versionCode = 3
        versionName = "0.3.0-finale"

        // The community spam-report server (Azure Functions), e.g. https://<app>.azurewebsites.net/
        // Not a secret. Set it in android/spam-api.txt (one line) or with -PspamApi=...; empty = off.
        val spamApi = (project.findProperty("spamApi") as String?)
            ?: rootProject.file("spam-api.txt").takeIf { it.exists() }?.readText()?.trim() ?: ""
        buildConfigField("String", "SPAM_API", "\"$spamApi\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        buildConfig = true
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
