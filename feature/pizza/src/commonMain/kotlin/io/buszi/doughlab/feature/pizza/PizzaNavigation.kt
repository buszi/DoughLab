package io.buszi.doughlab.feature.pizza

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/** @property plannerId selects the calculator's starting mode. */
@Serializable
data class PizzaCalculatorRoute(val plannerId: String) : NavKey

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val pizzaRoutes = SerializersModule {
    polymorphic(NavKey::class) { subclass(PizzaCalculatorRoute::class) }
}

fun EntryProviderScope<NavKey>.pizzaEntries(onBack: () -> Unit) {
    entry<PizzaCalculatorRoute> { route -> PizzaCalculatorScreen(plannerId = route.plannerId, onBack = onBack) }
}
