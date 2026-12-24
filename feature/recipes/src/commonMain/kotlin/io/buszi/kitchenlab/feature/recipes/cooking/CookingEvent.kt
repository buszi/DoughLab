package io.buszi.kitchenlab.feature.recipes.cooking

import io.buszi.kitchenlab.core.model.result.CookingResult

internal sealed interface CookingEvent {
    data class ShowStep(val index: Int) : CookingEvent

    /** Archives the recipe with how it turned out. */
    data class Finish(val result: CookingResult) : CookingEvent
}
