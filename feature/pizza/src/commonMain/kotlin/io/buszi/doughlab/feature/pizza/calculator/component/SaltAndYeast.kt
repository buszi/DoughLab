package io.buszi.doughlab.feature.pizza.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.ui.component.TactileStepperCard
import io.buszi.doughlab.core.ui.format.percentText
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorEvent
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaCalculatorUiState
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import io.buszi.doughlab.feature.pizza.calculator.previewState
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.salt
import io.buszi.doughlab.feature.pizza.resources.yeast_auto
import io.buszi.doughlab.feature.pizza.resources.yeast_in_biga
import io.buszi.doughlab.feature.pizza.resources.yeast_manual
import io.buszi.doughlab.feature.pizza.resources.yeast_reset
import org.jetbrains.compose.resources.stringResource

/** The yeast follows the fermentation until it is changed by hand; then a reset button appears. */
@Composable
internal fun SaltAndYeast(
    uiState: PizzaCalculatorUiState,
    saltPercent: Double,
    saltRange: ClosedFloatingPointRange<Double>,
    onSaltStep: (Double) -> Unit,
    onEvent: (PizzaCalculatorEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isManual = uiState.config.yeastPercentOverride != null
    Column(modifier, horizontalAlignment = Alignment.End) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TactileStepperCard(
                label = stringResource(Res.string.salt),
                value = percentText(saltPercent),
                onDecrease = { onSaltStep(-0.1) },
                onIncrease = { onSaltStep(0.1) },
                testTag = "stepper_salt",
                modifier = Modifier.weight(1f),
                decreaseEnabled = saltPercent > saltRange.start,
                increaseEnabled = saltPercent < saltRange.endInclusive,
            )
            TactileStepperCard(
                label = stringResource(
                    when {
                        uiState.config.usesBiga -> Res.string.yeast_in_biga
                        isManual -> Res.string.yeast_manual
                        else -> Res.string.yeast_auto
                    },
                ),
                value = percentText(uiState.yeastPercent, decimals = 2),
                onDecrease = { onEvent(PizzaCalculatorEvent.DecreaseYeast) },
                onIncrease = { onEvent(PizzaCalculatorEvent.IncreaseYeast) },
                testTag = "stepper_yeast",
                modifier = Modifier.weight(1f),
                decreaseEnabled = uiState.yeastPercent > NapoletanaInput.YEAST_PERCENT.start,
                increaseEnabled = uiState.yeastPercent < NapoletanaInput.YEAST_PERCENT.endInclusive,
            )
        }
        if (isManual) {
            TextButton(
                onClick = { onEvent(PizzaCalculatorEvent.ResetYeast) },
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_yeast_reset"),
            ) {
                Text(stringResource(Res.string.yeast_reset))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SaltAndYeastPreview() {
    val config = PizzaConfig(PizzaStyle.NAPOLETANA, NapoletanaInput(yeastPercentOverride = 0.45))
    PreviewSurface {
        SaltAndYeast(previewState(config), 2.8, NapoletanaInput.SALT_PERCENT, {}, {}, Modifier.padding(16.dp))
    }
}
