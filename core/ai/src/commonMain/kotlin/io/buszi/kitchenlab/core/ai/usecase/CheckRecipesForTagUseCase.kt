package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.tagging.TagCheck
import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import io.buszi.kitchenlab.core.ai.tagging.TagJudge
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Factory
import org.koin.core.annotation.Provided

/** Finds out which recipes a tag fits. Changes nothing, and stops as soon as nobody collects it. */
@Factory
class CheckRecipesForTagUseCase(@Provided private val judge: TagJudge, private val recipeRepository: RecipeRepository) {

    /** @param tagName as the user sees it. */
    operator fun invoke(tagName: String): Flow<TagCheck> = flow {
        val recipes = recipeRepository.observeRecipes().first()
        var check = TagCheck(recipes.size, isPreparing = true)
        emit(check)
        if (recipes.isEmpty()) return@flow

        val hasAi = judge.prepare()
        check = check.copy(isPreparing = false, method = if (hasAi) TagCheckMethod.AI else TagCheckMethod.NAMES)
        emit(check)
        var judgedCount = 0
        recipes.forEachIndexed { index, saved ->
            val judged = if (hasAi) saved.recipe?.let { judge.judge(it.toModelText(), listOf(tagName)) }?.single() else null
            if (judged != null) judgedCount++
            val likelihood = judged ?: if (isTagNamed(tagName, saved.title, saved.recipe)) 1f else 0f
            check = check.copy(
                likelihoods = check.likelihoods + (saved.id to likelihood),
                method = when (judgedCount) {
                    index + 1 -> TagCheckMethod.AI
                    0 -> TagCheckMethod.NAMES
                    else -> TagCheckMethod.PARTLY_AI
                },
            )
            emit(check)
        }
    }
}
