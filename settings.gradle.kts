rootProject.name = "Phone"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":core:model")
include(":core:common")
include(":core:designsystem")
include(":core:database")
include(":core:navigation")
include(":core:recorder-engine")

include(":feature:dialer:domain")
include(":feature:dialer:data")
include(":feature:dialer:ui")

include(":feature:recordings:domain")
include(":feature:recordings:data")
include(":feature:recordings:ui")

include(":feature:sync:domain")
include(":feature:sync:data")
include(":feature:sync:ui")

include(":composeApp")
