package io.buszi.kitchenlab.feature.settings.trash

internal sealed interface TrashEvent {
    /** @property id of a `TrashItemUi`. */
    data class BringBack(val id: String) : TrashEvent
    data class DeleteForGood(val id: String) : TrashEvent
    data object Empty : TrashEvent
    data object Retry : TrashEvent
}
