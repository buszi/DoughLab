package io.buszi.kitchenlab.core.math.topping

import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import io.buszi.kitchenlab.core.model.topping.ToppingSet

/** Smaller changes don't show, so they don't matter for what is already bought. */
private const val ROUNDING_GRAMS = 0.5

private fun sameName(nameKey: String) = nameKey.trim().lowercase()

/**
 * Adds up everything to buy. The items have no id yet, and staples are left out.
 *
 * @param toppings one set for each pizza or pan.
 * @param scales how much of the set each of them needs.
 */
fun shoppingList(toppings: List<ToppingSet>, scales: List<Double>): List<IngredientItem> =
    toppings.zip(scales) { set, scale -> set.scaled(scale).toppings }
        .flatten()
        .filterNot { it.isStaple }
        .groupBy { sameName(it.nameKey) }
        .map { (_, same) ->
            IngredientItem(id = "", nameKey = same.first().nameKey, amountGrams = same.sumOf { it.grams }, role = IngredientRole.TOPPING)
        }

/**
 * The list after the toppings have changed. Items added by hand stay, and so do ticks, unless more is needed
 * than before.
 */
fun List<IngredientItem>.withToppings(toppings: List<ToppingSet>, scales: List<Double>): List<IngredientItem> {
    val (planned, addedByHand) = partition { it.role == IngredientRole.TOPPING }
    val before = planned.associateBy { sameName(it.nameKey) }
    return shoppingList(toppings, scales).map { item ->
        val old = before[sameName(item.nameKey)] ?: return@map item
        item.copy(id = old.id, isChecked = old.isChecked && item.amountGrams <= old.amountGrams + ROUNDING_GRAMS)
    } + addedByHand
}

/** How many of the pizzas or pans need the ingredient. */
fun List<ToppingSet>.countWith(nameKey: String): Int =
    count { set -> set.toppings.any { !it.isStaple && sameName(it.nameKey) == sameName(nameKey) } }
