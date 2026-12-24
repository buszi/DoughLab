package io.buszi.kitchenlab.feature.recipes.archive.model

import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.scaling.ScaledRecipe
import kotlin.time.Instant

/**
 * @property scaled in the size it was made in, or null if it can't be read.
 * @property look from the tags the recipe has now, or the usual one if it was deleted.
 * @property photoPath the main photo, or null.
 */
internal data class FinishedRecipeUi(
    val id: String,
    val title: String,
    val scaled: ScaledRecipe?,
    val cookedAt: Instant,
    val result: CookingResult,
    val look: RecipeLook = RecipeLook(),
    val photoPath: String? = null,
)
