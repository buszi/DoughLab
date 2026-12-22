package io.buszi.kitchenlab.core.recipe

import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity.Amount
import io.buszi.kitchenlab.core.recipe.model.Quantity.TextOnly
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize

/** Invented for the tests, with every kind of quantity. */
internal val testRecipe = Recipe(
    title = "Barley with leek and squash",
    servings = 8.0,
    ingredientSections = listOf(
        IngredientSection(
            ingredients = listOf(
                RecipeIngredient("barley", "pearl barley", Amount(500.0, unit = RecipeUnit.GRAM), recognize("or 450 g rice")),
                RecipeIngredient("squash", "squash", Amount(1.0, unit = RecipeUnit.PIECE), recognize("about 900 g, diced")),
                RecipeIngredient("garlic", "garlic", Amount(4.0, 5.0, RecipeUnit.CLOVE)),
                RecipeIngredient("stock", "hot stock", Amount(1400.0, 1600.0, RecipeUnit.MILLILITER)),
                RecipeIngredient("sage", "sage", TextOnly("a few leaves")),
            ),
        ),
        IngredientSection(
            title = "Topping",
            ingredients = listOf(RecipeIngredient("seeds", "pumpkin seeds", Amount(3.0, unit = RecipeUnit.TABLESPOON))),
        ),
    ),
    stepSections = listOf(
        StepSection(
            steps = listOf(
                RecipeStep("Roast", recognize("Roast the squash for 25-30 min at 200 °C.")),
                RecipeStep("Cook", recognize("Pour in ~1.3 l of stock, cook for 20 minutes, then add the 30% cream.")),
            ),
        ),
    ),
    mainIngredientId = "barley",
)
