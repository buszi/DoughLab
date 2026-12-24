package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.format.annotatedText

/**
 * A card of its own, so that the place is found again after looking away. Its text is as wide as the card, because it is
 * read from a distance, with both hands busy.
 *
 * @param number counted through the whole recipe, so from 1 on.
 * @param label shown under the text.
 */
@Composable
internal fun StepItem(number: Int, step: RecipeStep, modifier: Modifier = Modifier, label: (@Composable () -> Unit)? = null) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLowest) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = if (step.title.isBlank()) Alignment.Top else Alignment.CenterVertically) {
                StepNumber(number)
                if (step.title.isBlank()) StepText(number, step, Modifier.weight(1f)) else Text(step.title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            }
            if (step.title.isNotBlank()) StepText(number, step)
            label?.invoke()
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun StepNumber(number: Int, modifier: Modifier = Modifier, size: Dp = 52.dp) {
    Box(modifier.size(size).background(MaterialTheme.colorScheme.primaryContainer, MaterialShapes.Cookie9Sided.toShape()), contentAlignment = Alignment.Center) {
        Text(
            text = rememberNumberFormat().format(number.toDouble()),
            style = (if (size < 52.dp) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleLarge).tabular(),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StepText(number: Int, step: RecipeStep, modifier: Modifier = Modifier) {
    Text(
        text = annotatedText(step.text),
        modifier = modifier.testTag("recipe_step_${number}_text"),
        style = MaterialTheme.typography.bodyLarge.tabular().copy(fontSize = 19.sp, lineHeight = 29.sp),
    )
}

@PreviewLightDark
@Composable
private fun StepItemPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            StepItem(1, RecipeStep("Stock", recognize("Bring 1.3 l of stock to a boil.").scaled(1.6)))
            StepItem(2, RecipeStep("", recognize("Cook for 20 min.")))
        }
    }
}
