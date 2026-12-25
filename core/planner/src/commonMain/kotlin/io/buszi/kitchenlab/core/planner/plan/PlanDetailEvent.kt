package io.buszi.kitchenlab.core.planner.plan

import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.topping.ToppingSet

sealed interface PlanDetailEvent {
    data class CheckIngredient(val id: String, val checked: Boolean) : PlanDetailEvent

    /**
     * Adds something of the user's own to the shopping list.
     *
     * @property grams 0 when the user gave no amount.
     */
    data class AddItem(val name: String, val grams: Double) : PlanDetailEvent

    data class RemoveItem(val id: String) : PlanDetailEvent

    /** @property portion index of the pizza or pan. */
    data class ChooseToppings(val portion: Int, val setId: String) : PlanDetailEvent

    /** Saves the set for all plans, and uses it for the [portion] and wherever this plan already had it. */
    data class SaveToppings(val portion: Int, val set: ToppingSet) : PlanDetailEvent

    /** Deletes the user's set, or their changes to a classic one. Plans keep what they have. */
    data class DeleteToppings(val setId: String) : PlanDetailEvent

    /** Opens the choice of when to bake a plan, or a finished bake once more. */
    data object ScheduleBake : PlanDetailEvent

    data class MoveBakeDay(val days: Int) : PlanDetailEvent

    data class MoveBakeTime(val minutes: Int) : PlanDetailEvent

    data object DismissSchedule : PlanDetailEvent

    /** Starts a bake at the chosen time. The plan or finished bake itself stays as it is. */
    data object StartBaking : PlanDetailEvent

    data object StartTimer : PlanDetailEvent

    data object StopTimer : PlanDetailEvent

    /** Archives the bake that is open here with how it turned out. */
    data class FinishBake(val result: CookingResult, val photoIds: List<String> = emptyList()) : PlanDetailEvent

    /** Changes how a finished bake turned out, and leaves it with the photos given here. */
    data class SaveResult(val result: CookingResult, val photoIds: List<String>) : PlanDetailEvent

    /** Changes one photo of a finished bake. */
    data class ChangePhoto(val change: PhotoChange) : PlanDetailEvent

    /** Deletes what is open here: a saved plan, or a bake, finished or not. */
    data object DeletePlan : PlanDetailEvent
}
