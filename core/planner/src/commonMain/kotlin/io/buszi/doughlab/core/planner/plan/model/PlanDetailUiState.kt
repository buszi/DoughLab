package io.buszi.doughlab.core.planner.plan.model

import io.buszi.doughlab.core.math.dough.DoughConfig
import io.buszi.doughlab.core.model.ingredient.IngredientItem

sealed interface PlanDetailUiState {
    data object Loading : PlanDetailUiState

    data object NotFound : PlanDetailUiState

    /** The user has just deleted the plan or ended the bake here, so the screen should close. */
    data object Deleted : PlanDetailUiState

    /**
     * @property config null if the saved inputs can't be read. The checklist still works then.
     * @property names the names of ingredients and steps by their keys. Toppings typed by the user aren't in it.
     * @property steps chronological; empty without a [config].
     * @property isBaking whether this is a bake and not a saved plan.
     * @property newBake the schedule being picked, or null if the user isn't starting to bake.
     */
    data class Ready(
        val title: String,
        val config: DoughConfig?,
        val dough: List<IngredientItem>,
        val toppings: List<IngredientItem>,
        val names: Map<String, String>,
        val steps: List<TimelineStepUi>,
        val timer: PlanTimer,
        val isBaking: Boolean,
        val newBake: BakeScheduleUi? = null,
    ) : PlanDetailUiState
}
