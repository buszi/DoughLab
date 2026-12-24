package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.model.timer.KitchenTimerTracker
import io.buszi.kitchenlab.core.model.timer.KitchenTimers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration
import kotlin.time.Instant

class FakeKitchenTimerTracker(private val now: () -> Instant = { Instant.DISTANT_PAST }) : KitchenTimerTracker {
    override val timers = MutableStateFlow(KitchenTimers())

    override fun start(plannedRecipeId: String, title: String, duration: Duration) =
        timers.update { it.started(plannedRecipeId, title, duration, now()) }

    override fun addTime(id: Int, time: Duration) = timers.update { it.extended(id, time, now()) }

    override fun stop(id: Int) = timers.update { it.stopped(id) }

    override fun stopAll(plannedRecipeId: String) = timers.update { it.stoppedFor(plannedRecipeId) }
}
