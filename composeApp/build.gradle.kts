plugins {
    id("kitchenlab.kmp.compose")
    id("kitchenlab.kmp.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.navigation3.ui)
            implementation(libs.androidx.lifecycle.viewmodelNavigation3)
            api(project(":core:model"))
            implementation(libs.koin.compose.viewmodel)
            implementation(project(":core:database"))
            implementation(project(":core:ui"))
            implementation(project(":core:ai"))
            implementation(project(":feature:home"))
            implementation(project(":feature:dough"))
            implementation(project(":feature:pizza"))
            implementation(project(":feature:focaccia"))
            implementation(project(":feature:recipes"))
            implementation(project(":feature:settings"))
            implementation(project(":core:planner"))
            implementation(project(":core:sync"))
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
