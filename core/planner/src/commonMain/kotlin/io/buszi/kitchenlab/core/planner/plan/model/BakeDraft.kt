package io.buszi.kitchenlab.core.planner.plan.model

import kotlinx.serialization.Serializable
import kotlin.time.Instant

/** @property bakeAt the time picked so far for a new bake, or null if the user isn't starting one. */
@Serializable
data class BakeDraft(val bakeAt: Instant? = null)
