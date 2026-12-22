package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_section_name
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HeadingFields(section: DraftEntry.Heading, onChange: (DraftEntry.Heading) -> Unit, modifier: Modifier = Modifier) {
    DraftTextField(
        text = section.title,
        onTextChange = { onChange(section.copy(title = it)) },
        label = stringResource(Res.string.editor_section_name),
        testTag = "input_section",
        modifier = modifier.fillMaxWidth().focusRequester(rememberFocusWhen(section.isBlank)),
    )
}

@PreviewLightDark
@Composable
private fun HeadingFieldsPreview() {
    PreviewSurface { HeadingFields(DraftEntry.Heading("1", "Béchamel"), {}, Modifier.padding(16.dp)) }
}
