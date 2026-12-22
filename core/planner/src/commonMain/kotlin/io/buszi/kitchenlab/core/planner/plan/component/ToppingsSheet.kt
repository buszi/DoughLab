package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_check
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.Spacing
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

private val draftSaver = Saver<ToppingSetDraft?, String>(
    save = { Json.encodeToString(ToppingSetDraft.serializer().nullable, it) },
    restore = { Json.decodeFromString(ToppingSetDraft.serializer().nullable, it) },
)

/** Chooses what goes on one pizza or pan. The sets can also be edited and created here. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ToppingsSheet(
    plan: PlanDetailUiState.Ready,
    portion: Int,
    onEvent: (PlanDetailEvent) -> Unit,
    onClose: () -> Unit,
) {
    val scale = plan.config?.toppingScales?.getOrNull(portion) ?: return
    val numberFormat = rememberNumberFormat()
    var draft by rememberSaveable(stateSaver = draftSaver) { mutableStateOf(null) }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        ToppingsSheetContent(
            plan = plan,
            portion = portion,
            onChoose = { id ->
                onEvent(PlanDetailEvent.ChooseToppings(portion, id))
                onClose()
            },
            onEdit = { set -> draft = ToppingSetDraft.of(set, scale, plan::nameOf, numberFormat::formatInput) },
            onCreate = { draft = ToppingSetDraft() },
            modifier = Modifier.exposeTestTags(),
        )
    }
    draft?.let { current ->
        ToppingSetEditor(
            draft = current,
            title = portionText(plan.config.batch, portion),
            origin = plan.toppingSets.find { it.set.id == current.id }?.origin,
            isStaple = plan::isStaple,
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
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = 16.dp),
    ) {
        Text(
            text = portionText(plan.config?.batch, portion),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(Res.string.toppings_choose),
            modifier = Modifier.padding(bottom = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        for ((set, origin) in plan.toppingSets) key(set.id) {
            val tag = if (origin == ToppingSetOrigin.OWN) "topping_set_own" else "topping_set_${set.id}"
            ToppingSetRow(
                name = plan.nameOf(set.nameKey),
                toppings = set.toppings.joinToString { plan.nameOf(it.nameKey) },
                isSelected = plan.portions.getOrNull(portion)?.id == set.id,
                onClick = { onChoose(set.id) },
                onEdit = { onEdit(set) },
                testTag = tag,
            )
        }
        TextButton(onClick = onCreate, modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_create_toppings")) {
            Text(stringResource(Res.string.toppings_create))
        }
    }
}

@Composable
private fun ToppingSetRow(
    name: String,
    toppings: String,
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
                .padding(vertical = 8.dp)
                .testTag(testTag),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.bodyLarge)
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
        IconButton(onClick = onEdit, modifier = Modifier.testTag("${testTag}_edit")) {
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
