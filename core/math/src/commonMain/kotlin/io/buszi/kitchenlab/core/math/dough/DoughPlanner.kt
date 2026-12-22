package io.buszi.kitchenlab.core.math.dough

import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor

/** A planner whose plans are doughs. The shared plan screen and the AI use cases read them through it. */
interface DoughPlanner : PlannerDescriptor {
    /** Null if [configJson] is damaged or holds values that are no longer allowed. */
    fun readConfig(configJson: String): DoughConfig?
}
