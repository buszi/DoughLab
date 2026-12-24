package io.buszi.kitchenlab.core.model.timer

import kotlinx.serialization.Serializable
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A countdown started while cooking. From [endsAt] on it rings.
 *
 * @property plannedRecipeId what is being cooked.
 * @property title what it is for, as the user sees it.
 * @property duration what it was started with, without the time added later.
 */
@Serializable
data class KitchenTimer(
    val id: Int,
    val plannedRecipeId: String,
    val title: String,
    val duration: Duration,
    val endsAt: Instant,
) {
    fun isRingingAt(now: Instant): Boolean = now >= endsAt

    /** Zero while it rings. */
    fun remainingAt(now: Instant): Duration = (endsAt - now).coerceAtLeast(Duration.ZERO)
}
