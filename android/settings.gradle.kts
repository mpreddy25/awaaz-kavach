pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Robolectric's large test-only jars from Google's mirror of Maven Central (Central rate-limits them).
        maven("https://maven-central.storage-download.googleapis.com/maven2/") { content { includeGroup("org.robolectric") } }
        mavenCentral()
    }
}
rootProject.name = "AwaazKavachCompanion"
include(":app")
