package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.date_day
import io.buszi.kitchenlab.core.ui.resources.date_time
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource

/**
 * Picks a day and a time in steps of half an hour.
 *
 * @param testTag prefix for the `_day` and `_hour` steppers.
 */
@Composable
fun DayAndTimeSteppers(
    title: String,
    instant: Instant,
    onMoveDay: (days: Int) -> Unit,
    onMoveTime: (minutes: Int) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val dates = rememberDateFormat()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TactileStepperCard(
                label = stringResource(Res.string.date_day),
                value = dates.day(instant),
                onDecrease = { onMoveDay(-1) },
                onIncrease = { onMoveDay(1) },
                testTag = "${testTag}_day",
                icon = Res.drawable.ic_event,
                modifier = Modifier.weight(1f),
            )
            TactileStepperCard(
                label = stringResource(Res.string.date_time),
                value = dates.time(instant),
                onDecrease = { onMoveTime(-30) },
                onIncrease = { onMoveTime(30) },
                testTag = "${testTag}_hour",
                icon = Res.drawable.ic_schedule,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun DayAndTimeSteppersPreview() {
    PreviewSurface {
        DayAndTimeSteppers("Bake time", Instant.parse("2026-12-26T18:00:00Z"), {}, {}, "preview", Modifier.padding(16.dp))
    }
}
