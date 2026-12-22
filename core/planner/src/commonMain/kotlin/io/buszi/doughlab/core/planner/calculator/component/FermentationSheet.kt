package io.buszi.doughlab.core.planner.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import io.buszi.doughlab.core.math.dough.DoughConfig
import io.buszi.doughlab.core.math.yeast.FermentationProfile
import io.buszi.doughlab.core.planner.calculator.CalculatorEvent
import io.buszi.doughlab.core.planner.calculator.CalculatorEvent.UpdateFermentation
import io.buszi.doughlab.core.planner.calculator.CalculatorUiState
import io.buszi.doughlab.core.planner.calculator.step
import io.buszi.doughlab.core.planner.calculator.stepFinalRise
import io.buszi.doughlab.core.planner.calculator.stepFirstRise
import io.buszi.doughlab.core.planner.calculator.withTotalHours
import io.buszi.doughlab.core.planner.preview.PreviewDoughConfig
import io.buszi.doughlab.core.planner.preview.previewState
import io.buszi.doughlab.core.planner.resources.Res
import io.buszi.doughlab.core.planner.resources.bake_day
import io.buszi.doughlab.core.planner.resources.bake_hour
import io.buszi.doughlab.core.planner.resources.bake_time
import io.buszi.doughlab.core.planner.resources.final_rise
import io.buszi.doughlab.core.planner.resources.first_rise
import io.buszi.doughlab.core.planner.resources.rises_hint
import io.buszi.doughlab.core.planner.resources.temperature
import io.buszi.doughlab.core.planner.resources.temperature_fridge
import io.buszi.doughlab.core.planner.resources.temperature_room
import io.buszi.doughlab.core.planner.resources.time_at_room_temperature
import io.buszi.doughlab.core.planner.resources.time_left_for_fridge
import io.buszi.doughlab.core.planner.resources.total_time
import io.buszi.doughlab.core.planner.resources.total_time_hint
import io.buszi.doughlab.core.ui.component.PresetChips
import io.buszi.doughlab.core.ui.component.TactileStepperCard
import io.buszi.doughlab.core.ui.format.celsiusText
import io.buszi.doughlab.core.ui.format.hoursText
import io.buszi.doughlab.core.ui.format.rememberDateFormat
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.testing.exposeTestTags
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FermentationSheet(
    uiState: CalculatorUiState<DoughConfig>,
    onEvent: (CalculatorEvent) -> Unit,
    totalHoursPresets: List<Double>,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        FermentationSheetContent(uiState, onEvent, totalHoursPresets, Modifier.exposeTestTags())
    }
}

@Composable
private fun FermentationSheetContent(
    uiState: CalculatorUiState<DoughConfig>,
    onEvent: (CalculatorEvent) -> Unit,
    totalHoursPresets: List<Double>,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.config.fermentation
    val dates = rememberDateFormat()
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Header(Res.string.total_time)
        Hint(stringResource(Res.string.total_time_hint))
        PresetChips(
            presets = totalHoursPresets,
            selected = profile.totalHours,
            label = { hoursText(it) },
            onSelect = { hours -> onEvent(UpdateFermentation { it.withTotalHours(hours) }) },
            testTag = "total_hours",
        )
        Row {
            Stepper(
                label = Res.string.total_time,
                value = hoursText(profile.totalHours),
                onStep = { sign -> onEvent(UpdateFermentation { it.withTotalHours(it.totalHours + sign) }) },
                testTag = "stepper_total_hours",
                canDecrease = profile.coldHours > 0,
                canIncrease = profile.totalHours < FermentationProfile.TOTAL_HOURS.endInclusive,
            )
        }
        Header(Res.string.time_at_room_temperature)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stepper(
                label = Res.string.first_rise,
                value = hoursText(profile.firstRiseHours),
                onStep = { sign -> onEvent(UpdateFermentation { it.stepFirstRise(by = sign * 0.5) }) },
                testTag = "stepper_first_rise",
                canDecrease = profile.firstRiseHours > FermentationProfile.MIN_RISE_HOURS,
                canIncrease = profile.coldHours > 0,
            )
            Stepper(
                label = Res.string.final_rise,
                value = hoursText(profile.finalRiseHours),
                onStep = { sign -> onEvent(UpdateFermentation { it.stepFinalRise(by = sign * 0.5) }) },
                testTag = "stepper_final_rise",
                canDecrease = profile.finalRiseHours > FermentationProfile.MIN_RISE_HOURS,
                canIncrease = profile.coldHours > 0,
            )
        }
        Hint(stringResource(Res.string.rises_hint))
        Text(
            text = stringResource(Res.string.time_left_for_fridge, hoursText(profile.coldHours)),
            modifier = Modifier.testTag("fridge_hours"),
            style = MaterialTheme.typography.titleMedium.tabular(),
        )
        Header(Res.string.temperature)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stepper(
                label = Res.string.temperature_room,
                value = celsiusText(profile.roomCelsius),
                onStep = { sign ->
                    onEvent(UpdateFermentation { it.copy(roomCelsius = it.roomCelsius.step(sign * 1.0, FermentationProfile.ROOM_CELSIUS)) })
                },
                testTag = "stepper_room_celsius",
                canDecrease = profile.roomCelsius > FermentationProfile.ROOM_CELSIUS.start,
                canIncrease = profile.roomCelsius < FermentationProfile.ROOM_CELSIUS.endInclusive,
            )
            Stepper(
                label = Res.string.temperature_fridge,
                value = celsiusText(profile.coldCelsius),
                onStep = { sign ->
                    onEvent(UpdateFermentation { it.copy(coldCelsius = it.coldCelsius.step(sign * 1.0, FermentationProfile.COLD_CELSIUS)) })
                },
                testTag = "stepper_cold_celsius",
                canDecrease = profile.coldCelsius > FermentationProfile.COLD_CELSIUS.start,
                canIncrease = profile.coldCelsius < FermentationProfile.COLD_CELSIUS.endInclusive,
            )
        }
        Header(Res.string.bake_time)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stepper(
                label = Res.string.bake_day,
                value = dates.day(uiState.bakeAt),
                onStep = { sign -> onEvent(CalculatorEvent.MoveBakeDay(sign)) },
                testTag = "stepper_bake_day",
            )
            Stepper(
                label = Res.string.bake_hour,
                value = dates.time(uiState.bakeAt),
                onStep = { sign -> onEvent(CalculatorEvent.MoveBakeTime(minutes = sign * 30)) },
                testTag = "stepper_bake_hour",
            )
        }
        ScheduleText(uiState, testTag = "sheet_schedule")
    }
}

@Composable
private fun Header(text: StringResource) {
    Text(stringResource(text), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** @param onStep receives -1 or 1. */
@Composable
private fun RowScope.Stepper(
    label: StringResource,
    value: String,
    onStep: (Int) -> Unit,
    testTag: String,
    canDecrease: Boolean = true,
    canIncrease: Boolean = true,
) {
    TactileStepperCard(
        label = stringResource(label),
        value = value,
        onDecrease = { onStep(-1) },
        onIncrease = { onStep(1) },
        testTag = testTag,
        modifier = Modifier.weight(1f),
        decreaseEnabled = canDecrease,
        increaseEnabled = canIncrease,
    )
}

@PreviewLightDark
@Composable
private fun FermentationSheetPreview() {
    PreviewSurface { FermentationSheetContent(previewState(PreviewDoughConfig()), {}, listOf(8.0, 24.0, 48.0, 72.0)) }
}
