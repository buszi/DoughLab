plugins {
    id("doughlab.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:math"))
            implementation(project(":core:pizza"))
            implementation(project(":core:database"))
            implementation(project(":core:ai"))
        }
    }
}
