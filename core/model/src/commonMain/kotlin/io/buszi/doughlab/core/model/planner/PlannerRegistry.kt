package io.buszi.doughlab.core.model.planner

import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/**
 * Every planner registered by the feature modules included in the app.
 *
 * `@Provided` exempts the list from Koin's config check: planners are optional plugins, so having
 * none is valid, but the check would report it as a missing definition.
 */
@Single
class PlannerRegistry(@Provided val planners: List<PlannerDescriptor>)
