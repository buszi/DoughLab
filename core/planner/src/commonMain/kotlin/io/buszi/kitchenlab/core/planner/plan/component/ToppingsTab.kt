package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.model.ShoppingItemUi
import io.buszi.kitchenlab.core.planner.plan.previewArchivedBake
import io.buszi.kitchenlab.core.planner.plan.previewPlan
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.section_pans
import io.buszi.kitchenlab.core.planner.resources.section_pizzas
import io.buszi.kitchenlab.core.planner.resources.section_shopping
import io.buszi.kitchenlab.core.planner.resources.shopping_empty
import io.buszi.kitchenlab.core.planner.resources.shopping_hint
import io.buszi.kitchenlab.core.planner.resources.topping_add
import io.buszi.kitchenlab.core.planner.resources.topping_remove
import io.buszi.kitchenlab.core.ui.component.IngredientRow
import io.buszi.kitchenlab.core.ui.component.ShareListButton
import io.buszi.kitchenlab.core.ui.format.gramsText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.share.listLine
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** What goes on each pizza or pan, and what to buy for all of them. Only an active bake has something to tick, and a finished one can only be read. */
@Composable
internal fun ToppingsTab(
    plan: PlanDetailUiState.Ready,
    onOpenPortion: (index: Int) -> Unit,
    onCheckedChange: (id: String, checked: Boolean) -> Unit,
    onAddItem: () -> Unit,
    onRemoveItem: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val batch = plan.config?.batch
    val isReadOnly = plan.archived != null
    Column(modifier) {
        if (plan.portions.isNotEmpty()) {
            SectionHeader(if (batch is DoughBatch.Pans) Res.string.section_pans else Res.string.section_pizzas)
            Column(Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                plan.portions.forEachIndexed { index, set ->
                    PortionCard(
                        label = portionText(batch, index),
                        name = plan.nameOf(set.nameKey),
                        toppings = set.toppings.joinToString { plan.nameOf(it.nameKey) },
                        onClick = { onOpenPortion(index) }.takeUnless { isReadOnly },
                        modifier = Modifier.testTag("portion_$index"),
                    )
                }
            }
        }
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionHeader(Res.string.section_shopping, Modifier.weight(1f))
            if (!isReadOnly) ShareListButton(plan.title, shoppingLines(plan))
        }
        if (!isReadOnly || plan.shoppingList.isEmpty()) Text(
            text = stringResource(if (plan.shoppingList.isEmpty()) Res.string.shopping_empty else Res.string.shopping_hint),
            modifier = Modifier.testTag("shopping_hint"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        for (item in plan.shoppingList) key(item.id) {
            ShoppingRow(
                item = item,
                name = plan.nameOf(item.nameKey),
                isKnown = item.nameKey in plan.names,
                batch = batch,
                onCheckedChange = { checked: Boolean -> onCheckedChange(item.id, checked) }.takeIf { plan.isBaking },
                onRemove = { onRemoveItem(item.id) }.takeUnless { isReadOnly },
            )
        }
        if (!isReadOnly) {
            TextButton(onClick = onAddItem, modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_add_topping")) {
                Text(stringResource(Res.string.topping_add))
            }
        }
    }
}

/** What is still to buy, so without what is ticked in a bake. */
@Composable
private fun shoppingLines(plan: PlanDetailUiState.Ready): List<String> =
    plan.shoppingList.filterNot { plan.isBaking && it.isChecked }.map { listLine(plan.nameOf(it.nameKey), amountText(it)) }

@Composable
private fun amountText(item: ShoppingItemUi): String = if (item.grams > 0) gramsText(item.grams) else ""

/** @param onClick null if the toppings can't be changed. */
@Composable
private fun PortionCard(label: String, name: String, toppings: String, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(name, Modifier.testTag("portion_name"), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = toppings,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onClick != null) Icon(painterResource(CoreRes.drawable.ic_edit), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Only items added by hand can be removed here. The others follow from the pizzas.
 *
 * @param onCheckedChange null in a saved plan, which is only a template, and in a finished bake.
 * @param onRemove null in a finished bake.
 */
@Composable
private fun ShoppingRow(
    item: ShoppingItemUi,
    name: String,
    isKnown: Boolean,
    batch: DoughBatch?,
    onCheckedChange: ((Boolean) -> Unit)?,
    onRemove: (() -> Unit)?,
) {
    val tag = if (isKnown) item.nameKey else "ingredient_custom"
    Row(verticalAlignment = Alignment.CenterVertically) {
        IngredientRow(
            name = name,
            amount = amountText(item),
            checked = item.isChecked && onCheckedChange != null,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.weight(1f).testTag(tag),
            supportingText = if (item.portionCount > 0) forPortionsText(batch, item.portionCount) else null,
        )
        if (item.isAddedByHand && onRemove != null) {
            IconButton(onClick = onRemove, modifier = Modifier.testTag("${tag}_remove")) {
                Icon(
                    painter = painterResource(CoreRes.drawable.ic_close),
                    contentDescription = stringResource(Res.string.topping_remove, name),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ToppingsTabPreview() {
    PreviewSurface { ToppingsTab(previewPlan(PreviewDoughConfig()), {}, { _, _ -> }, {}, {}, Modifier.padding(16.dp)) }
}

@PreviewLightDark
@Composable
private fun SavedPlanToppingsPreview() {
    val plan = previewPlan(PreviewDoughConfig(), isBaking = false)
    PreviewSurface { ToppingsTab(plan, {}, { _, _ -> }, {}, {}, Modifier.padding(16.dp)) }
}

@PreviewLightDark
@Composable
private fun ArchivedToppingsPreview() {
    PreviewSurface { ToppingsTab(previewArchivedBake, {}, { _, _ -> }, {}, {}, Modifier.padding(16.dp)) }
}

@PreviewLightDark
@Composable
private fun NothingToBuyPreview() {
    val plan = previewPlan(PreviewDoughConfig.twoPans).copy(shoppingList = emptyList())
    PreviewSurface { ToppingsTab(plan, {}, { _, _ -> }, {}, {}, Modifier.padding(16.dp)) }
}
