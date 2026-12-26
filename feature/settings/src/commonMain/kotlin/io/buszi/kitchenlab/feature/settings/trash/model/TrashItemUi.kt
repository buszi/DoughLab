package io.buszi.kitchenlab.feature.settings.trash.model

import io.buszi.kitchenlab.core.database.trash.ItemType
import kotlin.time.Instant

/**
 * @property id also tells apart items of different kinds.
 * @property name null for a photo of a dish that isn't known any longer.
 * @property photoPaths files that are on the phone.
 */
internal data class TrashItemUi(
    val id: String,
    val type: ItemType,
    val name: String?,
    val deletedAt: Instant,
    val photoCount: Int = 0,
    val photoPaths: List<String> = emptyList(),
)
