package io.buszi.kitchenlab.feature.home.model

import kotlinx.serialization.Serializable

/**
 * What was on Home when [tab] was last decided. It is saved with the tab, because Android can end the app while a plan is
 * being saved or a bake finished on another screen, and Home must still notice it afterwards.
 *
 * @property tab null until the plans are loaded for the first time, because they decide where to start.
 */
@Serializable
data class HomeSelection(
    val tab: HomeTab? = null,
    val planIds: Set<String> = emptySet(),
    val bakeIds: Set<String> = emptySet(),
) {
    /** Shows the tab of a plan just saved or a bake just started, and leaves an empty `Baking` once the last one is over. */
    fun follow(planIds: Set<String>, bakeIds: Set<String>): HomeSelection {
        val next = when {
            tab == null -> if (bakeIds.isNotEmpty()) HomeTab.BAKING else if (planIds.isNotEmpty()) HomeTab.PLANS else HomeTab.CREATE
            (bakeIds - this.bakeIds).isNotEmpty() -> HomeTab.BAKING
            (planIds - this.planIds).isNotEmpty() -> HomeTab.PLANS
            tab == HomeTab.BAKING && this.bakeIds.isNotEmpty() && bakeIds.isEmpty() -> HomeTab.PLANS
            else -> tab
        }
        return HomeSelection(next, planIds, bakeIds)
    }
}
