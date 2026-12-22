package io.buszi.kitchenlab.core.ai.model

import kotlinx.serialization.Serializable

/**
 * What goes on one pizza or pan.
 *
 * @property name the name of the topping set, such as "Margherita".
 * @property toppings each with its grams for this pizza or pan. 0 when the user gave no amount.
 */
@Serializable
data class PlanToppings(val name: String, val toppings: Map<String, Double>)
