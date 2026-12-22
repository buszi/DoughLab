package io.buszi.kitchenlab.navigation

/** A saved plan to open from outside of the app, such as from a notification. */
data class PlanRequest(val plannerId: String, val planId: String)
