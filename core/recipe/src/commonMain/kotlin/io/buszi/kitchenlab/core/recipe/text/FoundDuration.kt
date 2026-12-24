package io.buszi.kitchenlab.core.recipe.text

import kotlin.time.Duration

/**
 * A time written in a text.
 *
 * @property range where it is in the text.
 * @property duration the shorter one if the text gives two, as in "20–25 min".
 */
data class FoundDuration(val range: IntRange, val duration: Duration)
