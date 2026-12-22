package io.buszi.kitchenlab.core.ai.model

import kotlinx.serialization.Serializable
import kotlin.time.Instant

/**
 * @property summary one localized line, such as "4 balls · 65%".
 * @property bakeAt null, like [startAt], unless the plan is being baked.
 * @property toppings one for each pizza or pan, in their order.
 */
@Serializable
data class PlanDetails(
    val planId: String,
    val title: String,
    val summary: String,
    val startAt: Instant?,
    val bakeAt: Instant?,
    val dough: DoughCalculation,
    val toppings: List<PlanToppings>,
    val steps: List<PlanStep>,
)
