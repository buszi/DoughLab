package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface

/** Starts the ingredients or the steps of a recipe. */
@Composable
internal fun PartTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.padding(top = 20.dp, bottom = 4.dp).semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
}

@PreviewLightDark
@Composable
private fun PartTitlePreview() {
    PreviewSurface { PartTitle("Steps") }
}
