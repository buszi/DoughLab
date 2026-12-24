package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.yeast.YeastEstimator
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.salt
import io.buszi.kitchenlab.core.planner.resources.yeast_auto
import io.buszi.kitchenlab.core.planner.resources.yeast_in_biga
import io.buszi.kitchenlab.core.planner.resources.yeast_manual
import io.buszi.kitchenlab.core.planner.resources.yeast_reset
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.format.percentText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_salt
import io.buszi.kitchenlab.core.ui.resources.ic_yeast
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** The yeast follows the fermentation until it is changed by hand; then a reset button appears. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SaltAndYeast(
    uiState: CalculatorUiState<DoughConfig>,
    saltPercent: Double,
    saltRange: ClosedFloatingPointRange<Double>,
    onSaltStep: (Double) -> Unit,
    onEvent: (CalculatorEvent) -> Unit,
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
                icon = CoreRes.drawable.ic_salt,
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
                onDecrease = { onEvent(CalculatorEvent.DecreaseYeast) },
                onIncrease = { onEvent(CalculatorEvent.IncreaseYeast) },
                testTag = "stepper_yeast",
                icon = CoreRes.drawable.ic_yeast,
                modifier = Modifier.weight(1f),
                decreaseEnabled = uiState.yeastPercent > YeastEstimator.FRESH_PERCENT.start,
                increaseEnabled = uiState.yeastPercent < YeastEstimator.FRESH_PERCENT.endInclusive,
            )
        }
        Unfold(isManual) {
            TextButton(
                onClick = { onEvent(CalculatorEvent.ResetYeast) },
                shapes = ButtonDefaults.shapes(),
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
    PreviewSurface {
        SaltAndYeast(previewState(PreviewDoughConfig(yeastPercentOverride = 0.45)), 2.8, 1.5..3.5, {}, {}, Modifier.padding(16.dp))
    }
}
