package io.buszi.doughlab.core.database

import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.buszi.doughlab.core.database.entity.BakeNoteEntity
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.database.repository.ToppingSetRepository
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.ingredient.IngredientRole
import io.buszi.doughlab.core.model.plan.PlanDraft
import io.buszi.doughlab.core.model.plan.SavedPlan
import io.buszi.doughlab.core.model.planner.PlannerCategory
import io.buszi.doughlab.core.model.topping.Topping
import io.buszi.doughlab.core.model.topping.ToppingSet
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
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
        configJson = """{"ballCount":4}""",
        toppings = listOf(ToppingSet("own", "Mine", listOf(Topping("Nduja", 40.0), Topping("Pepper", 0.0, isStaple = true)))),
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

        assertEquals(draft, PlanDraft(saved.plannerId, saved.title, saved.configJson, saved.toppings, draft.ingredients))
        assertEquals(draft.ingredients, saved.ingredients.zip(draft.ingredients) { item, original -> item.copy(id = original.id) })
        assertEquals(clock.now, saved.createdAt)
        assertEquals(clock.now, saved.updatedAt)
    }

    @Test
    fun aBakeIsACopyThatLeavesThePlanAlone() = runBlocking {
        val planId = repository.createPlan(draft)
        repository.setIngredientChecked(plan(planId).ingredients.first().id, true)
        val original = plan(planId)

        val bakeAt = Instant.parse("2026-12-26T19:00:00Z")
        val bakeId = assertNotNull(repository.startBake(planId, bakeAt))
        val bake = plan(bakeId)
        assertEquals(bakeAt, bake.targetBakeAt)
        assertEquals(listOf(original.plannerId, original.title, original.configJson, original.toppings), listOf(bake.plannerId, bake.title, bake.configJson, bake.toppings))
        assertEquals(draft.ingredients, bake.ingredients.zip(draft.ingredients) { item, drafted -> item.copy(id = drafted.id) })

        repository.setIngredientChecked(bake.ingredients[1].id, true)
        repository.deleteIngredient(bake.ingredients[2].id)
        assertEquals(original, plan(planId))
        repository.deletePlan(bakeId)
        assertEquals(original, plan(planId))
        assertEquals(planId, repository.observePlans().first().single().id)
    }

    @Test
    fun aMissingPlanCannotBeBaked() = runBlocking {
        assertNull(repository.startBake("missing", clock.now))
    }

    /** Versions 1 to 3 have the same tables, so a new database without what version 4 added stands in for them. */
    private fun reopenAsVersion(version: Int) {
        stop()
        SQLiteDatabase.openDatabase(context.getDatabasePath("doughlab.db").path, null, SQLiteDatabase.OPEN_READWRITE).use {
            it.execSQL("DROP TABLE topping_set")
            it.execSQL("ALTER TABLE saved_plan DROP COLUMN toppingsJson")
            it.version = version
        }
        start()
    }

    private suspend fun createWithBakeTime(bakeAt: Instant): String {
        val id = repository.createPlan(draft)
        repository.setIngredientChecked(plan(id).ingredients.first().id, true)
        repository.updatePlan(plan(id).copy(targetBakeAt = bakeAt))
        return id
    }

    @Test
    fun updateFromVersion1ForgetsPastBakeTimesAndKeepsTheRestAsBakes() = runBlocking {
        val now = Clock.System.now()
        val past = createWithBakeTime(now - 1.hours)
        val ahead = createWithBakeTime(now + 1.hours)
        reopenAsVersion(1)

        assertNull(plan(past).targetBakeAt)
        assertEquals(listOf("Nduja"), plan(past).ingredients.map { it.nameKey })
        assertEquals((now + 1.hours).toEpochMilliseconds(), plan(ahead).targetBakeAt?.toEpochMilliseconds())
        assertEquals(setOf(past, ahead, "$ahead-plan"), repository.observePlans().first().map { it.id }.toSet())
    }

    @Test
    fun updateFromVersion2GivesEveryBakeASavedPlan() = runBlocking {
        val id = createWithBakeTime(Clock.System.now() - 1.hours)
        val bake = plan(id)
        reopenAsVersion(2)

        assertEquals(bake.targetBakeAt, plan(id).targetBakeAt)
        val saved = plan("$id-plan")
        assertNull(saved.targetBakeAt)
        assertEquals(listOf(draft.plannerId, draft.title, draft.configJson), listOf(saved.plannerId, saved.title, saved.configJson))
        assertEquals(listOf("Nduja" to false), saved.ingredients.map { it.nameKey to it.isChecked })
        // Found by its title, the bake comes first.
        assertEquals(id, repository.observePlans().first().first().id)

        repository.deletePlan(id)
        assertEquals(saved, plan(saved.id))
    }

    @Test
    fun updateFromVersion3LeavesOnlyWhatToBuyOnTheList() = runBlocking {
        fun old(key: String, role: IngredientRole) = IngredientItem(key, key, null, 10.0, null, role)
        val id = repository.createPlan(
            draft.copy(
                ingredients = listOf(
                    old("ingredient_flour", IngredientRole.FLOUR),
                    old("ingredient_salt", IngredientRole.SALT),
                    old("ingredient_dough_oil", IngredientRole.FAT),
                    old("ingredient_tomatoes", IngredientRole.SAUCE),
                    old("ingredient_fior_di_latte", IngredientRole.CHEESE),
                    old("ingredient_topping_oil", IngredientRole.TOPPING),
                    old("Nduja", IngredientRole.TOPPING),
                ),
            ),
        )
        repository.setIngredientChecked(plan(id).ingredients[3].id, true)
        reopenAsVersion(3)

        val updated = plan(id)
        assertEquals(emptyList(), updated.toppings)
        assertEquals(
            listOf(
                Triple("ingredient_tomatoes", IngredientRole.TOPPING, true),
                Triple("ingredient_fior_di_latte", IngredientRole.TOPPING, false),
                Triple("Nduja", IngredientRole.OTHER, false),
            ),
            updated.ingredients.map { Triple(it.nameKey, it.role, it.isChecked) },
        )
    }

    @Test
    fun toppingSetsAreKeptByCategory() = runBlocking {
        val sets = app.koin.get<ToppingSetRepository>()
        val mine = draft.toppings.single().copy(id = "")
        val id = sets.saveToppingSet(PlannerCategory.PIZZA, mine)
        sets.saveToppingSet(PlannerCategory.FOCACCIA, mine.copy(id = "classic", nameKey = "Onion"))
        assertEquals(listOf(mine.copy(id = id)), sets.observeToppingSets(PlannerCategory.PIZZA).first())

        sets.saveToppingSet(PlannerCategory.PIZZA, mine.copy(id = id, nameKey = "Renamed"))
        assertEquals(listOf("Renamed"), sets.observeToppingSets(PlannerCategory.PIZZA).first().map { it.nameKey })
        sets.deleteToppingSet(id)
        assertEquals(emptyList(), sets.observeToppingSets(PlannerCategory.PIZZA).first())
        assertEquals(listOf("Onion"), sets.observeToppingSets(PlannerCategory.FOCACCIA).first().map { it.nameKey })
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
        repository.createPlan(draft.copy(title = "Empty", ingredients = emptyList()))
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
