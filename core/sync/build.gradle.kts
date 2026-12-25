plugins {
    id("kitchenlab.kmp.library")
    id("kitchenlab.kmp.koin")
    alias(libs.plugins.kotlinSerialization)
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
            // Its Koin module is included in the one here, so whoever uses this one must see it.
            api(project(":core:database"))
            implementation(project(":core:syncmodel"))
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.contentNegotiation)
            implementation(libs.ktor.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.androidx.work.runtime)
            implementation(libs.koin.android)
            implementation(libs.ktor.client.android)
        }
        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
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
