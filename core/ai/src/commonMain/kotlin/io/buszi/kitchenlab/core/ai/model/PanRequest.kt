package io.buszi.kitchenlab.core.ai.model

import io.buszi.kitchenlab.core.math.pan.Pan
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import kotlinx.serialization.Serializable

/** Either a rectangular pan with both sides, or a round one with only a diameter. All in cm, 10 to 100. */
@Serializable
data class PanRequest(val lengthCm: Double? = null, val widthCm: Double? = null, val diameterCm: Double? = null) {
    internal fun toPan(): Pan = when {
        lengthCm != null && widthCm != null && diameterCm == null -> RectangularPan(lengthCm, widthCm)
        diameterCm != null && lengthCm == null && widthCm == null -> RoundPan(diameterCm)
        else -> throw IllegalArgumentException("A pan needs either a length and a width, or only a diameter")
    }
}
