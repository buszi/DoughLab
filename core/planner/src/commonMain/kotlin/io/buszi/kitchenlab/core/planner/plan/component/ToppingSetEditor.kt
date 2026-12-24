package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.planner.plan.model.ToppingDraft
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetDraft
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetOrigin
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.dialog_close
import io.buszi.kitchenlab.core.planner.resources.dialog_save
import io.buszi.kitchenlab.core.planner.resources.topping_add_row
import io.buszi.kitchenlab.core.planner.resources.topping_name
import io.buszi.kitchenlab.core.planner.resources.topping_remove
import io.buszi.kitchenlab.core.planner.resources.topping_row_grams
import io.buszi.kitchenlab.core.planner.resources.topping_row_name
import io.buszi.kitchenlab.core.planner.resources.topping_staple
import io.buszi.kitchenlab.core.planner.resources.toppings_delete
import io.buszi.kitchenlab.core.planner.resources.toppings_edit_title
import io.buszi.kitchenlab.core.planner.resources.toppings_grams_hint
import io.buszi.kitchenlab.core.planner.resources.toppings_new
import io.buszi.kitchenlab.core.planner.resources.toppings_plan_hint
import io.buszi.kitchenlab.core.planner.resources.toppings_restore
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.FullScreenDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_add
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import io.buszi.kitchenlab.core.ui.resources.ic_check
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.resources.ic_history
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Fills the screen, so that a stray swipe can't throw away what was typed.
 *
 * @param title the pizza or pan the grams are for.
 * @param origin null for a new set.
 * @param iconOf the icon of the ingredient with this name.
 * @param isStaple whether the user always has the ingredient with this name at home.
 */
@Composable
internal fun ToppingSetEditor(
    draft: ToppingSetDraft,
    title: String,
    origin: ToppingSetOrigin?,
    isStaple: (name: String) -> Boolean,
    iconOf: (name: String) -> DrawableResource,
    onChange: (ToppingSetDraft) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    FullScreenDialog(onDismissRequest = onDismiss) {
        ToppingSetEditorContent(draft, title, origin, isStaple, iconOf, onChange, onSave, onDelete, onDismiss, Modifier.exposeTestTags())
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ToppingSetEditorContent(
    draft: ToppingSetDraft,
    title: String,
    origin: ToppingSetOrigin?,
    isStaple: (name: String) -> Boolean,
    iconOf: (name: String) -> DrawableResource,
    onChange: (ToppingSetDraft) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (origin == null) Res.string.toppings_new else Res.string.toppings_edit_title), maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onDismiss, shapes = IconButtonDefaults.shapes(), modifier = Modifier.testTag("btn_close_editor")) {
                        Icon(painterResource(CoreRes.drawable.ic_close), stringResource(Res.string.dialog_close))
                    }
                },
                actions = {
                    Button(onClick = onSave, shapes = ButtonDefaults.shapes(), modifier = Modifier.padding(end = 12.dp).testTag("btn_save_toppings"), enabled = draft.canSave) {
                        Text(stringResource(Res.string.dialog_save))
                    }
                },
            )
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets).imePadding(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .widthIn(max = 640.dp)
                    .padding(horizontal = Spacing.screenHorizontal, vertical = 8.dp)
                    .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { onChange(draft.copy(name = it)) },
                    modifier = Modifier.fillMaxWidth().testTag("input_toppings_name"),
                    label = { Text(stringResource(Res.string.topping_name)) },
                    keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                    singleLine = true,
                )
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                Hint(Res.string.toppings_grams_hint)
                draft.toppings.forEachIndexed { index, topping ->
                    ToppingFields(
                        topping = topping,
                        icon = iconOf(topping.name),
                        onNameChange = { name ->
                            onChange(draft.withTopping(index) { it.copy(name = name, isStaple = it.isStaple || isStaple(name)) })
                        },
                        onGramsChange = { grams -> onChange(draft.withTopping(index) { it.copy(grams = grams, exactGrams = null) }) },
                        onStapleChange = { staple -> onChange(draft.withTopping(index) { it.copy(isStaple = staple) }) },
                        onRemove = { onChange(draft.withoutTopping(index)) },
                        testTag = "topping_$index",
                    )
                }
                FilledTonalButton(
                    onClick = { onChange(draft.copy(toppings = draft.toppings + ToppingDraft())) },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_add_topping_row"),
                ) {
                    ButtonIcon(CoreRes.drawable.ic_add)
                    Text(stringResource(Res.string.topping_add_row))
                }
                Hint(Res.string.toppings_plan_hint)
                if (origin == ToppingSetOrigin.OWN || origin == ToppingSetOrigin.CHANGED_CLASSIC) {
                    TextButton(
                        onClick = onDelete,
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_delete_toppings"),
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        ButtonIcon(if (origin == ToppingSetOrigin.OWN) CoreRes.drawable.ic_delete else CoreRes.drawable.ic_history)
                        Text(stringResource(if (origin == ToppingSetOrigin.OWN) Res.string.toppings_delete else Res.string.toppings_restore))
                    }
                }
            }
        }
    }
}

@Composable
private fun Hint(text: StringResource) {
    Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ToppingFields(
    topping: ToppingDraft,
    icon: DrawableResource,
    onNameChange: (String) -> Unit,
    onGramsChange: (String) -> Unit,
    onStapleChange: (Boolean) -> Unit,
    onRemove: () -> Unit,
    testTag: String,
) {
    Surface(Modifier.fillMaxWidth(), MaterialTheme.shapes.large, MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.colorScheme.onSurface) {
        Column(Modifier.padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = topping.name,
                    onValueChange = onNameChange,
                    modifier = Modifier.weight(1f).testTag("${testTag}_name"),
                    label = { Text(stringResource(Res.string.topping_row_name)) },
                    leadingIcon = { Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = topping.grams,
                    onValueChange = onGramsChange,
                    modifier = Modifier.width(96.dp).testTag("${testTag}_grams"),
                    textStyle = MaterialTheme.typography.bodyLarge.tabular(),
                    label = { Text(stringResource(Res.string.topping_row_grams), maxLines = 1) },
                    isError = parseGrams(topping.grams) == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    singleLine = true,
                )
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = topping.isStaple,
                    onClick = { onStapleChange(!topping.isStaple) },
                    label = { Text(stringResource(Res.string.topping_staple)) },
                    modifier = Modifier.testTag("${testTag}_staple"),
                    leadingIcon = if (topping.isStaple) {
                        { Icon(painterResource(CoreRes.drawable.ic_check), contentDescription = null) }
                    } else {
                        null
                    },
                )
                IconButton(onClick = onRemove, shapes = IconButtonDefaults.shapes(), modifier = Modifier.testTag("${testTag}_remove")) {
                    Icon(
                        painter = painterResource(CoreRes.drawable.ic_close),
                        contentDescription = stringResource(Res.string.topping_remove, topping.name),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ToppingSetEditorPreview() {
    val draft = ToppingSetDraft(
        id = "own",
        name = "Friday special",
        toppings = listOf(ToppingDraft("Mozzarella", "80"), ToppingDraft("Black pepper", "", isStaple = true), ToppingDraft("Ham", "a lot")),
    )
    PreviewSurface { ToppingSetEditorContent(draft, "Pizza 2", ToppingSetOrigin.OWN, { false }, { CoreRes.drawable.ic_basket }, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun NewToppingSetPreview() {
    PreviewSurface { ToppingSetEditorContent(ToppingSetDraft(), "Pizza 2", null, { false }, { CoreRes.drawable.ic_basket }, {}, {}, {}, {}) }
}
