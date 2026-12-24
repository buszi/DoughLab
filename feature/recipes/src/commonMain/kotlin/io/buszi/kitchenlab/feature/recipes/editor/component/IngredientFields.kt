package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.component.SegmentedControl
import io.buszi.kitchenlab.core.ui.component.SegmentedOption
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_star
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry
import io.buszi.kitchenlab.feature.recipes.editor.model.EntryProblem
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_amount
import io.buszi.kitchenlab.feature.recipes.resources.editor_amount_wrong
import io.buszi.kitchenlab.feature.recipes.resources.editor_from
import io.buszi.kitchenlab.feature.recipes.resources.editor_ingredient_name
import io.buszi.kitchenlab.feature.recipes.resources.editor_main
import io.buszi.kitchenlab.feature.recipes.resources.editor_main_hint
import io.buszi.kitchenlab.feature.recipes.resources.editor_main_unavailable
import io.buszi.kitchenlab.feature.recipes.resources.editor_name_missing
import io.buszi.kitchenlab.feature.recipes.resources.editor_note
import io.buszi.kitchenlab.feature.recipes.resources.editor_text_only
import io.buszi.kitchenlab.feature.recipes.resources.editor_to
import io.buszi.kitchenlab.feature.recipes.resources.editor_wont_scale_hint
import io.buszi.kitchenlab.feature.recipes.resources.editor_words
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** @param isMain whether the user chose it as the main one, even if its amount doesn't allow that now. */
@Composable
internal fun IngredientFields(
    ingredient: DraftEntry.Ingredient,
    isMain: Boolean,
    problems: Set<EntryProblem>,
    onChange: (DraftEntry.Ingredient) -> Unit,
    onMainChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DraftTextField(
            text = ingredient.name,
            onTextChange = { onChange(ingredient.copy(name = it)) },
            label = stringResource(Res.string.editor_ingredient_name),
            testTag = "input_ingredient_name",
            modifier = Modifier.fillMaxWidth().focusRequester(rememberFocusWhen(ingredient.isBlank)),
            error = stringResource(Res.string.editor_name_missing).takeIf { EntryProblem.NO_NAME in problems },
        )
        SegmentedControl(
            options = listOf(
                SegmentedOption(false, stringResource(Res.string.editor_amount), "quantity_amount"),
                SegmentedOption(true, stringResource(Res.string.editor_text_only), "quantity_text"),
            ),
            selected = ingredient.isTextOnly,
            onSelect = { onChange(ingredient.copy(isTextOnly = it)) },
        )
        if (ingredient.isTextOnly) {
            DraftTextField(
                text = ingredient.words,
                onTextChange = { onChange(ingredient.copy(words = it)) },
                label = stringResource(Res.string.editor_words),
                testTag = "input_words",
                modifier = Modifier.fillMaxWidth().focusRequester(rememberFocusWhen(ingredient.words.isBlank())),
                hint = stringResource(Res.string.editor_wont_scale_hint),
            )
        } else {
            AmountFields(ingredient, EntryProblem.WRONG_AMOUNT in problems, onChange)
            MainSwitch(isMain, ingredient.canBeMain, onMainChange)
        }
        ScalingTextField(
            value = ingredient.note,
            onValueChange = { onChange(ingredient.copy(note = it)) },
            label = stringResource(Res.string.editor_note),
            testTag = "input_note",
        )
    }
}

/** Two numbers instead of "4–5" in one field, because number keyboards often have no dash. */
@Composable
private fun AmountFields(ingredient: DraftEntry.Ingredient, isWrong: Boolean, onChange: (DraftEntry.Ingredient) -> Unit) {
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DraftTextField(
                text = ingredient.from,
                onTextChange = { onChange(ingredient.copy(from = it)) },
                label = stringResource(Res.string.editor_from),
                testTag = "input_from",
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Decimal,
            )
            DraftTextField(
                text = ingredient.to,
                onTextChange = { onChange(ingredient.copy(to = it)) },
                label = stringResource(Res.string.editor_to),
                testTag = "input_to",
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Decimal,
            )
            UnitMenu(ingredient.unit, onSelect = { onChange(ingredient.copy(unit = it)) }, Modifier.weight(1.3f))
        }
        if (isWrong) {
            Text(
                text = stringResource(Res.string.editor_amount_wrong),
                modifier = Modifier.padding(start = 16.dp, top = 4.dp).testTag("error_amount"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun MainSwitch(isMain: Boolean, canBeMain: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.minTouchTarget)
            .toggleable(value = isMain && canBeMain, enabled = canBeMain, role = Role.Switch, onValueChange = onChange)
            .testTag("switch_main"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(CoreRes.drawable.ic_star), contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.editor_main), style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringResource(if (canBeMain) Res.string.editor_main_hint else Res.string.editor_main_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = isMain && canBeMain, onCheckedChange = null, enabled = canBeMain)
    }
}

@PreviewLightDark
@Composable
private fun IngredientFieldsPreview() {
    val garlic = DraftEntry.Ingredient("1", "Garlic", from = "5", to = "4", unit = DisplayUnit.CLOVE, note = recognize("about 20 g, sliced"))
    PreviewSurface { IngredientFields(garlic, isMain = true, setOf(EntryProblem.WRONG_AMOUNT), {}, {}, Modifier.padding(16.dp)) }
}

@PreviewLightDark
@Composable
private fun TextOnlyFieldsPreview() {
    val thyme = DraftEntry.Ingredient("1", "Thyme", isTextOnly = true, words = "a few sprigs")
    PreviewSurface { IngredientFields(thyme, isMain = false, emptySet(), {}, {}, Modifier.padding(16.dp)) }
}
