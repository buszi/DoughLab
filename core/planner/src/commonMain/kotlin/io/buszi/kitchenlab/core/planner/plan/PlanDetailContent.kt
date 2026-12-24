package io.buszi.kitchenlab.core.planner.plan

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
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.planner.plan.component.AddItemDialog
import io.buszi.kitchenlab.core.planner.plan.component.DeletePlanDialog
import io.buszi.kitchenlab.core.planner.plan.component.DoughTab
import io.buszi.kitchenlab.core.planner.plan.component.PlanHeader
import io.buszi.kitchenlab.core.planner.plan.component.StartBakingSheet
import io.buszi.kitchenlab.core.planner.plan.component.TimelineTab
import io.buszi.kitchenlab.core.planner.plan.component.ToppingsSheet
import io.buszi.kitchenlab.core.planner.plan.component.ToppingsTab
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.model.PlanTab
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ask_assistant
import io.buszi.kitchenlab.core.planner.resources.bake_delete
import io.buszi.kitchenlab.core.planner.resources.bake_finish_message
import io.buszi.kitchenlab.core.planner.resources.bake_finish_title
import io.buszi.kitchenlab.core.planner.resources.delete_plan
import io.buszi.kitchenlab.core.planner.resources.ic_sparkle
import io.buszi.kitchenlab.core.planner.resources.navigate_back
import io.buszi.kitchenlab.core.planner.resources.plan_not_found
import io.buszi.kitchenlab.core.planner.resources.tab_dough
import io.buszi.kitchenlab.core.planner.resources.tab_timeline
import io.buszi.kitchenlab.core.planner.resources.tab_toppings
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.core.ui.component.EditResultSheet
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.component.FinishSheet
import io.buszi.kitchenlab.core.ui.component.LastResultCard
import io.buszi.kitchenlab.core.ui.component.ResultCard
import io.buszi.kitchenlab.core.ui.component.SegmentedControl
import io.buszi.kitchenlab.core.ui.component.SegmentedOption
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.resources.ic_search
import io.buszi.kitchenlab.core.ui.theme.Spacing
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** @param onAskAssistant null hides the assistant. */
@Composable
internal fun PlanDetailContent(
    uiState: PlanDetailUiState,
    onEvent: (PlanDetailEvent) -> Unit,
    onStartTimer: () -> Unit,
    onAskAssistant: (() -> Unit)?,
    onOpenBake: (bakeId: String) -> Unit,
    onBack: () -> Unit,
    initialTab: PlanTab = PlanTab.TOPPINGS,
    areNotificationsOff: Boolean = false,
) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    var isAddingItem by rememberSaveable { mutableStateOf(false) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    var openPortion by rememberSaveable { mutableStateOf<Int?>(null) }
    var isFinishing by rememberSaveable { mutableStateOf(false) }
    var isEditingResult by rememberSaveable { mutableStateOf(false) }
    val plan = uiState as? PlanDetailUiState.Ready

    Scaffold(
        topBar = { PlanTopBar(plan, onBack, onDelete = { isDeleting = true }) },
        floatingActionButton = {
            if (plan != null && plan.archived == null && onAskAssistant != null) {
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
                PlanDetailUiState.Loading, PlanDetailUiState.Closed -> Unit
                PlanDetailUiState.NotFound -> EmptyState(
                    icon = painterResource(CoreRes.drawable.ic_search),
                    title = stringResource(Res.string.plan_not_found),
                    modifier = Modifier.testTag("plan_not_found"),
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
                        onScheduleBake = { onEvent(PlanDetailEvent.ScheduleBake) },
                        onFinishBake = { isFinishing = true },
                        onStartTimer = onStartTimer,
                        onStopTimer = { onEvent(PlanDetailEvent.StopTimer) },
                    )
                    uiState.lastResult?.let { LastResultCard(it, onClick = { onOpenBake(it.id) }) }
                    uiState.archived?.let { ResultCard(it.result, onEdit = { isEditingResult = true }) }
                    SegmentedControl(
                        options = listOf(
                            SegmentedOption(PlanTab.TOPPINGS, stringResource(Res.string.tab_toppings), "tab_toppings"),
                            SegmentedOption(PlanTab.DOUGH, stringResource(Res.string.tab_dough), "tab_dough"),
                            SegmentedOption(PlanTab.TIMELINE, stringResource(Res.string.tab_timeline), "tab_timeline"),
                        ),
                        selected = tab,
                        onSelect = { tab = it },
                    )
                    when (tab) {
                        PlanTab.TOPPINGS -> ToppingsTab(
                            plan = uiState,
                            onOpenPortion = { openPortion = it },
                            onCheckedChange = { id, checked -> onEvent(PlanDetailEvent.CheckIngredient(id, checked)) },
                            onAddItem = { isAddingItem = true },
                            onRemoveItem = { id -> onEvent(PlanDetailEvent.RemoveItem(id)) },
                        )
                        PlanTab.DOUGH -> DoughTab(uiState)
                        PlanTab.TIMELINE -> TimelineTab(uiState.steps, uiState.names)
                    }
                }
            }
        }
    }

    if (isAddingItem) {
        AddItemDialog(
            onAdd = { name, grams ->
                isAddingItem = false
                onEvent(PlanDetailEvent.AddItem(name, grams))
            },
            onDismiss = { isAddingItem = false },
        )
    }
    openPortion?.let { portion ->
        if (plan != null) ToppingsSheet(plan, portion, onEvent, onClose = { openPortion = null })
    }
    plan?.newBake?.let { StartBakingSheet(it, onEvent) }
    FinishSheet(
        isOpen = isFinishing,
        title = stringResource(Res.string.bake_finish_title),
        message = stringResource(Res.string.bake_finish_message),
        onFinish = { result ->
            isFinishing = false
            onEvent(PlanDetailEvent.FinishBake(result))
        },
        onDismiss = { isFinishing = false },
    )
    plan?.archived?.let { archived ->
        EditResultSheet(
            isOpen = isEditingResult,
            result = archived.result,
            onSave = { result ->
                isEditingResult = false
                onEvent(PlanDetailEvent.SaveResult(result))
            },
            onDismiss = { isEditingResult = false },
        )
    }
    if (isDeleting && plan != null) {
        DeletePlanDialog(
            plan = plan,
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
private fun PlanTopBar(plan: PlanDetailUiState.Ready?, onBack: () -> Unit, onDelete: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = plan?.title.orEmpty(),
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
            if (plan != null) {
                IconButton(onClick = onDelete, modifier = Modifier.testTag("btn_delete_plan")) {
                    Icon(painterResource(CoreRes.drawable.ic_delete), stringResource(if (plan.isBaking || plan.archived != null) Res.string.bake_delete else Res.string.delete_plan))
                }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun SavedBigaDoughPreview() {
    val plan = previewPlan(PreviewDoughConfig(usesBiga = true), isBaking = false)
    PreviewSurface { PlanDetailContent(plan, {}, {}, {}, {}, {}, initialTab = PlanTab.DOUGH) }
}

@PreviewLightDark
@Composable
private fun LastResultPreview() {
    val last = LastResultUi("1", Instant.parse("2026-12-19T18:00:00Z"), CookingResult(4, "Less yeast next time"))
    PreviewSurface { PlanDetailContent(previewPlan(PreviewDoughConfig()).copy(lastResult = last), {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun ArchivedBakePreview() {
    PreviewSurface { PlanDetailContent(previewArchivedBake, {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun PansTimelinePreview() {
    PreviewSurface { PlanDetailContent(previewPlan(PreviewDoughConfig.twoPans), {}, {}, {}, {}, {}, initialTab = PlanTab.TIMELINE) }
}

@PreviewLightDark
@Composable
private fun NotFoundPreview() {
    PreviewSurface { PlanDetailContent(PlanDetailUiState.NotFound, {}, {}, {}, {}, {}) }
}
