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

rootProject.name = "SumUpTool"

include(":androidApp")
include(":iosApp")

// Shared modules
include(":shared:core:common")
include(":shared:core:network")
include(":shared:core:database")
include(":shared:core:datastore")
include(":shared:core:security")
include(":shared:core:analytics")
include(":shared:core:ui")
include(":shared:core:designsystem")
include(":shared:core:util")

include(":shared:domain")
include(":shared:data")
include(":shared:navigation")

include(":shared:feature:onboarding")
include(":shared:feature:home")
include(":shared:feature:summarize")
include(":shared:feature:history")
include(":shared:feature:search")
include(":shared:feature:favorites")
include(":shared:feature:collections")
include(":shared:feature:settings")
include(":shared:feature:providers")
include(":shared:feature:profile")

include(":shared:ios-bridge")