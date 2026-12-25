rootProject.name = "KitchenLab"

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

include(":androidApp")
include(":composeApp")
include(":core:model")
include(":core:math")
include(":core:pizza")
include(":core:focaccia")
include(":core:recipe")
include(":core:database")
include(":core:ui")
include(":core:ai")
include(":core:planner")
include(":core:sync")
include(":core:syncmodel")
include(":feature:home")
include(":feature:dough")
include(":feature:pizza")
include(":feature:focaccia")
include(":feature:recipes")
include(":feature:settings")
include(":server")
