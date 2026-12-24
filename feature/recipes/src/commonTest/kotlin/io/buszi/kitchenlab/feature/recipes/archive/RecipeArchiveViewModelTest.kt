package io.buszi.kitchenlab.feature.recipes.archive

import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.result.CookingResult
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
import io.buszi.kitchenlab.feature.recipes.archive.model.RecipeArchiveUiState
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.look
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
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
class RecipeArchiveViewModelTest {

    private val barley = RecipeIngredient("barley", "Pearl barley", Quantity.Amount(500.0, unit = RecipeUnit.GRAM))
    private val recipe = Recipe("Barley", 8.0, listOf(IngredientSection(ingredients = listOf(barley))), mainIngredientId = "barley")
    private val dinner = Instant.parse("2026-12-26T18:00:00Z")
    private val barleyDinner = finished("barley", "Barley", recipe, dinner, dinner + 1.days, CookingResult(4, "Więcej szałwii"))
    private val recipes = FakeRecipeRepository(listOf(FakeRecipeRepository.saved("recipe", recipe, setOf("dinner", "soup"))))
    private val repository = FakePlannedRecipeRepository(
        recipes,
        listOf(
            finished("early", "Soup", Recipe("Soup", 4.0), dinner + 5.days, dinner - 1.days),
            barleyDinner,
            barleyDinner.copy(id = "planned", finishedAt = null),
        ),
    )
    private val photos = FakePhotoRepository()
    private val viewModel by lazy { RecipeArchiveViewModel(repository, recipes, photos) }
    private val state get() = viewModel.uiState.value

    private fun finished(id: String, title: String, recipe: Recipe?, plannedFor: Instant, finishedAt: Instant, result: CookingResult = CookingResult()) =
        PlannedRecipe(id, "recipe", title, recipe, ChosenSize(12.0), plannedFor, emptySet(), Instant.DISTANT_PAST, finishedAt, result)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(block: suspend TestScope.() -> Unit) = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        block()
    }

    @Test
    fun showsTheMainPhotos() = test {
        photos.add(PhotoOwner.PlannedRecipe("barley"), listOf("a", "b"))
        assertEquals(mapOf("barley" to "a.jpg", "early" to null), state.recipes.associate { it.id to it.photoPath })
    }

    @Test
    fun listsFinishedOnesWithTheLatestFirstAndTheirDates() = test {
        // The soup was planned for later but made earlier.
        assertEquals(listOf("barley" to dinner, "early" to dinner - 1.days), state.recipes.map { it.id to it.cookedAt })
        assertEquals(CookingResult(4, "Więcej szałwii"), state.recipes.first().result)
    }

    @Test
    fun showsTheSizeItWasMadeIn() = test {
        val scaled = state.recipes.first().scaled
        assertEquals(DisplayAmount(750.0, null, DisplayUnit.GRAM), scaled?.mainAmount)
        assertEquals(12.0, scaled?.servings?.from)
    }

    @Test
    fun looksLikeItsRecipeUntilThatIsDeleted() = test {
        assertEquals(BuiltInTag.SOUP.look, state.recipes.first().look)
        recipes.deleteRecipe("recipe")
        assertEquals(RecipeLook(), state.recipes.first().look)
    }

    @Test
    fun searchesTitlesAndNotes() = test {
        viewModel.onQueryChange("SOUP")
        assertEquals(listOf("early"), state.recipes.map { it.id })
        viewModel.onQueryChange("szalwii")
        assertEquals(listOf("barley"), state.recipes.map { it.id })
        viewModel.onQueryChange("sushi")
        assertEquals(RecipeArchiveUiState(isLoading = false, isFiltered = true), state)
    }

    @Test
    fun canBeEmpty() = test {
        repository.planned.value = emptyList()
        assertEquals(RecipeArchiveUiState(isLoading = false), state)
    }

    @Test
    fun oneThatCannotBeReadIsStillListed() = test {
        repository.planned.value = listOf(barleyDinner.copy(recipe = null))
        val item = state.recipes.single()
        assertNull(item.scaled)
        assertEquals("Barley" to dinner, item.title to item.cookedAt)
    }
}
