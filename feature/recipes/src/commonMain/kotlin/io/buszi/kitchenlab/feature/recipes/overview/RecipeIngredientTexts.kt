package io.buszi.kitchenlab.feature.recipes.overview

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.ui.home.HomeIngredientTexts
import io.buszi.kitchenlab.feature.recipes.component.quantityText
import io.buszi.kitchenlab.feature.recipes.format.plainText
import io.buszi.kitchenlab.feature.recipes.scaling.ScaledRecipe

/** @property ingredient one of [scaled]. */
internal data class RecipeIngredientTexts(val scaled: ScaledRecipe, val ingredient: RecipeIngredient) : HomeIngredientTexts {
    override val amount: String
        @Composable get() = quantityText(scaled, ingredient)
    override val note: String
        @Composable get() = plainText(ingredient.note)
}
