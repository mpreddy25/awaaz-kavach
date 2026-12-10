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
        versionCode = 15
        versionName = "0.4.10"

        // The community spam-report server (Azure Functions), e.g. https://<app>.azurewebsites.net/
        // Not a secret. Set it in android/spam-api.txt (one line) or with -PspamApi=...; empty = off.
        val spamApi = (project.findProperty("spamApi") as String?)
            ?: rootProject.file("spam-api.txt").takeIf { it.exists() }?.readText()?.trim() ?: ""
        buildConfigField("String", "SPAM_API", "\"$spamApi\"")
    }

    // Two editions. "standard" is the website download: no accessibility service, so Play Protect
    // lets it install from a browser. "helper" adds the Kavach call helper (Listen during calls,
    // the WhatsApp call card) for a phone where it is installed over USB with adb.
    flavorDimensions += "edition"
    productFlavors {
        create("standard") {
            dimension = "edition"
            buildConfigField("boolean", "HELPER", "false")
        }
        create("helper") {
            dimension = "edition"
            versionNameSuffix = "-helper"
            buildConfigField("boolean", "HELPER", "true")
        }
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
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

// The app ships only the Android framework and the Kotlin standard library.

dependencies {
    // Test only, never shipped in the APK: JUnit, and org.json for the JVM (Android's copy is a stub in unit tests).
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    // Opens every screen on the JVM to catch crashes before a phone does (ScreensSmokeTest).
    testImplementation("org.robolectric:robolectric:4.14.1")
}

// Robolectric's Android runtime jar, fetched once by Gradle (and kept in Gradle's cache) instead of
// by Robolectric at test time, which Maven Central sometimes refuses with "429 Too Many Requests".
val robolectricRuntime: Configuration by configurations.creating
dependencies { robolectricRuntime("org.robolectric:android-all-instrumented:15-robolectric-12650502-i7") }
tasks.withType<Test>().configureEach {
    inputs.files(robolectricRuntime)
    doFirst {
        systemProperty("robolectric.offline", "true")
        systemProperty("robolectric.dependency.dir", robolectricRuntime.singleFile.parentFile.absolutePath)
    }
}
