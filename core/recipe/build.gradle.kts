plugins {
    id("kitchenlab.kmp.library")
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
        }
    }
}

// The tests read the examples in the skill for Gemini.
tasks.withType<Test>().configureEach {
    inputs.file(rootProject.file("gemini/kitchenlab-recipe/SKILL.md")).withPathSensitivity(PathSensitivity.RELATIVE)
}
