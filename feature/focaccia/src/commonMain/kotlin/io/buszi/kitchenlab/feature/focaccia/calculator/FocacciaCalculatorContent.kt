package io.buszi.kitchenlab.feature.focaccia.calculator

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.focaccia.FocacciaConfig
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScaffold
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.focaccia.calculator.component.FocacciaInputs
import io.buszi.kitchenlab.feature.focaccia.resources.Res
import io.buszi.kitchenlab.feature.focaccia.resources.calculator_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FocacciaCalculatorContent(
    uiState: CalculatorUiState<FocacciaConfig>,
    onEvent: (CalculatorEvent) -> Unit,
    onChange: ((FocacciaConfig) -> FocacciaConfig) -> Unit,
    onSave: (title: String) -> Unit,
    onBack: () -> Unit,
) {
    CalculatorScaffold(
        title = stringResource(Res.string.calculator_title),
        uiState = uiState,
        onEvent = onEvent,
        onSave = onSave,
        onBack = onBack,
        totalHoursPresets = listOf(24.0, 48.0, 72.0),
    ) {
        FocacciaInputs(uiState, onEvent, onChange = { change -> onChange { it.copy(input = change(it.input)) } })
    }
}

@PreviewLightDark
@Composable
private fun FocacciaCalculatorPreview() {
    PreviewSurface { FocacciaCalculatorContent(previewState(FocacciaConfig()), {}, {}, {}, {}) }
}
