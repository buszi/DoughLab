package io.buszi.doughlab.core.model.planner

import org.jetbrains.compose.resources.StringResource

/**
 * Plugin contract every culinary planner implements. Bind implementations with
 * `@Single(binds = [PlannerDescriptor::class])` and [PlannerRegistry] collects them.
 */
interface PlannerDescriptor {
    /** Stable slug, e.g. "pizza_napoletana". Persisted with saved plans, so never rename it. */
    val id: String
    val category: PlannerCategory
    val titleRes: StringResource
    val subtitleRes: StringResource

    /** Localized search keywords. */
    val searchTagsRes: List<StringResource>

    /** Type-safe `@Serializable` navigation route. */
    val route: Any
}
