package io.buszi.kitchenlab.core.math.pan

import kotlinx.serialization.Serializable

@Serializable
sealed interface Pan {
    val areaCm2: Double

    companion object {
        /** Accepted length of any side or diameter. */
        val DIMENSION_CM = 10.0..100.0

        /** How many pans one dough can fill. */
        const val MAX_COUNT = 10
    }
}
