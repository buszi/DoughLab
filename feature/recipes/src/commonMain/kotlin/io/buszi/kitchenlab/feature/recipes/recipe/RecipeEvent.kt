package io.buszi.kitchenlab.feature.recipes.recipe

import io.buszi.kitchenlab.feature.recipes.scaling.SizeEvent

internal sealed interface RecipeEvent {
    data object StartPlanning : RecipeEvent
    data class ChangeSize(val change: SizeEvent) : RecipeEvent
    data class MoveDay(val days: Int) : RecipeEvent
    data class MoveTime(val minutes: Int) : RecipeEvent
    data object DismissPlan : RecipeEvent
    data object ConfirmPlan : RecipeEvent
}
