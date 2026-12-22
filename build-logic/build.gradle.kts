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
            id = "doughlab.module-rules"
            implementationClass = "ModuleRulesPlugin"
        }
        register("kmpLibrary") {
            id = "doughlab.kmp.library"
            implementationClass = "KmpLibraryPlugin"
        }
        register("kmpCompose") {
            id = "doughlab.kmp.compose"
            implementationClass = "KmpComposePlugin"
        }
        register("kmpKoin") {
            id = "doughlab.kmp.koin"
            implementationClass = "KmpKoinPlugin"
        }
        register("feature") {
            id = "doughlab.feature"
            implementationClass = "FeaturePlugin"
        }
    }
}
