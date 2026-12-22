package io.buszi.kitchenlab.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.feature.home.labelRes
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.category_all
import org.jetbrains.compose.resources.stringResource

/** @param selected null selects the "All" chip. */
@Composable
internal fun CategoryChips(
    categories: List<PlannerCategory>,
    selected: PlannerCategory?,
    onSelect: (PlannerCategory?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(listOf(null) + categories) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = {
                    Text(
                        text = stringResource(category?.labelRes ?: Res.string.category_all),
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                modifier = Modifier.testTag("category_chip_${category?.name?.lowercase() ?: "all"}"),
                shape = PillShape,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
                border = null,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryChipsPreview() {
    PreviewSurface {
        CategoryChips(PlannerCategory.entries, selected = PlannerCategory.PIZZA, onSelect = {})
    }
}
