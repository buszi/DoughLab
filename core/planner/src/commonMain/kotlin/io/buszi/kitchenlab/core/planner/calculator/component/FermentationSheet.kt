package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent.UpdateFermentation
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.calculator.step
import io.buszi.kitchenlab.core.planner.calculator.stepFinalRise
import io.buszi.kitchenlab.core.planner.calculator.stepFirstRise
import io.buszi.kitchenlab.core.planner.calculator.withTotalHours
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.final_rise
import io.buszi.kitchenlab.core.planner.resources.first_rise
import io.buszi.kitchenlab.core.planner.resources.ic_cold
import io.buszi.kitchenlab.core.planner.resources.ic_proof
import io.buszi.kitchenlab.core.planner.resources.ic_rise
import io.buszi.kitchenlab.core.planner.resources.rises_hint
import io.buszi.kitchenlab.core.planner.resources.temperature
import io.buszi.kitchenlab.core.planner.resources.temperature_fridge
import io.buszi.kitchenlab.core.planner.resources.temperature_room
import io.buszi.kitchenlab.core.planner.resources.time_at_room_temperature
import io.buszi.kitchenlab.core.planner.resources.time_left_for_fridge
import io.buszi.kitchenlab.core.planner.resources.total_time
import io.buszi.kitchenlab.core.planner.resources.total_time_hint
import io.buszi.kitchenlab.core.ui.component.KitchenLabSheet
import io.buszi.kitchenlab.core.ui.component.PresetChips
import io.buszi.kitchenlab.core.ui.component.RollingText
import io.buszi.kitchenlab.core.ui.component.SheetContent
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.format.celsiusText
import io.buszi.kitchenlab.core.ui.format.hoursText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.core.ui.resources.ic_thermostat
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@Composable
internal fun FermentationSheet(
    isOpen: Boolean,
    uiState: CalculatorUiState<DoughConfig>,
    onEvent: (CalculatorEvent) -> Unit,
    totalHoursPresets: List<Double>,
    onDismiss: () -> Unit,
) {
    KitchenLabSheet(isOpen, onDismiss) {
        FermentationSheetContent(uiState, onEvent, totalHoursPresets)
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
    SheetContent(
        icon = painterResource(CoreRes.drawable.ic_schedule),
        title = stringResource(Res.string.total_time),
        message = stringResource(Res.string.total_time_hint),
    ) {
        FermentationBar(profile)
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
                icon = CoreRes.drawable.ic_schedule,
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
                icon = Res.drawable.ic_rise,
                canDecrease = profile.firstRiseHours > FermentationProfile.MIN_RISE_HOURS,
                canIncrease = profile.coldHours > 0,
            )
            Stepper(
                label = Res.string.final_rise,
                value = hoursText(profile.finalRiseHours),
                onStep = { sign -> onEvent(UpdateFermentation { it.stepFinalRise(by = sign * 0.5) }) },
                testTag = "stepper_final_rise",
                icon = Res.drawable.ic_proof,
                canDecrease = profile.finalRiseHours > FermentationProfile.MIN_RISE_HOURS,
                canIncrease = profile.coldHours > 0,
            )
        }
        Hint(stringResource(Res.string.rises_hint))
        RollingText(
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
                icon = CoreRes.drawable.ic_thermostat,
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
                icon = Res.drawable.ic_cold,
                canDecrease = profile.coldCelsius > FermentationProfile.COLD_CELSIUS.start,
                canIncrease = profile.coldCelsius < FermentationProfile.COLD_CELSIUS.endInclusive,
            )
        }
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
    icon: DrawableResource,
    canDecrease: Boolean = true,
    canIncrease: Boolean = true,
) {
    TactileStepperCard(
        label = stringResource(label),
        value = value,
        onDecrease = { onStep(-1) },
        onIncrease = { onStep(1) },
        testTag = testTag,
        icon = icon,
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
