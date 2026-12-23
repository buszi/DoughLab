plugins {
    id("kitchenlab.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:ai"))
            implementation(project(":core:database"))
            implementation(project(":core:recipe"))
            implementation(libs.androidx.navigationevent.compose)
            implementation(libs.respawn)
        }
    }
}
