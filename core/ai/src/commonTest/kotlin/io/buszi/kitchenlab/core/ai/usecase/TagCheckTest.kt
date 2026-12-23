package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.FakeTagJudge
import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import io.buszi.kitchenlab.core.ai.tagging.TagSuggestions
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class TagCheckTest {

    private val soup = recipe("Krem", "Dynia", "Bulion")
    private val roast = recipe("Pieczeń z dynią", "Schab")
    private val recipes = FakeRecipes(listOf(saved("soup", soup), saved("roast", roast), saved("broken", null)))

    @Test
    fun asksTheAiAboutEachRecipe() = runTest {
        val judge = FakeTagJudge { recipe, _ -> if ("Schab" in recipe) 0.9f else 0.6f }
        val checks = CheckRecipesForTagUseCase(judge, FakeRecipes(listOf(saved("soup", soup), saved("roast", roast))))("Mięsne").toList()

        assertEquals(listOf(true, false, false, false), checks.map { it.isPreparing })
        assertEquals(listOf(0, 0, 1, 2), checks.map { it.likelihoods.size })
        assertEquals(mapOf("soup" to 0.6f, "roast" to 0.9f), checks.last().likelihoods)
        assertEquals(TagCheckMethod.AI, checks.last().method)
        assertEquals(listOf(listOf("Mięsne"), listOf("Mięsne")), judge.askedTags)
    }

    @Test
    fun comparesNamesWithoutAi() = runTest {
        val judge = FakeTagJudge(isAvailable = false)
        val check = CheckRecipesForTagUseCase(judge, recipes)("DYNIA").last()
        // Without diacritics, "dynią" contains "dynia".
        assertEquals(mapOf("soup" to 1f, "roast" to 1f, "broken" to 0f), check.likelihoods)
        assertEquals(TagCheckMethod.NAMES, check.method)
        assertTrue(judge.askedTags.isEmpty())
        assertEquals(mapOf("soup" to 0f, "roast" to 1f, "broken" to 0f), CheckRecipesForTagUseCase(judge, recipes)("schab").last().likelihoods)
    }

    @Test
    fun comparesNamesOnlyOfRecipesTheAiCannotJudge() = runTest {
        val judge = FakeTagJudge { recipe, _ -> if ("Schab" in recipe) null else 0.1f }
        val check = CheckRecipesForTagUseCase(judge, recipes)("schab").last()
        assertEquals(mapOf("soup" to 0.1f, "roast" to 1f, "broken" to 0f), check.likelihoods)
        assertEquals(TagCheckMethod.PARTLY_AI, check.method)
    }

    @Test
    fun cancellingStopsTheAi() = runTest {
        var isStopped = false
        val judge = FakeTagJudge { _, _ ->
            try {
                awaitCancellation()
            } catch (e: CancellationException) {
                isStopped = true
                throw e
            }
        }
        val job = launch { CheckRecipesForTagUseCase(judge, recipes)("Zupa").collect {} }
        runCurrent()
        job.cancel()
        runCurrent()
        assertTrue(isStopped)
        assertEquals(1, judge.askedTags.size)
        // The same when only the first results are needed.
        assertEquals(1, CheckRecipesForTagUseCase(judge, recipes)("Zupa").take(1).toList().size)
    }

    @Test
    fun suggestsOwnTagsFirstAndBuiltInOnesOnlyIfTheyFit() = runTest {
        val own = (1..6).map { "Own $it" }
        val judge = FakeTagJudge { _, name -> if (name == "Own 6" || name == "Makaron") 0.5f else if (name == "Zupa") 0.8f else 0.49f }
        val found = SuggestTagsUseCase(judge)(soup, own, listOf("Makaron", "Zupa")).toList()
        assertEquals(listOf(emptyList(), listOf("Own 6"), listOf("Own 6", "Zupa")), found.map { it.tagNames })
        assertEquals(setOf<TagCheckMethod?>(TagCheckMethod.AI), found.map { it.method }.toSet())
        assertEquals(listOf(own.take(5), listOf("Own 6"), listOf("Makaron", "Zupa")), judge.askedTags)
        assertTrue(SuggestTagsUseCase(judge)(soup, emptyList(), emptyList()).toList().isEmpty())
    }

    @Test
    fun suggestsTagsByNameWithoutAnswersFromTheAi() = runTest {
        val withoutAi = SuggestTagsUseCase(FakeTagJudge(isAvailable = false))(soup, listOf("bulion", "Schab"), listOf("Dynia", "Zupa"))
        assertEquals(TagSuggestions(listOf("bulion", "Dynia"), TagCheckMethod.NAMES), withoutAi.last())
        val failing = FakeTagJudge { _, name -> if (name == "Dynia") null else 0f }
        assertEquals(TagSuggestions(listOf("Dynia"), TagCheckMethod.PARTLY_AI), SuggestTagsUseCase(failing)(soup, listOf("bulion"), listOf("Dynia")).last())
    }

    private fun recipe(title: String, vararg ingredients: String) = Recipe(
        title = title,
        servings = 4.0,
        ingredientSections = listOf(IngredientSection(ingredients = ingredients.map { RecipeIngredient(it, it, Quantity.TextOnly("")) })),
    )

    private fun saved(id: String, recipe: Recipe?) =
        SavedRecipe(id, recipe?.title ?: "Unreadable", recipe, Instant.fromEpochSeconds(0), Instant.fromEpochSeconds(0))

    private class FakeRecipes(private val recipes: List<SavedRecipe>) : RecipeRepository {
        override fun observeRecipes(): Flow<List<SavedRecipe>> = flowOf(recipes)
        override fun observeRecipe(recipeId: String): Flow<SavedRecipe?> = flowOf(recipes.find { it.id == recipeId })
        override suspend fun createRecipe(recipe: Recipe, tagIds: Set<String>): String = error("Not needed")
        override suspend fun updateRecipe(recipeId: String, recipe: Recipe, tagIds: Set<String>?) = error("Not needed")
        override suspend fun deleteRecipe(recipeId: String) = error("Not needed")
    }
}
