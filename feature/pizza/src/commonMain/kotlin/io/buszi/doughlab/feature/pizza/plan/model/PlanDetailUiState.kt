package io.buszi.doughlab.feature.pizza.plan.model

import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig

sealed interface PlanDetailUiState {
    data object Loading : PlanDetailUiState

    data object NotFound : PlanDetailUiState

    /** The user has just deleted the plan here, so the screen should close. */
    data object Deleted : PlanDetailUiState

    /**
     * @property config null if the saved inputs can't be read. The checklist still works then.
     * @property steps chronological; empty without a [config].
     */
    data class Ready(
        val title: String,
        val config: PizzaConfig?,
        val dough: List<IngredientItem>,
        val toppings: List<IngredientItem>,
        val steps: List<TimelineStepUi>,
        val timer: PlanTimer,
    ) : PlanDetailUiState
}
