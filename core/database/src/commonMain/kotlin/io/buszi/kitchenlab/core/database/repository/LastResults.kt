package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * The last finished bake with a result that matters while [plan] is open: of the plan itself, or of the plan a bake was
 * started from. Emits null when there is none, for a bake that doesn't know its plan, and for one in the archive.
 */
fun PlanRepository.observeLastResultFor(plan: SavedPlan): Flow<SavedPlanSummary?> {
    val planId = if (plan.targetBakeAt == null) plan.id else plan.sourcePlanId
    return if (planId == null || plan.finishedAt != null) flowOf(null) else observeLastBakeWithResult(planId)
}
