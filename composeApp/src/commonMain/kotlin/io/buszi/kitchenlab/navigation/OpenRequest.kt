package io.buszi.kitchenlab.navigation

/** A screen to open from outside of the app, such as from a notification. */
sealed interface OpenRequest {
    /** A saved plan or bake. */
    data class Plan(val plannerId: String, val planId: String) : OpenRequest

    /** The steps of a planned recipe. */
    data class Cooking(val plannedRecipeId: String) : OpenRequest
}
