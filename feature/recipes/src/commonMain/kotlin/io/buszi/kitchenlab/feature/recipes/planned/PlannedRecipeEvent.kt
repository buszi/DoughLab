package io.buszi.kitchenlab.feature.recipes.planned

import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.feature.recipes.planning.PlanningEvent
import io.buszi.kitchenlab.feature.recipes.scaling.SizeEvent

internal sealed interface PlannedRecipeEvent {
    data class ChangeSize(val change: SizeEvent) : PlannedRecipeEvent
    data class TickIngredient(val ingredientId: String, val isTicked: Boolean) : PlannedRecipeEvent
    data object ClearTicks : PlannedRecipeEvent

    /** Archives it with how it turned out. */
    data class Finish(val result: CookingResult, val photoIds: List<String> = emptyList()) : PlannedRecipeEvent

    /** Changes how a finished one turned out, and leaves it with the photos given here. */
    data class SaveResult(val result: CookingResult, val photoIds: List<String>) : PlannedRecipeEvent

    /** Changes one photo of a finished one. */
    data class ChangePhoto(val change: PhotoChange) : PlannedRecipeEvent

    /** Plans a finished one once more, as it was made then. */
    data class CookAgain(val event: PlanningEvent) : PlannedRecipeEvent

    data object Delete : PlannedRecipeEvent
}
