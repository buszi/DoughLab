package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.dough.Biga
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.fermentation
import io.buszi.kitchenlab.core.planner.resources.fermentation_biga
import io.buszi.kitchenlab.core.planner.resources.fermentation_cold
import io.buszi.kitchenlab.core.planner.resources.fermentation_room
import io.buszi.kitchenlab.core.planner.resources.fermentation_with_fridge
import io.buszi.kitchenlab.core.ui.component.pressShape
import io.buszi.kitchenlab.core.ui.format.celsiusText
import io.buszi.kitchenlab.core.ui.format.hoursText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Summary of the fermentation; opens [FermentationSheet]. */
@Composable
internal fun FermentationCard(uiState: CalculatorUiState<DoughConfig>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactions = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().testTag("fermentation_card"),
        shape = pressShape(interactions),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        interactionSource = interactions,
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(CoreRes.drawable.ic_schedule), contentDescription = null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(Res.string.fermentation), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Icon(painterResource(CoreRes.drawable.ic_edit), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FermentationBar(uiState.config.fermentation)
            Text(
                text = fermentationText(uiState.config),
                modifier = Modifier.testTag("fermentation_summary"),
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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

@PreviewLightDark
@Composable
private fun FermentationCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FermentationCard(previewState(PreviewDoughConfig()), onClick = {})
            FermentationCard(previewState(PreviewDoughConfig(usesBiga = true)), onClick = {})
        }
    }
}
