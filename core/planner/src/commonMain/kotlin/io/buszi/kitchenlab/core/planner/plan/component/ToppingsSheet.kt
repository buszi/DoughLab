package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import io.buszi.kitchenlab.core.planner.plan.PlanDetailEvent
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetDraft
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetOrigin
import io.buszi.kitchenlab.core.planner.plan.previewPlan
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.toppings_choose
import io.buszi.kitchenlab.core.planner.resources.toppings_create
import io.buszi.kitchenlab.core.planner.resources.toppings_edit
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.KitchenLabSheet
import io.buszi.kitchenlab.core.ui.component.ListSegment
import io.buszi.kitchenlab.core.ui.component.SegmentedList
import io.buszi.kitchenlab.core.ui.component.SheetContent
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_add
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import io.buszi.kitchenlab.core.ui.resources.ic_check
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.theme.Spacing
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

private val draftSaver = Saver<ToppingSetDraft?, String>(
    save = { Json.encodeToString(ToppingSetDraft.serializer().nullable, it) },
    restore = { Json.decodeFromString(ToppingSetDraft.serializer().nullable, it) },
)

/**
 * Chooses what goes on one pizza or pan. The sets can also be edited and created here.
 *
 * @param portion null closes it.
 */
@Composable
internal fun ToppingsSheet(
    plan: PlanDetailUiState.Ready,
    portion: Int?,
    onEvent: (PlanDetailEvent) -> Unit,
    onClose: () -> Unit,
) {
    val numberFormat = rememberNumberFormat()
    var draft by rememberSaveable(stateSaver = draftSaver) { mutableStateOf(null) }

    fun scaleOf(portion: Int): Double? = plan.config?.toppingScales?.getOrNull(portion)

    KitchenLabSheet(portion?.takeIf { scaleOf(it) != null }, onDismiss = onClose) { shown ->
        ToppingsSheetContent(
            plan = plan,
            portion = shown,
            onChoose = { id ->
                onEvent(PlanDetailEvent.ChooseToppings(shown, id))
                onClose()
            },
            onEdit = { set -> draft = ToppingSetDraft.of(set, scaleOf(shown) ?: 1.0, plan::nameOf, numberFormat::formatInput) },
            onCreate = { draft = ToppingSetDraft() },
        )
    }
    val current = draft
    val scale = portion?.let(::scaleOf)
    if (current != null && portion != null && scale != null) {
        ToppingSetEditor(
            draft = current,
            title = portionText(plan.config?.batch, portion),
            origin = plan.toppingSets.find { it.set.id == current.id }?.origin,
            isStaple = plan::isStaple,
            iconOf = { name -> plan.look.iconOf(plan.keyOf(name.trim())) },
            onChange = { draft = it },
            onSave = {
                onEvent(PlanDetailEvent.SaveToppings(portion, current.toToppingSet(scale, plan::keyOf)))
                draft = null
                onClose()
            },
            onDelete = {
                onEvent(PlanDetailEvent.DeleteToppings(current.id))
                draft = null
            },
            onDismiss = { draft = null },
        )
    }
}

@Composable
private fun ToppingsSheetContent(
    plan: PlanDetailUiState.Ready,
    portion: Int,
    onChoose: (setId: String) -> Unit,
    onEdit: (ToppingSet) -> Unit,
    onCreate: () -> Unit,
) {
    SheetContent(
        icon = painterResource(plan.look.icon ?: CoreRes.drawable.ic_basket),
        title = portionText(plan.config?.batch, portion),
        message = stringResource(Res.string.toppings_choose),
    ) {
        SegmentedList {
            plan.toppingSets.forEachIndexed { index, (set, origin) ->
                key(set.id) {
                    val isSelected = plan.portions.getOrNull(portion)?.id == set.id
                    ListSegment(index, plan.toppingSets.size, isDone = isSelected) {
                        ToppingSetRow(
                            name = plan.nameOf(set.nameKey),
                            toppings = set.toppings.joinToString { plan.nameOf(it.nameKey) },
                            icons = set.toppings.map { plan.look.iconOf(it.nameKey) }.distinct(),
                            isSelected = isSelected,
                            onClick = { onChoose(set.id) },
                            onEdit = { onEdit(set) },
                            testTag = if (origin == ToppingSetOrigin.OWN) "topping_set_own" else "topping_set_${set.id}",
                        )
                    }
                }
            }
        }
        FilledTonalButton(
            onClick = onCreate,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_create_toppings"),
        ) {
            ButtonIcon(CoreRes.drawable.ic_add)
            Text(stringResource(Res.string.toppings_create))
        }
    }
}

@Composable
private fun ToppingSetRow(
    name: String,
    toppings: String,
    icons: List<DrawableResource>,
    isSelected: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    testTag: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier
                .weight(1f)
                .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
                .heightIn(min = 52.dp)
                .padding(start = Spacing.cardPadding, top = 8.dp, bottom = 8.dp)
                .testTag(testTag),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                // Only decoration, as the names are below.
                Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (icon in icons) Icon(painterResource(icon), contentDescription = null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Text(
                    text = toppings,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (isSelected) {
                Icon(painterResource(CoreRes.drawable.ic_check), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        IconButton(onClick = onEdit, shapes = IconButtonDefaults.shapes(), modifier = Modifier.testTag("${testTag}_edit")) {
            Icon(
                painter = painterResource(CoreRes.drawable.ic_edit),
                contentDescription = stringResource(Res.string.toppings_edit, name),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ToppingsSheetPreview() {
    PreviewSurface { ToppingsSheetContent(previewPlan(PreviewDoughConfig()), portion = 1, {}, {}, {}) }
}
