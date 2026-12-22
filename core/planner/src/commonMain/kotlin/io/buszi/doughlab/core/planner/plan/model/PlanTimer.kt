package io.buszi.doughlab.core.planner.plan.model


enum class PlanTimer {
    /** Baking has already started, or there is no timeline. */
    UNAVAILABLE,
    READY,
    RUNNING,
}
