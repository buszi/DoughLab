package io.buszi.doughlab.core.math.pan

import kotlin.math.PI

data class RoundPan(val diameterCm: Double) : Pan {
    init {
        require(diameterCm in Pan.DIMENSION_CM) { "Pan diameter must be in ${Pan.DIMENSION_CM} cm, was $diameterCm" }
    }

    override val areaCm2: Double get() = PI * diameterCm * diameterCm / 4
}
