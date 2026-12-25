package io.buszi.kitchenlab.core.database.sync

import io.buszi.kitchenlab.core.database.entity.RecipeEntity

/** @property tagIds as on the server. A tag may be missing here. */
internal data class ReceivedRecipe(val recipe: RecipeEntity, val tagIds: Set<String>)
