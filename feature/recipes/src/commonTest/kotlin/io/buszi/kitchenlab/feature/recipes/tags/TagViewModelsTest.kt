package io.buszi.kitchenlab.feature.recipes.tags

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import io.buszi.kitchenlab.core.ai.usecase.CheckRecipesForTagUseCase
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.feature.recipes.FakeRecipeRepository
import io.buszi.kitchenlab.feature.recipes.FakeTagJudge
import io.buszi.kitchenlab.feature.recipes.FakeTagRepository
import io.buszi.kitchenlab.feature.recipes.TagRoute
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.tags.model.TagFit
import io.buszi.kitchenlab.feature.recipes.tags.model.TagRecipeUi
import io.buszi.kitchenlab.feature.recipes.tags.model.TagUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class TagViewModelsTest {

    private val names = mapOf(BuiltInTag.SOUP to "Zupa", BuiltInTag.DINNER to "Obiad")
    private val recipes = FakeRecipeRepository(
        listOf(
            FakeRecipeRepository.saved("1", Recipe("Żurek", 4.0), setOf("soup", "Family")),
            FakeRecipeRepository.saved("2", Recipe("Barszcz", 4.0), setOf("soup")),
        ),
    )
    private val tags = FakeTagRepository("Family", recipes = recipes)
    private val judge = FakeTagJudge()
    private val soup = BuiltInTag.SOUP.look!!

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(tagId: String, isNew: Boolean = false, block: suspend TestScope.(TagViewModel) -> Unit) = runTest {
        val viewModel = TagViewModel(TagRoute(tagId, isNew), SavedStateHandle(), tags, recipes, CheckRecipesForTagUseCase(judge, recipes))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        viewModel.load(names)
        block(viewModel)
    }

    private val TagViewModel.ready get() = uiState.value as TagUiState.Ready
    private fun recipesWith(tagId: String) = recipes.recipes.value.filter { recipe -> recipe.tags.any { it.id == tagId } }.map { it.id }

    @Test
    fun findsNamesThatAlreadyExist() {
        val existing = listOf(RecipeTag.BuiltIn(BuiltInTag.SOUP), RecipeTag.Own("1", "Do pracy"), RecipeTag.Own("2", "Żłobek"))
        for (name in listOf("Zupa", " zupa ", "do  PRACY", "zlobek")) assertTrue(existing.hasName(name, names), name)
        for (name in listOf("Zupy", "soup", "pracy", "")) assertFalse(existing.hasName(name, names), name)
        // A tag may keep its name or change only the spelling.
        assertFalse(existing.hasName("DO PRACY", names, exceptId = "1"))
        assertTrue(existing.hasName("Żłobek", names, exceptId = "1"))
    }

    @Test
    fun listsAllTagsWithTheirRecipesAndOpensANewOne() = runTest {
        val viewModel = TagListViewModel(tags, recipes)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        val usage = viewModel.uiState.value.tags
        assertEquals(BuiltInTag.entries.size + 1, usage.size)
        assertEquals(mapOf("soup" to 2, "Family" to 1), usage.filter { it.recipeCount > 0 }.associate { it.tag.id to it.recipeCount })
        viewModel.add("For work", names)
        assertEquals("For work", viewModel.addedIds.first())
        assertEquals("For work", viewModel.uiState.value.tags.last().tag.id)
    }

    @Test
    fun changesRecipesOnlyWhenSaved() = test("Family") { viewModel ->
        assertEquals(listOf(TagRecipeUi("2", "Barszcz", false, look = soup), TagRecipeUi("1", "Żurek", true, look = soup)), viewModel.ready.recipes)
        viewModel.onEvent(TagEvent.ChooseRecipe("2", isChosen = true))
        viewModel.onEvent(TagEvent.ChooseRecipe("1", isChosen = false))
        assertTrue(viewModel.ready.hasChanges)
        assertEquals(listOf("1"), recipesWith("Family"))
        viewModel.onEvent(TagEvent.Save)
        viewModel.saves.first()
        assertEquals(listOf("2"), recipesWith("Family"))
        assertEquals(listOf("1", "2"), recipesWith("soup"))
        assertFalse(viewModel.ready.hasChanges)
    }

    @Test
    fun choosingAndUndoingItIsNoChange() = test("soup") { viewModel ->
        viewModel.onEvent(TagEvent.ChooseRecipe("1", isChosen = false))
        viewModel.onEvent(TagEvent.ChooseRecipe("1", isChosen = true))
        assertFalse(viewModel.ready.hasChanges)
        // A recipe deleted elsewhere isn't a change either.
        recipes.deleteRecipe("1")
        assertFalse(viewModel.ready.hasChanges)
    }

    @Test
    fun checksTheRecipesOfANewTagAndAssignsNothing() {
        recipes.recipes.value += listOf("Pierogi" to "3", "Bigos" to "4").map { (title, id) -> FakeRecipeRepository.saved(id, Recipe(title, 4.0)) }
        judge.answer = { recipe, _ -> if ("Bigos" in recipe) 0.8f else if ("Pierogi" in recipe) 0.6f else if ("Barszcz" in recipe) 0.3f else 0.4f }
        tags.own.value += RecipeTag.Own("New", "New")
        test("New", isNew = true) { viewModel ->
            assertEquals(
                listOf(
                    TagRecipeUi("4", "Bigos", true, TagFit.FITS),
                    TagRecipeUi("3", "Pierogi", false, TagFit.MAYBE),
                    TagRecipeUi("1", "Żurek", false, TagFit.OTHER, soup),
                    TagRecipeUi("2", "Barszcz", false, TagFit.OTHER, soup),
                ),
                viewModel.ready.recipes,
            )
            assertEquals(null to TagCheckMethod.AI, viewModel.ready.check to viewModel.ready.method)
            assertTrue(viewModel.ready.hasChanges)
            assertTrue(recipesWith("New").isEmpty())
        }
    }

    @Test
    fun checkingAgainKeepsRecipesThatHaveTheTag() {
        val asked = mutableListOf<String>()
        judge.answer = { _, name -> 0.1f.also { asked += name } }
        test("soup") { viewModel ->
            assertEquals(null, viewModel.ready.method)
            viewModel.onEvent(TagEvent.Check)
            assertEquals(listOf("Zupa", "Zupa"), asked)
            assertTrue(viewModel.ready.recipes.all { it.isChosen && it.fit == TagFit.HAS_TAG })
            assertFalse(viewModel.ready.hasChanges)
        }
    }

    @Test
    fun aCancelledCheckChangesNothing() {
        val second = CompletableDeferred<Float>()
        judge.answer = { recipe, _ -> if ("Żurek" in recipe) 1f else second.await() }
        tags.own.value += RecipeTag.Own("New", "New")
        test("New", isNew = true) { viewModel ->
            assertEquals(1 to 2, viewModel.ready.check!!.let { it.likelihoods.size to it.recipeCount })
            viewModel.onEvent(TagEvent.CancelCheck)
            second.complete(1f)
            assertEquals(null to null, viewModel.ready.check to viewModel.ready.method)
            assertFalse(viewModel.ready.hasChanges)
        }
    }

    @Test
    fun withoutAiTicksRecipesThatNameTheTag() {
        tags.own.value += RecipeTag.Own("New", "zurek")
        test("New", isNew = true) { viewModel ->
            assertEquals(listOf("1"), viewModel.ready.recipes.filter { it.isChosen }.map { it.id })
            assertEquals(TagCheckMethod.NAMES, viewModel.ready.method)
        }
    }

    @Test
    fun renamesAndDeletes() = test("Family") { viewModel ->
        viewModel.onEvent(TagEvent.Rename("Relatives", names))
        assertEquals("Relatives", (viewModel.ready.tag as RecipeTag.Own).name)
        viewModel.onEvent(TagEvent.Delete)
        assertEquals<TagUiState>(TagUiState.Missing, viewModel.uiState.value)
        assertEquals(2, recipes.recipes.value.size)
    }
}
