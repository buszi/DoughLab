package io.buszi.kitchenlab.feature.recipes.recipe


internal sealed interface RecipeEvent {
    data class StepMainAmount(val isUp: Boolean) : RecipeEvent
    data class StepServings(val isUp: Boolean) : RecipeEvent

    /** @property amount in the unit the main ingredient is saved in. */
    data class SetMainAmount(val amount: Double) : RecipeEvent
    data class SetServings(val servings: Double) : RecipeEvent
    data object ShowOriginal : RecipeEvent
}
