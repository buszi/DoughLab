package io.buszi.doughlab.feature.pizza

import androidx.compose.runtime.Composable
import io.buszi.doughlab.core.pizza.ingredient.PizzaIngredientKeys
import io.buszi.doughlab.core.pizza.timeline.PizzaStepKeys
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.flour
import io.buszi.doughlab.feature.pizza.resources.olive_oil
import io.buszi.doughlab.feature.pizza.resources.salt
import io.buszi.doughlab.feature.pizza.resources.step_bake
import io.buszi.doughlab.feature.pizza.resources.step_bulk_rise
import io.buszi.doughlab.feature.pizza.resources.step_cold_ferment
import io.buszi.doughlab.feature.pizza.resources.step_divide_into_pans
import io.buszi.doughlab.feature.pizza.resources.step_final_proof
import io.buszi.doughlab.feature.pizza.resources.step_mix_biga
import io.buszi.doughlab.feature.pizza.resources.step_mix_dough
import io.buszi.doughlab.feature.pizza.resources.step_pan_proof
import io.buszi.doughlab.feature.pizza.resources.step_ripen_biga
import io.buszi.doughlab.feature.pizza.resources.step_shape_balls
import io.buszi.doughlab.feature.pizza.resources.topping_basil
import io.buszi.doughlab.feature.pizza.resources.topping_fior_di_latte
import io.buszi.doughlab.feature.pizza.resources.topping_tomatoes
import io.buszi.doughlab.feature.pizza.resources.water
import io.buszi.doughlab.feature.pizza.resources.yeast_manual
import org.jetbrains.compose.resources.stringResource

private val texts = mapOf(
    PizzaIngredientKeys.FLOUR to Res.string.flour,
    PizzaIngredientKeys.WATER to Res.string.water,
    PizzaIngredientKeys.SALT to Res.string.salt,
    PizzaIngredientKeys.YEAST to Res.string.yeast_manual,
    PizzaIngredientKeys.DOUGH_OIL to Res.string.olive_oil,
    PizzaIngredientKeys.TOMATOES to Res.string.topping_tomatoes,
    PizzaIngredientKeys.FIOR_DI_LATTE to Res.string.topping_fior_di_latte,
    PizzaIngredientKeys.BASIL to Res.string.topping_basil,
    PizzaIngredientKeys.TOPPING_OIL to Res.string.olive_oil,
    PizzaStepKeys.MIX_BIGA to Res.string.step_mix_biga,
    PizzaStepKeys.RIPEN_BIGA to Res.string.step_ripen_biga,
    PizzaStepKeys.MIX_DOUGH to Res.string.step_mix_dough,
    PizzaStepKeys.BULK_RISE to Res.string.step_bulk_rise,
    PizzaStepKeys.COLD_FERMENT to Res.string.step_cold_ferment,
    PizzaStepKeys.SHAPE_BALLS to Res.string.step_shape_balls,
    PizzaStepKeys.FINAL_PROOF to Res.string.step_final_proof,
    PizzaStepKeys.DIVIDE_INTO_PANS to Res.string.step_divide_into_pans,
    PizzaStepKeys.PAN_PROOF to Res.string.step_pan_proof,
    PizzaStepKeys.BAKE to Res.string.step_bake,
)

internal fun isPizzaTextKey(key: String): Boolean = key in texts

/** The name behind a key stored with a plan. Anything else was typed by the user and is shown as is. */
@Composable
internal fun pizzaText(key: String): String = texts[key]?.let { stringResource(it) } ?: key
