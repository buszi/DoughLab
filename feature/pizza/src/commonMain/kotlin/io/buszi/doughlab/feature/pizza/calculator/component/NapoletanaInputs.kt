package io.buszi.doughlab.feature.pizza.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.ui.component.SegmentedControl
import io.buszi.doughlab.core.ui.component.SegmentedOption
import io.buszi.doughlab.core.ui.component.SliderCard
import io.buszi.doughlab.core.ui.component.TactileStepperCard
import io.buszi.doughlab.core.ui.format.gramsText
import io.buszi.doughlab.core.ui.format.percentText
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorEvent
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorEvent.UpdateNapoletana
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaCalculatorUiState
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import io.buszi.doughlab.feature.pizza.calculator.previewState
import io.buszi.doughlab.feature.pizza.calculator.step
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.ball_count
import io.buszi.doughlab.feature.pizza.resources.ball_weight
import io.buszi.doughlab.feature.pizza.resources.biga_flour
import io.buszi.doughlab.feature.pizza.resources.hydration
import io.buszi.doughlab.feature.pizza.resources.preferment_biga
import io.buszi.doughlab.feature.pizza.resources.preferment_direct
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NapoletanaInputs(
    uiState: PizzaCalculatorUiState,
    onEvent: (PizzaCalculatorEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val input = uiState.config.napoletana
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TactileStepperCard(
                label = stringResource(Res.string.ball_count),
                value = input.ballCount.toString(),
                onDecrease = { onEvent(UpdateNapoletana { it.copy(ballCount = it.ballCount.step(-1, NapoletanaInput.BALL_COUNT)) }) },
                onIncrease = { onEvent(UpdateNapoletana { it.copy(ballCount = it.ballCount.step(1, NapoletanaInput.BALL_COUNT)) }) },
                testTag = "stepper_ball_count",
                modifier = Modifier.weight(1f),
                decreaseEnabled = input.ballCount > NapoletanaInput.BALL_COUNT.first,
                increaseEnabled = input.ballCount < NapoletanaInput.BALL_COUNT.last,
            )
            TactileStepperCard(
                label = stringResource(Res.string.ball_weight),
                value = gramsText(input.ballWeightGrams.toDouble()),
                onDecrease = { onEvent(UpdateNapoletana { it.copy(ballWeightGrams = it.ballWeightGrams.step(-5, NapoletanaInput.BALL_WEIGHT_GRAMS)) }) },
                onIncrease = { onEvent(UpdateNapoletana { it.copy(ballWeightGrams = it.ballWeightGrams.step(5, NapoletanaInput.BALL_WEIGHT_GRAMS)) }) },
                testTag = "stepper_ball_weight",
                modifier = Modifier.weight(1f),
                decreaseEnabled = input.ballWeightGrams > NapoletanaInput.BALL_WEIGHT_GRAMS.first,
                increaseEnabled = input.ballWeightGrams < NapoletanaInput.BALL_WEIGHT_GRAMS.last,
            )
        }
        SliderCard(
            label = stringResource(Res.string.hydration),
            value = input.hydrationPercent,
            valueText = { percentText(it) },
            range = NapoletanaInput.HYDRATION_PERCENT,
            step = 1.0,
            onValueChange = { percent -> onEvent(UpdateNapoletana { it.copy(hydrationPercent = percent) }) },
            testTag = "hydration",
            presets = listOf(62.0, 65.0, 68.0, 70.0),
        )
        SegmentedControl(
            options = listOf(
                SegmentedOption(PrefermentMode.DIRECT, stringResource(Res.string.preferment_direct), "preferment_direct"),
                SegmentedOption(PrefermentMode.BIGA, stringResource(Res.string.preferment_biga), "preferment_biga"),
            ),
            selected = input.prefermentMode,
            onSelect = { onEvent(PizzaCalculatorEvent.SelectPreferment(it)) },
        )
        if (input.prefermentMode == PrefermentMode.BIGA) {
            SliderCard(
                label = stringResource(Res.string.biga_flour),
                value = input.bigaFlourPercent,
                valueText = { percentText(it) },
                range = NapoletanaInput.BIGA_FLOUR_PERCENT,
                step = 5.0,
                onValueChange = { percent -> onEvent(UpdateNapoletana { it.copy(bigaFlourPercent = percent) }) },
                testTag = "biga_flour",
                presets = listOf(50.0, 80.0, 90.0, 100.0),
            )
        }
        SaltAndYeast(
            uiState = uiState,
            saltPercent = input.saltPercent,
            saltRange = NapoletanaInput.SALT_PERCENT,
            onSaltStep = { by -> onEvent(UpdateNapoletana { it.copy(saltPercent = it.saltPercent.step(by, NapoletanaInput.SALT_PERCENT)) }) },
            onEvent = onEvent,
        )
    }
}

@PreviewLightDark
@Composable
private fun NapoletanaInputsPreview() {
    val input = NapoletanaInput(prefermentMode = PrefermentMode.BIGA)
    PreviewSurface {
        NapoletanaInputs(previewState(PizzaConfig(PizzaStyle.NAPOLETANA, input)), {}, Modifier.padding(16.dp))
    }
}
