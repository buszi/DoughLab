package io.buszi.doughlab.navigation

import androidx.navigation3.runtime.NavKey
import io.buszi.doughlab.core.model.ModelKoinModule
import io.buszi.doughlab.core.model.planner.PlannerRegistry
import io.buszi.doughlab.feature.focaccia.FocacciaKoinModule
import io.buszi.doughlab.feature.home.HomeRoute
import io.buszi.doughlab.feature.pizza.PizzaKoinModule
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import org.koin.dsl.koinApplication
import org.koin.ksp.generated.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A route missing from [appRoutes] would crash the app when it goes to the background. */
class AppRoutesTest {

    @Test
    fun everyPlannerRouteCanBeSavedAndRestored() {
        val json = Json { serializersModule = appRoutes }
        val serializer = PolymorphicSerializer(NavKey::class)
        val planners = koinApplication { modules(ModelKoinModule().module, PizzaKoinModule().module, FocacciaKoinModule().module) }
            .koin.get<PlannerRegistry>().planners
        assertTrue(planners.isNotEmpty())

        for (route in planners.flatMap { listOf(it.route, it.planRoute("1"), it.planRoute("1", showTimeline = true)) } + HomeRoute) {
            assertEquals(route, json.decodeFromString(serializer, json.encodeToString(serializer, route)))
        }
    }
}
