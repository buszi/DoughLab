package io.buszi.kitchenlab.core.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test

/** Opens a database as an older version of the app left it. */
class MigrationTest : DatabaseTest() {

    /** From `schemas/1.json`. */
    private val version1 = listOf(
        "CREATE TABLE IF NOT EXISTS `saved_plan` (`id` TEXT NOT NULL, `plannerId` TEXT NOT NULL, `title` TEXT NOT NULL, `targetBakeEpochMillis` INTEGER, `configJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, `toppingsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `plan_ingredient` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `name` TEXT NOT NULL, `customLabel` TEXT, `amountGrams` REAL NOT NULL, `bakersPercentage` REAL, `role` TEXT NOT NULL, `isChecked` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_plan_ingredient_planId` ON `plan_ingredient` (`planId`)",
        "CREATE TABLE IF NOT EXISTS `bake_note` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `rating` INTEGER, `notes` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_bake_note_planId` ON `bake_note` (`planId`)",
        "CREATE TABLE IF NOT EXISTS `topping_set` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `name` TEXT NOT NULL, `toppingsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe_check` (`recipeId` TEXT NOT NULL, `ingredientId` TEXT NOT NULL, PRIMARY KEY(`recipeId`, `ingredientId`), FOREIGN KEY(`recipeId`) REFERENCES `recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
        "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'daf26642ca95294533b85da6c0ef856e')",
    )

    @Test
    fun version1KeepsPlansBakesAndRecipes() = runBlocking {
        // The recipe in the format of today, which version 1 wrote too.
        val recipeId = app.koin.get<RecipeRepository>().createRecipe(SampleRecipe.recipe)
        val content = openFile(SQLiteDatabase.OPEN_READONLY).use { db ->
            db.rawQuery("SELECT contentJson FROM recipe WHERE id = '$recipeId'", null).use { it.moveToFirst(); it.getString(0) }
        }
        stop()
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("kitchenlab.db")
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath("kitchenlab.db"), null).use { db ->
            version1.forEach(db::execSQL)
            db.version = 1
            db.execSQL("INSERT INTO saved_plan VALUES ('plan', 'pizza_napoletana', 'Friday', NULL, '{}', 1, 1, '[]')")
            db.execSQL("INSERT INTO saved_plan VALUES ('bake', 'pizza_napoletana', 'Friday', 5, '{}', 1, 2, '[]')")
            db.execSQL("INSERT INTO plan_ingredient VALUES ('item', 'bake', 'basil', NULL, 8.0, NULL, 'OTHER', 1, 0)")
            db.execSQL("INSERT INTO bake_note VALUES ('note', 'bake', 5, 'Good', 1)")
            db.execSQL("INSERT INTO topping_set VALUES ('set', 'PIZZA', 'Mine', '[]')")
            db.execSQL("INSERT INTO recipe VALUES (?, 'Barley with squash', ?, 1, 1)", arrayOf(recipeId, content))
            db.execSQL("INSERT INTO recipe_check VALUES ('$recipeId', 'barley')")
        }
        start()

        val plans = app.koin.get<PlanRepository>().observePlans().first()
        assertEquals(listOf("bake", "plan"), plans.map { it.id })
        assertTrue(assertNotNull(app.koin.get<PlanRepository>().observePlan("bake").first()).ingredients.single().isChecked)
        assertEquals(SampleRecipe.recipe, app.koin.get<RecipeRepository>().observeRecipe(recipeId).first()?.recipe)
        for (table in listOf("bake_note", "topping_set")) assertEquals(1L, rowCount(table), table)

        val planned = app.koin.get<PlannedRecipeRepository>()
        val id = assertNotNull(planned.planRecipe(recipeId, ChosenSize(), clock.now))
        // Ticks from version 1 aren't carried over.
        assertEquals(emptySet(), planned.observePlannedRecipe(id).first()?.checkedIngredientIds)
        val tables = openFile(SQLiteDatabase.OPEN_READONLY).use { db ->
            assertEquals(2, db.version)
            db.rawQuery("SELECT name FROM sqlite_master WHERE type = 'table'", null).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.getString(0)) } }
        }
        assertFalse("recipe_check" in tables)
    }
}
