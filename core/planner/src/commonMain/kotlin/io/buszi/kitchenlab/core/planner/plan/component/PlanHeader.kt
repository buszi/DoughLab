package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.model.PlanTimer
import io.buszi.kitchenlab.core.planner.plan.previewArchivedBake
import io.buszi.kitchenlab.core.planner.plan.previewPlan
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.bake_again
import io.buszi.kitchenlab.core.planner.resources.bake_start
import io.buszi.kitchenlab.core.planner.resources.ic_bake
import io.buszi.kitchenlab.core.planner.resources.ic_stop
import io.buszi.kitchenlab.core.planner.resources.ic_timer
import io.buszi.kitchenlab.core.planner.resources.plan_duration
import io.buszi.kitchenlab.core.planner.resources.preferment_biga
import io.buszi.kitchenlab.core.planner.resources.schedule_start_and_bake
import io.buszi.kitchenlab.core.planner.resources.timer_notifications_off
import io.buszi.kitchenlab.core.planner.resources.timer_start
import io.buszi.kitchenlab.core.planner.resources.timer_stop
import io.buszi.kitchenlab.core.planner.text.batchText
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.Fact
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.format.durationText
import io.buszi.kitchenlab.core.ui.format.percentText
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.photo.HeaderPhoto
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.finish
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.core.ui.resources.ic_finish
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.core.ui.resources.ic_water
import io.buszi.kitchenlab.core.ui.resources.ic_yeast
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.colors
import io.buszi.kitchenlab.core.ui.theme.shape
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** What the plan makes and how long it takes. While it is being baked, also when, and its live timer. */
@Composable
internal fun PlanHeader(
    plan: PlanDetailUiState.Ready,
    areNotificationsOff: Boolean,
    onScheduleBake: () -> Unit,
    onFinishBake: () -> Unit,
    onStartTimer: () -> Unit,
    onStopTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = plan.look.category.colors
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = colors.container, contentColor = colors.onContainer) {
        Column {
            plan.photoPath?.let { HeaderPhoto(it) }
            Column(
                modifier = Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Batch(plan)
                Changing(plan, contentKey = { it.steps.firstOrNull()?.startAt }) { Schedule(it) }
                Changing(plan, contentKey = { it.isBaking to it.timer }) { Actions(it, onScheduleBake, onFinishBake, onStartTimer, onStopTimer) }
                if (plan.timer == PlanTimer.RUNNING && areNotificationsOff) {
                    Text(
                        text = stringResource(Res.string.timer_notifications_off),
                        modifier = Modifier.testTag("timer_notifications_off"),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

/** Fades one part of the header into another when the plan turns into a bake or its timer starts. */
@Composable
private fun Changing(plan: PlanDetailUiState.Ready, contentKey: (PlanDetailUiState.Ready) -> Any?, content: @Composable (PlanDetailUiState.Ready) -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = plan,
        transitionSpec = {
            fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) using SizeTransform(clip = false) { _, _ -> snap() }
        },
        contentKey = contentKey,
    ) { shown ->
        // What fades away is no longer there for screen readers and tests.
        val isLeaving = contentKey(shown) != contentKey(plan)
        Column(if (isLeaving) Modifier.clearAndSetSemantics {} else Modifier, Arrangement.spacedBy(8.dp)) { content(shown) }
    }
}

@Composable
private fun Batch(plan: PlanDetailUiState.Ready) {
    val colors = plan.look.category.colors
    // Turns around once when the plan turns into a bake.
    val turn by animateFloatAsState(if (plan.isBaking) 360f else 0f, MaterialTheme.motionScheme.slowSpatialSpec())
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        if (plan.photoPath == null) plan.look.icon?.let { ShapeIcon(painterResource(it), colors.accent, colors.onAccent, Modifier.graphicsLayer { rotationZ = turn }, size = 72.dp, shape = plan.look.category.shape) }
        plan.config?.let { config ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(batchText(config.batch), Modifier.testTag("plan_batch"), style = MaterialTheme.typography.titleLarge.tabular())
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Chip(percentText(config.hydrationPercent), CoreRes.drawable.ic_water, testTag = "plan_hydration")
                    if (config.usesBiga) Chip(stringResource(Res.string.preferment_biga), CoreRes.drawable.ic_yeast, testTag = "plan_biga")
                }
            }
        }
    }
}

@Composable
private fun Schedule(plan: PlanDetailUiState.Ready) {
    val dates = rememberDateFormat()
    plan.archived?.let { Fact(dates.dayAndYear(it.cookedAt), CoreRes.drawable.ic_event, testTag = "plan_baked_on") }
    val startAt = plan.steps.firstOrNull()?.startAt
    val bakeAt = plan.steps.lastOrNull()?.startAt
    if (startAt != null && bakeAt != null) {
        Fact(
            text = stringResource(Res.string.schedule_start_and_bake, dates.weekdayAndTime(startAt), dates.weekdayAndTime(bakeAt)),
            icon = CoreRes.drawable.ic_schedule,
            testTag = "plan_schedule",
        )
    } else if (plan.steps.isNotEmpty()) {
        Fact(
            text = stringResource(Res.string.plan_duration, durationText(plan.steps.last().offsetMinutes)),
            icon = CoreRes.drawable.ic_schedule,
            testTag = "plan_duration",
        )
    }
}

/** The main button takes the whole width, to be easy to hit with floury hands. */
@Composable
private fun Actions(
    plan: PlanDetailUiState.Ready,
    onScheduleBake: () -> Unit,
    onFinishBake: () -> Unit,
    onStartTimer: () -> Unit,
    onStopTimer: () -> Unit,
) {
    val colors = plan.look.category.colors
    // They turn squarer while they are pressed.
    val shapes = ButtonDefaults.shapes()
    val mainModifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
    val mainColors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.onAccent)
    val isSavedPlan = plan.steps.isNotEmpty() && plan.steps.first().startAt == null
    val canBakeAgain = plan.archived != null && plan.config != null
    if (isSavedPlan || canBakeAgain) {
        Button(onScheduleBake, shapes, mainModifier.testTag(if (canBakeAgain) "btn_bake_again" else "btn_start_baking"), colors = mainColors) {
            ButtonIcon(Res.drawable.ic_bake)
            Text(stringResource(if (canBakeAgain) Res.string.bake_again else Res.string.bake_start))
        }
    }
    if (!plan.isBaking) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        when (plan.timer) {
            PlanTimer.UNAVAILABLE -> Unit
            PlanTimer.READY -> Button(onStartTimer, shapes, mainModifier.testTag("btn_start_live_timer"), colors = mainColors) {
                ButtonIcon(Res.drawable.ic_timer)
                Text(stringResource(Res.string.timer_start))
            }
            PlanTimer.RUNNING -> OutlinedButton(
                onClick = onStopTimer,
                shapes = shapes,
                modifier = mainModifier.testTag("btn_stop_live_timer"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onContainer),
                border = BorderStroke(1.dp, colors.accent),
            ) {
                ButtonIcon(Res.drawable.ic_stop)
                Text(stringResource(Res.string.timer_stop))
            }
        }
        TextButton(
            onClick = onFinishBake,
            shapes = shapes,
            modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_finish_bake"),
            colors = ButtonDefaults.textButtonColors(contentColor = colors.onContainer),
        ) {
            ButtonIcon(CoreRes.drawable.ic_finish)
            Text(stringResource(CoreRes.string.finish))
        }
    }
}

@Composable
private fun Chip(text: String, icon: DrawableResource, testTag: String) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLowest, PillShape)
            .padding(start = 8.dp, top = 6.dp, end = 12.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text, Modifier.testTag(testTag), style = MaterialTheme.typography.labelLarge.tabular(), color = MaterialTheme.colorScheme.onSurface)
    }
}

@PreviewLightDark
@Composable
private fun PlanHeaderPreview() {
    val plan = previewPlan(PreviewDoughConfig())
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            PreviewHeader(previewPlan(PreviewDoughConfig(), isBaking = false))
            PreviewHeader(plan)
            PreviewHeader(plan.copy(photoPath = ""))
            PreviewHeader(previewArchivedBake)
            PreviewHeader(plan.copy(timer = PlanTimer.RUNNING), areNotificationsOff = true)
        }
    }
}

@Composable
private fun PreviewHeader(plan: PlanDetailUiState.Ready, areNotificationsOff: Boolean = false) {
    PlanHeader(plan, areNotificationsOff, onScheduleBake = {}, onFinishBake = {}, onStartTimer = {}, onStopTimer = {})
}
