package io.buszi.kitchenlab.feature.recipes.tags.model

/** @property tags built-in ones in their own order, then the user's by name. */
internal data class TagListUiState(val isLoading: Boolean = true, val tags: List<TagUsage> = emptyList())
