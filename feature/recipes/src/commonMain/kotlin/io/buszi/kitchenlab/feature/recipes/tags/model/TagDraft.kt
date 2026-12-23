package io.buszi.kitchenlab.feature.recipes.tags.model

import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import kotlinx.serialization.Serializable

/**
 * @property recipeIds the recipes chosen for a tag, or null while nothing was changed.
 * @property isChecking whether the recipes are being checked. If the app's process ends, the check starts again.
 * @property likelihoods what the last check found out, by recipe id, or null without one.
 * @property method of the last check.
 */
@Serializable
internal data class TagDraft(
    val recipeIds: Set<String>? = null,
    val isChecking: Boolean = false,
    val likelihoods: Map<String, Float>? = null,
    val method: TagCheckMethod = TagCheckMethod.AI,
)
