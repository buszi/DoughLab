plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.gradle.android)
    compileOnly(libs.gradle.compose)
    compileOnly(libs.gradle.kotlin)
    compileOnly(libs.gradle.ksp)
}

gradlePlugin {
    plugins {
        register("moduleRules") {
            id = "kitchenlab.module-rules"
            implementationClass = "ModuleRulesPlugin"
        }
        register("kmpLibrary") {
            id = "kitchenlab.kmp.library"
            implementationClass = "KmpLibraryPlugin"
        }
        register("kmpCompose") {
            id = "kitchenlab.kmp.compose"
            implementationClass = "KmpComposePlugin"
        }
        register("kmpKoin") {
            id = "kitchenlab.kmp.koin"
            implementationClass = "KmpKoinPlugin"
        }
        register("feature") {
            id = "kitchenlab.feature"
            implementationClass = "FeaturePlugin"
        }
    }
}
