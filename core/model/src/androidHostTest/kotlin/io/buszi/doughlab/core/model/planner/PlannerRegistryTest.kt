package io.buszi.doughlab.core.model.planner

import io.buszi.doughlab.core.model.ModelKoinModule
import org.jetbrains.compose.resources.StringResource
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.ksp.generated.module
import kotlin.test.Test
import kotlin.test.assertEquals

/** Lives in androidHostTest because the KSP-generated `.module` is not visible from commonTest. */
class PlannerRegistryTest {

    private fun registryWith(vararg features: Module): PlannerRegistry =
        koinApplication { modules(ModelKoinModule().module, *features) }.koin.get()

    @Test
    fun collectsDescriptorsBoundInSeparateModules() {
        val registry = registryWith(
            module { single { FirstPlanner() } bind PlannerDescriptor::class },
            module { single { SecondPlanner() } bind PlannerDescriptor::class },
        )

        assertEquals(setOf("first", "second"), registry.planners.map { it.id }.toSet())
        assertEquals(2, registry.planners.size)
    }

    @Test
    fun isEmptyWhenNoPlannerIsRegistered() {
        assertEquals(emptyList(), registryWith().planners)
    }

    private class FirstPlanner : FakePlanner("first")
    private class SecondPlanner : FakePlanner("second")

    private abstract class FakePlanner(override val id: String) : PlannerDescriptor {
        override val category = PlannerCategory.OTHER
        override val titleRes: StringResource get() = error("Not used")
        override val subtitleRes: StringResource get() = error("Not used")
        override val searchTagsRes: List<StringResource> = emptyList()
        override val route: Any = id
    }
}
