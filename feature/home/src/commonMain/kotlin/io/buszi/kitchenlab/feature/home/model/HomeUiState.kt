package io.buszi.kitchenlab.feature.home.model

import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.update.AppUpdate
import org.jetbrains.compose.resources.DrawableResource

/**
 * @property selectedTab which of [activePlans], [savedPlans] and [planners] is on the screen.
 * @property categories categories that have at least one planner.
 * @property categoryIcons the icon of the first planner of each category.
 * @property selectedCategory null shows everything.
 * @property activePlans plans being baked, the next to bake first. They aren't in [savedPlans].
 * @property activeTimer the plan being followed live, if any.
 * @property appUpdate a newer version of the app, if there is one.
 * @property isFiltered whether a search or category is hiding some of the content.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val selectedTab: HomeTab = HomeTab.CREATE,
    val categories: List<PlannerCategory> = emptyList(),
    val categoryIcons: Map<PlannerCategory, DrawableResource> = emptyMap(),
    val selectedCategory: PlannerCategory? = null,
    val planners: List<PlannerCardUi> = emptyList(),
    val activePlans: List<SavedPlanCardUi> = emptyList(),
    val savedPlans: List<SavedPlanCardUi> = emptyList(),
    val activeTimer: ActiveTimerUi? = null,
    val appUpdate: AppUpdate? = null,
    val isFiltered: Boolean = false,
) {
    /** How many items the tab has after filtering. */
    fun countIn(tab: HomeTab): Int = when (tab) {
        HomeTab.BAKING -> activePlans.size
        HomeTab.PLANS -> savedPlans.size
        HomeTab.CREATE -> planners.size
    }

    fun hasMatchesOutside(tab: HomeTab): Boolean = HomeTab.entries.any { it != tab && countIn(it) > 0 }
}
