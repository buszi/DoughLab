package io.buszi.doughlab.core.database

import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.buszi.doughlab.core.database.entity.BakeNoteEntity
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.ingredient.IngredientRole
import io.buszi.doughlab.core.model.plan.PlanDraft
import io.buszi.doughlab.core.model.plan.SavedPlan
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.ksp.generated.module
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** Runs against the real Koin graph, database file and system SQLite. */
class PlanRepositoryTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val clock = object : Clock {
        var now = Instant.parse("2026-12-25T10:00:00Z")
        override fun now() = now
    }
    private lateinit var app: KoinApplication
    private val database get() = app.koin.get<AppDatabase>()
    private val repository get() = app.koin.get<PlanRepository>()

    private val draft = PlanDraft(
        plannerId = "pizza_napoletana",
        title = "Friday Napoletana",
        targetBakeAt = Instant.parse("2026-12-26T19:00:00Z"),
        configJson = """{"ballCount":4}""",
        ingredients = listOf(
            IngredientItem("flour", "ingredient_flour", null, 619.05, 100.0, IngredientRole.FLOUR),
            IngredientItem("water", "ingredient_water", null, 402.38, 65.0, IngredientRole.WATER),
            IngredientItem("custom", "Nduja", "Spicy", 80.0, null, IngredientRole.TOPPING),
        ),
    )

    @Before
    fun open() {
        context.deleteDatabase("doughlab.db")
        start()
    }

    @After
    fun close() {
        stop()
        context.deleteDatabase("doughlab.db")
    }

    private fun start() {
        app = koinApplication {
            androidContext(context)
            allowOverride(true)
            modules(DatabaseKoinModule().module, module { single<Clock> { clock } })
        }
    }

    private fun stop() {
        database.close()
        app.close()
    }

    private suspend fun plan(id: String): SavedPlan = assertNotNull(repository.observePlan(id).first())

    @Test
    fun createdPlanIsReadBackUnchanged() = runBlocking {
        val saved = plan(repository.createPlan(draft))

        assertEquals(draft, PlanDraft(saved.plannerId, saved.title, saved.targetBakeAt, saved.configJson, draft.ingredients))
        assertEquals(draft.ingredients, saved.ingredients.zip(draft.ingredients) { item, original -> item.copy(id = original.id) })
        assertEquals(clock.now, saved.createdAt)
        assertEquals(clock.now, saved.updatedAt)
    }

    @Test
    fun plansFromTheSameDraftDoNotShareIngredients() = runBlocking {
        val first = repository.createPlan(draft)
        val second = repository.createPlan(draft)
        repository.setIngredientChecked(plan(first).ingredients.first().id, true)

        assertEquals(listOf(true, false, false), plan(first).ingredients.map { it.isChecked })
        assertEquals(listOf(false, false, false), plan(second).ingredients.map { it.isChecked })
    }

    @Test
    fun updateReplacesIngredientsAndKeepsCreationTime() = runBlocking {
        val original = plan(repository.createPlan(draft))
        clock.now += 1.hours
        repository.updatePlan(original.copy(title = "Saturday", ingredients = original.ingredients.drop(1).reversed()))

        val updated = plan(original.id)
        assertEquals("Saturday", updated.title)
        assertEquals(listOf("Nduja", "ingredient_water"), updated.ingredients.map { it.nameKey })
        assertEquals(original.createdAt, updated.createdAt)
        assertEquals(clock.now, updated.updatedAt)
    }

    @Test
    fun checkedStateSurvivesReopeningTheDatabase() = runBlocking {
        val id = repository.createPlan(draft)
        val water = plan(id).ingredients[1].id
        repository.setIngredientChecked(water, true)

        stop()
        start()
        assertEquals(listOf(false, true, false), plan(id).ingredients.map { it.isChecked })

        repository.setIngredientChecked(water, false)
        assertEquals(listOf(false, false, false), plan(id).ingredients.map { it.isChecked })
    }

    @Test
    fun addedIngredientGoesLast() = runBlocking {
        val id = repository.createPlan(draft)
        repository.addIngredient(id, IngredientItem("x", "Basil", null, 8.0, null, IngredientRole.TOPPING))

        assertEquals(listOf("ingredient_flour", "ingredient_water", "Nduja", "Basil"), plan(id).ingredients.map { it.nameKey })
    }

    @Test
    fun deletingAnIngredientKeepsTheOthers() = runBlocking {
        val id = repository.createPlan(draft)
        repository.deleteIngredient(plan(id).ingredients[1].id)

        assertEquals(listOf("ingredient_flour", "Nduja"), plan(id).ingredients.map { it.nameKey })
    }

    @Test
    fun listShowsNewestFirstWithProgress() = runBlocking {
        val older = repository.createPlan(draft)
        clock.now += 1.hours
        repository.createPlan(draft.copy(title = "Empty", targetBakeAt = null, ingredients = emptyList()))
        repository.setIngredientChecked(plan(older).ingredients.first().id, true)

        val plans = repository.observePlans().first()
        assertEquals(listOf("Empty", "Friday Napoletana"), plans.map { it.title })
        assertEquals(listOf(0 to 0, 1 to 3), plans.map { it.checkedCount to it.ingredientCount })
        assertNull(plans.first().targetBakeAt)
    }

    @Test
    fun deletingAPlanRemovesItsIngredientsAndNotes() = runBlocking {
        val deleted = repository.createPlan(draft)
        val kept = repository.createPlan(draft)
        for (planId in listOf(deleted, kept)) {
            database.bakeNoteDao().upsertNote(BakeNoteEntity("note-$planId", planId, 5, "Great crust", 0))
        }

        repository.deletePlan(deleted)

        assertNull(repository.observePlan(deleted).first())
        assertEquals(3L, rowCount("plan_ingredient"))
        assertEquals(1L, rowCount("bake_note"))
        assertEquals(3, plan(kept).ingredients.size)
    }

    @Test
    fun bakeNotesCanBeEditedAndDeleted() = runBlocking {
        val planId = repository.createPlan(draft)
        val dao = database.bakeNoteDao()
        val note = BakeNoteEntity("note", planId, null, "Too wet", 0)

        dao.upsertNote(note)
        dao.upsertNote(note.copy(rating = 3))
        assertEquals(listOf(note.copy(rating = 3)), dao.observeNotes(planId).first())

        dao.deleteNote(note.id)
        assertEquals(emptyList(), dao.observeNotes(planId).first())
    }

    @Test
    fun ingredientNeedsAnExistingPlan() {
        assertFailsWith<Exception> { runBlocking { repository.addIngredient("missing", draft.ingredients.first()) } }
        assertEquals(0L, rowCount("plan_ingredient"))
    }

    /** Reads the file directly, so rows hidden by the DAO queries are counted too. */
    private fun rowCount(table: String): Long =
        SQLiteDatabase.openDatabase(context.getDatabasePath("doughlab.db").path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            db.rawQuery("SELECT COUNT(*) FROM $table", null).use { it.moveToFirst(); it.getLong(0) }
        }
}
