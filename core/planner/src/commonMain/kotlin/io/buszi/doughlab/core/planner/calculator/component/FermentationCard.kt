package io.buszi.doughlab.core.planner.calculator.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.math.dough.Biga
import io.buszi.doughlab.core.math.dough.DoughConfig
import io.buszi.doughlab.core.planner.calculator.CalculatorUiState
import io.buszi.doughlab.core.planner.preview.PreviewDoughConfig
import io.buszi.doughlab.core.planner.preview.previewState
import io.buszi.doughlab.core.planner.resources.Res
import io.buszi.doughlab.core.planner.resources.fermentation
import io.buszi.doughlab.core.planner.resources.fermentation_biga
import io.buszi.doughlab.core.planner.resources.fermentation_cold
import io.buszi.doughlab.core.planner.resources.fermentation_room
import io.buszi.doughlab.core.planner.resources.fermentation_with_fridge
import io.buszi.doughlab.core.planner.resources.schedule_start_and_bake
import io.buszi.doughlab.core.planner.resources.schedule_start_in_past
import io.buszi.doughlab.core.ui.format.celsiusText
import io.buszi.doughlab.core.ui.format.hoursText
import io.buszi.doughlab.core.ui.format.rememberDateFormat
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.stringResource

/** Summary of the schedule; opens [FermentationSheet]. */
@Composable
internal fun FermentationCard(uiState: CalculatorUiState<DoughConfig>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().testTag("fermentation_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(Res.string.fermentation), style = MaterialTheme.typography.titleMedium)
            Text(
                text = fermentationText(uiState.config),
                modifier = Modifier.testTag("fermentation_summary"),
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ScheduleText(uiState, testTag = "fermentation_schedule")
        }
    }
}

@Composable
private fun fermentationText(config: DoughConfig): String {
    val profile = config.fermentation
    val room = stringResource(Res.string.fermentation_room, hoursText(profile.roomHours), celsiusText(profile.roomCelsius))
    val dough = if (profile.coldHours > 0) {
        stringResource(
            Res.string.fermentation_with_fridge,
            hoursText(profile.totalHours),
            stringResource(Res.string.fermentation_cold, hoursText(profile.coldHours), celsiusText(profile.coldCelsius)),
            room,
        )
    } else {
        room
    }
    if (!config.usesBiga) return dough
    val biga = stringResource(Res.string.fermentation_biga, hoursText(Biga.RIPENING_HOURS.toDouble()), celsiusText(Biga.RIPENING_CELSIUS))
    return "$biga\n$dough"
}

/** When to start and when to bake, or a warning if the start has already passed. */
@Composable
internal fun ScheduleText(uiState: CalculatorUiState<DoughConfig>, testTag: String, modifier: Modifier = Modifier) {
    val dates = rememberDateFormat()
    Text(
        text = stringResource(
            if (uiState.isStartInPast) Res.string.schedule_start_in_past else Res.string.schedule_start_and_bake,
            dates.weekdayAndTime(uiState.startAt),
            dates.weekdayAndTime(uiState.bakeAt),
        ),
        modifier = modifier.testTag(testTag),
        style = MaterialTheme.typography.labelLarge.tabular(),
        color = if (uiState.isStartInPast) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
    )
}

@PreviewLightDark
@Composable
private fun FermentationCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FermentationCard(previewState(PreviewDoughConfig()), onClick = {})
            FermentationCard(previewState(PreviewDoughConfig(usesBiga = true), isStartInPast = true), onClick = {})
        }
    }
}
