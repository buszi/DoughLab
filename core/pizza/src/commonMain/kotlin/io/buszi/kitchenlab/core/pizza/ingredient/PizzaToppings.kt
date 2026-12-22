package io.buszi.kitchenlab.core.pizza.ingredient

import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.pan.Pan
import io.buszi.kitchenlab.core.model.topping.Topping
import io.buszi.kitchenlab.core.model.topping.ToppingSet

/** Classic pizzas, with grams for one ball of dough. */
object PizzaToppings {
    /**
     * How much of a pan takes the toppings of one round pizza. Recipes for a 60 x 40 cm pan use about 300 g of
     * tomatoes and 300-350 g of cheese, which is four times as much.
     */
    private const val PIZZA_AREA_CM2 = 600.0

    /**
     * Margherita, Marinara and most of the Capricciosa follow AVPN's 2024 regulations, which give "some leaves"
     * of basil. The Capricciosa's ham, artichokes and olives are GialloZafferano's, and the Diavola and Quattro
     * formaggi are Attilio Bachetti's, without the olives and grated cheese he adds to the Diavola.
     */
    val classics = listOf(
        ToppingSet("margherita", PizzaToppingKeys.MARGHERITA, listOf(tomatoes(75.0), fiorDiLatte(80.0), basil(), oil(7.0))),
        ToppingSet(
            "marinara",
            PizzaToppingKeys.MARINARA,
            listOf(tomatoes(80.0), Topping(PizzaIngredientKeys.GARLIC, 3.0), Topping(PizzaIngredientKeys.OREGANO, 0.5, isStaple = true), oil(7.0)),
        ),
        ToppingSet(
            "diavola",
            PizzaToppingKeys.DIAVOLA,
            listOf(tomatoes(75.0), fiorDiLatte(80.0), Topping(PizzaIngredientKeys.SPICY_SALAMI, 80.0), basil(), oil(7.0)),
        ),
        ToppingSet(
            "capricciosa",
            PizzaToppingKeys.CAPRICCIOSA,
            listOf(
                tomatoes(80.0),
                fiorDiLatte(80.0),
                Topping(PizzaIngredientKeys.HAM, 35.0),
                Topping(PizzaIngredientKeys.MUSHROOMS, 50.0),
                Topping(PizzaIngredientKeys.ARTICHOKES, 15.0),
                Topping(PizzaIngredientKeys.BLACK_OLIVES, 7.0),
                basil(),
                oil(10.0),
            ),
        ),
        ToppingSet(
            "quattro_formaggi",
            PizzaToppingKeys.QUATTRO_FORMAGGI,
            listOf(
                fiorDiLatte(90.0),
                Topping(PizzaIngredientKeys.GORGONZOLA, 50.0),
                Topping(PizzaIngredientKeys.RICOTTA, 50.0),
                Topping(PizzaIngredientKeys.PECORINO, 30.0),
                oil(7.0),
            ),
        ),
    )

    fun scaleFor(pan: Pan): Double = pan.areaCm2 / PIZZA_AREA_CM2

    private fun tomatoes(grams: Double) = Topping(PizzaIngredientKeys.TOMATOES, grams)

    private fun fiorDiLatte(grams: Double) = Topping(PizzaIngredientKeys.FIOR_DI_LATTE, grams)

    private fun basil() = Topping(PizzaIngredientKeys.BASIL, 2.0)

    private fun oil(grams: Double) = Topping(DoughIngredientKeys.TOPPING_OIL, grams, isStaple = true)
}
