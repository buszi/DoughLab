package io.buszi.kitchenlab.core.ai.model

import kotlinx.serialization.Serializable

/** A plan that was just saved. It has no dates until the user starts baking it. */
@Serializable
data class SavedPizzaPlan(
    val planId: String,
    val title: String,
    val dough: DoughCalculation,
)
