package io.buszi.kitchenlab.feature.home.model

import io.buszi.kitchenlab.core.model.update.AppUpdate
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import kotlin.time.Instant

/**
 * @property now null until everything is loaded.
 * @property current what is being made: the one with the timer first, and then by when their next step starts.
 * @property comingUp what starts later, by day.
 * @property past what should be ready by now but wasn't finished in the app, the latest first.
 * @property toBuyCount how many ingredients of everything that isn't [past] are still to be ticked.
 * @property appUpdate a newer version of the app, if there is one.
 * @property syncFailedSince when the user's server last got everything, if that was long ago because syncing fails.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val now: Instant? = null,
    val current: List<CurrentItemUi> = emptyList(),
    val comingUp: List<HomeDayUi> = emptyList(),
    val past: List<HomeItemUi> = emptyList(),
    val toBuyCount: Int = 0,
    val appUpdate: AppUpdate? = null,
    val syncFailedSince: Instant? = null,
) {
    val isEmpty: Boolean get() = current.isEmpty() && comingUp.isEmpty() && past.isEmpty()
}
