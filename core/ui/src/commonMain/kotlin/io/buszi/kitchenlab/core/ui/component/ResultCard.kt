package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.resources.result_edit
import io.buszi.kitchenlab.core.ui.resources.result_empty
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** How something in the archive turned out, with the whole note. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ResultCard(result: CookingResult, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Row(Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                result.rating?.let { RatingStars(it, Modifier.testTag("result_rating")) }
                if (result.note.isNotEmpty()) {
                    Text(result.note, Modifier.testTag("result_note"), style = MaterialTheme.typography.bodyLarge)
                }
                if (result == CookingResult()) {
                    Text(
                        text = stringResource(Res.string.result_empty),
                        modifier = Modifier.testTag("result_empty"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onEdit, IconButtonDefaults.shapes(), Modifier.size(Spacing.minTouchTarget).testTag("btn_edit_result")) {
                Icon(painterResource(Res.drawable.ic_edit), stringResource(Res.string.result_edit), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ResultCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ResultCard(CookingResult(4, "Less yeast next time, and two more hours in the fridge."), {})
            ResultCard(CookingResult(rating = 3), {})
            ResultCard(CookingResult(note = "Too salty"), {})
            ResultCard(CookingResult(), {})
        }
    }
}
