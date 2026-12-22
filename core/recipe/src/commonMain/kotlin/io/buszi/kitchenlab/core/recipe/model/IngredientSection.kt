package io.buszi.kitchenlab.core.recipe.model

import kotlinx.serialization.Serializable

/** @property title such as "Béchamel", or null in a recipe that isn't divided. */
@Serializable
data class IngredientSection(val title: String? = null, val ingredients: List<RecipeIngredient>)
