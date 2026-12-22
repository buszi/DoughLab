import com.google.devtools.ksp.gradle.KspExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Koin Annotations for modules that declare Koin definitions.
 *
 * KSP runs per target (`kspAndroid`), which also processes commonMain. Adding `kspCommonMainMetadata`
 * as well would generate every definition twice. New targets need their own `ksp<Target>` line.
 */
class KmpKoinPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("kitchenlab.kmp.library")
        pluginManager.apply("com.google.devtools.ksp")

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.getByName("commonMain").dependencies {
                implementation(libs.findLibrary("koin-core").get())
                implementation(libs.findLibrary("koin-annotations").get())
            }
        }
        extensions.configure<KspExtension> {
            // Checks each module's own definitions. Bindings from another Gradle module are only
            // reachable when the @Module class lists that module's Koin module in `includes`.
            arg("KOIN_CONFIG_CHECK", "true")
        }
        dependencies.add("kspAndroid", libs.findLibrary("koin-kspCompiler").get())
        Unit
    }
}
