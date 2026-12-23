package io.buszi.kitchenlab.core.model.plan

import io.buszi.kitchenlab.core.model.result.CookingResult
import kotlin.time.Instant

/** A saved plan as shown in lists, with its checklist progress. See [SavedPlan] for the fields. */
data class SavedPlanSummary(
    val id: String,
    val plannerId: String,
    val title: String,
    val targetBakeAt: Instant?,
    val configJson: String,
    val ingredientCount: Int,
    val checkedCount: Int,
    val finishedAt: Instant? = null,
    val result: CookingResult = CookingResult(),
)
