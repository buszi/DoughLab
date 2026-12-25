package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.ui.component.Fact
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.photo.HeaderPhoto
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.RecipeShape
import io.buszi.kitchenlab.feature.recipes.look.RecipeTone
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_servings
import org.jetbrains.compose.resources.painterResource

/**
 * The card at the top of a recipe, coloured by what kind of food it is. The main facts and buttons go in [content].
 *
 * @param photoPath the recipe's picture, shown above the title in place of the icon, or null.
 */
@Composable
internal fun RecipeHeader(
    title: String,
    look: RecipeLook,
    modifier: Modifier = Modifier,
    titleTag: String = "recipe_heading",
    photoPath: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = look.tone.colors
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = colors.container, contentColor = colors.onContainer) {
        Column {
            photoPath?.let { HeaderPhoto(it) }
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Large text needs the whole width for the title.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                    maxItemsInEachRow = if (LocalDensity.current.fontScale > 1.3f) 1 else 2,
                ) {
                    if (photoPath == null) ShapeIcon(painterResource(look.icon), colors.accent, colors.onAccent, size = 72.dp, shape = RecipeShape)
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f).semantics { heading() }.testTag(titleTag),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
                content()
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun RecipeHeaderPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            RecipeHeader("Barley with squash", RecipeLook()) { Fact("8 servings", Res.drawable.ic_servings, "a") }
            RecipeHeader("Barley with squash", RecipeLook(), photoPath = "") { Fact("8 servings", Res.drawable.ic_servings, "a") }
            RecipeHeader("Cheesecake", BuiltInTag.CAKE.look!!) { PlannedProgress(3, 8, RecipeTone.WHEAT) }
        }
    }
}
