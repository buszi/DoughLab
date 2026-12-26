package io.buszi.kitchenlab.feature.settings.trash.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.database.trash.ItemType
import io.buszi.kitchenlab.core.ui.component.SheetButton
import io.buszi.kitchenlab.core.ui.component.SheetContent
import io.buszi.kitchenlab.core.ui.photo.PhotoImage
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.trash_bring_back
import io.buszi.kitchenlab.feature.settings.resources.trash_delete
import io.buszi.kitchenlab.feature.settings.resources.trash_photo_note
import io.buszi.kitchenlab.feature.settings.resources.trash_photos
import io.buszi.kitchenlab.feature.settings.resources.trash_tag_note
import io.buszi.kitchenlab.feature.settings.trash.model.TrashItemUi
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** What can be done with one item of the trash. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TrashItemSheet(item: TrashItemUi, onBringBack: () -> Unit, onDelete: () -> Unit) {
    SheetContent(painterResource(iconOf(item.type)), nameOf(item), message = deletedText(item), messageTag = "trash_item_deleted") {
        if (item.photoPaths.isNotEmpty()) {
            LazyRow(Modifier.fillMaxWidth().testTag("trash_item_photos"), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(item.photoPaths) { PhotoImage(it, contentDescription = null, Modifier.size(144.dp).clip(MaterialTheme.shapes.large)) }
            }
        }
        val note = when {
            item.type == ItemType.TAG -> stringResource(Res.string.trash_tag_note)
            item.type == ItemType.PHOTO -> stringResource(Res.string.trash_photo_note)
            item.photoCount > 0 -> stringResource(Res.string.trash_photos, item.photoCount)
            else -> null
        }
        if (note != null) Text(note, Modifier.testTag("trash_item_note"), style = MaterialTheme.typography.bodyLarge)
        SheetButton(stringResource(Res.string.trash_bring_back), onBringBack, "btn_bring_back")
        Row(Modifier.fillMaxWidth(), Arrangement.Center) {
            TextButton(
                onClick = onDelete,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_delete_for_good"),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(stringResource(Res.string.trash_delete))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun TrashItemSheetPreview() {
    PreviewSurface { TrashItemSheet(TrashItemUi("1", ItemType.BAKE, "Friday Napoletana", Instant.parse("2026-12-25T18:00:00Z"), 2, listOf("", "")), {}, {}) }
}
