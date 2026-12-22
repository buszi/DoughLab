package io.buszi.doughlab.feature.pizza.plan.model

enum class PlanTimer {
    /** Baking has already started, or there is no timeline. */
    UNAVAILABLE,
    READY,
    RUNNING,
}
