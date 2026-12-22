package io.buszi.doughlab.feature.pizza.plan.component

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
import io.buszi.doughlab.core.math.pan.RectangularPan
import io.buszi.doughlab.core.math.pan.RoundPan
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.pizza.teglia.TegliaInput
import io.buszi.doughlab.core.ui.component.IngredientRow
import io.buszi.doughlab.core.ui.format.gramsText
import io.buszi.doughlab.core.ui.format.percentText
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.resources.ic_close
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.core.ui.theme.tabular
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import io.buszi.doughlab.feature.pizza.isPizzaTextKey
import io.buszi.doughlab.feature.pizza.pizzaText
import io.buszi.doughlab.feature.pizza.plan.model.PlanDetailUiState
import io.buszi.doughlab.feature.pizza.plan.previewPlan
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.pan_number
import io.buszi.doughlab.feature.pizza.resources.plan_biga_portion
import io.buszi.doughlab.feature.pizza.resources.section_dough
import io.buszi.doughlab.feature.pizza.resources.section_toppings
import io.buszi.doughlab.feature.pizza.resources.topping_add
import io.buszi.doughlab.feature.pizza.resources.topping_remove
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
        IngredientRows(plan.dough, onCheckedChange)
        SectionHeader(Res.string.section_toppings, Modifier.padding(top = 16.dp))
        IngredientRows(plan.toppings, onCheckedChange, onRemoveTopping)
        TextButton(onClick = onAddTopping, modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_add_topping")) {
            Text(stringResource(Res.string.topping_add))
        }
    }
}

/** The list holds totals, so this says how to split them: into the biga, or between the pans. */
@Composable
private fun portionsText(config: PizzaConfig): String? {
    config.calculate().biga?.let { biga ->
        return stringResource(
            Res.string.plan_biga_portion,
            gramsText(biga.flourGrams),
            gramsText(biga.waterGrams),
            gramsText(biga.yeastGrams),
        )
    }
    val pans = config.teglia.pans
    if (config.style != PizzaStyle.TEGLIA || pans.size < 2) return null
    return pans.mapIndexed { index, pan ->
        "${stringResource(Res.string.pan_number, index + 1)}: ${gramsText(config.teglia.doughWeightFor(pan))}"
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
    onCheckedChange: (id: String, checked: Boolean) -> Unit,
    onRemove: ((id: String) -> Unit)? = null,
) {
    for (item in items) key(item.id) {
        val name = pizzaText(item.nameKey)
        val tag = if (isPizzaTextKey(item.nameKey)) item.nameKey else "ingredient_custom"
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
    val teglia = TegliaInput(pans = listOf(RectangularPan(40.0, 30.0), RoundPan(32.0)))
    PreviewSurface {
        IngredientsTab(previewPlan(PizzaConfig(PizzaStyle.TEGLIA, teglia = teglia)), { _, _ -> }, {}, {}, Modifier.padding(16.dp))
    }
}
