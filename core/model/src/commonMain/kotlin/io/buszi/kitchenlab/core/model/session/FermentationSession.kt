package io.buszi.kitchenlab.core.model.session

import kotlinx.serialization.Serializable
import kotlin.time.Instant

/**
 * A saved plan being followed live.
 *
 * @property steps chronological. The last one, baking, ends the session as soon as it starts.
 */
@Serializable
data class FermentationSession(
    val planId: String,
    val plannerId: String,
    val planTitle: String,
    val steps: List<SessionStep>,
) {
    init {
        require(steps.isNotEmpty()) { "A session needs at least one step" }
    }

    val endsAt: Instant get() = steps.last().startAt

    /** Null once the session is over. */
    fun stageAt(now: Instant): SessionStage? {
        val next = steps.indexOfFirst { it.startAt > now }
        return if (next < 0) null else SessionStage(steps.getOrNull(next - 1), endsAt = steps[next].startAt)
    }
}
