pluginManagement {
    includeBuild("build-logic")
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
        mavenCentral()
    }
}

rootProject.name = "lecteurMp3"

include(":app")
include(":core:common")
include(":core:data")
include(":core:player")
include(":core:ui")
include(":feature:library")
include(":feature:audiobooks")
include(":feature:player")
include(":feature:playlists")
include(":feature:search")
include(":feature:settings")
