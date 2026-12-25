import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.ksp)
    id("kitchenlab.module-rules")
}

val appVersion = libs.versions.kitchenlab.get()

// Set by the release workflow. Builds without them are for development.
val signingKeystore = providers.environmentVariable("SIGNING_KEYSTORE_PATH")
val signingPassword = providers.environmentVariable("SIGNING_PASSWORD")

// Set by the release workflow, so that nobody builds a release by accident instead of the test app.
val isReleaseAllowed = providers.gradleProperty("kitchenlab.release").map { it.toBoolean() }.getOrElse(false)

// Set by e2e/sync_test.py: a test app with an id of its own, which trusts the certificate of a server on this computer.
val isSyncTest = providers.gradleProperty("kitchenlab.syncTest").map { it.toBoolean() }.getOrElse(false)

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
    implementation(libs.mlkit.genaiAgent)
    implementation(libs.mlkit.genaiDecision)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.kotlin.testJunit)
}

android {
    namespace = "io.buszi.kitchenlab"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "io.buszi.kitchenlab"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // 1.2.3 is 10203. GitHubRelease calculates the same from the release's tag.
        versionCode = appVersion.split(".").map { it.toInt() }.let { (major, minor, patch) ->
            require(minor < 100 && patch < 100) { "Version $appVersion needs a minor and patch below 100" }
            major * 10_000 + minor * 100 + patch
        }
        versionName = appVersion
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
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        // The test app: as close to a release as possible, but installed next to the real app with data of its own.
        create("trial") {
            initWith(getByName("release"))
            isDefault = true
            applicationIdSuffix = if (isSyncTest) ".synctest" else ".trial"
            versionNameSuffix = "-trial"
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

androidComponents {
    beforeVariants(selector().withBuildType("release")) { it.enable = isReleaseAllowed }
    if (isSyncTest) {
        onVariants(selector().withBuildType("trial")) { variant ->
            variant.sources.manifests.addStaticManifestFile("src/syncTest/AndroidManifest.xml")
            variant.sources.res?.addStaticSourceDirectory("src/syncTest/res")
            variant.sources.res?.addStaticSourceDirectory("build/syncTest/res")
        }
    }
}
