package io.buszi.doughlab.feature.pizza.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.math.pan.RectangularPan
import io.buszi.doughlab.core.math.pan.RoundPan
import io.buszi.doughlab.core.pizza.config.PizzaConfig
import io.buszi.doughlab.core.pizza.config.PizzaStyle
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.pizza.teglia.TegliaInput
import io.buszi.doughlab.core.ui.component.SegmentedControl
import io.buszi.doughlab.core.ui.component.SegmentedOption
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.resources.ic_arrow_back
import io.buszi.doughlab.core.ui.resources.ic_delete
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.feature.pizza.plan.component.AddToppingDialog
import io.buszi.doughlab.feature.pizza.plan.component.DeletePlanDialog
import io.buszi.doughlab.feature.pizza.plan.component.IngredientsTab
import io.buszi.doughlab.feature.pizza.plan.component.PlanHeader
import io.buszi.doughlab.feature.pizza.plan.component.TimelineTab
import io.buszi.doughlab.feature.pizza.plan.model.PlanDetailUiState
import io.buszi.doughlab.feature.pizza.plan.model.PlanTab
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.ask_assistant
import io.buszi.doughlab.feature.pizza.resources.delete_plan
import io.buszi.doughlab.feature.pizza.resources.ic_sparkle
import io.buszi.doughlab.feature.pizza.resources.navigate_back
import io.buszi.doughlab.feature.pizza.resources.plan_not_found
import io.buszi.doughlab.feature.pizza.resources.tab_ingredients
import io.buszi.doughlab.feature.pizza.resources.tab_timeline
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.doughlab.core.ui.resources.Res as CoreRes

/** @param onAskAssistant null hides the assistant. */
@Composable
internal fun PlanDetailContent(
    uiState: PlanDetailUiState,
    onEvent: (PlanDetailEvent) -> Unit,
    onStartTimer: () -> Unit,
    onAskAssistant: (() -> Unit)?,
    onBack: () -> Unit,
    initialTab: PlanTab = PlanTab.INGREDIENTS,
    areNotificationsOff: Boolean = false,
) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    var isAddingTopping by rememberSaveable { mutableStateOf(false) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    val plan = uiState as? PlanDetailUiState.Ready

    Scaffold(
        topBar = { PlanTopBar(title = plan?.title.orEmpty(), onBack, onDelete = { isDeleting = true }.takeIf { plan != null }) },
        floatingActionButton = {
            if (plan != null && onAskAssistant != null) {
                ExtendedFloatingActionButton(
                    text = { Text(stringResource(Res.string.ask_assistant)) },
                    icon = { Icon(painterResource(Res.drawable.ic_sparkle), contentDescription = null) },
                    onClick = onAskAssistant,
                    modifier = Modifier.testTag("fab_ask_assistant"),
                    shape = CircleShape,
                )
            }
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
            when (uiState) {
                PlanDetailUiState.Loading, PlanDetailUiState.Deleted -> Unit
                PlanDetailUiState.NotFound -> Text(
                    text = stringResource(Res.string.plan_not_found),
                    modifier = Modifier.padding(Spacing.screenHorizontal).testTag("plan_not_found"),
                )
                is PlanDetailUiState.Ready -> Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .widthIn(max = 640.dp)
                        .padding(horizontal = Spacing.screenHorizontal)
                        // Lets the last row scroll clear of the assistant button.
                        .padding(top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PlanHeader(
                        plan = uiState,
                        areNotificationsOff = areNotificationsOff,
                        onStartTimer = onStartTimer,
                        onStopTimer = { onEvent(PlanDetailEvent.StopTimer) },
                    )
                    SegmentedControl(
                        options = listOf(
                            SegmentedOption(PlanTab.INGREDIENTS, stringResource(Res.string.tab_ingredients), "tab_ingredients"),
                            SegmentedOption(PlanTab.TIMELINE, stringResource(Res.string.tab_timeline), "tab_timeline"),
                        ),
                        selected = tab,
                        onSelect = { tab = it },
                    )
                    when (tab) {
                        PlanTab.INGREDIENTS -> IngredientsTab(
                            plan = uiState,
                            onCheckedChange = { id, checked -> onEvent(PlanDetailEvent.CheckIngredient(id, checked)) },
                            onAddTopping = { isAddingTopping = true },
                            onRemoveTopping = { id -> onEvent(PlanDetailEvent.RemoveTopping(id)) },
                        )
                        PlanTab.TIMELINE -> TimelineTab(uiState.steps)
                    }
                }
            }
        }
    }

    if (isAddingTopping) {
        AddToppingDialog(
            onAdd = { name, grams ->
                isAddingTopping = false
                onEvent(PlanDetailEvent.AddTopping(name, grams))
            },
            onDismiss = { isAddingTopping = false },
        )
    }
    if (isDeleting && plan != null) {
        DeletePlanDialog(
            planTitle = plan.title,
            onDelete = {
                isDeleting = false
                onEvent(PlanDetailEvent.DeletePlan)
            },
            onDismiss = { isDeleting = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlanTopBar(title: String, onBack: () -> Unit, onDelete: (() -> Unit)?) {
    TopAppBar(
        title = {
            Text(
                text = title,
                modifier = Modifier.testTag("plan_title"),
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
            if (onDelete != null) {
                IconButton(onClick = onDelete, modifier = Modifier.testTag("btn_delete_plan")) {
                    Icon(painterResource(CoreRes.drawable.ic_delete), stringResource(Res.string.delete_plan))
                }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun BigaIngredientsPreview() {
    val config = PizzaConfig(PizzaStyle.NAPOLETANA, NapoletanaInput(prefermentMode = PrefermentMode.BIGA))
    PreviewSurface { PlanDetailContent(previewPlan(config), {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun TegliaTimelinePreview() {
    val config = PizzaConfig(PizzaStyle.TEGLIA, teglia = TegliaInput(pans = listOf(RectangularPan(40.0, 30.0), RoundPan(32.0))))
    PreviewSurface { PlanDetailContent(previewPlan(config), {}, {}, {}, {}, initialTab = PlanTab.TIMELINE) }
}

@PreviewLightDark
@Composable
private fun NotFoundPreview() {
    PreviewSurface { PlanDetailContent(PlanDetailUiState.NotFound, {}, {}, {}, {}) }
}
