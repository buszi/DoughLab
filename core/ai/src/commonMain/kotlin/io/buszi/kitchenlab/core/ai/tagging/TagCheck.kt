package io.buszi.kitchenlab.core.ai.tagging

/**
 * How far checking the recipes for one tag has got.
 *
 * @property isPreparing whether it still waits for the AI, which may have to be downloaded.
 * @property likelihoods from 0 to 1 by recipe id, for those checked so far. See [TagLikelihood].
 */
data class TagCheck(
    val recipeCount: Int,
    val likelihoods: Map<String, Float> = emptyMap(),
    val method: TagCheckMethod = TagCheckMethod.AI,
    val isPreparing: Boolean = false,
)
