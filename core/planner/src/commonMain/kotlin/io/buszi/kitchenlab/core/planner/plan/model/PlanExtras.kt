package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi

/**
 * What a plan's screen shows besides the plan itself.
 *
 * @property photos of the bake that is open.
 * @property source the plan the bake was copied from, if it still exists.
 * @property pictures of all plans.
 */
internal data class PlanExtras(
    val draft: BakeDraft,
    val toppingSets: List<ToppingSetUi>,
    val lastResult: LastResultUi?,
    val source: SavedPlan?,
    val photos: List<DishPhoto>,
    val pictures: DishPictures,
)
