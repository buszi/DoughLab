package io.buszi.kitchenlab.timer

import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.timer.KitchenTimer
import io.buszi.kitchenlab.core.model.timer.KitchenTimerTracker
import io.buszi.kitchenlab.core.model.timer.KitchenTimers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** Keeps the timers' notifications and the alarm in step with them. Ringing itself is up to [TimerRingingService]. */
class AndroidKitchenTimerTracker(
    private val store: KitchenTimerStore,
    private val notifier: KitchenTimerNotifier,
    private val alarm: KitchenTimerAlarm,
    private val timeCalculator: TimeCalculator,
) : KitchenTimerTracker {

    private val mutableTimers = MutableStateFlow(store.load().withoutEndedBefore(timeCalculator.now() - 1.hours))
    override val timers: StateFlow<KitchenTimers> = mutableTimers.asStateFlow()

    /** Whether the service is on, which then follows [timers] by itself. */
    private var isRinging = false

    /** What the alarm is set to. Setting the same one again could make it late: Android moves any alarm at least 5 s ahead. */
    private var scheduledFor: Instant? = null

    override fun start(plannedRecipeId: String, title: String, duration: Duration) =
        change { started(plannedRecipeId, title, duration, timeCalculator.now()) }

    override fun addTime(id: Int, time: Duration) = change { extended(id, time, timeCalculator.now()) }

    override fun stop(id: Int) = change { stopped(id) }

    override fun stopAll(plannedRecipeId: String) = change { stoppedFor(plannedRecipeId) }

    fun ringing(): List<KitchenTimer> = timers.value.ringingAt(timeCalculator.now())

    /** Restores what a restart, a force-stop or an update has removed. */
    fun refresh() {
        val now = timeCalculator.now()
        timers.value.all.filterNot { it.isRingingAt(now) }.forEach(notifier::showRunning)
        scheduleNext()
    }

    /** @param startRinging starts the service, which Android allows in the background only right after an exact alarm. */
    fun onAlarm(startRinging: () -> Unit) {
        scheduledFor = null
        if (ringing().isNotEmpty()) {
            isRinging = true
            startRinging()
        }
        scheduleNext()
    }

    fun onRingingStarted() {
        isRinging = true
    }

    fun onRingingStopped() {
        isRinging = false
        scheduleNext()
    }

    /** A timer that has ended but doesn't ring yet needs the alarm too, even if its time is in the past. */
    private fun scheduleNext() {
        val next = if (isRinging) timers.value.nextEndAfter(timeCalculator.now()) else timers.value.all.minOfOrNull { it.endsAt }
        if (next == scheduledFor) return
        scheduledFor = next
        if (next == null) alarm.cancel() else alarm.schedule(next)
    }

    private fun change(change: KitchenTimers.() -> KitchenTimers) {
        val old = timers.value
        val new = old.change()
        if (new == old) return
        store.save(new)
        mutableTimers.value = new
        val now = timeCalculator.now()
        // Only what changed, so that a notification the user has swiped away stays away.
        for (timer in old.all) if (new.all.none { it.id == timer.id }) notifier.cancelRunning(timer.id)
        for (timer in new.all - old.all.toSet()) if (!timer.isRingingAt(now)) notifier.showRunning(timer)
        scheduleNext()
    }
}
