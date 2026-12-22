package io.buszi.kitchenlab.core.model.topping

import kotlinx.serialization.Serializable

/**
 * @property nameKey localization key, or the name typed by the user.
 * @property grams 0 when the user gave no amount.
 * @property isStaple always at home, like oil or pepper, so it isn't on the shopping list.
 */
@Serializable
data class Topping(val nameKey: String, val grams: Double, val isStaple: Boolean = false)
