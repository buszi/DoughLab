package io.buszi.kitchenlab.core.planner.text

import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.dough.DoughStepKeys
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.flour
import io.buszi.kitchenlab.core.planner.resources.olive_oil
import io.buszi.kitchenlab.core.planner.resources.salt
import io.buszi.kitchenlab.core.planner.resources.step_bake
import io.buszi.kitchenlab.core.planner.resources.step_bake_short
import io.buszi.kitchenlab.core.planner.resources.step_bulk_rise
import io.buszi.kitchenlab.core.planner.resources.step_bulk_rise_short
import io.buszi.kitchenlab.core.planner.resources.step_cold_ferment
import io.buszi.kitchenlab.core.planner.resources.step_cold_ferment_short
import io.buszi.kitchenlab.core.planner.resources.step_divide_into_pans
import io.buszi.kitchenlab.core.planner.resources.step_divide_into_pans_short
import io.buszi.kitchenlab.core.planner.resources.step_final_proof
import io.buszi.kitchenlab.core.planner.resources.step_final_proof_short
import io.buszi.kitchenlab.core.planner.resources.step_mix_biga
import io.buszi.kitchenlab.core.planner.resources.step_mix_biga_short
import io.buszi.kitchenlab.core.planner.resources.step_mix_dough
import io.buszi.kitchenlab.core.planner.resources.step_mix_dough_short
import io.buszi.kitchenlab.core.planner.resources.step_pan_proof
import io.buszi.kitchenlab.core.planner.resources.step_pan_proof_short
import io.buszi.kitchenlab.core.planner.resources.step_ripen_biga
import io.buszi.kitchenlab.core.planner.resources.step_ripen_biga_short
import io.buszi.kitchenlab.core.planner.resources.step_shape_balls
import io.buszi.kitchenlab.core.planner.resources.step_shape_balls_short
import io.buszi.kitchenlab.core.planner.resources.water
import io.buszi.kitchenlab.core.planner.resources.yeast_manual
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

private val texts = mapOf(
    DoughIngredientKeys.FLOUR to Res.string.flour,
    DoughIngredientKeys.WATER to Res.string.water,
    DoughIngredientKeys.SALT to Res.string.salt,
    DoughIngredientKeys.YEAST to Res.string.yeast_manual,
    DoughIngredientKeys.DOUGH_OIL to Res.string.olive_oil,
    DoughIngredientKeys.TOPPING_OIL to Res.string.olive_oil,
    DoughStepKeys.MIX_BIGA to Res.string.step_mix_biga,
    DoughStepKeys.RIPEN_BIGA to Res.string.step_ripen_biga,
    DoughStepKeys.MIX_DOUGH to Res.string.step_mix_dough,
    DoughStepKeys.BULK_RISE to Res.string.step_bulk_rise,
    DoughStepKeys.COLD_FERMENT to Res.string.step_cold_ferment,
    DoughStepKeys.SHAPE_BALLS to Res.string.step_shape_balls,
    DoughStepKeys.FINAL_PROOF to Res.string.step_final_proof,
    DoughStepKeys.DIVIDE_INTO_PANS to Res.string.step_divide_into_pans,
    DoughStepKeys.PAN_PROOF to Res.string.step_pan_proof,
    DoughStepKeys.BAKE to Res.string.step_bake,
)

private val shortStepTitles = mapOf(
    DoughStepKeys.MIX_BIGA to Res.string.step_mix_biga_short,
    DoughStepKeys.RIPEN_BIGA to Res.string.step_ripen_biga_short,
    DoughStepKeys.MIX_DOUGH to Res.string.step_mix_dough_short,
    DoughStepKeys.BULK_RISE to Res.string.step_bulk_rise_short,
    DoughStepKeys.COLD_FERMENT to Res.string.step_cold_ferment_short,
    DoughStepKeys.SHAPE_BALLS to Res.string.step_shape_balls_short,
    DoughStepKeys.FINAL_PROOF to Res.string.step_final_proof_short,
    DoughStepKeys.DIVIDE_INTO_PANS to Res.string.step_divide_into_pans_short,
    DoughStepKeys.PAN_PROOF to Res.string.step_pan_proof_short,
    DoughStepKeys.BAKE to Res.string.step_bake_short,
)

/**
 * The name behind an ingredient or step key stored with a plan. Anything else was typed by the user and is
 * returned as is.
 *
 * @param ownTexts the planner's own keys, such as its toppings.
 */
suspend fun loadDoughText(key: String, ownTexts: Map<String, StringResource> = emptyMap()): String =
    (texts[key] ?: ownTexts[key])?.let { getString(it) } ?: key

suspend fun loadShortStepTitle(key: String): String = shortStepTitles[key]?.let { getString(it) } ?: key
