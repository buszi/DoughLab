package io.buszi.kitchenlab.core.recipe.model

import kotlinx.serialization.Serializable

/**
 * A text whose amounts can scale. It is saved in parts, so that recognising amounts differently later doesn't
 * change saved recipes. [io.buszi.kitchenlab.core.recipe.text.AmountRecognizer] makes it from what the user typed.
 */
@Serializable
data class ScalableText(val parts: List<TextPart> = emptyList()) {

    /** The text as the user typed it. Only for a recipe that isn't scaled. */
    val written: String
        get() = parts.joinToString("") { part ->
            when (part) {
                is TextPart.Plain -> part.text
                is TextPart.Measured -> requireNotNull(part.written) { "A scaled text has no spelling of its own" }
            }
        }

    fun scaled(factor: Double) = ScalableText(
        parts.map { part ->
            if (part is TextPart.Measured && part.scales) part.copy(amount = part.amount.scaled(factor), written = null) else part
        },
    )
}
