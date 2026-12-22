package io.buszi.doughlab.core.planner.plan


sealed interface PlanDetailEvent {
    data class CheckIngredient(val id: String, val checked: Boolean) : PlanDetailEvent

    /** @property grams 0 when the user gave no amount. */
    data class AddTopping(val name: String, val grams: Double) : PlanDetailEvent

    data class RemoveTopping(val id: String) : PlanDetailEvent

    data object StartTimer : PlanDetailEvent

    data object StopTimer : PlanDetailEvent

    data object DeletePlan : PlanDetailEvent
}
