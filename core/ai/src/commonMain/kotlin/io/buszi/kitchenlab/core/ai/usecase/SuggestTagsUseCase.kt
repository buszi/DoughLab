package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import io.buszi.kitchenlab.core.ai.tagging.TagJudge
import io.buszi.kitchenlab.core.ai.tagging.TagLikelihood
import io.buszi.kitchenlab.core.ai.tagging.TagSuggestions
import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Factory
import org.koin.core.annotation.Provided

/** Finds tags for a recipe that may not be saved yet. Assigns nothing, and stops as soon as nobody collects it. */
@Factory
class SuggestTagsUseCase(@Provided private val judge: TagJudge) {

    /**
     * Checking all tags takes many seconds, so the suggestions grow while it runs, starting with the user's own.
     *
     * @param ownNames of the user's tags. Those that only [may fit][TagLikelihood.MAYBE] are included.
     * @param builtInNames as the user sees them. There are many, so only those that [fit][TagLikelihood.FITS] are included.
     */
    operator fun invoke(recipe: Recipe, ownNames: List<String>, builtInNames: List<String>): Flow<TagSuggestions> = flow {
        if (ownNames.isEmpty() && builtInNames.isEmpty()) return@flow
        val hasAi = judge.prepare()
        val text = recipe.toModelText()
        val groups = ownNames.chunked(TagJudge.MAX_TAGS).map { it to TagLikelihood.MAYBE } +
            builtInNames.chunked(TagJudge.MAX_TAGS).map { it to TagLikelihood.FITS }
        var suggestions = TagSuggestions()
        for ((names, limit) in groups) {
            val likelihoods = if (hasAi) judge.judge(text, names) else null
            val method = if (likelihoods == null) TagCheckMethod.NAMES else TagCheckMethod.AI
            suggestions = TagSuggestions(
                tagNames = suggestions.tagNames + names.filterIndexed { index, name ->
                    likelihoods?.let { it[index] >= limit } ?: isTagNamed(name, recipe.title, recipe)
                },
                method = if (suggestions.method == null || suggestions.method == method) method else TagCheckMethod.PARTLY_AI,
            )
            emit(suggestions)
        }
    }
}
