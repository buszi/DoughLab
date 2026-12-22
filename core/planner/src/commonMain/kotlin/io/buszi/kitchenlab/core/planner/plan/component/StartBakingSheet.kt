package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.planner.plan.PlanDetailEvent
import io.buszi.kitchenlab.core.planner.plan.model.BakeScheduleUi
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.bake_day
import io.buszi.kitchenlab.core.planner.resources.bake_hour
import io.buszi.kitchenlab.core.planner.resources.bake_schedule_hint
import io.buszi.kitchenlab.core.planner.resources.bake_schedule_start
import io.buszi.kitchenlab.core.planner.resources.bake_start
import io.buszi.kitchenlab.core.planner.resources.bake_time
import io.buszi.kitchenlab.core.planner.resources.schedule_bake_in_past
import io.buszi.kitchenlab.core.planner.resources.schedule_start_in_past
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.format.durationText
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** Picks when to bake a saved plan. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StartBakingSheet(schedule: BakeScheduleUi, onEvent: (PlanDetailEvent) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onEvent(PlanDetailEvent.DismissSchedule) },
        sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        StartBakingSheetContent(schedule, onEvent, Modifier.exposeTestTags())
    }
}

/** Moving the start also moves the bake time and the other way round, because the dough needs a fixed time. */
@Composable
private fun StartBakingSheetContent(
    schedule: BakeScheduleUi,
    onEvent: (PlanDetailEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dates = rememberDateFormat()
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.bake_start),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(
                Res.string.bake_schedule_hint,
                durationText((schedule.bakeAt - schedule.startAt).inWholeMinutes.toInt()),
            ),
            modifier = Modifier.testTag("bake_schedule_hint"),
            style = MaterialTheme.typography.bodyMedium.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DayAndTime(Res.string.bake_schedule_start, schedule.startAt, onEvent, testTag = "stepper_start")
        DayAndTime(Res.string.bake_time, schedule.bakeAt, onEvent, testTag = "stepper_bake")
        if (schedule.isStartInPast) {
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
        Button(
            onClick = { onEvent(PlanDetailEvent.StartBaking) },
            modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_confirm_baking"),
            enabled = !schedule.isBakeInPast,
        ) {
            Text(stringResource(Res.string.bake_start))
        }
    }
}

@Composable
private fun DayAndTime(title: StringResource, instant: Instant, onEvent: (PlanDetailEvent) -> Unit, testTag: String) {
    val dates = rememberDateFormat()
    Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TactileStepperCard(
            label = stringResource(Res.string.bake_day),
            value = dates.day(instant),
            onDecrease = { onEvent(PlanDetailEvent.MoveBakeDay(-1)) },
            onIncrease = { onEvent(PlanDetailEvent.MoveBakeDay(1)) },
            testTag = "${testTag}_day",
            modifier = Modifier.weight(1f),
        )
        TactileStepperCard(
            label = stringResource(Res.string.bake_hour),
            value = dates.time(instant),
            onDecrease = { onEvent(PlanDetailEvent.MoveBakeTime(-30)) },
            onIncrease = { onEvent(PlanDetailEvent.MoveBakeTime(30)) },
            testTag = "${testTag}_hour",
            modifier = Modifier.weight(1f),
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
private fun StartBakingSheetStartInPastPreview() {
    PreviewSurface { StartBakingSheetContent(previewSchedule.copy(isStartInPast = true), {}) }
}
