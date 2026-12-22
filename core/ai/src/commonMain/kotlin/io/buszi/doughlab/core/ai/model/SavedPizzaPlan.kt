package io.buszi.doughlab.core.ai.model

import kotlinx.serialization.Serializable
import kotlin.time.Instant

/** @property startAt when the first step has to begin. Can be in the past if baking was asked for too soon. */
@Serializable
data class SavedPizzaPlan(
    val planId: String,
    val title: String,
    val startAt: Instant,
    val bakeAt: Instant,
    val dough: DoughCalculation,
)
