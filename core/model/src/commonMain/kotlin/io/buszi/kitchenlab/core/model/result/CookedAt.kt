package io.buszi.kitchenlab.core.model.result

import kotlin.time.Instant

/** When something finished was made: at the planned time, or when it was finished if that was earlier. */
fun cookedAt(plannedFor: Instant, finishedAt: Instant): Instant = minOf(plannedFor, finishedAt)
