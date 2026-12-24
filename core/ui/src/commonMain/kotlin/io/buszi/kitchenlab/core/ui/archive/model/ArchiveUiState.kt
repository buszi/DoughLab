package io.buszi.kitchenlab.core.ui.archive.model

/**
 * @property items the latest first.
 * @property isFiltered whether the user is searching, so that an empty list means nothing matches.
 */
data class ArchiveUiState(
    val isLoading: Boolean = true,
    val items: List<ArchiveItemUi> = emptyList(),
    val isFiltered: Boolean = false,
)
