package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.planner.plan.PlanDetailEvent
import io.buszi.kitchenlab.core.planner.plan.model.BakeScheduleUi
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.bake_again
import io.buszi.kitchenlab.core.planner.resources.bake_schedule_hint
import io.buszi.kitchenlab.core.planner.resources.bake_schedule_start
import io.buszi.kitchenlab.core.planner.resources.bake_start
import io.buszi.kitchenlab.core.planner.resources.bake_time
import io.buszi.kitchenlab.core.planner.resources.ic_bake
import io.buszi.kitchenlab.core.planner.resources.plan_changed_since
import io.buszi.kitchenlab.core.planner.resources.schedule_bake_in_past
import io.buszi.kitchenlab.core.planner.resources.schedule_start_in_past
import io.buszi.kitchenlab.core.ui.component.ChangedSinceCard
import io.buszi.kitchenlab.core.ui.component.DayAndTimeSteppers
import io.buszi.kitchenlab.core.ui.component.KitchenLabSheet
import io.buszi.kitchenlab.core.ui.component.SheetButton
import io.buszi.kitchenlab.core.ui.component.SheetContent
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.format.durationText
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.tabular
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Picks when to bake a saved plan, or a finished bake once more.
 *
 * @param schedule null closes it.
 * @param isAgain whether it is a finished bake.
 * @param onOpenPlan opens today's version of the plan. Null unless it was changed since the bake.
 */
@Composable
internal fun StartBakingSheet(schedule: BakeScheduleUi?, isAgain: Boolean, onOpenPlan: (() -> Unit)?, onEvent: (PlanDetailEvent) -> Unit) {
    KitchenLabSheet(schedule, onDismiss = { onEvent(PlanDetailEvent.DismissSchedule) }) {
        StartBakingSheetContent(it, onEvent, isAgain, onOpenPlan)
    }
}

/** Moving the start also moves the bake time and the other way round, because the dough needs a fixed time. */
@Composable
private fun StartBakingSheetContent(
    schedule: BakeScheduleUi,
    onEvent: (PlanDetailEvent) -> Unit,
    isAgain: Boolean = false,
    onOpenPlan: (() -> Unit)? = null,
) {
    val dates = rememberDateFormat()
    SheetContent(
        icon = painterResource(Res.drawable.ic_bake),
        title = stringResource(if (isAgain) Res.string.bake_again else Res.string.bake_start),
        message = stringResource(
            Res.string.bake_schedule_hint,
            durationText((schedule.bakeAt - schedule.startAt).inWholeMinutes.toInt()),
        ),
        messageTag = "bake_schedule_hint",
    ) {
        if (onOpenPlan != null) ChangedSinceCard(stringResource(Res.string.plan_changed_since), onOpenPlan)
        for ((title, instant, testTag) in listOf(
            Triple(Res.string.bake_schedule_start, schedule.startAt, "stepper_start"),
            Triple(Res.string.bake_time, schedule.bakeAt, "stepper_bake"),
        )) {
            DayAndTimeSteppers(
                title = stringResource(title),
                instant = instant,
                onMoveDay = { onEvent(PlanDetailEvent.MoveBakeDay(it)) },
                onMoveTime = { onEvent(PlanDetailEvent.MoveBakeTime(it)) },
                testTag = testTag,
            )
        }
        Unfold(schedule.isStartInPast) {
            Text(
                text = if (schedule.isBakeInPast) {
                    stringResource(Res.string.schedule_bake_in_past)
                } else {
                    stringResource(Res.string.schedule_start_in_past, dates.weekdayAndTime(schedule.startAt))
                },
                modifier = Modifier.testTag("bake_schedule_warning"),
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = MaterialTheme.colorScheme.error,
            )
        }
        SheetButton(
            text = stringResource(Res.string.bake_start),
            onClick = { onEvent(PlanDetailEvent.StartBaking) },
            testTag = "btn_confirm_baking",
            enabled = !schedule.isBakeInPast,
        )
    }
}

private val previewSchedule = Instant.parse("2026-12-26T18:00:00Z").let { bakeAt ->
    BakeScheduleUi(startAt = bakeAt - 24.hours, bakeAt = bakeAt, isStartInPast = false, isBakeInPast = false)
}

@PreviewLightDark
@Composable
private fun StartBakingSheetPreview() {
    PreviewSurface { StartBakingSheetContent(previewSchedule, {}) }
}

@PreviewLightDark
@Composable
private fun BakeAgainSheetPreview() {
    PreviewSurface { StartBakingSheetContent(previewSchedule, {}, isAgain = true, onOpenPlan = {}) }
}

@PreviewLightDark
@Composable
private fun StartBakingSheetStartInPastPreview() {
    PreviewSurface { StartBakingSheetContent(previewSchedule.copy(isStartInPast = true), {}) }
}
