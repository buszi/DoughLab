package io.buszi.doughlab.feature.focaccia.calculator

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.doughlab.core.focaccia.FocacciaConfig
import io.buszi.doughlab.core.planner.calculator.CalculatorEvent
import io.buszi.doughlab.core.planner.calculator.CalculatorScaffold
import io.buszi.doughlab.core.planner.calculator.CalculatorUiState
import io.buszi.doughlab.core.planner.preview.previewState
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.feature.focaccia.calculator.component.FocacciaInputs
import io.buszi.doughlab.feature.focaccia.resources.Res
import io.buszi.doughlab.feature.focaccia.resources.calculator_title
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

@PreviewLightDark
@Composable
private fun FocacciaCalculatorStartInPastPreview() {
    PreviewSurface { FocacciaCalculatorContent(previewState(FocacciaConfig(), isStartInPast = true), {}, {}, {}, {}) }
}
