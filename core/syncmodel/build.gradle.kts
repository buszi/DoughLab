import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("kitchenlab.kmp.library")
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    // For the server.
    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.serialization.json)
        }
    }
}
