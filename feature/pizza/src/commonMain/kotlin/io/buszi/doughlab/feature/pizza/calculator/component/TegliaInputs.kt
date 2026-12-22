package io.buszi.doughlab.feature.pizza.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.math.pan.RectangularPan
import io.buszi.doughlab.core.math.pan.RoundPan
import io.buszi.doughlab.core.pizza.teglia.TegliaInput
import io.buszi.doughlab.core.ui.component.SliderCard
import io.buszi.doughlab.core.ui.component.TactileStepperCard
import io.buszi.doughlab.core.ui.format.percentText
import io.buszi.doughlab.core.ui.format.rememberNumberFormat
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorEvent
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorEvent.UpdateTeglia
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaCalculatorUiState
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import io.buszi.doughlab.feature.pizza.calculator.previewState
import io.buszi.doughlab.feature.pizza.calculator.step
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.hydration
import io.buszi.doughlab.feature.pizza.resources.olive_oil
import io.buszi.doughlab.feature.pizza.resources.pan_add
import io.buszi.doughlab.feature.pizza.resources.surface_factor
import io.buszi.doughlab.feature.pizza.resources.unit_grams_per_cm2
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TegliaInputs(
    uiState: PizzaCalculatorUiState,
    onEvent: (PizzaCalculatorEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val input = uiState.config.teglia
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        input.pans.forEachIndexed { index, pan ->
            PanCard(
                index = index,
                pan = pan,
                doughGrams = input.doughWeightFor(pan),
                onChange = { change ->
                    onEvent(UpdateTeglia { it.copy(pans = it.pans.mapIndexed { i, old -> if (i == index) change(old) else old }) })
                },
                onRemove = if (input.pans.size > TegliaInput.PAN_COUNT.first) {
                    {
                        onEvent(
                            UpdateTeglia {
                                if (it.pans.size > TegliaInput.PAN_COUNT.first) it.copy(pans = it.pans.filterIndexed { i, _ -> i != index }) else it
                            },
                        )
                    }
                } else {
                    null
                },
            )
        }
        if (input.pans.size < TegliaInput.PAN_COUNT.last) {
            // Starts as a copy: the next pan is usually a small change away from the last one.
            OutlinedButton(
                onClick = {
                    onEvent(UpdateTeglia { if (it.pans.size < TegliaInput.PAN_COUNT.last) it.copy(pans = it.pans + it.pans.last()) else it })
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_add_pan"),
            ) {
                Text(stringResource(Res.string.pan_add))
            }
        }
        SliderCard(
            label = stringResource(Res.string.surface_factor),
            value = input.surfaceFactor,
            valueText = { stringResource(Res.string.unit_grams_per_cm2, rememberNumberFormat().format(it, decimals = 2)) },
            range = TegliaInput.SURFACE_FACTOR,
            step = 0.01,
            onValueChange = { factor -> onEvent(UpdateTeglia { it.copy(surfaceFactor = factor) }) },
            testTag = "surface_factor",
        )
        SliderCard(
            label = stringResource(Res.string.hydration),
            value = input.hydrationPercent,
            valueText = { percentText(it) },
            range = TegliaInput.HYDRATION_PERCENT,
            step = 1.0,
            onValueChange = { percent -> onEvent(UpdateTeglia { it.copy(hydrationPercent = percent) }) },
            testTag = "hydration",
            presets = listOf(75.0, 80.0, 85.0),
        )
        TactileStepperCard(
            label = stringResource(Res.string.olive_oil),
            value = percentText(input.oilPercent),
            onDecrease = { onEvent(UpdateTeglia { it.copy(oilPercent = it.oilPercent.step(-0.5, TegliaInput.OIL_PERCENT)) }) },
            onIncrease = { onEvent(UpdateTeglia { it.copy(oilPercent = it.oilPercent.step(0.5, TegliaInput.OIL_PERCENT)) }) },
            testTag = "stepper_oil",
            decreaseEnabled = input.oilPercent > TegliaInput.OIL_PERCENT.start,
            increaseEnabled = input.oilPercent < TegliaInput.OIL_PERCENT.endInclusive,
        )
        SaltAndYeast(
            uiState = uiState,
            saltPercent = input.saltPercent,
            saltRange = TegliaInput.SALT_PERCENT,
            onSaltStep = { by -> onEvent(UpdateTeglia { it.copy(saltPercent = it.saltPercent.step(by, TegliaInput.SALT_PERCENT)) }) },
            onEvent = onEvent,
        )
    }
}

@PreviewLightDark
@Composable
private fun TegliaInputsPreview() {
    val input = TegliaInput(pans = listOf(RectangularPan(40.0, 30.0), RoundPan(32.0)))
    PreviewSurface {
        TegliaInputs(previewState(PizzaConfig(PizzaStyle.TEGLIA, teglia = input)), {}, Modifier.padding(16.dp))
    }
}
