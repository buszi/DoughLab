package io.buszi.kitchenlab.feature.recipes.list

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.feature.recipes.FakePhotoRepository
import io.buszi.kitchenlab.feature.recipes.FakePlannedRecipeRepository
import io.buszi.kitchenlab.feature.recipes.FakeRecipeRepository
import io.buszi.kitchenlab.feature.recipes.list.model.PlannedRecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListSelection
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListTab
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.look
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeListViewModelTest {

    private val barley = RecipeIngredient("barley", "Kasza jęczmienna", Quantity.Amount(1500.0, unit = RecipeUnit.GRAM))
    private val squash = Recipe("Barley with squash", 8.0, listOf(IngredientSection(ingredients = listOf(barley))), mainIngredientId = "barley")
    private val repository = FakeRecipeRepository(
        listOf(saved("1", squash.title, squash), saved("2", "Żurek", Recipe("Żurek", 4.0)), saved("3", "Damaged", null)),
    )
    private val plannedRepository = FakePlannedRecipeRepository(repository)
    private val photos = FakePhotoRepository()
    private val viewModel by lazy { RecipeListViewModel(SavedStateHandle(), repository, plannedRepository, photos) }

    private fun saved(id: String, title: String, recipe: Recipe?) =
        SavedRecipe(id, title, recipe, Instant.DISTANT_PAST, Instant.DISTANT_PAST)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(block: suspend TestScope.() -> Unit) = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        block()
    }

    private fun titles() = viewModel.uiState.value.recipes.map { it.title }

    @Test
    fun recipesAndTheirCopiesShowThePicture() = test {
        plannedRepository.planRecipe("1", ChosenSize(8.0), Instant.DISTANT_FUTURE)
        photos.sourcePictures.value = mapOf("1" to "a.jpg")
        assertEquals(listOf("a.jpg", null, null), viewModel.uiState.value.recipes.map { it.photoPath })
        assertEquals("a.jpg", viewModel.uiState.value.planned.single().photoPath)
    }

    @Test
    fun showsMainIngredientAndServings() = test {
        assertEquals(
            listOf(
                RecipeCardUi("1", "Barley with squash", "Kasza jęczmienna", DisplayAmount(1.5, null, DisplayUnit.KILOGRAM), 8),
                RecipeCardUi("2", "Żurek", null, null, 4),
                RecipeCardUi("3", "Damaged", null, null, null),
            ),
            viewModel.uiState.value.recipes,
        )
    }

    @Test
    fun searchesTitlesAndIngredientsWithoutDiacritics() = test {
        viewModel.onQueryChange("zurek")
        assertEquals(listOf("Żurek"), titles())
        viewModel.onQueryChange("JECZMIENNA")
        assertEquals(listOf("Barley with squash"), titles())
        viewModel.onQueryChange("")
        assertEquals(3, titles().size)
    }

    @Test
    fun duplicatesAndDeletes() = test {
        viewModel.duplicate("1", "Barley with squash (copy)")
        assertEquals(listOf("Barley with squash (copy)", "Barley with squash", "Żurek", "Damaged"), titles())
        assertEquals(squash.copy(title = "Barley with squash (copy)"), repository.recipes.value.first().recipe)

        viewModel.duplicate("3", "Damaged (copy)")
        assertEquals(4, titles().size)
        viewModel.delete("1")
        assertEquals(listOf("Barley with squash (copy)", "Żurek", "Damaged"), titles())
    }

    @Test
    fun aCopyHasTheSameTags() = test {
        repository.updateRecipe("1", squash, setOf("vegetarian", "own"))
        viewModel.duplicate("1", "Copy")
        assertEquals(listOf("vegetarian", "own"), repository.recipes.value.first { it.title == "Copy" }.tags.map { it.id })
    }

    @Test
    fun showsPlannedRecipesWithTheirProgress() = test {
        val sunday = Instant.parse("2026-12-27T18:00:00Z")
        val saturday = Instant.parse("2026-12-26T18:00:00Z")
        val later = plannedRepository.planRecipe("1", ChosenSize(), sunday)!!
        val next = plannedRepository.planRecipe("2", ChosenSize(), saturday)!!
        plannedRepository.setIngredientChecked(later, "barley", checked = true)
        assertEquals(
            listOf(
                PlannedRecipeCardUi(next, "Żurek", saturday, checkedCount = 0, ingredientCount = 0),
                PlannedRecipeCardUi(later, "Barley with squash", sunday, checkedCount = 1, ingredientCount = 1),
            ),
            viewModel.uiState.value.planned,
        )

        viewModel.onQueryChange("jeczmienna")
        assertEquals(listOf(later), viewModel.uiState.value.planned.map { it.id })
        viewModel.onQueryChange("")
        plannedRepository.finish(next)
        assertEquals(listOf(later), viewModel.uiState.value.planned.map { it.id })
    }

    @Test
    fun aPlannedRecipeLooksLikeTheOneItWasCopiedFrom() = test {
        repository.updateRecipe("1", squash, setOf("dinner", "soup"))
        plannedRepository.planRecipe("1", ChosenSize(), Instant.parse("2026-12-27T18:00:00Z"))
        assertEquals(BuiltInTag.SOUP.look, viewModel.uiState.value.recipes.single { it.id == "1" }.look)
        assertEquals(BuiltInTag.SOUP.look, viewModel.uiState.value.planned.single().look)
        viewModel.delete("1")
        assertEquals(RecipeLook(), viewModel.uiState.value.planned.single().look)
    }

    @Test
    fun tellsNoMatchesFromNoRecipes() = test {
        viewModel.onQueryChange("sushi")
        assertEquals(emptyList(), titles())
        assertTrue(viewModel.uiState.value.hasRecipes)
        repository.recipes.value = emptyList()
        assertFalse(viewModel.uiState.value.hasRecipes)
    }

    private val saturday = Instant.parse("2026-12-26T18:00:00Z")
    private val state get() = viewModel.uiState.value

    @Test
    fun startsOnRecipesWhenNothingIsPlanned() = test { assertEquals(RecipeListTab.RECIPES, state.selectedTab) }

    @Test
    fun startsOnPlannedWhenSomethingIs() = runTest {
        plannedRepository.planRecipe("1", ChosenSize(), saturday)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        assertEquals(RecipeListTab.PLANNED, state.selectedTab)
    }

    @Test
    fun showsTheTabOfWhatChangedOnAnotherScreen() = test {
        val first = plannedRepository.planRecipe("1", ChosenSize(), saturday)!!
        assertEquals(RecipeListTab.PLANNED, state.selectedTab)
        val second = plannedRepository.planRecipe("2", ChosenSize(), saturday)!!
        plannedRepository.finish(first)
        assertEquals(RecipeListTab.PLANNED, state.selectedTab)
        plannedRepository.finish(second)
        assertEquals(RecipeListTab.RECIPES, state.selectedTab)

        plannedRepository.planRecipe("1", ChosenSize(), saturday)
        repository.createRecipe(squash.copy(title = "Shared"))
        assertEquals(RecipeListTab.RECIPES, state.selectedTab)
    }

    @Test
    fun staysOnTheChosenTabOtherwise() = test {
        val planned = plannedRepository.planRecipe("1", ChosenSize(), saturday)!!
        viewModel.onTabSelect(RecipeListTab.RECIPES)
        plannedRepository.setIngredientChecked(planned, "barley", checked = true)
        viewModel.delete("2")
        assertEquals(RecipeListTab.RECIPES, state.selectedTab)

        viewModel.onTabSelect(RecipeListTab.PLANNED)
        viewModel.onQueryChange("sushi")
        assertEquals(RecipeListTab.PLANNED, state.selectedTab)
        assertFalse(state.hasMatchesOutside(state.selectedTab))
        viewModel.onQueryChange("damaged")
        assertTrue(state.hasMatchesOutside(state.selectedTab))
        assertTrue(state.hasPlanned)
    }

    private suspend fun addTags() {
        repository.updateRecipe("1", squash.copy(description = "Kremowe danie z pieca"), setOf("vegetarian", "dinner", "Żłobek"))
        repository.updateRecipe("2", Recipe("Żurek", 4.0), setOf("dinner", "soup", "Do pracy"))
        viewModel.onTagNamesChange(mapOf(BuiltInTag.SOUP to "Zupa", BuiltInTag.DINNER to "Obiad", BuiltInTag.VEGETARIAN to "Wegetariańskie"))
    }

    @Test
    fun filtersByAllChosenTagsTogetherWithSearch() = test {
        assertEquals(emptyList(), state.tags)
        addTags()
        // Only those in use, in the usual order.
        assertEquals(listOf("dinner", "soup", "vegetarian", "Do pracy", "Żłobek"), state.tags.map { it.id })
        viewModel.onTagChange("dinner", isChosen = true)
        assertEquals(listOf("Barley with squash", "Żurek"), titles())
        viewModel.onQueryChange("jeczmienna")
        assertEquals(listOf("Barley with squash"), titles())
        viewModel.onTagChange("soup", isChosen = true)
        assertEquals(emptyList(), titles())
        viewModel.onQueryChange("")
        assertEquals(listOf("Żurek"), titles())
        assertEquals(setOf("dinner", "soup"), state.chosenTagIds)
        viewModel.onTagChange("dinner", isChosen = false)
        assertEquals(setOf("soup"), state.chosenTagIds)
        viewModel.onTagsClear()
        assertEquals(3, titles().size)
    }

    @Test
    fun searchesTagNamesAndDescriptionsOnlyInRecipes() = test {
        addTags()
        plannedRepository.planRecipe("1", ChosenSize(), saturday)
        for (query in listOf("wegetarianskie", "ZLOBEK", "kremowe", "obiad piec")) {
            viewModel.onQueryChange(query)
            assertEquals(listOf("Barley with squash"), titles(), query)
            assertEquals(emptyList(), state.planned, query)
        }
        viewModel.onQueryChange("zupa")
        assertEquals(listOf("Żurek"), titles())
    }

    @Test
    fun chosenTagsLeavePlannedRecipesAndStopCountingWhenUnused() = test {
        addTags()
        plannedRepository.planRecipe("1", ChosenSize(), saturday)
        viewModel.onTagChange("soup", isChosen = true)
        assertEquals(1 to listOf("Żurek"), state.planned.size to titles())
        viewModel.delete("2")
        assertEquals(emptySet(), state.chosenTagIds)
        assertEquals(listOf("Barley with squash", "Damaged"), titles())
    }

    @Test
    fun noticesWhatChangedWhileTheAppWasEnded() {
        val before = RecipeListSelection(RecipeListTab.RECIPES, plannedIds = emptySet(), recipeIds = setOf("1"))
        assertEquals(RecipeListTab.PLANNED, before.follow(setOf("planned"), setOf("1")).tab)
        val planned = RecipeListSelection(RecipeListTab.PLANNED, plannedIds = setOf("planned"), recipeIds = setOf("1"))
        assertEquals(RecipeListTab.RECIPES, planned.follow(emptySet(), setOf("1")).tab)
        assertEquals(planned, planned.follow(setOf("planned"), setOf("1")))
        assertEquals(setOf("dinner"), planned.copy(tagIds = setOf("dinner")).follow(emptySet(), setOf("1")).tagIds)
    }
}
