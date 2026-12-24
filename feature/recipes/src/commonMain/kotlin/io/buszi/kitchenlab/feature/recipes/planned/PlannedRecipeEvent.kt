package io.buszi.kitchenlab.feature.recipes.planned

import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.feature.recipes.scaling.SizeEvent

internal sealed interface PlannedRecipeEvent {
    data class ChangeSize(val change: SizeEvent) : PlannedRecipeEvent
    data class TickIngredient(val ingredientId: String, val isTicked: Boolean) : PlannedRecipeEvent
    data object ClearTicks : PlannedRecipeEvent

    /** Archives it with how it turned out. */
    data class Finish(val result: CookingResult) : PlannedRecipeEvent

    /** Changes how a finished one turned out. */
    data class SaveResult(val result: CookingResult) : PlannedRecipeEvent

    data object Delete : PlannedRecipeEvent
}
