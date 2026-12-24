package io.buszi.kitchenlab.navigation

import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.model.ModelKoinModule
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.feature.focaccia.FocacciaKoinModule
import io.buszi.kitchenlab.feature.home.ShoppingRoute
import io.buszi.kitchenlab.feature.pizza.PizzaKoinModule
import io.buszi.kitchenlab.feature.recipes.PlannedRecipeRoute
import io.buszi.kitchenlab.feature.recipes.RecipeEditorRoute
import io.buszi.kitchenlab.feature.recipes.RecipeRoute
import io.buszi.kitchenlab.feature.recipes.TagListRoute
import io.buszi.kitchenlab.feature.recipes.TagRoute
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import org.koin.dsl.koinApplication
import org.koin.ksp.generated.module

/** A route missing from [appRoutes] would crash the app when it goes to the background. */
class AppRoutesTest {

    @Test
    fun everyRouteCanBeSavedAndRestored() {
        val json = Json { serializersModule = appRoutes }
        val serializer = PolymorphicSerializer(NavKey::class)
        val planners = koinApplication { modules(ModelKoinModule().module, PizzaKoinModule().module, FocacciaKoinModule().module) }
            .koin.get<PlannerRegistry>().planners
        assertTrue(planners.isNotEmpty())

        for (route in planners.flatMap { listOf(it.route, it.planRoute("1"), it.planRoute("1", showTimeline = true)) } + AppSection.entries.map { it.root } + ShoppingRoute + RecipeRoute("1") + PlannedRecipeRoute("1") + RecipeEditorRoute("1") + RecipeEditorRoute.forShared() + TagListRoute + TagRoute("1", isNew = true)) {
            assertEquals(route, json.decodeFromString(serializer, json.encodeToString(serializer, route)))
        }
    }
}
