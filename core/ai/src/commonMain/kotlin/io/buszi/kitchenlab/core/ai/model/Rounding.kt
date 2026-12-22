package io.buszi.kitchenlab.core.ai.model

import kotlin.math.round

/** Two decimals: enough for grams of yeast, without the noise of a raw double. */
internal fun Double.rounded(): Double = round(this * 100) / 100
