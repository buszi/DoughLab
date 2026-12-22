package io.buszi.kitchenlab.feature.recipes.list.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.format.amountText
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeCardUi
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.recipe_unreadable
import io.buszi.kitchenlab.feature.recipes.resources.servings
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** A recipe that can't be read can only be deleted. */
@Composable
internal fun RecipeCard(
    recipe: RecipeCardUi,
    onClick: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isReadable = recipe.servings != null
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = isReadable,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(start = Spacing.cardPadding, top = Spacing.cardPadding, bottom = Spacing.cardPadding)) {
                Text(recipe.title, Modifier.testTag("recipe_title"), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = summary(recipe),
                    modifier = Modifier.testTag("recipe_summary"),
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            RecipeMenu(recipe.title, onDuplicate.takeIf { isReadable }, onDelete, Modifier.padding(horizontal = 4.dp))
        }
    }
}

/** "Pearl barley 500 g · 8 servings". After an amount, Polish would need another form of the name. */
@Composable
private fun summary(recipe: RecipeCardUi): String {
    if (recipe.servings == null) return stringResource(Res.string.recipe_unreadable)
    return listOfNotNull(
        recipe.mainAmount?.let { "${recipe.mainIngredient} ${amountText(it)}" },
        pluralStringResource(Res.plurals.servings, recipe.servings, recipe.servings),
    ).joinToString(" · ")
}

@PreviewLightDark
@Composable
private fun RecipeCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            RecipeCard(RecipeCardUi("1", "Barley with squash", "pearl barley", DisplayAmount(1.5, null, DisplayUnit.KILOGRAM), 8), {}, {}, {})
            RecipeCard(RecipeCardUi("2", "Tomato soup", null, null, 1), {}, {}, {})
            RecipeCard(RecipeCardUi("3", "From a newer version", null, null, null), {}, {}, {})
        }
    }
}
