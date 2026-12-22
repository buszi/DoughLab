package io.buszi.kitchenlab.core.model.topping

import kotlinx.serialization.Serializable

/**
 * What goes on one pizza, or one pan. Plans keep copies of the sets they use, so changing or deleting a set
 * leaves them as they are.
 *
 * @property id empty until the set is saved for the first time.
 * @property nameKey localization key, or the name typed by the user.
 */
@Serializable
data class ToppingSet(val id: String, val nameKey: String, val toppings: List<Topping>) {
    fun scaled(factor: Double) = copy(toppings = toppings.map { it.copy(grams = it.grams * factor) })
}
