package io.buszi.kitchenlab.feature.recipes.planning.model

import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import kotlin.time.Instant
import kotlinx.serialization.Serializable

/** @property plannedFor null if the user isn't planning the recipe. */
@Serializable
internal data class NewPlanDraft(val size: ChosenSize = ChosenSize(), val plannedFor: Instant? = null)
