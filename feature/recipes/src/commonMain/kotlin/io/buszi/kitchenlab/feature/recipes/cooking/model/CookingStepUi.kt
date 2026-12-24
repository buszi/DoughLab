package io.buszi.kitchenlab.feature.recipes.cooking.model

import io.buszi.kitchenlab.core.recipe.model.RecipeStep

/** @property section the name of the part it belongs to, or null if the recipe isn't divided. */
internal data class CookingStepUi(val section: String?, val step: RecipeStep)
