package io.buszi.kitchenlab.feature.recipes.list.model

import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.look

/**
 * @property mainIngredient null if the recipe has none.
 * @property mainAmount the amount of [mainIngredient].
 * @property servings null if the recipe can't be read.
 */
internal data class RecipeCardUi(
    val id: String,
    val title: String,
    val mainIngredient: String?,
    val mainAmount: DisplayAmount?,
    val servings: Int?,
    val look: RecipeLook = RecipeLook(),
)
