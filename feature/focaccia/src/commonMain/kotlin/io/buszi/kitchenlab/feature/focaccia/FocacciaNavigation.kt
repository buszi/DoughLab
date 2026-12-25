package io.buszi.kitchenlab.feature.focaccia

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.planner.plan.PlanDetailScreen
import io.buszi.kitchenlab.core.planner.plan.model.PlanTab
import io.buszi.kitchenlab.core.ui.navigation.ContinuedRoute
import io.buszi.kitchenlab.feature.focaccia.calculator.FocacciaCalculatorScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object FocacciaCalculatorRoute : NavKey

/**
 * One saved plan, or one bake.
 *
 * @property showTimeline opens the timeline instead of the toppings.
 * @property startedFrom the plan whose screen turned into this bake.
 */
@Serializable
data class FocacciaPlanRoute(
    val planId: String,
    val showTimeline: Boolean = false,
    val startedFrom: String? = null,
) : NavKey, ContinuedRoute {
    override val cardRoute get() = copy(startedFrom = null)
}

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val focacciaRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(FocacciaCalculatorRoute::class)
        subclass(FocacciaPlanRoute::class)
    }
}

/** @param onReplace receives the route that should take the current one's place: a plan just saved, or a bake just started. */
fun EntryProviderScope<NavKey>.focacciaEntries(onOpen: (route: NavKey) -> Unit, onBack: () -> Unit, onReplace: (route: NavKey) -> Unit) {
    entry<FocacciaCalculatorRoute> {
        FocacciaCalculatorScreen(
            onBack = onBack,
            onPlanSaved = { planId -> onReplace(FocacciaPlanRoute(planId)) },
        )
    }
    entry<FocacciaPlanRoute>(clazzContentKey = { it.startedFrom ?: it.planId }) { route ->
        PlanDetailScreen(
            planId = route.planId,
            initialTab = if (route.showTimeline) PlanTab.TIMELINE else PlanTab.TOPPINGS,
            onBack = onBack,
            onOpenPlan = { planId -> onOpen(FocacciaPlanRoute(planId)) },
            onBakeStarted = { bakeId -> onReplace(FocacciaPlanRoute(bakeId, showTimeline = true, startedFrom = route.planId)) },
        )
    }
}
