package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.finish
import io.buszi.kitchenlab.core.ui.resources.result_note
import io.buszi.kitchenlab.core.ui.resources.result_rating
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * Asks how a bake or a recipe turned out before it goes to the archive. Both the rating and the note can stay empty.
 *
 * Keep it in the composition while it is closed: it remembers what was typed, so that a stray swipe can't lose it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinishSheet(isOpen: Boolean, title: String, message: String, onFinish: (CookingResult) -> Unit, onDismiss: () -> Unit) {
    var rating by rememberSaveable { mutableStateOf<Int?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    if (!isOpen) return
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        FinishSheetContent(
            title = title,
            message = message,
            result = CookingResult(rating, note),
            onChange = {
                rating = it.rating
                note = it.note
            },
            onFinish = onFinish,
            modifier = Modifier.exposeTestTags(),
        )
    }
}

@Composable
private fun FinishSheetContent(
    title: String,
    message: String,
    result: CookingResult,
    onChange: (CookingResult) -> Unit,
    onFinish: (CookingResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(stringResource(Res.string.result_rating), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        RatingInput(result.rating, onChange = { onChange(result.copy(rating = it)) })
        OutlinedTextField(
            value = result.note,
            onValueChange = { onChange(result.copy(note = it)) },
            modifier = Modifier.fillMaxWidth().testTag("input_result_note"),
            label = { Text(stringResource(Res.string.result_note)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            minLines = 3,
            maxLines = 6,
        )
        Button(
            onClick = { onFinish(result) },
            modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_confirm_finish"),
        ) {
            Text(stringResource(Res.string.finish))
        }
    }
}

@PreviewLightDark
@Composable
private fun EmptyFinishSheetPreview() {
    PreviewSurface { FinishSheetContent("Finish this bake?", "It goes to the archive.", CookingResult(), {}, {}) }
}

@PreviewLightDark
@Composable
private fun FilledFinishSheetPreview() {
    PreviewSurface { FinishSheetContent("Finish this bake?", "It goes to the archive.", CookingResult(4, "Less yeast next time"), {}, {}) }
}
