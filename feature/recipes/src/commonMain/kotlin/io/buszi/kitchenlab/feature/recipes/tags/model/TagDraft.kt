package io.buszi.kitchenlab.feature.recipes.tags.model

import kotlinx.serialization.Serializable

/** @property recipeIds the recipes chosen for a tag, or null while the user has changed nothing. */
@Serializable
internal data class TagDraft(val recipeIds: Set<String>? = null)
