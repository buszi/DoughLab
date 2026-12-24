package io.buszi.kitchenlab.core.ui.navigation

/**
 * A route that may take the place of another one without leaving its screen, as a bake does with its plan. Both then have
 * the same content key.
 */
interface ContinuedRoute {
    /** The route as a card opens it, for [growsInto]. */
    val cardRoute: Any
}
