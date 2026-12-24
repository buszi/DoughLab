package io.buszi.kitchenlab.core.planner.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.planner.calculator.component.FermentationCard
import io.buszi.kitchenlab.core.planner.calculator.component.FermentationSheet
import io.buszi.kitchenlab.core.planner.calculator.component.PansInput
import io.buszi.kitchenlab.core.planner.calculator.component.ResultsCard
import io.buszi.kitchenlab.core.planner.calculator.component.SavePlanDialog
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.navigate_back
import io.buszi.kitchenlab.core.planner.resources.save_plan
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * The frame of a calculator: the planner's own [inputs], then the fermentation and the live totals.
 *
 * @param totalHoursPresets fermentation times offered as chips.
 */
@Composable
fun CalculatorScaffold(
    title: String,
    uiState: CalculatorUiState<DoughConfig>,
    onEvent: (CalculatorEvent) -> Unit,
    onSave: (title: String) -> Unit,
    onBack: () -> Unit,
    totalHoursPresets: List<Double> = listOf(8.0, 24.0, 48.0, 72.0),
    inputs: @Composable ColumnScope.() -> Unit,
) {
    var isFermentationOpen by rememberSaveable { mutableStateOf(false) }
    var isSaveOpen by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints {
        // In a wide window a bottom card would leave too little height for the inputs.
        val isWide = maxWidth > maxHeight
        Scaffold(
            topBar = { CalculatorTopBar(title, onBack, onSaveClick = { isSaveOpen = true }) },
            bottomBar = { if (!isWide) ResultsCard(uiState) },
        ) { insets ->
            Row(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
                CalculatorInputs(
                    uiState = uiState,
                    onFermentationClick = { isFermentationOpen = true },
                    modifier = Modifier.weight(3f),
                    inputs = inputs,
                )
                if (isWide) {
                    Box(
                        Modifier
                            .weight(2f)
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End))
                            .verticalScroll(rememberScrollState())
                            .padding(top = 8.dp, end = Spacing.screenHorizontal, bottom = 8.dp),
                    ) {
                        ResultsCard(uiState, isDocked = false)
                    }
                }
            }
        }
    }
    if (isFermentationOpen) {
        FermentationSheet(uiState, onEvent, totalHoursPresets, onDismiss = { isFermentationOpen = false })
    }
    if (isSaveOpen) {
        SavePlanDialog(
            onSave = { title ->
                isSaveOpen = false
                onSave(title)
            },
            onDismiss = { isSaveOpen = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CalculatorTopBar(title: String, onBack: () -> Unit, onSaveClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = title,
                modifier = Modifier.testTag("calculator_title"),
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack, shapes = IconButtonDefaults.shapes(), modifier = Modifier.testTag("btn_back")) {
                Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.navigate_back))
            }
        },
        actions = {
            Button(onClick = onSaveClick, shapes = ButtonDefaults.shapes(), modifier = Modifier.padding(end = 12.dp).testTag("btn_save_plan")) {
                Text(stringResource(Res.string.save_plan))
            }
        },
    )
}

@Composable
private fun CalculatorInputs(
    uiState: CalculatorUiState<DoughConfig>,
    onFermentationClick: () -> Unit,
    modifier: Modifier = Modifier,
    inputs: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .testTag("calculator_inputs")
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start))
                .widthIn(max = 640.dp)
                .padding(horizontal = Spacing.screenHorizontal, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            inputs()
            FermentationCard(uiState, onClick = onFermentationClick)
        }
    }
}

@PreviewLightDark
@Composable
private fun CalculatorScaffoldPreview() {
    PreviewSurface {
        CalculatorScaffold("Calculator", previewState(PreviewDoughConfig.twoPans), {}, {}, {}) {
            PansInput(listOf(RectangularPan(40.0, 30.0)), gramsPerPan = listOf(720.0), onChange = {})
        }
    }
}
