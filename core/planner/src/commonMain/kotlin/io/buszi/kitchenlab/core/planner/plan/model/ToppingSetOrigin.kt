package io.buszi.kitchenlab.core.planner.plan.model

enum class ToppingSetOrigin {
    CLASSIC,

    /** Changed by the user. Deleting the change brings the original back. */
    CHANGED_CLASSIC,

    OWN,
}
