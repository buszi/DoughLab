package io.buszi.kitchenlab.feature.recipes.tags.model

/** @property isChosen whether the recipe has the tag, or will have it once that is saved. */
internal data class TagRecipeUi(val id: String, val title: String, val isChosen: Boolean)
