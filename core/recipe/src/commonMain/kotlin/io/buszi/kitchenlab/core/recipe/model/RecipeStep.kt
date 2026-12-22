package io.buszi.kitchenlab.core.recipe.model

import kotlinx.serialization.Serializable

/** @property title a word or two, such as "Mushrooms". */
@Serializable
data class RecipeStep(val title: String, val text: ScalableText)
