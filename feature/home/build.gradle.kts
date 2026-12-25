plugins {
    id("kitchenlab.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:sync"))
            implementation(libs.kotlinx.datetime)
        }
    }
}
