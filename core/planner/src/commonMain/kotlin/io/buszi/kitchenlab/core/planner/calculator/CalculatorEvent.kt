package io.buszi.kitchenlab.core.planner.calculator

import io.buszi.kitchenlab.core.math.yeast.FermentationProfile

/**
 * What every calculator can do. Changes to a planner's own inputs go through [CalculatorViewModel.update].
 *
 * Updates carry a function of the current value rather than a new one, so that taps faster than
 * recomposition all count.
 */
sealed interface CalculatorEvent {
    data class UpdateFermentation(val change: (FermentationProfile) -> FermentationProfile) : CalculatorEvent
    data object IncreaseYeast : CalculatorEvent
    data object DecreaseYeast : CalculatorEvent
    data object ResetYeast : CalculatorEvent
}
