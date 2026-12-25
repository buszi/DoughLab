package io.buszi.kitchenlab.feature.recipes.planning

import io.buszi.kitchenlab.feature.recipes.scaling.SizeEvent

/** What the user does in the sheet that plans a recipe. */
internal sealed interface PlanningEvent {
    data object StartPlanning : PlanningEvent
    data class ChangeSize(val change: SizeEvent) : PlanningEvent
    data class MoveDay(val days: Int) : PlanningEvent
    data class MoveTime(val minutes: Int) : PlanningEvent
    data object DismissPlan : PlanningEvent
    data object ConfirmPlan : PlanningEvent
}
