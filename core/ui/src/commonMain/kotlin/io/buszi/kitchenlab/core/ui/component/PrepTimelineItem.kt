package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.timeline_status_active
import io.buszi.kitchenlab.core.ui.resources.timeline_status_completed
import io.buszi.kitchenlab.core.ui.resources.timeline_status_upcoming
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.stringResource

/**
 * One step on the vertical prep timeline. Stack items without spacing so the rail stays continuous.
 *
 * @param time formatted clock time, e.g. "Fri 18:00".
 * @param isFirst hides the rail above the node.
 * @param isLast hides the rail below the node.
 */
@Composable
fun PrepTimelineItem(
    time: String,
    title: String,
    status: PrepTimelineStatus,
    modifier: Modifier = Modifier,
    duration: String? = null,
    temperature: String? = null,
    isFirst: Boolean = false,
    isLast: Boolean = false,
) {
    val statusLabel = stringResource(
        when (status) {
            PrepTimelineStatus.COMPLETED -> Res.string.timeline_status_completed
            PrepTimelineStatus.ACTIVE -> Res.string.timeline_status_active
            PrepTimelineStatus.UPCOMING -> Res.string.timeline_status_upcoming
        },
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .semantics(mergeDescendants = true) { stateDescription = statusLabel },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TimelineRail(status, isFirst, isLast)
        Column(
            modifier = Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = time,
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (duration != null) {
                Text(
                    text = duration,
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (temperature != null) {
            Text(
                text = temperature,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer, PillShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun TimelineRail(status: PrepTimelineStatus, isFirst: Boolean, isLast: Boolean) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    val nodeColor = when (status) {
        PrepTimelineStatus.COMPLETED -> MaterialTheme.colorScheme.outlineVariant
        PrepTimelineStatus.ACTIVE -> MaterialTheme.colorScheme.secondary
        PrepTimelineStatus.UPCOMING -> MaterialTheme.colorScheme.primary
    }
    Canvas(Modifier.width(16.dp).fillMaxHeight()) {
        // Centered on the first text line.
        val node = Offset(size.width / 2, 10.dp.toPx())
        if (!isFirst) drawLine(lineColor, Offset(node.x, 0f), node, strokeWidth = 2.dp.toPx())
        if (!isLast) drawLine(lineColor, node, Offset(node.x, size.height), strokeWidth = 2.dp.toPx())
        drawCircle(nodeColor, radius = if (status == PrepTimelineStatus.ACTIVE) 7.dp.toPx() else 5.dp.toPx(), center = node)
    }
}

@PreviewLightDark
@Composable
private fun PrepTimelineItemPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp)) {
            PrepTimelineItem("Fri 18:00", "Mix the dough", PrepTimelineStatus.COMPLETED, duration = "20 min", isFirst = true)
            PrepTimelineItem("Fri 19:00", "Cold ferment", PrepTimelineStatus.ACTIVE, duration = "20 h", temperature = "4°C")
            PrepTimelineItem("Sat 19:00", "Bake", PrepTimelineStatus.UPCOMING, temperature = "450°C", isLast = true)
        }
    }
}
