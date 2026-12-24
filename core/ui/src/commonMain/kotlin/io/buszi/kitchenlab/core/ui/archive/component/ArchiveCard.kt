package io.buszi.kitchenlab.core.ui.archive.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.ui.archive.model.ArchiveItemUi
import io.buszi.kitchenlab.core.ui.component.Fact
import io.buszi.kitchenlab.core.ui.component.RatingStars
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.component.pressShape
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource

/** @param badge the icon of what was made, or nothing. */
@Composable
internal fun ArchiveCard(item: ArchiveItemUi, onClick: () -> Unit, modifier: Modifier = Modifier, badge: @Composable () -> Unit = {}) {
    val interactions = remember { MutableInteractionSource() }
    val dates = rememberDateFormat()
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = item.canOpen,
        shape = pressShape(interactions),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        interactionSource = interactions,
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                badge()
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.title, Modifier.testTag("archive_title"), style = MaterialTheme.typography.titleLarge)
                    if (item.summary.isNotEmpty()) {
                        Text(
                            text = item.summary,
                            modifier = Modifier.testTag("archive_summary"),
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Fact(dates.dayAndYear(item.cookedAt), Res.drawable.ic_event, testTag = "archive_date")
                item.result.rating?.let { RatingStars(it, Modifier.testTag("archive_rating")) }
            }
            if (item.result.note.isNotEmpty()) {
                Surface(Modifier.fillMaxWidth(), MaterialTheme.shapes.medium, MaterialTheme.colorScheme.surfaceContainerLow) {
                    Text(
                        text = item.result.note,
                        modifier = Modifier.padding(12.dp).testTag("archive_note"),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ArchiveCardPreview() {
    val item = ArchiveItemUi("1", "Friday Napoletana", "4 balls · 65%", Instant.parse("2026-12-26T18:00:00Z"), CookingResult())
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ArchiveCard(item.copy(result = CookingResult(4, "Less yeast next time, and two more hours in the fridge. The flour from the new bag drinks more water.")), {}) {
                ShapeIcon(painterResource(Res.drawable.ic_flour), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, size = 56.dp)
            }
            ArchiveCard(item.copy(result = CookingResult(rating = 5)), {})
            ArchiveCard(item.copy(summary = ""), {})
        }
    }
}
