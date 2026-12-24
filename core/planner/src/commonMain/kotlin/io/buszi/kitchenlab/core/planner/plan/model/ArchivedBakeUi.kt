package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.model.result.CookingResult
import kotlin.time.Instant

/** What only a finished bake has. */
data class ArchivedBakeUi(val bakedAt: Instant, val result: CookingResult)
