package io.buszi.kitchenlab.core.planner.plan.model


enum class PlanTimer {
    /** The plan isn't being baked, or its bake time has come. */
    UNAVAILABLE,
    READY,
    RUNNING,
}
