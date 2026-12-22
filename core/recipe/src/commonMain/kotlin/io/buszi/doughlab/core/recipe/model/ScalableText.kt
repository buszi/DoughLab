package io.buszi.doughlab.core.recipe.model

import kotlinx.serialization.Serializable

/**
 * A text whose amounts can scale. It is saved in parts, so that recognising amounts differently later doesn't
 * change saved recipes. [io.buszi.doughlab.core.recipe.text.AmountRecognizer] makes it from what the user typed.
 */
@Serializable
data class ScalableText(val parts: List<TextPart> = emptyList()) {

    fun scaled(factor: Double) = ScalableText(
        parts.map { part ->
            if (part is TextPart.Measured && part.scales) part.copy(amount = part.amount.scaled(factor), written = null) else part
        },
    )
}
