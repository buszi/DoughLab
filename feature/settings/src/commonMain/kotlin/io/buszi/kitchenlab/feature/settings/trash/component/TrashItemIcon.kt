package io.buszi.kitchenlab.feature.settings.trash.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.database.trash.ItemType
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_bookmark
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.resources.ic_image
import io.buszi.kitchenlab.core.ui.resources.ic_recipes
import io.buszi.kitchenlab.core.ui.resources.ic_tomato
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.ic_tag
import io.buszi.kitchenlab.feature.settings.trash.model.TrashItemUi
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Its first photo, or an icon that says what it is. */
@Composable
internal fun TrashItemIcon(item: TrashItemUi, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    ShapeIcon(painterResource(iconOf(item.type)), colors.secondaryContainer, colors.onSecondaryContainer, modifier, photoPath = item.photoPaths.firstOrNull())
}

internal fun iconOf(type: ItemType) = when (type) {
    ItemType.RECIPE -> CoreRes.drawable.ic_recipes
    ItemType.PLANNED_RECIPE -> CoreRes.drawable.ic_event
    ItemType.PLAN -> CoreRes.drawable.ic_bookmark
    ItemType.BAKE -> CoreRes.drawable.ic_flour
    ItemType.TOPPING_SET -> CoreRes.drawable.ic_tomato
    ItemType.TAG -> Res.drawable.ic_tag
    ItemType.PHOTO -> CoreRes.drawable.ic_image
}

@PreviewLightDark
@Composable
private fun TrashItemIconPreview() {
    PreviewSurface {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (type in ItemType.entries) TrashItemIcon(TrashItemUi("", type, null, Instant.DISTANT_PAST))
        }
    }
}
