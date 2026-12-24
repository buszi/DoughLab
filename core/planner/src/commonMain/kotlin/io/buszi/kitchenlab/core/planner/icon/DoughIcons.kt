package io.buszi.kitchenlab.core.planner.icon

import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.dough.DoughStepKeys
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ic_bake
import io.buszi.kitchenlab.core.planner.resources.ic_cold
import io.buszi.kitchenlab.core.planner.resources.ic_dough_balls
import io.buszi.kitchenlab.core.planner.resources.ic_mix
import io.buszi.kitchenlab.core.planner.resources.ic_pans
import io.buszi.kitchenlab.core.planner.resources.ic_proof
import io.buszi.kitchenlab.core.planner.resources.ic_rise
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.resources.ic_oil
import io.buszi.kitchenlab.core.ui.resources.ic_salt
import io.buszi.kitchenlab.core.ui.resources.ic_water
import io.buszi.kitchenlab.core.ui.resources.ic_yeast
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Icons of the steps in `DoughStepKeys`. */
internal val doughStepIcons = mapOf(
    DoughStepKeys.MIX_BIGA to Res.drawable.ic_mix,
    DoughStepKeys.RIPEN_BIGA to CoreRes.drawable.ic_yeast,
    DoughStepKeys.MIX_DOUGH to Res.drawable.ic_mix,
    DoughStepKeys.BULK_RISE to Res.drawable.ic_rise,
    DoughStepKeys.COLD_FERMENT to Res.drawable.ic_cold,
    DoughStepKeys.SHAPE_BALLS to Res.drawable.ic_dough_balls,
    DoughStepKeys.FINAL_PROOF to Res.drawable.ic_proof,
    DoughStepKeys.DIVIDE_INTO_PANS to Res.drawable.ic_pans,
    DoughStepKeys.PAN_PROOF to Res.drawable.ic_proof,
    DoughStepKeys.BAKE to Res.drawable.ic_bake,
)

/** Icons of the ingredients every dough has. */
internal val doughIngredientIcons = mapOf(
    DoughIngredientKeys.FLOUR to CoreRes.drawable.ic_flour,
    DoughIngredientKeys.WATER to CoreRes.drawable.ic_water,
    DoughIngredientKeys.SALT to CoreRes.drawable.ic_salt,
    DoughIngredientKeys.YEAST to CoreRes.drawable.ic_yeast,
    DoughIngredientKeys.DOUGH_OIL to CoreRes.drawable.ic_oil,
    DoughIngredientKeys.TOPPING_OIL to CoreRes.drawable.ic_oil,
)
