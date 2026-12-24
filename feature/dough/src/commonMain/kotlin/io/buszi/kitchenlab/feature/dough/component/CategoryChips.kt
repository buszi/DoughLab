package io.buszi.kitchenlab.feature.dough.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_all
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.dough.labelRes
import io.buszi.kitchenlab.feature.dough.resources.Res
import io.buszi.kitchenlab.feature.dough.resources.category_all
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Connected buttons, of which the chosen one is round.
 *
 * @param selected null selects "All".
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun CategoryChips(
    categories: List<PlannerCategory>,
    icons: Map<PlannerCategory, DrawableResource>,
    selected: PlannerCategory?,
    onSelect: (PlannerCategory?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val choices = listOf(null) + categories
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        itemsIndexed(choices) { index, category ->
            ToggleButton(
                checked = category == selected,
                onCheckedChange = { onSelect(category) },
                // Only one can be chosen.
                modifier = Modifier.semantics { role = Role.RadioButton }.testTag("category_chip_${category?.name?.lowercase() ?: "all"}"),
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    choices.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                val icon = if (category == null) CoreRes.drawable.ic_all else icons[category]
                icon?.let {
                    Icon(
                        painter = painterResource(it),
                        contentDescription = null,
                        modifier = Modifier.padding(end = ToggleButtonDefaults.IconSpacing).size(18.dp),
                        tint = if (category == selected) LocalContentColor.current else MaterialTheme.colorScheme.primary,
                    )
                }
                Text(stringResource(category?.labelRes ?: Res.string.category_all), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryChipsPreview() {
    PreviewSurface {
        CategoryChips(PlannerCategory.entries, mapOf(PlannerCategory.PIZZA to CoreRes.drawable.ic_flour), selected = PlannerCategory.PIZZA, onSelect = {})
    }
}
