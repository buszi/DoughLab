package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.painterResource

/**
 * A sheet from the bottom, always fully open. Put a [SheetContent] in it.
 *
 * Keep it in the composition while it is closed, or it disappears at once instead of sliding away.
 *
 * @param shown what the sheet is about, or null to close it. It keeps showing the last value while it slides away.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T : Any> KitchenLabSheet(shown: T?, onDismiss: () -> Unit, content: @Composable (T) -> Unit) {
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
    var closing by remember { mutableStateOf<T?>(null) }
    LaunchedEffect(shown) {
        if (shown != null) {
            // Opened again before it was gone.
            if (closing != null && sheetState.targetValue == SheetValue.Hidden) sheetState.show()
            closing = shown
        } else if (closing != null) {
            sheetState.hide()
            closing = null
        }
    }
    val value = shown ?: closing ?: return
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(Modifier.exposeTestTags()) { content(value) }
    }
}

/** For a sheet that is only open or closed. */
@Composable
fun KitchenLabSheet(isOpen: Boolean, onDismiss: () -> Unit, content: @Composable () -> Unit) =
    KitchenLabSheet(Unit.takeIf { isOpen }, onDismiss) { content() }

/**
 * What every sheet looks like: an icon and a title on top, and the rest scrolling with them. On its own, so that it can
 * be previewed.
 *
 * @param message what the sheet is for, if the title doesn't say it.
 * @param messageTag test tag of the [message].
 */
@Composable
fun SheetContent(
    icon: Painter,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    messageTag: String = "sheet_message",
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SheetTitle(icon, title)
        if (message != null) {
            Text(
                text = message,
                modifier = Modifier.testTag(messageTag),
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        content()
    }
}

/** The top of a [SheetContent], for a sheet that scrolls in its own way. */
@Composable
fun SheetTitle(icon: Painter, title: String, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        ShapeIcon(icon, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, size = 56.dp)
        Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
    }
}

/** The main button at the end of a sheet, as wide as the sheet. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SheetButton(text: String, onClick: () -> Unit, testTag: String, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp).testTag(testTag),
        enabled = enabled,
    ) {
        Text(text)
    }
}

@PreviewLightDark
@Composable
private fun SheetContentPreview() {
    PreviewSurface {
        Column {
            SheetContent(painterResource(Res.drawable.ic_event), "Plan this recipe", message = "It takes about two hours.") { SheetButton("Plan", {}, "plan") }
            SheetContent(painterResource(Res.drawable.ic_event), "Plan this recipe") { SheetButton("Plan", {}, "plan", enabled = false) }
        }
    }
}
