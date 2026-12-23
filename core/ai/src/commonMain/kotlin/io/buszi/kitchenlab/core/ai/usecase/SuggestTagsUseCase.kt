package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.tagging.TagJudge
import io.buszi.kitchenlab.core.ai.tagging.TagLikelihood
import io.buszi.kitchenlab.core.recipe.model.Recipe
import org.koin.core.annotation.Factory
import org.koin.core.annotation.Provided

/** Says which of some tags fit a recipe that may not be saved yet. */
@Factory
class SuggestTagsUseCase(@Provided private val judge: TagJudge) {

    /**
     * @param tagNames as the user sees them.
     * @return those of [tagNames] that fit.
     */
    suspend operator fun invoke(recipe: Recipe, tagNames: List<String>): List<String> {
        if (tagNames.isEmpty()) return emptyList()
        val hasAi = judge.prepare()
        val text = recipe.toModelText()
        return tagNames.chunked(TagJudge.MAX_TAGS).flatMap { names ->
            val likelihoods = if (hasAi) judge.judge(text, names) else null
            names.filterIndexed { index, name ->
                likelihoods?.let { it[index] >= TagLikelihood.FITS } ?: isTagNamed(name, recipe.title, recipe)
            }
        }
    }
}
