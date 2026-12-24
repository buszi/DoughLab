package io.buszi.kitchenlab.feature.pizza.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.pizza.teglia.TegliaInput
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.calculator.component.InputGroup
import io.buszi.kitchenlab.core.planner.calculator.component.PansInput
import io.buszi.kitchenlab.core.planner.calculator.component.SaltAndYeast
import io.buszi.kitchenlab.core.planner.calculator.step
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.planner.resources.hydration
import io.buszi.kitchenlab.core.planner.resources.ic_height
import io.buszi.kitchenlab.core.planner.resources.olive_oil
import io.buszi.kitchenlab.core.planner.resources.section_pans
import io.buszi.kitchenlab.core.planner.resources.surface_factor
import io.buszi.kitchenlab.core.planner.resources.tab_dough
import io.buszi.kitchenlab.core.planner.resources.unit_grams_per_cm2
import io.buszi.kitchenlab.core.ui.component.SliderCard
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.format.percentText
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_oil
import io.buszi.kitchenlab.core.ui.resources.ic_water
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes
import io.buszi.kitchenlab.core.planner.resources.Res as PlannerRes

@Composable
internal fun TegliaInputs(
    uiState: CalculatorUiState<PizzaConfig>,
    onEvent: (CalculatorEvent) -> Unit,
    onChange: ((TegliaInput) -> TegliaInput) -> Unit,
    modifier: Modifier = Modifier,
) {
    val input = uiState.config.teglia
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InputGroup(stringResource(PlannerRes.string.section_pans)) {
            PansInput(
                pans = input.pans,
                gramsPerPan = input.pans.map(input::doughWeightFor),
                onChange = { change -> onChange { it.copy(pans = change(it.pans)) } },
            )
            SliderCard(
                label = stringResource(PlannerRes.string.surface_factor),
                value = input.surfaceFactor,
                valueText = { stringResource(PlannerRes.string.unit_grams_per_cm2, rememberNumberFormat().format(it, decimals = 2)) },
                range = TegliaInput.SURFACE_FACTOR,
                step = 0.01,
                onValueChange = { factor -> onChange { it.copy(surfaceFactor = factor) } },
                testTag = "surface_factor",
                icon = PlannerRes.drawable.ic_height,
            )
        }
        InputGroup(stringResource(PlannerRes.string.tab_dough)) {
            SliderCard(
                label = stringResource(PlannerRes.string.hydration),
                value = input.hydrationPercent,
                valueText = { percentText(it) },
                range = TegliaInput.HYDRATION_PERCENT,
                step = 1.0,
                onValueChange = { percent -> onChange { it.copy(hydrationPercent = percent) } },
                testTag = "hydration",
                icon = CoreRes.drawable.ic_water,
                presets = listOf(75.0, 80.0, 85.0),
            )
            TactileStepperCard(
                label = stringResource(PlannerRes.string.olive_oil),
                value = percentText(input.oilPercent),
                onDecrease = { onChange { it.copy(oilPercent = it.oilPercent.step(-0.5, TegliaInput.OIL_PERCENT)) } },
                onIncrease = { onChange { it.copy(oilPercent = it.oilPercent.step(0.5, TegliaInput.OIL_PERCENT)) } },
                testTag = "stepper_oil",
                icon = CoreRes.drawable.ic_oil,
                decreaseEnabled = input.oilPercent > TegliaInput.OIL_PERCENT.start,
                increaseEnabled = input.oilPercent < TegliaInput.OIL_PERCENT.endInclusive,
            )
            SaltAndYeast(
                uiState = uiState,
                saltPercent = input.saltPercent,
                saltRange = TegliaInput.SALT_PERCENT,
                onSaltStep = { by -> onChange { it.copy(saltPercent = it.saltPercent.step(by, TegliaInput.SALT_PERCENT)) } },
                onEvent = onEvent,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TegliaInputsPreview() {
    val input = TegliaInput(pans = listOf(RectangularPan(40.0, 30.0), RoundPan(32.0)))
    PreviewSurface {
        TegliaInputs(previewState(PizzaConfig(PizzaStyle.TEGLIA, teglia = input)), {}, {}, Modifier.padding(16.dp))
    }
}
