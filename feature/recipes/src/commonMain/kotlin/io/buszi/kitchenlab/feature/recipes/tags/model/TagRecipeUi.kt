package io.buszi.kitchenlab.feature.recipes.tags.model

import io.buszi.kitchenlab.feature.recipes.look.RecipeLook

/**
 * @property isChosen whether the recipe has the tag, or will have it once that is saved.
 * @property fit null if the recipes weren't checked.
 */
internal data class TagRecipeUi(val id: String, val title: String, val isChosen: Boolean, val fit: TagFit? = null, val look: RecipeLook = RecipeLook())
