package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.component.WontScaleLabel
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry
import io.buszi.kitchenlab.feature.recipes.format.amountText
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_check
import io.buszi.kitchenlab.feature.recipes.resources.editor_check_hint
import io.buszi.kitchenlab.feature.recipes.resources.editor_main
import io.buszi.kitchenlab.feature.recipes.resources.editor_move_down
import io.buszi.kitchenlab.feature.recipes.resources.editor_move_up
import io.buszi.kitchenlab.feature.recipes.resources.editor_needs_correction
import io.buszi.kitchenlab.feature.recipes.resources.editor_new_ingredient
import io.buszi.kitchenlab.feature.recipes.resources.editor_new_section
import io.buszi.kitchenlab.feature.recipes.resources.editor_new_step
import io.buszi.kitchenlab.feature.recipes.resources.editor_remove
import io.buszi.kitchenlab.feature.recipes.resources.editor_reorder
import io.buszi.kitchenlab.feature.recipes.resources.ic_arrow_down
import io.buszi.kitchenlab.feature.recipes.resources.ic_arrow_up
import io.buszi.kitchenlab.feature.recipes.resources.ic_drag_handle
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * An ingredient, step or section. Shows one or two lines, and the [fields] when it is open.
 *
 * @param isUnclear whether it was pasted and not fully understood, so the user should check it.
 * @param dragModifier goes on the handle.
 * @param testTag tag of the row that opens and closes the card.
 */
@Composable
internal fun EntryCard(
    entry: DraftEntry,
    isOpen: Boolean,
    isMain: Boolean,
    hasProblems: Boolean,
    isUnclear: Boolean,
    onToggle: () -> Unit,
    onMove: (isDown: Boolean) -> Unit,
    onRemove: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    dragModifier: Modifier = Modifier,
    fields: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (entry is DraftEntry.Heading) colors.surfaceContainerLow else colors.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                hasProblems -> colors.error
                isUnclear -> colors.tertiary
                else -> colors.outlineVariant
            },
        ),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(dragModifier.size(Spacing.minTouchTarget).testTag("${testTag}_handle"), contentAlignment = Alignment.Center) {
                    Icon(painterResource(Res.drawable.ic_drag_handle), stringResource(Res.string.editor_reorder), tint = colors.onSurfaceVariant)
                }
                Summary(
                    entry = entry,
                    isMain = isMain,
                    hasProblems = hasProblems,
                    isUnclear = isUnclear,
                    isShort = isOpen,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onToggle)
                        .testTag(testTag)
                        .heightIn(min = 56.dp)
                        .padding(top = 8.dp, end = 12.dp, bottom = 8.dp),
                )
                if (isOpen) {
                    CardButton(Res.drawable.ic_arrow_up, Res.string.editor_move_up, "btn_move_up") { onMove(false) }
                    CardButton(Res.drawable.ic_arrow_down, Res.string.editor_move_down, "btn_move_down") { onMove(true) }
                    CardButton(CoreRes.drawable.ic_delete, Res.string.editor_remove, "btn_remove_entry", onRemove)
                }
            }
            if (isOpen) {
                Column(Modifier.padding(start = Spacing.cardPadding, end = Spacing.cardPadding, bottom = Spacing.cardPadding)) {
                    if (isUnclear) {
                        Text(
                            text = stringResource(Res.string.editor_check_hint),
                            modifier = Modifier.padding(bottom = 12.dp).testTag("hint_unclear"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    fields()
                }
            }
        }
    }
}

@Composable
private fun CardButton(icon: DrawableResource, description: StringResource, testTag: String, onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(Spacing.minTouchTarget).testTag(testTag)) {
        Icon(painterResource(icon), stringResource(description), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** @param isShort only the first line, because the fields below say the rest. */
@Composable
private fun Summary(
    entry: DraftEntry,
    isMain: Boolean,
    hasProblems: Boolean,
    isUnclear: Boolean,
    isShort: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.Center) {
        val (title, details) = when (entry) {
            is DraftEntry.Heading -> entry.title.ifBlank { stringResource(Res.string.editor_new_section) } to ""
            is DraftEntry.Ingredient -> entry.name.ifBlank { stringResource(Res.string.editor_new_ingredient) } to ingredientDetails(entry)
            is DraftEntry.Step -> {
                val text = entry.text.written
                if (entry.title.isBlank() && text.isNotBlank()) {
                    text to ""
                } else {
                    entry.title.ifBlank { stringResource(Res.string.editor_new_step) } to text
                }
            }
        }
        Text(
            text = title,
            style = if (entry is DraftEntry.Heading) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (isShort) return@Column
        if (details.isNotBlank()) {
            Text(
                text = details,
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isMain) {
            Text(
                text = stringResource(Res.string.editor_main),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        if (entry is DraftEntry.Ingredient && entry.isTextOnly) WontScaleLabel(Modifier.padding(top = 4.dp))
        if (isUnclear) {
            Text(
                text = stringResource(Res.string.editor_check),
                modifier = Modifier.testTag("label_unclear"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
        if (hasProblems) {
            Text(
                text = stringResource(Res.string.editor_needs_correction),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun ingredientDetails(ingredient: DraftEntry.Ingredient): String {
    val quantity = if (ingredient.isTextOnly) ingredient.words else ingredient.amount?.let { amountText(it.exact()) }
    return listOfNotNull(quantity, ingredient.note.written).filter { it.isNotBlank() }.joinToString(" · ")
}

@PreviewLightDark
@Composable
private fun EntryCardPreview() {
    val entries = listOf(
        DraftEntry.Heading("1", "Béchamel"),
        DraftEntry.Ingredient("2", "Pearl barley", from = "500"),
        DraftEntry.Ingredient("3", "Thyme", isTextOnly = true, words = "a few sprigs"),
        DraftEntry.Ingredient("4", "Garlic", from = "lots"),
        DraftEntry.Step("5", "Stock", recognize("Bring 1.3 l of stock to a boil.")),
    )
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (entry in entries) EntryCard(entry, false, entry.id == "2", entry.id == "4", entry.id == "3", {}, {}, {}, "a") {}
            EntryCard(entries[0], true, false, false, true, {}, {}, {}, "a") { HeadingFields(DraftEntry.Heading("1", "Béchamel"), {}) }
        }
    }
}
