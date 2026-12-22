package io.buszi.doughlab.feature.pizza

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorScreen
import io.buszi.doughlab.feature.pizza.plan.PlanDetailScreen
import io.buszi.doughlab.feature.pizza.plan.model.PlanTab
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/** @property plannerId selects the calculator's starting mode. */
@Serializable
data class PizzaCalculatorRoute(val plannerId: String) : NavKey

/**
 * One saved plan.
 *
 * @property showTimeline opens the timeline instead of the ingredients.
 */
@Serializable
data class PizzaPlanRoute(val planId: String, val showTimeline: Boolean = false) : NavKey

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val pizzaRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(PizzaCalculatorRoute::class)
        subclass(PizzaPlanRoute::class)
    }
}

/** @param onPlanSaved receives the route that should take the calculator's place. */
fun EntryProviderScope<NavKey>.pizzaEntries(onBack: () -> Unit, onPlanSaved: (route: NavKey) -> Unit) {
    entry<PizzaCalculatorRoute> { route ->
        PizzaCalculatorScreen(
            plannerId = route.plannerId,
            onBack = onBack,
            onPlanSaved = { planId -> onPlanSaved(PizzaPlanRoute(planId)) },
        )
    }
    entry<PizzaPlanRoute> { route ->
        PlanDetailScreen(
            planId = route.planId,
            initialTab = if (route.showTimeline) PlanTab.TIMELINE else PlanTab.INGREDIENTS,
            onBack = onBack,
        )
    }
}
