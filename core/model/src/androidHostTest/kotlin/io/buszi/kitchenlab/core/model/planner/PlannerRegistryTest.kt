package io.buszi.kitchenlab.core.model.planner

import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.model.ModelKoinModule
import org.jetbrains.compose.resources.DrawableResource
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
    fun collectsDescriptorsFromSeparateModulesInFixedOrder() {
        val registry = registryWith(
            module { single { SecondPlanner() } bind PlannerDescriptor::class },
            module { single { FirstPlanner() } bind PlannerDescriptor::class },
        )

        assertEquals(listOf("first", "second"), registry.planners.map { it.id })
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
        override val iconRes: DrawableResource get() = error("Not used")
        override val searchTagsRes: List<StringResource> = emptyList()
        override val route = object : NavKey {}
        override fun planRoute(planId: String, showTimeline: Boolean) = route
        override suspend fun stepTitle(titleKey: String) = titleKey
        override suspend fun stepShortTitle(titleKey: String) = titleKey
        override suspend fun ingredientName(nameKey: String) = nameKey
        override suspend fun describePlan(configJson: String): String? = null
    }
}
