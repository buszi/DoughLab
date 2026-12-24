package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import io.buszi.kitchenlab.core.planner.plan.model.PlanLook
import io.buszi.kitchenlab.core.planner.plan.model.ShoppingItemUi
import io.buszi.kitchenlab.core.planner.plan.previewArchivedBake
import io.buszi.kitchenlab.core.planner.plan.previewPlan
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ic_dough_balls
import io.buszi.kitchenlab.core.planner.resources.ic_pans
import io.buszi.kitchenlab.core.planner.resources.section_pans
import io.buszi.kitchenlab.core.planner.resources.section_pizzas
import io.buszi.kitchenlab.core.planner.resources.section_shopping
import io.buszi.kitchenlab.core.planner.resources.shopping_empty
import io.buszi.kitchenlab.core.planner.resources.shopping_hint
import io.buszi.kitchenlab.core.planner.resources.shopping_progress
import io.buszi.kitchenlab.core.planner.resources.topping_add
import io.buszi.kitchenlab.core.planner.resources.topping_remove
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.IngredientRow
import io.buszi.kitchenlab.core.ui.component.ListSegment
import io.buszi.kitchenlab.core.ui.component.PartTitle
import io.buszi.kitchenlab.core.ui.component.ProgressWave
import io.buszi.kitchenlab.core.ui.component.SegmentedList
import io.buszi.kitchenlab.core.ui.component.SegmentedListScope
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.component.ShareListButton
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.format.gramsText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_add
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.share.listLine
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.colors
import io.buszi.kitchenlab.core.ui.theme.shape
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.DrawableResource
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
            PartTitle(
                text = stringResource(if (batch is DoughBatch.Pans) Res.string.section_pans else Res.string.section_pizzas),
                icon = if (batch is DoughBatch.Pans) Res.drawable.ic_pans else Res.drawable.ic_dough_balls,
                spaceAbove = 0.dp,
            )
            SegmentedList(Modifier.padding(vertical = 4.dp)) {
                plan.portions.forEachIndexed { index, set ->
                    PortionCard(
                        index = index,
                        count = plan.portions.size,
                        label = portionText(batch, index),
                        look = plan.look,
                        name = plan.nameOf(set.nameKey),
                        toppings = set.toppings.joinToString { plan.nameOf(it.nameKey) },
                        onClick = { onOpenPortion(index) }.takeUnless { isReadOnly },
                        modifier = Modifier.testTag("portion_$index"),
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.Bottom) {
            PartTitle(stringResource(Res.string.section_shopping), Modifier.weight(1f).heightIn(min = Spacing.minTouchTarget), CoreRes.drawable.ic_basket)
            if (!isReadOnly) ShareListButton(plan.title, shoppingLines(plan))
        }
        if (!isReadOnly || plan.shoppingList.isEmpty()) Text(
            text = stringResource(if (plan.shoppingList.isEmpty()) Res.string.shopping_empty else Res.string.shopping_hint),
            modifier = Modifier.padding(bottom = 12.dp).testTag("shopping_hint"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (plan.shoppingList.isNotEmpty()) {
            Unfold(plan.isBaking) { ShoppingProgress(ready = plan.shoppingList.count { it.isChecked }, total = plan.shoppingList.size) }
            SegmentedList {
                plan.shoppingList.forEachIndexed { index, item ->
                    key(item.id) {
                        ListSegment(index, plan.shoppingList.size, isDone = plan.isBaking && item.isChecked) {
                            ShoppingRow(
                                item = item,
                                name = plan.nameOf(item.nameKey),
                                icon = plan.look.iconOf(item.nameKey),
                                isKnown = item.nameKey in plan.names,
                                batch = batch,
                                onCheckedChange = { checked: Boolean -> onCheckedChange(item.id, checked) }.takeIf { plan.isBaking },
                                onRemove = { onRemoveItem(item.id) }.takeUnless { isReadOnly },
                            )
                        }
                    }
                }
            }
        }
        if (!isReadOnly) {
            FilledTonalButton(
                onClick = onAddItem,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.padding(top = 12.dp).heightIn(min = Spacing.minTouchTarget).testTag("btn_add_topping"),
            ) {
                ButtonIcon(CoreRes.drawable.ic_add)
                Text(stringResource(Res.string.topping_add))
            }
        }
    }
}

@Composable
private fun ShoppingProgress(ready: Int, total: Int) {
    Column(Modifier.padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(Res.string.shopping_progress, ready, total),
            modifier = Modifier.testTag("shopping_progress"),
            style = MaterialTheme.typography.labelLarge.tabular(),
        )
        ProgressWave(ready.toFloat() / total, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondaryContainer, Modifier.fillMaxWidth())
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
private fun SegmentedListScope.PortionCard(
    index: Int,
    count: Int,
    label: String,
    look: PlanLook,
    name: String,
    toppings: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    ListSegment(index, count, modifier, onClick = onClick) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            look.icon?.let { ShapeIcon(painterResource(it), look.category.colors.container, look.category.colors.onContainer, shape = look.category.shape) }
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
    icon: DrawableResource,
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
            icon = icon,
            contentPadding = PaddingValues(horizontal = Spacing.cardPadding, vertical = 8.dp),
        )
        if (item.isAddedByHand && onRemove != null) {
            IconButton(onClick = onRemove, shapes = IconButtonDefaults.shapes(), modifier = Modifier.testTag("${tag}_remove")) {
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
