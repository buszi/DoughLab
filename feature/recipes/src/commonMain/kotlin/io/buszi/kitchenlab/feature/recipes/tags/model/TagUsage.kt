package io.buszi.kitchenlab.feature.recipes.tags.model

import io.buszi.kitchenlab.core.database.repository.RecipeTag

internal data class TagUsage(val tag: RecipeTag, val recipeCount: Int)
