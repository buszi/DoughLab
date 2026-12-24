package io.buszi.kitchenlab.feature.recipes.cooking.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.component.StepNumber
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingStepUi
import io.buszi.kitchenlab.feature.recipes.format.annotatedText
import kotlin.time.Duration

/**
 * One step in text large enough to read from across the counter. A long one scrolls.
 *
 * @param number counted through the whole recipe, so from 1 on.
 * @param onTime called when a time in the text is tapped.
 */
@Composable
internal fun CookingStepPage(number: Int, step: CookingStepUi, onTime: (Duration) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.screenHorizontal, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            StepNumber(number, size = 64.dp)
            Column(Modifier.weight(1f)) {
                step.section?.let {
                    Text(it, Modifier.testTag("cooking_section_$number"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                if (step.step.title.isNotBlank()) {
                    Text(step.step.title, Modifier.testTag("cooking_step_${number}_title").semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
        TimedText(
            text = annotatedText(step.step.text),
            style = MaterialTheme.typography.bodyLarge.tabular().copy(fontSize = 26.sp, lineHeight = 38.sp),
            testTag = "cooking_step_$number",
            onTime = onTime,
        )
    }
}

@PreviewLightDark
@Composable
private fun CookingStepPagePreview() {
    PreviewSurface {
        Column {
            CookingStepPage(1, CookingStepUi("Barley", RecipeStep("Stock", recognize("Bring 1.3 l of stock to a boil.").scaled(1.6))), {}, Modifier.weight(1f))
            CookingStepPage(2, CookingStepUi(null, RecipeStep("", recognize("Cook for 20 min."))), {}, Modifier.weight(1f))
        }
    }
}
