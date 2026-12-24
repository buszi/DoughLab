package io.buszi.kitchenlab.feature.recipes.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.StepNumber
import io.buszi.kitchenlab.feature.recipes.editor.component.PasteError
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.gemini_change
import io.buszi.kitchenlab.feature.recipes.resources.gemini_copy
import io.buszi.kitchenlab.feature.recipes.resources.gemini_copy_hint
import io.buszi.kitchenlab.feature.recipes.resources.gemini_copy_title
import io.buszi.kitchenlab.feature.recipes.resources.gemini_paste_hint
import io.buszi.kitchenlab.feature.recipes.resources.gemini_paste_title
import io.buszi.kitchenlab.feature.recipes.resources.ic_copy
import io.buszi.kitchenlab.feature.recipes.resources.ic_paste
import io.buszi.kitchenlab.feature.recipes.resources.paste_button
import io.buszi.kitchenlab.feature.recipes.resources.recipe_back
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Waits while the user changes a saved recipe in a chat with Gemini.
 *
 * @param title of the recipe.
 * @param hasPasteFailed whether there was no recipe in what they last pasted.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ChangeWithGeminiContent(title: String, hasPasteFailed: Boolean, onCopy: () -> Unit, onPaste: () -> Unit, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.gemini_change), maxLines = 1) },
                navigationIcon = {
                    IconButton(onClose, IconButtonDefaults.shapes(), Modifier.testTag("btn_back")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.recipe_back))
                    }
                },
            )
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = Spacing.screenHorizontal, top = 8.dp, end = Spacing.screenHorizontal, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(title, Modifier.padding(bottom = 4.dp).testTag("gemini_recipe_title"), style = MaterialTheme.typography.headlineMedium)
                Part(1, stringResource(Res.string.gemini_copy_title), stringResource(Res.string.gemini_copy_hint)) {
                    Button(onCopy, ButtonDefaults.shapes(), Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_copy_prompt")) {
                        ButtonIcon(Res.drawable.ic_copy)
                        Text(stringResource(Res.string.gemini_copy))
                    }
                }
                Part(2, stringResource(Res.string.gemini_paste_title), stringResource(Res.string.gemini_paste_hint)) {
                    Unfold(hasPasteFailed) { PasteError(Modifier.padding(bottom = 12.dp)) }
                    FilledTonalButton(onPaste, ButtonDefaults.shapes(), Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_paste_recipe")) {
                        ButtonIcon(Res.drawable.ic_paste)
                        Text(stringResource(Res.string.paste_button))
                    }
                }
            }
        }
    }
}

@Composable
private fun Part(number: Int, title: String, hint: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLowest) {
        Column(Modifier.padding(Spacing.cardPadding)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                StepNumber(number)
                Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            }
            Text(hint, Modifier.padding(vertical = 12.dp), style = MaterialTheme.typography.bodyLarge)
            content()
        }
    }
}

@PreviewLightDark
@Composable
private fun ChangeWithGeminiPreview() {
    PreviewSurface { ChangeWithGeminiContent("Barley with squash", hasPasteFailed = false, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun ChangeWithGeminiFailedPreview() {
    PreviewSurface { ChangeWithGeminiContent("Barley with squash", hasPasteFailed = true, {}, {}, {}) }
}
