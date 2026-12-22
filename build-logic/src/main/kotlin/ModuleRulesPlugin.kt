import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.kotlin.dsl.withType

/** Fails configuration when a module declares a dependency that SPEC.md section 3 forbids. */
class ModuleRulesPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        val from = target.path
        target.configurations.configureEach {
            dependencies.withType<ProjectDependency>().configureEach {
                if (path != from && !isAllowed(from, path)) {
                    throw GradleException("Forbidden module dependency: $from -> $path (see SPEC.md, Strict Dependency Rules)")
                }
            }
        }
    }

    /** Models and math of one culinary category, and the only modules that may use them. */
    private val categoryUsers = mapOf(
        ":core:pizza" to setOf(":feature:pizza", ":core:ai"),
        ":core:focaccia" to setOf(":feature:focaccia", ":core:ai"),
    )

    private fun isAllowed(from: String, to: String): Boolean = when {
        to in categoryUsers -> from in categoryUsers.getValue(to)
        from == ":core:model" -> false
        from == ":core:math" -> to == ":core:model"
        from in categoryUsers -> to == ":core:model" || to == ":core:math"
        from.startsWith(":core:") || from.startsWith(":feature:") -> to.startsWith(":core:")
        from == ":composeApp" -> to.startsWith(":core:") || to.startsWith(":feature:")
        from == ":androidApp" -> to == ":composeApp" || to == ":core:ai"
        else -> throw GradleException("No dependency rules defined for module $from")
    }
}
