package io.buszi.kitchenlab.core.ui.home

import androidx.compose.runtime.Immutable
import androidx.navigation3.runtime.NavKey
import kotlin.time.Instant

/**
 * Something on Home that is being made or planned for a date.
 *
 * @property summary a line about its size or settings, or empty.
 * @property at when to bake or eat it.
 * @property steps chronological. Empty if there is no schedule, or if it can't be read.
 * @property route null if nothing in this version of the app can show it.
 * @property photoPath the picture of its recipe or plan, shown in place of the icon, or null.
 * @property isTimerRunning whether it is followed live. Only one item at a time is.
 */
@Immutable
data class HomeItemUi(
    val id: String,
    val title: String,
    val summary: String,
    val at: Instant,
    val steps: List<HomeStepUi>,
    val checkedCount: Int,
    val ingredientCount: Int,
    val route: NavKey?,
    val look: HomeItemLook,
    val isTimerRunning: Boolean = false,
    val photoPath: String? = null,
) {
    /** When there is something to do for the first time. */
    val startsAt: Instant get() = steps.firstOrNull()?.startAt ?: at
}
