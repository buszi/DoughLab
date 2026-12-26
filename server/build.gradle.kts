import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSerialization)
    application
    id("kitchenlab.module-rules")
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

application {
    applicationName = "kitchenlab-server"
    mainClass = "io.buszi.kitchenlab.server.MainKt"
}

dependencies {
    implementation(project(":core:syncmodel"))
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.kage)
    implementation(libs.ktor.serialization.json)
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.bodyLimit)
    implementation(libs.ktor.server.callLogging)
    implementation(libs.ktor.server.cio)
    implementation(libs.ktor.server.contentNegotiation)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.statusPages)
    implementation(libs.logback.classic)
    implementation(libs.sqlite.jdbc)
    testImplementation(libs.kotlin.testJunit)
    testImplementation(libs.ktor.client.contentNegotiation)
    testImplementation(libs.ktor.server.testHost)
}
