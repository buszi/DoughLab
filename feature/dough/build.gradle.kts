plugins {
    id("kitchenlab.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:database"))
            implementation(project(":core:math"))
            implementation(libs.respawn)
        }
    }
}
