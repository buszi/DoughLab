package io.buszi.kitchenlab.feature.pizza.calculator

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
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
        SlidingStyle(uiState) { state ->
            when (state.config.style) {
                PizzaStyle.NAPOLETANA -> NapoletanaInputs(
                    uiState = state,
                    onEvent = onEvent,
                    onChange = { change -> onChange { it.copy(napoletana = change(it.napoletana)) } },
                )
                PizzaStyle.TEGLIA -> TegliaInputs(
                    uiState = state,
                    onEvent = onEvent,
                    onChange = { change -> onChange { it.copy(teglia = change(it.teglia)) } },
                )
            }
        }
    }
}

/** The inputs of one style slide out to the side, and those of the other one in, as the buttons above are placed. */
@Composable
private fun SlidingStyle(uiState: CalculatorUiState<PizzaConfig>, inputs: @Composable (CalculatorUiState<PizzaConfig>) -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = uiState,
        transitionSpec = {
            val direction = if (targetState.config.style > initialState.config.style) 1 else -1
            slideInHorizontally(motion.defaultEffectsSpec()) { direction * it } + fadeIn(motion.defaultEffectsSpec()) togetherWith
                slideOutHorizontally(motion.defaultEffectsSpec()) { -direction * it } + fadeOut(motion.defaultEffectsSpec()) using
                SizeTransform(clip = false) { _, _ -> motion.defaultEffectsSpec() }
        },
        contentKey = { it.config.style },
    ) { state ->
        // What slides out is no longer there for screen readers and tests. Its numbers stay as they were.
        val isLeaving = state.config.style != uiState.config.style
        Box(if (isLeaving) Modifier.clearAndSetSemantics {} else Modifier) { inputs(state) }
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
