import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Everything a `:feature:*` module needs: Compose UI, Koin view models and type-safe navigation. */
class FeaturePlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("kitchenlab.kmp.compose")
        pluginManager.apply("kitchenlab.kmp.koin")
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.getByName("commonMain").dependencies {
                implementation(project(":core:model"))
                implementation(project(":core:ui"))
                implementation(libs.findLibrary("koin-compose-viewmodel").get())
                implementation(libs.findLibrary("kotlinx-serialization-core").get())
            }
            sourceSets.getByName("commonTest").dependencies {
                implementation(libs.findLibrary("kotlinx-coroutines-test").get())
            }
        }
    }
}
