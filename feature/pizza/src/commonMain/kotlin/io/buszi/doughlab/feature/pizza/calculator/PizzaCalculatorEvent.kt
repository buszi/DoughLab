package io.buszi.doughlab.feature.pizza.calculator

import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.pizza.teglia.TegliaInput
import io.buszi.doughlab.core.pizza.yeast.FermentationProfile
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle

/**
 * Updates carry a function of the current value rather than a new one, so that taps faster than
 * recomposition all count.
 */
sealed interface PizzaCalculatorEvent {
    data class SelectStyle(val style: PizzaStyle) : PizzaCalculatorEvent
    data class SelectPreferment(val mode: PrefermentMode) : PizzaCalculatorEvent
    data class UpdateNapoletana(val change: (NapoletanaInput) -> NapoletanaInput) : PizzaCalculatorEvent
    data class UpdateTeglia(val change: (TegliaInput) -> TegliaInput) : PizzaCalculatorEvent
    data class UpdateFermentation(val change: (FermentationProfile) -> FermentationProfile) : PizzaCalculatorEvent
    data object IncreaseYeast : PizzaCalculatorEvent
    data object DecreaseYeast : PizzaCalculatorEvent
    data object ResetYeast : PizzaCalculatorEvent
    data class MoveBakeDay(val days: Int) : PizzaCalculatorEvent
    data class MoveBakeTime(val minutes: Int) : PizzaCalculatorEvent
}
