package io.buszi.doughlab.core.planner.plan.model

import io.buszi.doughlab.core.math.dough.DoughConfig
import io.buszi.doughlab.core.model.ingredient.IngredientItem

sealed interface PlanDetailUiState {
    data object Loading : PlanDetailUiState

    data object NotFound : PlanDetailUiState

    /** The user has just deleted the plan here, so the screen should close. */
    data object Deleted : PlanDetailUiState

    /**
     * @property config null if the saved inputs can't be read. The checklist still works then.
     * @property names the names of ingredients and steps by their keys. Toppings typed by the user aren't in it.
     * @property steps chronological; empty without a [config].
     */
    data class Ready(
        val title: String,
        val config: DoughConfig?,
        val dough: List<IngredientItem>,
        val toppings: List<IngredientItem>,
        val names: Map<String, String>,
        val steps: List<TimelineStepUi>,
        val timer: PlanTimer,
    ) : PlanDetailUiState
}
