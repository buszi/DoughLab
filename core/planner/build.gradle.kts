plugins {
    id("kitchenlab.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:math"))
            api(project(":core:ai"))
            api(project(":core:database"))
            implementation(libs.kotlinx.datetime)
            implementation(libs.respawn)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
