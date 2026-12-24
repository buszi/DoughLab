package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.result.cookedAt
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlin.time.Instant

/**
 * A copy of a recipe planned for a date, with a checklist of its own.
 *
 * @property recipeId where it was copied from, which may have been changed or deleted since.
 * @property recipe unscaled. Null if it or its size can't be read, for example because a newer version of the app saved it.
 * @property size what to scale [recipe] to.
 * @property checkedIngredientIds ingredients ticked off, all of them in [recipe].
 * @property finishedAt null while it is planned.
 * @property result how it turned out.
 * @property cookingStep index of the step last shown while cooking, counted through all sections. 0 until then.
 */
data class PlannedRecipe(
    val id: String,
    val recipeId: String,
    val title: String,
    val recipe: Recipe?,
    val size: ChosenSize,
    val plannedFor: Instant,
    val checkedIngredientIds: Set<String>,
    val createdAt: Instant,
    val finishedAt: Instant?,
    val result: CookingResult = CookingResult(),
    val cookingStep: Int = 0,
) {
    /** The date of a finished one, or null while it is planned. */
    val cookedAt: Instant? get() = finishedAt?.let { cookedAt(plannedFor, it) }
}
