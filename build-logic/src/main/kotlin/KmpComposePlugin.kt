import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * [KmpLibraryPlugin] plus Compose Multiplatform, for modules that contain UI.
 *
 * Resources are generated as a public `Res` in `<module namespace>.resources`.
 */
class KmpComposePlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("kitchenlab.kmp.library")
        pluginManager.apply("org.jetbrains.compose")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        extensions.configure<KotlinMultiplatformExtension> {
            targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
                androidResources {
                    enable = true
                }
            }
            sourceSets.getByName("commonMain").dependencies {
                listOf(
                    "compose-runtime",
                    "compose-foundation",
                    "compose-material3",
                    "compose-ui",
                    "compose-components-resources",
                    "compose-uiToolingPreview",
                    "androidx-lifecycle-viewmodelCompose",
                    "androidx-lifecycle-runtimeCompose",
                ).forEach { implementation(libs.findLibrary(it).get()) }
            }
        }
        extensions.configure<ComposeExtension> {
            extensions.configure<ResourcesExtension> {
                publicResClass = true
                packageOfResClass = "${target.moduleNamespace}.resources"
            }
        }
        // Renders previews in the IDE without shipping the tooling to consumers.
        dependencies.add("androidRuntimeClasspath", libs.findLibrary("compose-uiTooling").get())
        Unit
    }
}
