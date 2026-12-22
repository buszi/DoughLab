package io.buszi.doughlab.feature.pizza.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.ui.component.SegmentedControl
import io.buszi.doughlab.core.ui.component.SegmentedOption
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.resources.ic_arrow_back
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.feature.pizza.calculator.component.FermentationCard
import io.buszi.doughlab.feature.pizza.calculator.component.FermentationSheet
import io.buszi.doughlab.feature.pizza.calculator.component.NapoletanaInputs
import io.buszi.doughlab.feature.pizza.calculator.component.ResultsCard
import io.buszi.doughlab.feature.pizza.calculator.component.SavePlanDialog
import io.buszi.doughlab.feature.pizza.calculator.component.TegliaInputs
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaCalculatorUiState
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.calculator_title
import io.buszi.doughlab.feature.pizza.resources.navigate_back
import io.buszi.doughlab.feature.pizza.resources.save_plan
import io.buszi.doughlab.feature.pizza.resources.style_napoletana
import io.buszi.doughlab.feature.pizza.resources.style_teglia
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.doughlab.core.ui.resources.Res as CoreRes

@Composable
internal fun PizzaCalculatorContent(
    uiState: PizzaCalculatorUiState,
    onEvent: (PizzaCalculatorEvent) -> Unit,
    onSave: (title: String) -> Unit,
    onBack: () -> Unit,
) {
    var isFermentationOpen by rememberSaveable { mutableStateOf(false) }
    var isSaveOpen by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints {
        // In a wide window a bottom card would leave too little height for the inputs.
        val isWide = maxWidth > maxHeight
        Scaffold(
            topBar = { CalculatorTopBar(onBack, onSaveClick = { isSaveOpen = true }) },
            bottomBar = { if (!isWide) ResultsCard(uiState) },
        ) { insets ->
            Row(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
                CalculatorInputs(
                    uiState = uiState,
                    onEvent = onEvent,
                    onFermentationClick = { isFermentationOpen = true },
                    modifier = Modifier.weight(3f),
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
        FermentationSheet(uiState, onEvent, onDismiss = { isFermentationOpen = false })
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorTopBar(onBack: () -> Unit, onSaveClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(Res.string.calculator_title),
                modifier = Modifier.testTag("calculator_title"),
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back")) {
                Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.navigate_back))
            }
        },
        actions = {
            Button(onClick = onSaveClick, modifier = Modifier.padding(end = 12.dp).testTag("btn_save_plan")) {
                Text(stringResource(Res.string.save_plan))
            }
        },
    )
}

@Composable
private fun CalculatorInputs(
    uiState: PizzaCalculatorUiState,
    onEvent: (PizzaCalculatorEvent) -> Unit,
    onFermentationClick: () -> Unit,
    modifier: Modifier = Modifier,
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
            SegmentedControl(
                options = listOf(
                    SegmentedOption(PizzaStyle.NAPOLETANA, stringResource(Res.string.style_napoletana), "style_napoletana"),
                    SegmentedOption(PizzaStyle.TEGLIA, stringResource(Res.string.style_teglia), "style_teglia"),
                ),
                selected = uiState.config.style,
                onSelect = { onEvent(PizzaCalculatorEvent.SelectStyle(it)) },
            )
            when (uiState.config.style) {
                PizzaStyle.NAPOLETANA -> NapoletanaInputs(uiState, onEvent)
                PizzaStyle.TEGLIA -> TegliaInputs(uiState, onEvent)
            }
            FermentationCard(uiState, onClick = onFermentationClick)
        }
    }
}

@PreviewLightDark
@Composable
private fun NapoletanaBigaPreview() {
    val input = NapoletanaInput(prefermentMode = PrefermentMode.BIGA, bigaFlourPercent = 80.0)
    PreviewSurface { PizzaCalculatorContent(previewState(PizzaConfig(PizzaStyle.NAPOLETANA, input)), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun TegliaPreview() {
    PreviewSurface { PizzaCalculatorContent(previewState(PizzaConfig(PizzaStyle.TEGLIA)), {}, {}, {}) }
}

@Preview(widthDp = 900, heightDp = 420)
@Composable
private fun WidePreview() {
    PreviewSurface { PizzaCalculatorContent(previewState(PizzaConfig(PizzaStyle.NAPOLETANA)), {}, {}, {}) }
}
