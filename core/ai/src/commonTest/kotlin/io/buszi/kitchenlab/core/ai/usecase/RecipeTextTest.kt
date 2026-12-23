package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import kotlin.test.Test
import kotlin.test.assertEquals

class RecipeTextTest {

    @Test
    fun writesEverythingDown() {
        val recipe = Recipe(
            title = "Kasza z dynią",
            servings = 4.0,
            ingredientSections = listOf(
                IngredientSection(
                    ingredients = listOf(
                        RecipeIngredient("a", "Kasza", Quantity.Amount(500.0, unit = RecipeUnit.GRAM), recognize("przepłukana")),
                        RecipeIngredient("b", "Czosnek", Quantity.Amount(4.0, 5.0, RecipeUnit.CLOVE)),
                        RecipeIngredient("c", "Szalotki", Quantity.Amount(1.5, unit = RecipeUnit.NONE)),
                    ),
                ),
                IngredientSection("Do podania", listOf(RecipeIngredient("d", "Tymianek", Quantity.TextOnly("kilka gałązek")))),
            ),
            description = "Danie jednogarnkowe z kaszy.",
            stepSections = listOf(StepSection(steps = listOf(RecipeStep("Upiecz", recognize("Dodaj 200 ml bulionu.")), RecipeStep("", recognize("Podaj."))))),
        )

        assertEquals(
            """
            Title: Kasza z dynią
            Description: Danie jednogarnkowe z kaszy.
            Servings: 4
            Ingredients:
            - Kasza, 500 g, przepłukana
            - Czosnek, 4-5 cloves
            - Szalotki, 1.5
            Do podania:
            - Tymianek, kilka gałązek
            Steps:
            - Upiecz: Dodaj 200 ml bulionu.
            - Podaj.
            """.trimIndent(),
            recipe.toModelText(),
        )
    }
}
