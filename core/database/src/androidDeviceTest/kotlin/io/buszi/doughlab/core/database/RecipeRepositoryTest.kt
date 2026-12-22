package io.buszi.doughlab.core.database

import android.database.sqlite.SQLiteDatabase
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.database.repository.RecipeRepository
import io.buszi.doughlab.core.database.repository.SavedRecipe
import io.buszi.doughlab.core.database.repository.ToppingSetRepository
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.ingredient.IngredientRole
import io.buszi.doughlab.core.model.plan.PlanDraft
import io.buszi.doughlab.core.model.planner.PlannerCategory
import io.buszi.doughlab.core.model.topping.Topping
import io.buszi.doughlab.core.model.topping.ToppingSet
import io.buszi.doughlab.core.recipe.model.IngredientSection
import io.buszi.doughlab.core.recipe.model.Quantity
import io.buszi.doughlab.core.recipe.model.Recipe
import io.buszi.doughlab.core.recipe.model.RecipeIngredient
import io.buszi.doughlab.core.recipe.model.RecipeStep
import io.buszi.doughlab.core.recipe.model.RecipeUnit
import io.buszi.doughlab.core.recipe.model.StepSection
import io.buszi.doughlab.core.recipe.text.AmountRecognizer.recognize
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test

class RecipeRepositoryTest : DatabaseTest() {

    private val repository get() = app.koin.get<RecipeRepository>()

    private val barley = RecipeIngredient("barley", "Kasza jęczmienna", Quantity.Amount(500.0, unit = RecipeUnit.GRAM))
    private val garlic = RecipeIngredient("garlic", "Garlic", Quantity.Amount(4.0, 5.0, RecipeUnit.CLOVE), recognize("about 20 g"))
    private val sage = RecipeIngredient("sage", "Sage", Quantity.TextOnly("a few leaves"))
    private val recipe = Recipe(
        title = "Barley with squash",
        servings = 8.0,
        ingredientSections = listOf(IngredientSection("Base", listOf(barley, garlic)), IngredientSection("Topping", listOf(sage))),
        stepSections = listOf(StepSection(steps = listOf(RecipeStep("Cook", recognize("Wlej ~1,3 l bulionu i gotuj 20 min."))))),
        mainIngredientId = "barley",
    )

    private suspend fun saved(id: String): SavedRecipe = assertNotNull(repository.observeRecipe(id).first())

    @Test
    fun createdRecipeIsReadBackUnchangedAfterReopening() = runBlocking {
        val id = repository.createRecipe(recipe)
        stop()
        start()
        assertEquals(SavedRecipe(id, recipe.title, recipe, emptySet(), clock.now, clock.now), saved(id))
    }

    @Test
    fun updateKeepsCreationTimeAndMovesTheRecipeToTheTop() = runBlocking {
        val first = repository.createRecipe(recipe)
        val createdAt = clock.now
        clock.now += 1.hours
        val second = repository.createRecipe(recipe.copy(title = "Other"))
        assertEquals(listOf(second, first), repository.observeRecipes().first().map { it.id })

        clock.now += 1.hours
        val changed = recipe.copy(title = "Renamed", servings = 4.0)
        repository.updateRecipe(first, changed)
        assertEquals(SavedRecipe(first, "Renamed", changed, emptySet(), createdAt, clock.now), saved(first))
        assertEquals(listOf(first, second), repository.observeRecipes().first().map { it.id })
    }

    @Test
    fun aMissingRecipeCannotBeUpdated() = runBlocking {
        assertFailsWith<NoSuchElementException> { repository.updateRecipe("missing", recipe) }
        assertEquals(emptyList(), repository.observeRecipes().first())
    }

    @Test
    fun ticksBelongToOneRecipeAndSurviveEditing() = runBlocking {
        val id = repository.createRecipe(recipe)
        val other = repository.createRecipe(recipe)
        // Twice, as after a double tap.
        repeat(2) { repository.setIngredientChecked(id, "barley", true) }
        repository.setIngredientChecked(id, "sage", true)
        repository.setIngredientChecked(id, "garlic", true)
        repository.setIngredientChecked(id, "garlic", false)
        assertEquals(setOf("barley", "sage"), saved(id).checkedIngredientIds)
        assertEquals(emptySet(), saved(other).checkedIngredientIds)

        repository.updateRecipe(id, recipe.copy(ingredientSections = recipe.ingredientSections.take(1)))
        assertEquals(setOf("barley"), saved(id).checkedIngredientIds)
        repository.clearChecks(id)
        assertEquals(emptySet(), saved(id).checkedIngredientIds)
    }

    @Test
    fun deletingARecipeRemovesItsTicksAndKeepsTheOthers() = runBlocking {
        val deleted = repository.createRecipe(recipe)
        val kept = repository.createRecipe(recipe)
        for (id in listOf(deleted, kept)) repository.setIngredientChecked(id, "barley", true)
        repository.deleteRecipe(deleted)

        assertNull(repository.observeRecipe(deleted).first())
        assertEquals(1L, rowCount("recipe_check"))
        assertEquals(setOf("barley"), saved(kept).checkedIngredientIds)
    }

    @Test
    fun anUnreadableRecipeKeepsItsTitleAndDoesNotHideTheOthers() = runBlocking {
        val damaged = repository.createRecipe(recipe)
        repository.createRecipe(recipe)
        stop()
        openFile(SQLiteDatabase.OPEN_READWRITE).use { it.execSQL("UPDATE recipe SET contentJson = '{' WHERE id = '$damaged'") }
        start()

        assertEquals(recipe.title to null, saved(damaged).let { it.title to it.recipe })
        assertEquals(2, repository.observeRecipes().first().size)
    }

    @Test
    fun updateFromVersion4KeepsPlansBakesAndToppingSets() = runBlocking {
        val plans = app.koin.get<PlanRepository>()
        val set = ToppingSet("own", "Mine", listOf(Topping("Nduja", 40.0)))
        val ingredient = IngredientItem("", "Nduja", null, 160.0, null, IngredientRole.TOPPING)
        val planId = plans.createPlan(PlanDraft("pizza_napoletana", "Friday", """{"ballCount":4}""", listOf(set), listOf(ingredient)))
        val bakeId = assertNotNull(plans.startBake(planId, clock.now + 24.hours))
        plans.setIngredientChecked(assertNotNull(plans.observePlan(bakeId).first()).ingredients.single().id, true)
        app.koin.get<ToppingSetRepository>().saveToppingSet(PlannerCategory.PIZZA, set)
        val before = listOf(planId, bakeId).map { plans.observePlan(it).first() }
        reopenAsVersion(4)

        val updated = app.koin.get<PlanRepository>()
        assertEquals(before, listOf(planId, bakeId).map { updated.observePlan(it).first() })
        assertEquals(listOf(set), app.koin.get<ToppingSetRepository>().observeToppingSets(PlannerCategory.PIZZA).first())
        assertEquals(emptyList(), repository.observeRecipes().first())
        val id = repository.createRecipe(recipe)
        repository.setIngredientChecked(id, "sage", true)
        assertEquals(setOf("sage"), saved(id).checkedIngredientIds)
    }
}
