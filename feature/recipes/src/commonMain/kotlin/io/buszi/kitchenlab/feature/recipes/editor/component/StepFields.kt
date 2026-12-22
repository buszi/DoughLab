package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry
import io.buszi.kitchenlab.feature.recipes.editor.model.EntryProblem
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_step_text
import io.buszi.kitchenlab.feature.recipes.resources.editor_step_text_missing
import io.buszi.kitchenlab.feature.recipes.resources.editor_step_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun StepFields(step: DraftEntry.Step, problems: Set<EntryProblem>, onChange: (DraftEntry.Step) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DraftTextField(
            text = step.title,
            onTextChange = { onChange(step.copy(title = it)) },
            label = stringResource(Res.string.editor_step_title),
            testTag = "input_step_title",
            modifier = Modifier.fillMaxWidth().focusRequester(rememberFocusWhen(step.isBlank)),
        )
        ScalingTextField(
            value = step.text,
            onValueChange = { onChange(step.copy(text = it)) },
            label = stringResource(Res.string.editor_step_text),
            testTag = "input_step_text",
            error = stringResource(Res.string.editor_step_text_missing).takeIf { EntryProblem.NO_TEXT in problems },
        )
    }
}

@PreviewLightDark
@Composable
private fun StepFieldsPreview() {
    val step = DraftEntry.Step("1", "Stock", recognize("Bring 1.3 l of stock to a boil."))
    PreviewSurface { StepFields(step, emptySet(), {}, Modifier.padding(16.dp)) }
}
