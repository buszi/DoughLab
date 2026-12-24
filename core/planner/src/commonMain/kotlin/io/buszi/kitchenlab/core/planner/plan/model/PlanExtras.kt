package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.ui.archive.model.ArchivePhotosUi
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi

/** What a plan's screen shows besides the plan itself. */
internal data class PlanExtras(
    val draft: BakeDraft,
    val toppingSets: List<ToppingSetUi>,
    val lastResult: LastResultUi?,
    val photos: ArchivePhotosUi,
)
