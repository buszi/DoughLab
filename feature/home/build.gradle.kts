plugins {
    id("doughlab.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:database"))
            implementation(libs.respawn)
        }
    }
}
