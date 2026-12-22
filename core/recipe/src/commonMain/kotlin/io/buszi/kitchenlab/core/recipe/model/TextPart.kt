package io.buszi.kitchenlab.core.recipe.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A piece of a [ScalableText]. */
@Serializable
sealed interface TextPart {

    @Serializable
    @SerialName("plain")
    data class Plain(val text: String) : TextPart

    /**
     * An amount found in the text.
     *
     * @property written the amount as the user typed it, or null once it is scaled and has to be formatted.
     * @property scales false if the amount stays the same in a scaled recipe, such as the size of a pot.
     */
    @Serializable
    @SerialName("amount")
    data class Measured(val amount: Quantity.Amount, val written: String?, val scales: Boolean = true) : TextPart
}
