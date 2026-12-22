plugins {
    id("kitchenlab.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:focaccia"))
            implementation(project(":core:planner"))
            implementation(libs.respawn)
        }
    }
}
