package io.buszi.kitchenlab.core.model.timer

import kotlinx.serialization.Serializable
import kotlin.time.Duration
import kotlin.time.Instant

/** All timers that run or ring, in the order they were started. A stopped one is gone. */
@Serializable
data class KitchenTimers(val all: List<KitchenTimer> = emptyList()) {

    fun started(plannedRecipeId: String, title: String, duration: Duration, now: Instant): KitchenTimers {
        require(duration.isPositive()) { "A timer needs a positive duration, not $duration" }
        val id = (all.maxOfOrNull { it.id } ?: 0) + 1
        return KitchenTimers(all + KitchenTimer(id, plannedRecipeId, title, duration, endsAt = now + duration))
    }

    /** A ringing timer goes silent and counts down [time] from [now]. */
    fun extended(id: Int, time: Duration, now: Instant): KitchenTimers =
        KitchenTimers(all.map { if (it.id == id) it.copy(endsAt = maxOf(it.endsAt, now) + time) else it })

    fun stopped(id: Int): KitchenTimers = KitchenTimers(all.filter { it.id != id })

    fun stoppedFor(plannedRecipeId: String): KitchenTimers = KitchenTimers(all.filter { it.plannedRecipeId != plannedRecipeId })

    /** Without those that ended before [time], which are old news if the phone was off. */
    fun withoutEndedBefore(time: Instant): KitchenTimers = KitchenTimers(all.filter { it.endsAt >= time })

    fun ringingAt(now: Instant): List<KitchenTimer> = all.filter { it.isRingingAt(now) }

    /** When the next one starts to ring, or null if none is counting down. */
    fun nextEndAfter(now: Instant): Instant? = all.map { it.endsAt }.filter { it > now }.minOrNull()
}
