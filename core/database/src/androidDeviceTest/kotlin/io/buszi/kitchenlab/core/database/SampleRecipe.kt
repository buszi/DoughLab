package io.buszi.kitchenlab.core.database

import io.buszi.kitchenlab.core.model.topping.Topping
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize

/** With every kind of quantity, sections and amounts in texts. */
object SampleRecipe {
    private val barley = RecipeIngredient("barley", "Kasza jęczmienna", Quantity.Amount(500.0, unit = RecipeUnit.GRAM))
    private val garlic = RecipeIngredient("garlic", "Garlic", Quantity.Amount(4.0, 5.0, RecipeUnit.CLOVE), recognize("about 20 g"))
    private val sage = RecipeIngredient("sage", "Sage", Quantity.TextOnly("a few leaves"))
    val recipe = Recipe(
        title = "Barley with squash",
        servings = 8.0,
        ingredientSections = listOf(IngredientSection("Base", listOf(barley, garlic)), IngredientSection("Topping", listOf(sage))),
        stepSections = listOf(StepSection(steps = listOf(RecipeStep("Cook", recognize("Wlej ~1,3 l bulionu i gotuj 20 min."))))),
        mainIngredientId = "barley",
    )
}
