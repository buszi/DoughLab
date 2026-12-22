plugins {
    id("doughlab.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:database"))
            implementation(project(":core:ui"))
            implementation(project(":core:ai"))
            implementation(project(":feature:home"))
            implementation(project(":feature:pizza"))
        }
    }
}
