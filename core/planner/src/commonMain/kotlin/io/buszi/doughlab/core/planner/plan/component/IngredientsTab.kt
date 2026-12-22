package io.buszi.doughlab.core.planner.plan.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.math.dough.DoughBatch
import io.buszi.doughlab.core.math.dough.DoughConfig
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.doughlab.core.planner.plan.previewPlan
import io.buszi.doughlab.core.planner.preview.PreviewDoughConfig
import io.buszi.doughlab.core.planner.resources.Res
import io.buszi.doughlab.core.planner.resources.pan_number
import io.buszi.doughlab.core.planner.resources.plan_biga_portion
import io.buszi.doughlab.core.planner.resources.section_dough
import io.buszi.doughlab.core.planner.resources.section_toppings
import io.buszi.doughlab.core.planner.resources.topping_add
import io.buszi.doughlab.core.planner.resources.topping_remove
import io.buszi.doughlab.core.ui.component.IngredientRow
import io.buszi.doughlab.core.ui.format.gramsText
import io.buszi.doughlab.core.ui.format.percentText
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.resources.ic_close
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.doughlab.core.ui.resources.Res as CoreRes

@Composable
internal fun IngredientsTab(
    plan: PlanDetailUiState.Ready,
    onCheckedChange: (id: String, checked: Boolean) -> Unit,
    onAddTopping: () -> Unit,
    onRemoveTopping: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        SectionHeader(Res.string.section_dough)
        plan.config?.let { portionsText(it) }?.let { text ->
            Text(
                text = text,
                modifier = Modifier.padding(vertical = 4.dp).testTag("dough_portions"),
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IngredientRows(plan.dough, plan.names, onCheckedChange)
        SectionHeader(Res.string.section_toppings, Modifier.padding(top = 16.dp))
        IngredientRows(plan.toppings, plan.names, onCheckedChange, onRemoveTopping)
        TextButton(onClick = onAddTopping, modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_add_topping")) {
            Text(stringResource(Res.string.topping_add))
        }
    }
}

/** The list holds totals, so this says how to split them: into the biga, or between the pans. */
@Composable
private fun portionsText(config: DoughConfig): String? {
    config.calculate().biga?.let { biga ->
        return stringResource(
            Res.string.plan_biga_portion,
            gramsText(biga.flourGrams),
            gramsText(biga.waterGrams),
            gramsText(biga.yeastGrams),
        )
    }
    val pans = (config.batch as? DoughBatch.Pans)?.gramsPerPan.orEmpty()
    if (pans.size < 2) return null
    return pans.mapIndexed { index, grams ->
        "${stringResource(Res.string.pan_number, index + 1)}: ${gramsText(grams)}"
    }.joinToString(" · ")
}

@Composable
private fun SectionHeader(title: StringResource, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(title),
        modifier = modifier.semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun IngredientRows(
    items: List<IngredientItem>,
    names: Map<String, String>,
    onCheckedChange: (id: String, checked: Boolean) -> Unit,
    onRemove: ((id: String) -> Unit)? = null,
) {
    for (item in items) key(item.id) {
        val name = names[item.nameKey] ?: item.nameKey
        val tag = if (item.nameKey in names) item.nameKey else "ingredient_custom"
        Row(verticalAlignment = Alignment.CenterVertically) {
            IngredientRow(
                name = name,
                amount = if (item.amountGrams > 0) gramsText(item.amountGrams) else "",
                checked = item.isChecked,
                onCheckedChange = { onCheckedChange(item.id, it) },
                modifier = Modifier.weight(1f).testTag(tag),
                bakersPercentage = item.bakersPercentage?.let { percentText(it, decimals = if (it < 1) 2 else 1) },
            )
            if (onRemove != null) {
                IconButton(onClick = { onRemove(item.id) }, modifier = Modifier.testTag("${tag}_remove")) {
                    Icon(
                        painter = painterResource(CoreRes.drawable.ic_close),
                        contentDescription = stringResource(Res.string.topping_remove, name),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun IngredientsTabPreview() {
    PreviewSurface {
        IngredientsTab(previewPlan(PreviewDoughConfig.twoPans), { _, _ -> }, {}, {}, Modifier.padding(16.dp))
    }
}
