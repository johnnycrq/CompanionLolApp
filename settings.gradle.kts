pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "CompanionLolApp"
include(":app")
include(":data:storage:sqldelight")
include(":data:storage:impl")
include(":data:network")
include(":domain")
include(":core:model")
include(":core:io")
include(":core:ui")
include(":core:test-util")
include(":ui:login")
include(":ui:settings")
include(":ui:champion")
include(":ui:details")
