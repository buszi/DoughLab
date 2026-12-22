package io.buszi.kitchenlab.core.pizza.config

import kotlinx.serialization.Serializable

/** @property plannerId stored with saved plans, so never change it. */
@Serializable
enum class PizzaStyle(val plannerId: String) {
    NAPOLETANA("pizza_napoletana"),
    TEGLIA("pizza_teglia"),
}
