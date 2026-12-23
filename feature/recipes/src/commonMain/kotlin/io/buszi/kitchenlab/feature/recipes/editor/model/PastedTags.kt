package io.buszi.kitchenlab.feature.recipes.editor.model

import io.buszi.kitchenlab.core.database.repository.RecipeTag

/**
 * What the tags of a pasted recipe are in this app.
 *
 * @property known in the order they are shown.
 * @property unknown names the user may add to their own tags.
 */
internal data class PastedTags(val known: List<RecipeTag> = emptyList(), val unknown: List<String> = emptyList())
