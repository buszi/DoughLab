package io.buszi.doughlab.core.ai

import androidx.navigation3.runtime.NavKey
import io.buszi.doughlab.core.model.planner.PlannerCategory
import io.buszi.doughlab.core.model.planner.PlannerDescriptor
import io.buszi.doughlab.core.model.planner.PlannerRegistry
import io.buszi.doughlab.core.pizza.config.PizzaStyle
import io.buszi.doughlab.core.pizza.ingredient.PizzaIngredientKeys
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.StringResource

/** Texts are their own resource keys. */
@OptIn(InternalResourceApi::class)
class FakePlanner(override val id: String, title: String, tags: String) : PlannerDescriptor {
    override val category = PlannerCategory.PIZZA
    override val titleRes = StringResource(title, title, emptySet())
    override val subtitleRes = StringResource("About $title", "About $title", emptySet())
    override val iconRes = DrawableResource("icon", emptySet())
    override val searchTagsRes = listOf(StringResource(tags, tags, emptySet()))
    override val route = object : NavKey {}

    override fun planRoute(planId: String, showTimeline: Boolean) = route
    override suspend fun stepTitle(titleKey: String) = error("Not used")
    override suspend fun stepShortTitle(titleKey: String) = error("Not used")
    override suspend fun describePlan(configJson: String) = error("Not used")

    override suspend fun ingredientName(nameKey: String) = when (nameKey) {
        PizzaIngredientKeys.FLOUR -> "Mąka"
        PizzaIngredientKeys.FIOR_DI_LATTE -> "Fior di latte"
        PizzaIngredientKeys.DOUGH_OIL, PizzaIngredientKeys.TOPPING_OIL -> "Olive oil"
        else -> nameKey
    }
}

val fakeRegistry = PlannerRegistry(
    listOf(
        FakePlanner(PizzaStyle.NAPOLETANA.plannerId, "Pizza Napoletana", "neapolitan, neapolitańska"),
        FakePlanner(PizzaStyle.TEGLIA.plannerId, "Teglia alla Romana", "roman, pan"),
    ),
)
