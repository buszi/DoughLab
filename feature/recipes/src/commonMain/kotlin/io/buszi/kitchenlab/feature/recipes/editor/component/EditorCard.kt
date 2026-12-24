package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface

/**
 * A card of the editor that opens to show its fields. It gets rounder while it is open.
 *
 * @param mark colour of the border of a card that needs attention, or null.
 */
@Composable
internal fun EditorCard(
    isOpen: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    mark: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val corner by animateDpAsState(if (isOpen) 32.dp else 24.dp, MaterialTheme.motionScheme.fastSpatialSpec())
    Surface(modifier.fillMaxWidth(), RoundedCornerShape(corner), color, border = mark?.let { BorderStroke(2.dp, it) }) {
        Column(content = content)
    }
}

/**
 * The fields of an [EditorCard]. While they fold up, they are no longer there for screen readers and tests, but a field
 * keeps what is still typed in it.
 *
 * @param isInstant for when something else moves the cards, which would lose track of them.
 */
@Composable
internal fun FoldingFields(isOpen: Boolean, isInstant: Boolean, content: @Composable () -> Unit) {
    if (isInstant) {
        if (isOpen) content()
        return
    }
    Unfold(isOpen) {
        Box(if (isOpen) Modifier else Modifier.clearAndSetSemantics {}) { content() }
    }
}

@PreviewLightDark
@Composable
private fun EditorCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EditorCard(isOpen = false) { Text("Closed", Modifier.padding(16.dp)) }
            EditorCard(isOpen = true, mark = MaterialTheme.colorScheme.error) {
                Text("Open", Modifier.padding(16.dp))
                FoldingFields(isOpen = true, isInstant = false) { Text("Fields", Modifier.padding(16.dp)) }
            }
        }
    }
}
