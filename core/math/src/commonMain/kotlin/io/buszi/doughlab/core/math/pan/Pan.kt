package io.buszi.doughlab.core.math.pan

sealed interface Pan {
    val areaCm2: Double

    companion object {
        /** Accepted length of any side or diameter. */
        val DIMENSION_CM = 10.0..100.0
    }
}
