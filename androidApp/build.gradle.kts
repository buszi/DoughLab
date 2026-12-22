import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.ksp)
    id("doughlab.module-rules")
}

// Set by the release workflow. Builds without them are for development.
val releaseVersionCode = providers.gradleProperty("doughlab.versionCode").map { it.toInt() }
val signingKeystore = providers.environmentVariable("SIGNING_KEYSTORE_PATH")
val signingPassword = providers.environmentVariable("SIGNING_PASSWORD")

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(project(":composeApp"))
    implementation(project(":core:ai"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appfunctions)
    ksp(libs.androidx.appfunctions.compiler)
    implementation(libs.koin.android)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.kotlin.testJunit)
}

android {
    namespace = "io.buszi.doughlab"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "io.buszi.doughlab"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = releaseVersionCode.getOrElse(1)
        // GitHubRelease reads the version code back from the release's tag.
        versionName = "1.0.$versionCode"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    signingConfigs {
        if (signingKeystore.isPresent) {
            create("release") {
                storeFile = file(signingKeystore.get())
                storePassword = signingPassword.get()
                keyAlias = "doughlab"
                keyPassword = signingPassword.get()
            }
        }
    }
    buildTypes {
        release {
            // Without the key, the APK stays unsigned and can't be installed.
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}
