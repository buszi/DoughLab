package io.buszi.kitchenlab.feature.recipes.list.model

import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.look
import kotlin.time.Instant

/**
 * @property ingredientCount 0 if the recipe can't be read.
 * @property look that of the recipe it was copied from, or the common one if that was deleted.
 * @property photoPath the picture of that recipe, shown in place of the icon, or null.
 */
internal data class PlannedRecipeCardUi(
    val id: String,
    val title: String,
    val plannedFor: Instant,
    val checkedCount: Int,
    val ingredientCount: Int,
    val look: RecipeLook = RecipeLook(),
    val photoPath: String? = null,
)
