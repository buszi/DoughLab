package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlin.time.Instant

/**
 * @property recipe null if it can't be read, for example because a newer version of the app saved it.
 * @property checkedIngredientIds ingredients ticked off, all of them in [recipe].
 */
data class SavedRecipe(
    val id: String,
    val title: String,
    val recipe: Recipe?,
    val checkedIngredientIds: Set<String>,
    val createdAt: Instant,
    val updatedAt: Instant,
)
