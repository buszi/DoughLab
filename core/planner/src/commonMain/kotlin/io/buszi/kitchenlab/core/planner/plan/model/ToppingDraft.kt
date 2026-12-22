package io.buszi.kitchenlab.core.planner.plan.model

import kotlinx.serialization.Serializable

/**
 * One line of a [ToppingSetDraft].
 *
 * @property grams as typed by the user.
 * @property exactGrams the amount behind [grams] until the user changes it, so that rounding doesn't.
 */
@Serializable
data class ToppingDraft(
    val name: String = "",
    val grams: String = "",
    val isStaple: Boolean = false,
    val exactGrams: Double? = null,
)
