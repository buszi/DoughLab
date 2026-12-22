plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.gradle.android)
    compileOnly(libs.gradle.kotlin)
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
    }
}
