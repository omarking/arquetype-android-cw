pluginManagement {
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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "CodewayArchetype"
include(":app")
include(":core:common")
include(":core:network")
include(":core:database")
include(":core:ui")
include(":core:domain")
include(":core:logging")
include(":core:analytics")
include(":core:session")
include(":feature:auth")
include(":feature:home")
include(":feature:onboarding")
include(":feature:settings")
include(":feature:devtools")
