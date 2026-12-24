package io.buszi.kitchenlab.core.ui.archive.model

import io.buszi.kitchenlab.core.model.photo.DishPhoto

/**
 * The photos of something in the archive.
 *
 * @property all in the order they were added.
 * @property hasSource whether the recipe or plan it was made from is still there, to give it a picture.
 */
data class ArchivePhotosUi(val all: List<DishPhoto> = emptyList(), val hasSource: Boolean = false)
