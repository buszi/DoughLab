package io.buszi.kitchenlab.feature.pizza

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.planner.plan.PlanDetailScreen
import io.buszi.kitchenlab.core.planner.plan.model.PlanTab
import io.buszi.kitchenlab.core.ui.navigation.ContinuedRoute
import io.buszi.kitchenlab.feature.pizza.calculator.PizzaCalculatorScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/** @property plannerId selects the calculator's starting mode. */
@Serializable
data class PizzaCalculatorRoute(val plannerId: String) : NavKey

/**
 * One saved plan, or one bake.
 *
 * @property showTimeline opens the timeline instead of the toppings.
 * @property startedFrom the plan whose screen turned into this bake.
 */
@Serializable
data class PizzaPlanRoute(
    val planId: String,
    val showTimeline: Boolean = false,
    val startedFrom: String? = null,
) : NavKey, ContinuedRoute {
    override val cardRoute get() = copy(startedFrom = null)
}

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val pizzaRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(PizzaCalculatorRoute::class)
        subclass(PizzaPlanRoute::class)
    }
}

/** @param onReplace receives the route that should take the current one's place: a plan just saved, or a bake just started. */
fun EntryProviderScope<NavKey>.pizzaEntries(onOpen: (route: NavKey) -> Unit, onBack: () -> Unit, onReplace: (route: NavKey) -> Unit) {
    entry<PizzaCalculatorRoute> { route ->
        PizzaCalculatorScreen(
            plannerId = route.plannerId,
            onBack = onBack,
            onPlanSaved = { planId -> onReplace(PizzaPlanRoute(planId)) },
        )
    }
    entry<PizzaPlanRoute>(clazzContentKey = { it.startedFrom ?: it.planId }) { route ->
        PlanDetailScreen(
            planId = route.planId,
            initialTab = if (route.showTimeline) PlanTab.TIMELINE else PlanTab.TOPPINGS,
            onBack = onBack,
            onOpenBake = { bakeId -> onOpen(PizzaPlanRoute(bakeId)) },
            onBakeStarted = { bakeId -> onReplace(PizzaPlanRoute(bakeId, showTimeline = true, startedFrom = route.planId)) },
        )
    }
}
