package io.buszi.doughlab.core.planner.plan


sealed interface PlanDetailEvent {
    data class CheckIngredient(val id: String, val checked: Boolean) : PlanDetailEvent

    /** @property grams 0 when the user gave no amount. */
    data class AddTopping(val name: String, val grams: Double) : PlanDetailEvent

    data class RemoveTopping(val id: String) : PlanDetailEvent

    /** Opens the choice of when to bake. */
    data object ScheduleBake : PlanDetailEvent

    data class MoveBakeDay(val days: Int) : PlanDetailEvent

    data class MoveBakeTime(val minutes: Int) : PlanDetailEvent

    data object DismissSchedule : PlanDetailEvent

    /** Starts a bake at the chosen time. The plan itself stays as it is. */
    data object StartBaking : PlanDetailEvent

    data object StartTimer : PlanDetailEvent

    data object StopTimer : PlanDetailEvent

    /** Deletes what is open here: a saved plan, or a bake that is over. */
    data object DeletePlan : PlanDetailEvent
}
