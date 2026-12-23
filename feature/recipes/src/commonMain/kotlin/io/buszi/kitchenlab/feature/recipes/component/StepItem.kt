package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.format.annotatedText

/**
 * @param number counted through the whole recipe, so from 1 on.
 * @param text the text of the step, in case it should look different.
 */
@Composable
internal fun StepItem(number: Int, step: RecipeStep, modifier: Modifier = Modifier, text: AnnotatedString = annotatedText(step.text)) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(32.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
            Text(
                text = rememberNumberFormat().format(number.toDouble()),
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Column(Modifier.weight(1f).padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (step.title.isNotBlank()) Text(step.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = text,
                modifier = Modifier.testTag("recipe_step_${number}_text"),
                // Read from a distance, with both hands busy.
                style = MaterialTheme.typography.bodyLarge.tabular().copy(fontSize = 18.sp, lineHeight = 28.sp),
            )
        }
    }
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
