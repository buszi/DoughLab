plugins {
    id("kitchenlab.kmp.library")
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            implementation(libs.kotlinx.serialization.core)
            api(project(":core:math"))
        }
    }
}
