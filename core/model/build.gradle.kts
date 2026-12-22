plugins {
    id("doughlab.kmp.library")
    id("doughlab.kmp.koin")
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.compose.components.resources)
            implementation(libs.kotlinx.serialization.core)
        }
    }
}
