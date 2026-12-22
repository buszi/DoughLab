package io.buszi.doughlab.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.ui.component.DoughLabSearchBar
import io.buszi.doughlab.core.ui.component.IngredientRow
import io.buszi.doughlab.core.ui.component.MetricStripCard
import io.buszi.doughlab.core.ui.component.PrepTimelineItem
import io.buszi.doughlab.core.ui.component.PrepTimelineStatus
import io.buszi.doughlab.core.ui.component.TactileStepperCard
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.theme.Spacing

/** Temporary start screen showing every shared component with sample data. Delete in Task 4.1. */
@Composable
internal fun ComponentCatalog() {
    var query by remember { mutableStateOf("") }
    var balls by remember { mutableIntStateOf(4) }
    var weight by remember { mutableIntStateOf(260) }
    var hydration by remember { mutableFloatStateOf(65f) }
    var checked by remember { mutableStateOf(setOf("Salt")) }

    Surface(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.sectionGap),
        ) {
            DoughLabSearchBar(query, { query = it }, placeholder = "Search planners", testTag = "catalog_search_bar")
            MetricStripCard(
                stage = "Cold ferment",
                remaining = "14h 20m",
                targetTemperature = "4°C",
                onClick = {},
                modifier = Modifier.testTag("catalog_metric_strip"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TactileStepperCard(
                    label = "Ball count",
                    value = "$balls",
                    onDecrease = { balls-- },
                    onIncrease = { balls++ },
                    testTag = "catalog_stepper_count",
                    modifier = Modifier.weight(1f),
                    decreaseEnabled = balls > 1,
                )
                TactileStepperCard(
                    label = "Ball weight",
                    value = "$weight g",
                    onDecrease = { weight -= 5 },
                    onIncrease = { weight += 5 },
                    testTag = "catalog_stepper_weight",
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {}) { Text("Save plan") }
                TextButton(onClick = {}) { Text("+ Add topping") }
            }
            Slider(value = hydration, onValueChange = { hydration = it }, valueRange = 55f..75f)
            Column {
                listOf(
                    Triple("Flour", "619 g", "100%"),
                    Triple("Water", "402 g", "65%"),
                    Triple("Salt", "17.3 g", "2.8%"),
                    Triple("Fresh basil", "8 g", null),
                ).forEach { (name, amount, percentage) ->
                    IngredientRow(
                        name = name,
                        amount = amount,
                        bakersPercentage = percentage,
                        checked = name in checked,
                        onCheckedChange = { checked = if (it) checked + name else checked - name },
                        modifier = Modifier.testTag("catalog_ingredient_${name.lowercase().replace(' ', '_')}"),
                    )
                }
            }
            Column {
                PrepTimelineItem("Fri 18:00", "Mix the dough", PrepTimelineStatus.COMPLETED, duration = "20 min", isFirst = true)
                PrepTimelineItem("Fri 19:00", "Cold ferment", PrepTimelineStatus.ACTIVE, duration = "20 h", temperature = "4°C")
                PrepTimelineItem("Sat 19:00", "Bake", PrepTimelineStatus.UPCOMING, temperature = "450°C", isLast = true)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ComponentCatalogPreview() {
    PreviewSurface { ComponentCatalog() }
}
