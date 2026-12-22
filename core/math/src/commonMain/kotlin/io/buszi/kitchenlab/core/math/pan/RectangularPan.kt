package io.buszi.kitchenlab.core.math.pan

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("rectangular")
data class RectangularPan(val lengthCm: Double, val widthCm: Double) : Pan {
    init {
        require(lengthCm in Pan.DIMENSION_CM) { "Pan length must be in ${Pan.DIMENSION_CM} cm, was $lengthCm" }
        require(widthCm in Pan.DIMENSION_CM) { "Pan width must be in ${Pan.DIMENSION_CM} cm, was $widthCm" }
    }

    override val areaCm2: Double get() = lengthCm * widthCm
}
