package io.buszi.kitchenlab.feature.pizza

import io.buszi.kitchenlab.core.pizza.ingredient.PizzaIngredientKeys
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_cheese
import io.buszi.kitchenlab.core.ui.resources.ic_herb
import io.buszi.kitchenlab.core.ui.resources.ic_mushroom
import io.buszi.kitchenlab.core.ui.resources.ic_olive
import io.buszi.kitchenlab.core.ui.resources.ic_salami
import io.buszi.kitchenlab.core.ui.resources.ic_tomato
import io.buszi.kitchenlab.core.ui.resources.ic_vegetable

internal val pizzaToppingIcons = mapOf(
    PizzaIngredientKeys.TOMATOES to Res.drawable.ic_tomato,
    PizzaIngredientKeys.FIOR_DI_LATTE to Res.drawable.ic_cheese,
    PizzaIngredientKeys.BASIL to Res.drawable.ic_herb,
    PizzaIngredientKeys.GARLIC to Res.drawable.ic_vegetable,
    PizzaIngredientKeys.OREGANO to Res.drawable.ic_herb,
    PizzaIngredientKeys.SPICY_SALAMI to Res.drawable.ic_salami,
    PizzaIngredientKeys.GORGONZOLA to Res.drawable.ic_cheese,
    PizzaIngredientKeys.RICOTTA to Res.drawable.ic_cheese,
    PizzaIngredientKeys.PECORINO to Res.drawable.ic_cheese,
    PizzaIngredientKeys.HAM to Res.drawable.ic_salami,
    PizzaIngredientKeys.MUSHROOMS to Res.drawable.ic_mushroom,
    PizzaIngredientKeys.ARTICHOKES to Res.drawable.ic_vegetable,
    PizzaIngredientKeys.BLACK_OLIVES to Res.drawable.ic_olive,
)
