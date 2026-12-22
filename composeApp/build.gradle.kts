plugins {
    id("doughlab.kmp.compose")
    id("doughlab.kmp.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.navigation3.ui)
            implementation(libs.androidx.lifecycle.viewmodelNavigation3)
            implementation(project(":core:model"))
            implementation(project(":core:database"))
            implementation(project(":core:ui"))
            implementation(project(":core:ai"))
            implementation(project(":feature:home"))
            implementation(project(":feature:pizza"))
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
