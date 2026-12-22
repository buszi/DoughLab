package io.buszi.kitchenlab.feature.pizza.calculator

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScaffold
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.ui.component.SegmentedControl
import io.buszi.kitchenlab.core.ui.component.SegmentedOption
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.pizza.calculator.component.NapoletanaInputs
import io.buszi.kitchenlab.feature.pizza.calculator.component.TegliaInputs
import io.buszi.kitchenlab.feature.pizza.resources.Res
import io.buszi.kitchenlab.feature.pizza.resources.calculator_title
import io.buszi.kitchenlab.feature.pizza.resources.style_napoletana
import io.buszi.kitchenlab.feature.pizza.resources.style_teglia
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PizzaCalculatorContent(
    uiState: CalculatorUiState<PizzaConfig>,
    onEvent: (CalculatorEvent) -> Unit,
    onChange: ((PizzaConfig) -> PizzaConfig) -> Unit,
    onSave: (title: String) -> Unit,
    onBack: () -> Unit,
) {
    CalculatorScaffold(stringResource(Res.string.calculator_title), uiState, onEvent, onSave, onBack) {
        SegmentedControl(
            options = listOf(
                SegmentedOption(PizzaStyle.NAPOLETANA, stringResource(Res.string.style_napoletana), "style_napoletana"),
                SegmentedOption(PizzaStyle.TEGLIA, stringResource(Res.string.style_teglia), "style_teglia"),
            ),
            selected = uiState.config.style,
            onSelect = { style -> onChange { it.copy(style = style) } },
        )
        when (uiState.config.style) {
            PizzaStyle.NAPOLETANA -> NapoletanaInputs(
                uiState = uiState,
                onEvent = onEvent,
                onChange = { change -> onChange { it.copy(napoletana = change(it.napoletana)) } },
            )
            PizzaStyle.TEGLIA -> TegliaInputs(
                uiState = uiState,
                onEvent = onEvent,
                onChange = { change -> onChange { it.copy(teglia = change(it.teglia)) } },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun NapoletanaCalculatorPreview() {
    PreviewSurface { PizzaCalculatorContent(previewState(PizzaConfig(PizzaStyle.NAPOLETANA)), {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun TegliaCalculatorPreview() {
    PreviewSurface { PizzaCalculatorContent(previewState(PizzaConfig(PizzaStyle.TEGLIA)), {}, {}, {}, {}) }
}
