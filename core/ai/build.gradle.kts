plugins {
    id("doughlab.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            implementation(project(":core:math"))
            implementation(project(":core:pizza"))
            implementation(project(":core:database"))
        }
    }
}
