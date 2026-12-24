package io.buszi.kitchenlab.core.model.timer

import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration

/**
 * Runs the timers of cooking mode, shows them outside of the app and makes them ring until they are stopped or get more
 * time. They survive restarts. Call from the main thread.
 */
interface KitchenTimerTracker {
    val timers: StateFlow<KitchenTimers>

    fun start(plannedRecipeId: String, title: String, duration: Duration)

    fun addTime(id: Int, time: Duration)

    fun stop(id: Int)

    /** For when the planned recipe is finished or deleted. */
    fun stopAll(plannedRecipeId: String)
}
