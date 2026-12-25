package io.buszi.kitchenlab.feature.recipes.list.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.ui.component.Fact
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.component.pressShape
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.PlannedProgress
import io.buszi.kitchenlab.feature.recipes.list.model.PlannedRecipeCardUi
import io.buszi.kitchenlab.feature.recipes.look.RecipeShape
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.planned_for
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Filled with the colour of its recipe, since it is what the user is about to cook. */
@Composable
internal fun PlannedRecipeCard(planned: PlannedRecipeCardUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val dates = rememberDateFormat()
    val colors = planned.look.tone.colors
    val interactions = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = pressShape(interactions),
        color = colors.container,
        contentColor = colors.onContainer,
        interactionSource = interactions,
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                ShapeIcon(painterResource(planned.look.icon), colors.accent, colors.onAccent, size = 56.dp, shape = RecipeShape, photoPath = planned.photoPath)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(planned.title, Modifier.testTag("planned_title"), style = MaterialTheme.typography.titleLarge)
                    Fact(
                        text = stringResource(Res.string.planned_for, dates.day(planned.plannedFor), dates.time(planned.plannedFor)),
                        icon = CoreRes.drawable.ic_event,
                        testTag = "planned_time",
                    )
                }
            }
            PlannedProgress(planned.checkedCount, planned.ingredientCount, planned.look.tone)
        }
    }
}

@PreviewLightDark
@Composable
private fun PlannedRecipeCardPreview() {
    PreviewSurface {
        PlannedRecipeCard(PlannedRecipeCardUi("1", "Barley with squash", Instant.parse("2026-12-26T18:00:00Z"), 3, 8, BuiltInTag.RICE_AND_GROATS.look!!), {}, Modifier.padding(16.dp))
    }
}
