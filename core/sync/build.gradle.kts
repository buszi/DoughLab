plugins {
    id("kitchenlab.kmp.library")
    id("kitchenlab.kmp.koin")
}

kotlin {
    android {
        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:model"))
            implementation(project(":core:database"))
            implementation(project(":core:syncmodel"))
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.contentNegotiation)
            implementation(libs.ktor.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.android)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlin.testJunit)
            implementation(libs.androidx.room3.runtime)
            implementation(libs.androidx.testRunner)
            implementation(libs.androidx.testCore)
            implementation(libs.koin.android)
            implementation(libs.ktor.client.mock)
        }
    }
}
