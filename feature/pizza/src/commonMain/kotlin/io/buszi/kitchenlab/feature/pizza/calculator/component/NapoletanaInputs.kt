package io.buszi.kitchenlab.feature.pizza.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.dough.PrefermentMode
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.calculator.component.InputGroup
import io.buszi.kitchenlab.core.planner.calculator.component.SaltAndYeast
import io.buszi.kitchenlab.core.planner.calculator.step
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.planner.resources.group_size
import io.buszi.kitchenlab.core.planner.resources.hydration
import io.buszi.kitchenlab.core.planner.resources.ic_dough_balls
import io.buszi.kitchenlab.core.planner.resources.ic_weight
import io.buszi.kitchenlab.core.planner.resources.preferment_biga
import io.buszi.kitchenlab.core.planner.resources.tab_dough
import io.buszi.kitchenlab.core.ui.component.SegmentedControl
import io.buszi.kitchenlab.core.ui.component.SegmentedOption
import io.buszi.kitchenlab.core.ui.component.SliderCard
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.format.gramsText
import io.buszi.kitchenlab.core.ui.format.percentText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.resources.ic_water
import io.buszi.kitchenlab.feature.pizza.resources.Res
import io.buszi.kitchenlab.feature.pizza.resources.ball_count
import io.buszi.kitchenlab.feature.pizza.resources.ball_weight
import io.buszi.kitchenlab.feature.pizza.resources.biga_flour
import io.buszi.kitchenlab.feature.pizza.resources.preferment_direct
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes
import io.buszi.kitchenlab.core.planner.resources.Res as PlannerRes

@Composable
internal fun NapoletanaInputs(
    uiState: CalculatorUiState<PizzaConfig>,
    onEvent: (CalculatorEvent) -> Unit,
    onChange: ((NapoletanaInput) -> NapoletanaInput) -> Unit,
    modifier: Modifier = Modifier,
) {
    val input = uiState.config.napoletana
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InputGroup(stringResource(PlannerRes.string.group_size)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TactileStepperCard(
                    label = stringResource(Res.string.ball_count),
                    value = input.ballCount.toString(),
                    onDecrease = { onChange { it.copy(ballCount = it.ballCount.step(-1, NapoletanaInput.BALL_COUNT)) } },
                    onIncrease = { onChange { it.copy(ballCount = it.ballCount.step(1, NapoletanaInput.BALL_COUNT)) } },
                    testTag = "stepper_ball_count",
                    icon = PlannerRes.drawable.ic_dough_balls,
                    modifier = Modifier.weight(1f),
                    decreaseEnabled = input.ballCount > NapoletanaInput.BALL_COUNT.first,
                    increaseEnabled = input.ballCount < NapoletanaInput.BALL_COUNT.last,
                )
                TactileStepperCard(
                    label = stringResource(Res.string.ball_weight),
                    value = gramsText(input.ballWeightGrams.toDouble()),
                    onDecrease = { onChange { it.copy(ballWeightGrams = it.ballWeightGrams.step(-5, NapoletanaInput.BALL_WEIGHT_GRAMS)) } },
                    onIncrease = { onChange { it.copy(ballWeightGrams = it.ballWeightGrams.step(5, NapoletanaInput.BALL_WEIGHT_GRAMS)) } },
                    testTag = "stepper_ball_weight",
                    icon = PlannerRes.drawable.ic_weight,
                    modifier = Modifier.weight(1f),
                    decreaseEnabled = input.ballWeightGrams > NapoletanaInput.BALL_WEIGHT_GRAMS.first,
                    increaseEnabled = input.ballWeightGrams < NapoletanaInput.BALL_WEIGHT_GRAMS.last,
                )
            }
        }
        InputGroup(stringResource(PlannerRes.string.tab_dough)) {
            SliderCard(
                label = stringResource(PlannerRes.string.hydration),
                value = input.hydrationPercent,
                valueText = { percentText(it) },
                range = NapoletanaInput.HYDRATION_PERCENT,
                step = 1.0,
                onValueChange = { percent -> onChange { it.copy(hydrationPercent = percent) } },
                testTag = "hydration",
                icon = CoreRes.drawable.ic_water,
                presets = listOf(62.0, 65.0, 68.0, 70.0),
            )
            Column {
                SegmentedControl(
                    options = listOf(
                        SegmentedOption(PrefermentMode.DIRECT, stringResource(Res.string.preferment_direct), "preferment_direct"),
                        SegmentedOption(PrefermentMode.BIGA, stringResource(PlannerRes.string.preferment_biga), "preferment_biga"),
                    ),
                    selected = input.prefermentMode,
                    onSelect = { mode -> onChange { it.withPreferment(mode) } },
                )
                Unfold(input.prefermentMode == PrefermentMode.BIGA) {
                    SliderCard(
                        label = stringResource(Res.string.biga_flour),
                        value = input.bigaFlourPercent,
                        valueText = { percentText(it) },
                        range = NapoletanaInput.BIGA_FLOUR_PERCENT,
                        step = 5.0,
                        onValueChange = { percent -> onChange { it.copy(bigaFlourPercent = percent) } },
                        testTag = "biga_flour",
                        modifier = Modifier.padding(top = 8.dp),
                        icon = CoreRes.drawable.ic_flour,
                        presets = listOf(50.0, 80.0, 90.0, 100.0),
                    )
                }
            }
            SaltAndYeast(
                uiState = uiState,
                saltPercent = input.saltPercent,
                saltRange = NapoletanaInput.SALT_PERCENT,
                onSaltStep = { by -> onChange { it.copy(saltPercent = it.saltPercent.step(by, NapoletanaInput.SALT_PERCENT)) } },
                onEvent = onEvent,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun NapoletanaInputsPreview() {
    val input = NapoletanaInput(prefermentMode = PrefermentMode.BIGA)
    PreviewSurface {
        NapoletanaInputs(previewState(PizzaConfig(PizzaStyle.NAPOLETANA, input)), {}, {}, Modifier.padding(16.dp))
    }
}
