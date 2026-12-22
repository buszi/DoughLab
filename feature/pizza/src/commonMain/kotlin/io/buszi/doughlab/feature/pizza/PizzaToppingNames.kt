package io.buszi.doughlab.feature.pizza

import io.buszi.doughlab.core.pizza.ingredient.PizzaIngredientKeys
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.topping_basil
import io.buszi.doughlab.feature.pizza.resources.topping_fior_di_latte
import io.buszi.doughlab.feature.pizza.resources.topping_tomatoes

internal val pizzaToppingNames = mapOf(
    PizzaIngredientKeys.TOMATOES to Res.string.topping_tomatoes,
    PizzaIngredientKeys.FIOR_DI_LATTE to Res.string.topping_fior_di_latte,
    PizzaIngredientKeys.BASIL to Res.string.topping_basil,
)
