package io.buszi.kitchenlab.feature.recipes.planned

import io.buszi.kitchenlab.feature.recipes.scaling.SizeEvent

internal sealed interface PlannedRecipeEvent {
    data class ChangeSize(val change: SizeEvent) : PlannedRecipeEvent
    data class TickIngredient(val ingredientId: String, val isTicked: Boolean) : PlannedRecipeEvent
    data object ClearTicks : PlannedRecipeEvent
    data object Finish : PlannedRecipeEvent
    data object Delete : PlannedRecipeEvent
}
