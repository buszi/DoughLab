package io.buszi.kitchenlab.core.math.dough

import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole

/** What to weigh out for the dough. Oil is left out if there is none. */
fun DoughPortion.toIngredients(): List<IngredientItem> {
    fun item(key: String, grams: Double, role: IngredientRole) =
        IngredientItem(id = key, nameKey = key, amountGrams = grams, bakersPercentage = grams / flourGrams * 100, role = role)

    return listOfNotNull(
        item(DoughIngredientKeys.FLOUR, flourGrams, IngredientRole.FLOUR),
        item(DoughIngredientKeys.WATER, waterGrams, IngredientRole.WATER),
        item(DoughIngredientKeys.SALT, saltGrams, IngredientRole.SALT),
        item(DoughIngredientKeys.YEAST, yeastGrams, IngredientRole.YEAST),
        item(DoughIngredientKeys.DOUGH_OIL, oilGrams, IngredientRole.FAT).takeIf { oilGrams > 0 },
    )
}
