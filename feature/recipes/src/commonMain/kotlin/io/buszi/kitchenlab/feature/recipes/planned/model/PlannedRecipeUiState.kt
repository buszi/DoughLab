package io.buszi.kitchenlab.feature.recipes.planned.model

import io.buszi.kitchenlab.core.ui.archive.model.ArchivedUi
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.planning.model.NewPlanUi
import io.buszi.kitchenlab.feature.recipes.scaling.ScaledRecipe
import kotlin.time.Instant

internal sealed interface PlannedRecipeUiState {
    /** Set only for a finished one, which can be read but not changed, except for its result. */
    val archived: ArchivedUi? get() = null

    data object Loading : PlannedRecipeUiState

    /** The user has just finished it, or it was deleted. */
    data object Closed : PlannedRecipeUiState

    /** It can only be deleted. If it is [archived], its result can still be changed. */
    data class Unreadable(val title: String, override val archived: ArchivedUi? = null, val look: RecipeLook = RecipeLook()) : PlannedRecipeUiState

    /**
     * @property tickedIds ingredients that are ready.
     * @property lastResult how the same recipe turned out the last time. Null in the archive, or if it never got a result.
     * @property cookingStep index of the step last shown while cooking.
     * @property look that of the recipe it was copied from, or the common one if that was deleted.
     * @property newPlan what the user has chosen so far for cooking a finished one again, or null if they aren't planning that.
     * @property changedRecipeId the recipe it was copied from, if it isn't the same any more. Set only in the archive.
     * @property photoPath the picture of the recipe, or null. Null in the archive, which shows its own photos instead.
     */
    data class Ready(
        val scaled: ScaledRecipe,
        val plannedFor: Instant,
        val tickedIds: Set<String>,
        override val archived: ArchivedUi? = null,
        val lastResult: LastResultUi? = null,
        val look: RecipeLook = RecipeLook(),
        val cookingStep: Int = 0,
        val photoPath: String? = null,
        val newPlan: NewPlanUi? = null,
        val changedRecipeId: String? = null,
    ) : PlannedRecipeUiState
}
