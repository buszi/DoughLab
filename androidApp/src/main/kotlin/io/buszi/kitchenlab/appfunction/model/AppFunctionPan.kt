package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import io.buszi.kitchenlab.core.ai.model.PanRequest

/** A baking pan. Rectangular with a length and a width, or round with only a diameter. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppFunctionPan(
    /** The length of a rectangular pan in cm, from 10 to 100. */
    val lengthCm: Double? = null,
    /** The width of a rectangular pan in cm, from 10 to 100. */
    val widthCm: Double? = null,
    /** The diameter of a round pan in cm, from 10 to 100. */
    val diameterCm: Double? = null,
)

internal fun AppFunctionPan.toRequest() = PanRequest(lengthCm, widthCm, diameterCm)
