package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.model.topping.ToppingSet

/** @property origin says whether it can be deleted. */
data class ToppingSetUi(val set: ToppingSet, val origin: ToppingSetOrigin)
