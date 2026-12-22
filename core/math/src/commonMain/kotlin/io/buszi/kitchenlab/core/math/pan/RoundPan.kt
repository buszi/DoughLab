package io.buszi.kitchenlab.core.math.pan

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.PI

@Serializable
@SerialName("round")
data class RoundPan(val diameterCm: Double) : Pan {
    init {
        require(diameterCm in Pan.DIMENSION_CM) { "Pan diameter must be in ${Pan.DIMENSION_CM} cm, was $diameterCm" }
    }

    override val areaCm2: Double get() = PI * diameterCm * diameterCm / 4
}
