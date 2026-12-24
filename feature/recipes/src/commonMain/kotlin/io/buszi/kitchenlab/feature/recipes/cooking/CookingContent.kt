package io.buszi.kitchenlab.feature.recipes.cooking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.FinishSheet
import io.buszi.kitchenlab.core.ui.component.ProgressWave
import io.buszi.kitchenlab.core.ui.component.RollingText
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.component.rememberTabPagerState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.finish
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import io.buszi.kitchenlab.core.ui.resources.ic_finish
import io.buszi.kitchenlab.core.ui.resources.ic_timer
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.component.sampleRecipe
import io.buszi.kitchenlab.feature.recipes.cooking.component.CookingStepPage
import io.buszi.kitchenlab.feature.recipes.cooking.component.IngredientsSheet
import io.buszi.kitchenlab.feature.recipes.cooking.component.OwnTimerSheet
import io.buszi.kitchenlab.feature.recipes.cooking.component.TimerStrip
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingStepUi
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingUiState
import io.buszi.kitchenlab.feature.recipes.cooking.model.KitchenTimerUi
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.cooking_next
import io.buszi.kitchenlab.feature.recipes.resources.cooking_previous
import io.buszi.kitchenlab.feature.recipes.resources.cooking_progress
import io.buszi.kitchenlab.feature.recipes.resources.planned_finish_message
import io.buszi.kitchenlab.feature.recipes.resources.planned_finish_title
import io.buszi.kitchenlab.feature.recipes.resources.recipe_back
import io.buszi.kitchenlab.feature.recipes.resources.recipe_ingredients
import io.buszi.kitchenlab.feature.recipes.resources.timer_own_title
import io.buszi.kitchenlab.feature.recipes.resources.timer_step
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** @param onStartTimer like [onEvent], but also asks for permission to show notifications. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun CookingContent(
    uiState: CookingUiState,
    onEvent: (CookingEvent) -> Unit,
    onStartTimer: (CookingEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isShowingIngredients by rememberSaveable { mutableStateOf(false) }
    var isSettingTimer by rememberSaveable { mutableStateOf(false) }
    var isFinishing by rememberSaveable { mutableStateOf(false) }
    val state = uiState as? CookingUiState.Ready
    Scaffold(
        modifier = modifier.keepScreenOn(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state?.scaled?.recipe?.title.orEmpty(),
                        modifier = Modifier.testTag("cooking_title"),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onBack, IconButtonDefaults.shapes(), Modifier.testTag("btn_back")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.recipe_back))
                    }
                },
                actions = {
                    if (state != null) {
                        IconButton({ isSettingTimer = true }, IconButtonDefaults.shapes(), Modifier.testTag("btn_own_timer")) {
                            Icon(painterResource(CoreRes.drawable.ic_timer), stringResource(Res.string.timer_own_title))
                        }
                    }
                    if (state != null && state.scaled.recipe.ingredients.isNotEmpty()) {
                        IconButton({ isShowingIngredients = true }, IconButtonDefaults.shapes(), Modifier.testTag("btn_cooking_ingredients")) {
                            Icon(painterResource(CoreRes.drawable.ic_basket), stringResource(Res.string.recipe_ingredients))
                        }
                    }
                },
            )
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            if (state != null) Steps(state, onEvent, onStartTimer, onFinish = { isFinishing = true })
        }
    }
    if (state != null) {
        IngredientsSheet(isShowingIngredients, state.scaled, onDismiss = { isShowingIngredients = false })
        val timerTitle = timerTitle(state, state.stepIndex)
        OwnTimerSheet(
            isOpen = isSettingTimer,
            title = timerTitle,
            onStart = {
                isSettingTimer = false
                onStartTimer(CookingEvent.StartOwnTimer(timerTitle, it))
            },
            onDismiss = { isSettingTimer = false },
        )
    }
    FinishSheet(
        isOpen = isFinishing,
        title = stringResource(Res.string.planned_finish_title),
        message = stringResource(Res.string.planned_finish_message),
        onFinish = { result, photoIds ->
            isFinishing = false
            onEvent(CookingEvent.Finish(result, photoIds))
        },
        onDismiss = { isFinishing = false },
    )
}

@Composable
private fun Steps(state: CookingUiState.Ready, onEvent: (CookingEvent) -> Unit, onStartTimer: (CookingEvent) -> Unit, onFinish: () -> Unit) {
    val count = state.steps.size
    val pages = rememberTabPagerState(state.stepIndex, count) { onEvent(CookingEvent.ShowStep(it)) }
    // Follows a swipe before it ends, so that the buttons go on from the step that is coming.
    val index = pages.selectedIndex.coerceIn(state.steps.indices)
    Column(Modifier.widthIn(max = 640.dp).fillMaxSize()) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.screenHorizontal, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressWave((index + 1f) / count, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondaryContainer, Modifier.weight(1f))
            RollingText(
                text = stringResource(Res.string.cooking_progress, index + 1, count),
                modifier = Modifier.testTag("cooking_progress"),
                style = MaterialTheme.typography.titleMedium.tabular(),
            )
        }
        // Keeps the last ones while it folds.
        var lastTimers by remember { mutableStateOf(state.timers) }
        if (state.timers.isNotEmpty()) lastTimers = state.timers
        Unfold(state.timers.isNotEmpty()) {
            TimerStrip(lastTimers, onAddMinute = { onEvent(CookingEvent.AddMinute(it)) }, onStop = { onEvent(CookingEvent.StopTimer(it)) })
        }
        HorizontalPager(pages.pagerState, Modifier.weight(1f).fillMaxWidth().testTag("cooking_steps")) { page ->
            val title = timerTitle(state, page)
            CookingStepPage(page + 1, state.steps[page], onTime = { onStartTimer(CookingEvent.StartFoundTimer(title, it)) })
        }
        StepButtons(
            hasPrevious = index > 0,
            hasNext = index < count - 1,
            onPrevious = { pages.select(index - 1) },
            onNext = { pages.select(index + 1) },
            onFinish = onFinish,
        )
    }
}

/** The step's own title, or its number if it has none. */
@Composable
private fun timerTitle(state: CookingUiState.Ready, index: Int): String =
    state.steps[index].step.title.ifBlank { stringResource(Res.string.timer_step, index + 1) }

/** Always in the same place and large, to be hit with an elbow or a floury finger. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StepButtons(hasPrevious: Boolean, hasNext: Boolean, onPrevious: () -> Unit, onNext: () -> Unit, onFinish: () -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = Spacing.screenHorizontal, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(
            onClick = onPrevious,
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(72.dp).testTag("btn_previous_step"),
            enabled = hasPrevious,
        ) {
            Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.cooking_previous), Modifier.size(32.dp))
        }
        Button(
            onClick = if (hasNext) onNext else onFinish,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.weight(1f).heightIn(min = 72.dp).testTag(if (hasNext) "btn_next_step" else "btn_finish_cooking"),
        ) {
            if (!hasNext) ButtonIcon(CoreRes.drawable.ic_finish)
            Text(stringResource(if (hasNext) Res.string.cooking_next else CoreRes.string.finish), style = MaterialTheme.typography.titleLarge)
        }
    }
}

private fun sampleState(stepIndex: Int) = CookingUiState.Ready(
    scaled = sampleRecipe.inSize(ChosenSize(13.0)),
    steps = listOf(
        CookingStepUi("Barley", RecipeStep("Stock", recognize("Bring 1.3 l of stock to a boil.").scaled(1.6))),
        CookingStepUi("To serve", RecipeStep("", recognize("Leave it for 5 min and serve with thyme."))),
    ),
    stepIndex = stepIndex,
)

@PreviewLightDark
@Composable
private fun CookingPreview() {
    PreviewSurface { CookingContent(sampleState(0), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun LastStepPreview() {
    PreviewSurface { CookingContent(sampleState(1).copy(timers = listOf(KitchenTimerUi(2, "Stock", null), KitchenTimerUi(1, "Barley", "12:05"))), {}, {}, {}) }
}
