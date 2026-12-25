package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.ui.archive.model.ArchivePhotosUi
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi

/**
 * What a plan's screen shows besides the plan itself.
 *
 * @property photos of the bake that is open.
 * @property pictures of all plans.
 */
internal data class PlanExtras(
    val draft: BakeDraft,
    val toppingSets: List<ToppingSetUi>,
    val lastResult: LastResultUi?,
    val photos: ArchivePhotosUi,
    val pictures: DishPictures,
)
