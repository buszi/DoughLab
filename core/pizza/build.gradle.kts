plugins {
    id("doughlab.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(project(":core:math"))
        }
    }
}
