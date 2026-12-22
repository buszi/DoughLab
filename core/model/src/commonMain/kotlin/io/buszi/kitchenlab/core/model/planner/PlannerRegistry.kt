package io.buszi.kitchenlab.core.model.planner

import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/**
 * Every planner registered by the feature modules included in the app, ordered by category and id
 * because Koin returns them in no particular order.
 *
 * `@Provided` exempts the list from Koin's config check: planners are optional plugins, so having
 * none is valid, but the check would report it as a missing definition.
 */
@Single
class PlannerRegistry(@Provided planners: List<PlannerDescriptor>) {
    val planners: List<PlannerDescriptor> = planners.sortedWith(compareBy({ it.category }, { it.id }))
}
