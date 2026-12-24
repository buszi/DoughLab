package io.buszi.kitchenlab.feature.home

import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** Baking and eating take a while, so it is too early to ask how something turned out when its time comes. */
private val TIME_TO_FINISH = 1.hours

/** Whether what was planned for this time should be over by [now]. Nothing has to be bought for it any more. */
internal fun Instant.isOverBy(now: Instant): Boolean = this + TIME_TO_FINISH <= now
