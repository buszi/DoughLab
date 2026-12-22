package io.buszi.kitchenlab.core.ai

import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.focaccia.FocacciaConfig
import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.pizza.ingredient.PizzaIngredientKeys
import io.buszi.kitchenlab.core.pizza.ingredient.PizzaToppingKeys
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.StringResource

/** Texts are their own resource keys. */
@OptIn(InternalResourceApi::class)
class FakePlanner(override val id: String, title: String, tags: String) : DoughPlanner {
    override val category = if (id == FocacciaConfig.PLANNER_ID) PlannerCategory.FOCACCIA else PlannerCategory.PIZZA
    override val titleRes = StringResource(title, title, emptySet())
    override val subtitleRes = StringResource("About $title", "About $title", emptySet())
    override val iconRes = DrawableResource("icon", emptySet())
    override val searchTagsRes = listOf(StringResource(tags, tags, emptySet()))
    override val route = object : NavKey {}

    override fun planRoute(planId: String, showTimeline: Boolean) = route
    override suspend fun stepTitle(titleKey: String) = "Step $titleKey"
    override suspend fun stepShortTitle(titleKey: String) = error("Not used")
    override fun readConfig(configJson: String) =
        if (id == FocacciaConfig.PLANNER_ID) FocacciaConfig.fromJson(configJson) else PizzaConfig.fromJson(configJson)

    override suspend fun describePlan(configJson: String) = "About the plan"

    override suspend fun ingredientName(nameKey: String) = when (nameKey) {
        DoughIngredientKeys.FLOUR -> "Mąka"
        PizzaToppingKeys.MARGHERITA -> "Margherita"
        PizzaIngredientKeys.BASIL -> "Świeża bazylia"
        PizzaIngredientKeys.FIOR_DI_LATTE -> "Fior di latte"
        DoughIngredientKeys.DOUGH_OIL, DoughIngredientKeys.TOPPING_OIL -> "Olive oil"
        else -> nameKey
    }
}

val fakeRegistry = PlannerRegistry(
    listOf(
        FakePlanner(PizzaStyle.NAPOLETANA.plannerId, "Pizza Napoletana", "neapolitan, neapolitańska"),
        FakePlanner(PizzaStyle.TEGLIA.plannerId, "Teglia alla Romana", "roman, pan"),
        FakePlanner(FocacciaConfig.PLANNER_ID, "Focaccia", "rosemary, pan"),
    ),
)
