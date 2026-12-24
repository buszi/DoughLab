package io.buszi.kitchenlab.core.model.planner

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

    /** Route to one of this planner's saved plans, optionally straight to its timeline. */
    fun planRoute(planId: String, showTimeline: Boolean = false): NavKey

    /** Localized name of a step in this planner's timelines. */
    suspend fun stepTitle(titleKey: String): String

    /** [stepTitle] in 6 characters or fewer, for places as narrow as a Live Update. */
    suspend fun stepShortTitle(titleKey: String): String

    /** Icon of a step in this planner's timelines, or null for a common one. */
    fun stepIcon(titleKey: String): DrawableResource? = null

    /** Icon of an ingredient in this planner's plans, or null for a common one, as for names typed by the user. */
    fun ingredientIcon(nameKey: String): DrawableResource? = null

    /** Localized name of an ingredient in this planner's plans. Names typed by the user are returned as they are. */
    suspend fun ingredientName(nameKey: String): String

    /** One localized line about a saved plan, e.g. "4 balls · 65%", or null if [configJson] can't be read. */
    suspend fun describePlan(configJson: String): String?
}
