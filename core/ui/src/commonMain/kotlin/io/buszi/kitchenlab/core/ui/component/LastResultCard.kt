package io.buszi.kitchenlab.core.ui.component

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
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_history
import io.buszi.kitchenlab.core.ui.resources.last_result
import io.buszi.kitchenlab.core.ui.theme.tabular
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Reminds of the last time while making the same again, so the note is always shown whole. */
@Composable
fun LastResultCard(last: LastResultUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactions = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().testTag("last_result"),
        shape = pressShape(interactions),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        interactionSource = interactions,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(Res.drawable.ic_history), contentDescription = null, Modifier.size(20.dp))
                Text(
                    text = stringResource(Res.string.last_result, rememberDateFormat().dayAndYear(last.cookedAt)),
                    modifier = Modifier.weight(1f).testTag("last_result_date"),
                    style = MaterialTheme.typography.labelLarge.tabular(),
                )
                last.result.rating?.let { RatingStars(it, Modifier.testTag("last_result_rating")) }
            }
            if (last.result.note.isNotEmpty()) {
                Text(last.result.note, Modifier.testTag("last_result_note"), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun LastResultCardPreview() {
    val last = LastResultUi("1", Instant.parse("2026-12-26T18:00:00Z"), CookingResult(4, "Less yeast next time, and two more hours in the fridge."))
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LastResultCard(last, {})
            LastResultCard(last.copy(result = CookingResult(rating = 5)), {})
            LastResultCard(last.copy(result = CookingResult(note = "Too salty")), {})
        }
    }
}
