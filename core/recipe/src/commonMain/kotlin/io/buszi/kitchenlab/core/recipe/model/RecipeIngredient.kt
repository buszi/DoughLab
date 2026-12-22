package io.buszi.kitchenlab.core.recipe.model

import kotlinx.serialization.Serializable

/**
 * @property id unique in the recipe.
 * @property note how to prepare or replace it, such as "finely diced", or its weight if [quantity] counts pieces.
 */
@Serializable
data class RecipeIngredient(
    val id: String,
    val name: String,
    val quantity: Quantity,
    val note: ScalableText = ScalableText(),
)
