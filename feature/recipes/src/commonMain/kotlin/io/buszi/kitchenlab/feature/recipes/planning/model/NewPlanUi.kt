package io.buszi.kitchenlab.feature.recipes.planning.model

import io.buszi.kitchenlab.feature.recipes.scaling.ScaledRecipe
import kotlin.time.Instant

/** @property isInPast whether [plannedFor] has already passed, so the recipe can't be planned for it. */
internal data class NewPlanUi(val scaled: ScaledRecipe, val plannedFor: Instant, val isInPast: Boolean)
