package io.buszi.kitchenlab.feature.pizza

import io.buszi.kitchenlab.core.pizza.ingredient.PizzaIngredientKeys
import io.buszi.kitchenlab.core.pizza.ingredient.PizzaToppingKeys
import io.buszi.kitchenlab.feature.pizza.resources.Res
import io.buszi.kitchenlab.feature.pizza.resources.topping_artichokes
import io.buszi.kitchenlab.feature.pizza.resources.topping_basil
import io.buszi.kitchenlab.feature.pizza.resources.topping_black_olives
import io.buszi.kitchenlab.feature.pizza.resources.topping_fior_di_latte
import io.buszi.kitchenlab.feature.pizza.resources.topping_garlic
import io.buszi.kitchenlab.feature.pizza.resources.topping_gorgonzola
import io.buszi.kitchenlab.feature.pizza.resources.topping_ham
import io.buszi.kitchenlab.feature.pizza.resources.topping_mushrooms
import io.buszi.kitchenlab.feature.pizza.resources.topping_oregano
import io.buszi.kitchenlab.feature.pizza.resources.topping_pecorino
import io.buszi.kitchenlab.feature.pizza.resources.topping_ricotta
import io.buszi.kitchenlab.feature.pizza.resources.topping_set_capricciosa
import io.buszi.kitchenlab.feature.pizza.resources.topping_set_diavola
import io.buszi.kitchenlab.feature.pizza.resources.topping_set_margherita
import io.buszi.kitchenlab.feature.pizza.resources.topping_set_marinara
import io.buszi.kitchenlab.feature.pizza.resources.topping_set_quattro_formaggi
import io.buszi.kitchenlab.feature.pizza.resources.topping_spicy_salami
import io.buszi.kitchenlab.feature.pizza.resources.topping_tomatoes

internal val pizzaToppingNames = mapOf(
    PizzaIngredientKeys.TOMATOES to Res.string.topping_tomatoes,
    PizzaIngredientKeys.FIOR_DI_LATTE to Res.string.topping_fior_di_latte,
    PizzaIngredientKeys.BASIL to Res.string.topping_basil,
    PizzaIngredientKeys.GARLIC to Res.string.topping_garlic,
    PizzaIngredientKeys.OREGANO to Res.string.topping_oregano,
    PizzaIngredientKeys.SPICY_SALAMI to Res.string.topping_spicy_salami,
    PizzaIngredientKeys.GORGONZOLA to Res.string.topping_gorgonzola,
    PizzaIngredientKeys.RICOTTA to Res.string.topping_ricotta,
    PizzaIngredientKeys.PECORINO to Res.string.topping_pecorino,
    PizzaIngredientKeys.HAM to Res.string.topping_ham,
    PizzaIngredientKeys.MUSHROOMS to Res.string.topping_mushrooms,
    PizzaIngredientKeys.ARTICHOKES to Res.string.topping_artichokes,
    PizzaIngredientKeys.BLACK_OLIVES to Res.string.topping_black_olives,
    PizzaToppingKeys.MARGHERITA to Res.string.topping_set_margherita,
    PizzaToppingKeys.MARINARA to Res.string.topping_set_marinara,
    PizzaToppingKeys.DIAVOLA to Res.string.topping_set_diavola,
    PizzaToppingKeys.CAPRICCIOSA to Res.string.topping_set_capricciosa,
    PizzaToppingKeys.QUATTRO_FORMAGGI to Res.string.topping_set_quattro_formaggi,
)
