package io.buszi.doughlab.core.model.planner

import androidx.navigation3.runtime.NavKey
import org.jetbrains.compose.resources.DrawableResource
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

    /** Single-color icon, tinted by the UI. */
    val iconRes: DrawableResource

    /** Localized search keywords. One resource may hold several, separated by commas. */
    val searchTagsRes: List<StringResource>

    /** Type-safe `@Serializable` navigation route. */
    val route: NavKey

    /** Route to one of this planner's saved plans. */
    fun planRoute(planId: String): NavKey

    /** One localized line about a saved plan, e.g. "4 balls · 65%", or null if [configJson] can't be read. */
    suspend fun describePlan(configJson: String): String?
}
