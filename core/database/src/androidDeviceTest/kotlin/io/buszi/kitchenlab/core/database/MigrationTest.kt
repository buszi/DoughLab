package io.buszi.kitchenlab.core.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.database.sync.SyncStore
import io.buszi.kitchenlab.core.database.trash.TrashRepository
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import java.io.File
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

    /** From `schemas/2.json`. */
    private val version2 = listOf(
        "CREATE TABLE IF NOT EXISTS `saved_plan` (`id` TEXT NOT NULL, `plannerId` TEXT NOT NULL, `title` TEXT NOT NULL, `targetBakeEpochMillis` INTEGER, `configJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, `toppingsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `plan_ingredient` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `name` TEXT NOT NULL, `customLabel` TEXT, `amountGrams` REAL NOT NULL, `bakersPercentage` REAL, `role` TEXT NOT NULL, `isChecked` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_plan_ingredient_planId` ON `plan_ingredient` (`planId`)",
        "CREATE TABLE IF NOT EXISTS `bake_note` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `rating` INTEGER, `notes` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_bake_note_planId` ON `bake_note` (`planId`)",
        "CREATE TABLE IF NOT EXISTS `topping_set` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `name` TEXT NOT NULL, `toppingsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe` (`id` TEXT NOT NULL, `recipeId` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `sizeJson` TEXT NOT NULL, `plannedForEpochMillis` INTEGER NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `finishedAtEpochMillis` INTEGER, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe_check` (`plannedRecipeId` TEXT NOT NULL, `ingredientId` TEXT NOT NULL, PRIMARY KEY(`plannedRecipeId`, `ingredientId`), FOREIGN KEY(`plannedRecipeId`) REFERENCES `planned_recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
        "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '22a79d2ed2570214703562b9ee906105')",
    )

    /** From `schemas/3.json`. */
    private val version3 = listOf(
        "CREATE TABLE IF NOT EXISTS `saved_plan` (`id` TEXT NOT NULL, `plannerId` TEXT NOT NULL, `title` TEXT NOT NULL, `targetBakeEpochMillis` INTEGER, `configJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, `toppingsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `plan_ingredient` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `name` TEXT NOT NULL, `customLabel` TEXT, `amountGrams` REAL NOT NULL, `bakersPercentage` REAL, `role` TEXT NOT NULL, `isChecked` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_plan_ingredient_planId` ON `plan_ingredient` (`planId`)",
        "CREATE TABLE IF NOT EXISTS `bake_note` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `rating` INTEGER, `notes` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_bake_note_planId` ON `bake_note` (`planId`)",
        "CREATE TABLE IF NOT EXISTS `topping_set` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `name` TEXT NOT NULL, `toppingsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe` (`id` TEXT NOT NULL, `recipeId` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `sizeJson` TEXT NOT NULL, `plannedForEpochMillis` INTEGER NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `finishedAtEpochMillis` INTEGER, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe_check` (`plannedRecipeId` TEXT NOT NULL, `ingredientId` TEXT NOT NULL, PRIMARY KEY(`plannedRecipeId`, `ingredientId`), FOREIGN KEY(`plannedRecipeId`) REFERENCES `planned_recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE TABLE IF NOT EXISTS `tag` (`id` TEXT NOT NULL, `builtInKey` TEXT, `name` TEXT, `tagGroup` TEXT, `createdAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe_tag` (`recipeId` TEXT NOT NULL, `tagId` TEXT NOT NULL, PRIMARY KEY(`recipeId`, `tagId`), FOREIGN KEY(`recipeId`) REFERENCES `recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`tagId`) REFERENCES `tag`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_recipe_tag_tagId` ON `recipe_tag` (`tagId`)",
        "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
        "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'd008e631d5a3f60bdbf919ead2b16fd8')",
    )

    /** From `schemas/4.json`. */
    private val version4 = listOf(
        "CREATE TABLE IF NOT EXISTS `saved_plan` (`id` TEXT NOT NULL, `plannerId` TEXT NOT NULL, `title` TEXT NOT NULL, `targetBakeEpochMillis` INTEGER, `configJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, `toppingsJson` TEXT NOT NULL, `sourcePlanId` TEXT, `finishedAtEpochMillis` INTEGER, `rating` INTEGER, `note` TEXT NOT NULL DEFAULT '', PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `plan_ingredient` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `name` TEXT NOT NULL, `customLabel` TEXT, `amountGrams` REAL NOT NULL, `bakersPercentage` REAL, `role` TEXT NOT NULL, `isChecked` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_plan_ingredient_planId` ON `plan_ingredient` (`planId`)",
        "CREATE TABLE IF NOT EXISTS `topping_set` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `name` TEXT NOT NULL, `toppingsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe` (`id` TEXT NOT NULL, `recipeId` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `sizeJson` TEXT NOT NULL, `plannedForEpochMillis` INTEGER NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `finishedAtEpochMillis` INTEGER, `rating` INTEGER, `note` TEXT NOT NULL DEFAULT '', PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe_check` (`plannedRecipeId` TEXT NOT NULL, `ingredientId` TEXT NOT NULL, PRIMARY KEY(`plannedRecipeId`, `ingredientId`), FOREIGN KEY(`plannedRecipeId`) REFERENCES `planned_recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE TABLE IF NOT EXISTS `tag` (`id` TEXT NOT NULL, `builtInKey` TEXT, `name` TEXT, `tagGroup` TEXT, `createdAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe_tag` (`recipeId` TEXT NOT NULL, `tagId` TEXT NOT NULL, PRIMARY KEY(`recipeId`, `tagId`), FOREIGN KEY(`recipeId`) REFERENCES `recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`tagId`) REFERENCES `tag`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_recipe_tag_tagId` ON `recipe_tag` (`tagId`)",
        "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
        "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'b6cb56fff8be7f156c98ee18ce4fdbe0')",
    )

    /** From `schemas/5.json`. */
    private val version5 = listOf(
        "CREATE TABLE IF NOT EXISTS `saved_plan` (`id` TEXT NOT NULL, `plannerId` TEXT NOT NULL, `title` TEXT NOT NULL, `targetBakeEpochMillis` INTEGER, `configJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, `toppingsJson` TEXT NOT NULL, `sourcePlanId` TEXT, `finishedAtEpochMillis` INTEGER, `rating` INTEGER, `note` TEXT NOT NULL DEFAULT '', PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `plan_ingredient` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `name` TEXT NOT NULL, `customLabel` TEXT, `amountGrams` REAL NOT NULL, `bakersPercentage` REAL, `role` TEXT NOT NULL, `isChecked` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_plan_ingredient_planId` ON `plan_ingredient` (`planId`)",
        "CREATE TABLE IF NOT EXISTS `topping_set` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `name` TEXT NOT NULL, `toppingsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe` (`id` TEXT NOT NULL, `recipeId` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `sizeJson` TEXT NOT NULL, `plannedForEpochMillis` INTEGER NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `finishedAtEpochMillis` INTEGER, `rating` INTEGER, `note` TEXT NOT NULL DEFAULT '', `cookingStep` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe_check` (`plannedRecipeId` TEXT NOT NULL, `ingredientId` TEXT NOT NULL, PRIMARY KEY(`plannedRecipeId`, `ingredientId`), FOREIGN KEY(`plannedRecipeId`) REFERENCES `planned_recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE TABLE IF NOT EXISTS `tag` (`id` TEXT NOT NULL, `builtInKey` TEXT, `name` TEXT, `tagGroup` TEXT, `createdAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe_tag` (`recipeId` TEXT NOT NULL, `tagId` TEXT NOT NULL, PRIMARY KEY(`recipeId`, `tagId`), FOREIGN KEY(`recipeId`) REFERENCES `recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`tagId`) REFERENCES `tag`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_recipe_tag_tagId` ON `recipe_tag` (`tagId`)",
        "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
        "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'eae3717c4d208714867ffdf43eace404')",
    )

    /** From `schemas/6.json`. */
    private val version6 = listOf(
        "CREATE TABLE IF NOT EXISTS `saved_plan` (`id` TEXT NOT NULL, `plannerId` TEXT NOT NULL, `title` TEXT NOT NULL, `targetBakeEpochMillis` INTEGER, `configJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, `toppingsJson` TEXT NOT NULL, `sourcePlanId` TEXT, `finishedAtEpochMillis` INTEGER, `rating` INTEGER, `note` TEXT NOT NULL DEFAULT '', PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `plan_ingredient` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `name` TEXT NOT NULL, `customLabel` TEXT, `amountGrams` REAL NOT NULL, `bakersPercentage` REAL, `role` TEXT NOT NULL, `isChecked` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_plan_ingredient_planId` ON `plan_ingredient` (`planId`)",
        "CREATE TABLE IF NOT EXISTS `topping_set` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `name` TEXT NOT NULL, `toppingsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe` (`id` TEXT NOT NULL, `recipeId` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `sizeJson` TEXT NOT NULL, `plannedForEpochMillis` INTEGER NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `finishedAtEpochMillis` INTEGER, `rating` INTEGER, `note` TEXT NOT NULL DEFAULT '', `cookingStep` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe_check` (`plannedRecipeId` TEXT NOT NULL, `ingredientId` TEXT NOT NULL, PRIMARY KEY(`plannedRecipeId`, `ingredientId`), FOREIGN KEY(`plannedRecipeId`) REFERENCES `planned_recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE TABLE IF NOT EXISTS `tag` (`id` TEXT NOT NULL, `builtInKey` TEXT, `name` TEXT, `tagGroup` TEXT, `createdAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe_tag` (`recipeId` TEXT NOT NULL, `tagId` TEXT NOT NULL, PRIMARY KEY(`recipeId`, `tagId`), FOREIGN KEY(`recipeId`) REFERENCES `recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`tagId`) REFERENCES `tag`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_recipe_tag_tagId` ON `recipe_tag` (`tagId`)",
        "CREATE TABLE IF NOT EXISTS `photo` (`id` TEXT NOT NULL, `bakeId` TEXT, `plannedRecipeId` TEXT, `sortOrder` INTEGER NOT NULL, `isMain` INTEGER NOT NULL, `isPicture` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`bakeId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`plannedRecipeId`) REFERENCES `planned_recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_photo_bakeId` ON `photo` (`bakeId`)",
        "CREATE INDEX IF NOT EXISTS `index_photo_plannedRecipeId` ON `photo` (`plannedRecipeId`)",
        "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
        "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '34c247221f03160709b2e5b4241c8f53')",
    )

    /** From `schemas/8.json`. */
    private val version8 = listOf(
        "CREATE TABLE IF NOT EXISTS `saved_plan` (`id` TEXT NOT NULL, `plannerId` TEXT NOT NULL, `title` TEXT NOT NULL, `targetBakeEpochMillis` INTEGER, `configJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, `toppingsJson` TEXT NOT NULL, `sourcePlanId` TEXT, `finishedAtEpochMillis` INTEGER, `rating` INTEGER, `note` TEXT NOT NULL DEFAULT '', PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `plan_ingredient` (`id` TEXT NOT NULL, `planId` TEXT NOT NULL, `name` TEXT NOT NULL, `customLabel` TEXT, `amountGrams` REAL NOT NULL, `bakersPercentage` REAL, `role` TEXT NOT NULL, `isChecked` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`planId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_plan_ingredient_planId` ON `plan_ingredient` (`planId`)",
        "CREATE TABLE IF NOT EXISTS `topping_set` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `name` TEXT NOT NULL, `toppingsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe` (`id` TEXT NOT NULL, `recipeId` TEXT NOT NULL, `title` TEXT NOT NULL, `contentJson` TEXT NOT NULL, `sizeJson` TEXT NOT NULL, `plannedForEpochMillis` INTEGER NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, `finishedAtEpochMillis` INTEGER, `rating` INTEGER, `note` TEXT NOT NULL DEFAULT '', `cookingStep` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `planned_recipe_check` (`plannedRecipeId` TEXT NOT NULL, `ingredientId` TEXT NOT NULL, PRIMARY KEY(`plannedRecipeId`, `ingredientId`), FOREIGN KEY(`plannedRecipeId`) REFERENCES `planned_recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE TABLE IF NOT EXISTS `tag` (`id` TEXT NOT NULL, `builtInKey` TEXT, `name` TEXT, `tagGroup` TEXT, `createdAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `recipe_tag` (`recipeId` TEXT NOT NULL, `tagId` TEXT NOT NULL, PRIMARY KEY(`recipeId`, `tagId`), FOREIGN KEY(`recipeId`) REFERENCES `recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`tagId`) REFERENCES `tag`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_recipe_tag_tagId` ON `recipe_tag` (`tagId`)",
        "CREATE TABLE IF NOT EXISTS `photo` (`id` TEXT NOT NULL, `bakeId` TEXT, `plannedRecipeId` TEXT, `sortOrder` INTEGER NOT NULL, `isMain` INTEGER NOT NULL, `isPicture` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`bakeId`) REFERENCES `saved_plan`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`plannedRecipeId`) REFERENCES `planned_recipe`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        "CREATE INDEX IF NOT EXISTS `index_photo_bakeId` ON `photo` (`bakeId`)",
        "CREATE INDEX IF NOT EXISTS `index_photo_plannedRecipeId` ON `photo` (`plannedRecipeId`)",
        "CREATE TABLE IF NOT EXISTS `sync_state` (`kind` TEXT NOT NULL, `itemId` TEXT NOT NULL, `parentId` TEXT, `hash` TEXT NOT NULL, `revision` INTEGER NOT NULL, PRIMARY KEY(`kind`, `itemId`))",
        "CREATE TABLE IF NOT EXISTS `sync_server` (`id` INTEGER NOT NULL, `deviceId` TEXT NOT NULL, `instanceId` TEXT, `latestRevision` INTEGER NOT NULL, `pulledRevision` INTEGER NOT NULL, PRIMARY KEY(`id`))",
        "CREATE TABLE IF NOT EXISTS `sync_photo` (`photoId` TEXT NOT NULL, PRIMARY KEY(`photoId`))",
        "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
        "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '3fbcf0d93a8d4f4b569b3a7f2ae21c4f')",
    )

    /** The names of all tables, after a check that the file was brought to the current version. */
    private fun tables(): List<String> = openFile(SQLiteDatabase.OPEN_READONLY).use { db ->
        assertEquals(9, db.version)
        db.rawQuery("SELECT name FROM sqlite_master WHERE type = 'table'", null).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.getString(0)) } }
    }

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
        assertEquals(1L, rowCount("topping_set"))

        val planned = app.koin.get<PlannedRecipeRepository>()
        val id = assertNotNull(planned.planRecipe(recipeId, ChosenSize(), clock.now))
        // Ticks from version 1 aren't carried over.
        assertEquals(emptySet(), planned.observePlannedRecipe(id).first()?.checkedIngredientIds)
        assertFalse("recipe_check" in tables())
    }

    @Test
    fun version2KeepsEverythingAndGetsTheBuiltInTags() = runBlocking {
        val recipes = app.koin.get<RecipeRepository>()
        val content = recipes.createRecipe(SampleRecipe.recipe).let { id ->
            openFile(SQLiteDatabase.OPEN_READONLY).use { db ->
                db.rawQuery("SELECT contentJson FROM recipe WHERE id = '$id'", null).use { it.moveToFirst(); it.getString(0) }
            }
        }
        stop()
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("kitchenlab.db")
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath("kitchenlab.db"), null).use { db ->
            version2.forEach(db::execSQL)
            db.version = 2
            db.execSQL("INSERT INTO saved_plan VALUES ('plan', 'pizza_napoletana', 'Friday', NULL, '{}', 1, 1, '[]')")
            db.execSQL("INSERT INTO plan_ingredient VALUES ('item', 'plan', 'basil', NULL, 8.0, NULL, 'OTHER', 1, 0)")
            db.execSQL("INSERT INTO bake_note VALUES ('note', 'plan', 5, 'Good', 1)")
            db.execSQL("INSERT INTO topping_set VALUES ('set', 'PIZZA', 'Mine', '[]')")
            db.execSQL("INSERT INTO recipe VALUES ('recipe', 'Barley with squash', ?, 1, 2)", arrayOf(content))
            db.execSQL("INSERT INTO planned_recipe VALUES ('planned', 'recipe', 'Barley with squash', ?, '{}', 5, 1, NULL)", arrayOf(content))
            db.execSQL("INSERT INTO planned_recipe_check VALUES ('planned', 'barley')")
        }
        start()

        val recipe = assertNotNull(app.koin.get<RecipeRepository>().observeRecipe("recipe").first())
        assertEquals(SampleRecipe.recipe to emptyList(), recipe.recipe to recipe.tags)
        assertEquals(1L to 2L, recipe.createdAt.toEpochMilliseconds() to recipe.updatedAt.toEpochMilliseconds())
        val planned = assertNotNull(app.koin.get<PlannedRecipeRepository>().observePlannedRecipe("planned").first())
        assertEquals(SampleRecipe.recipe to setOf("barley"), planned.recipe to planned.checkedIngredientIds)
        assertEquals("Friday", app.koin.get<PlanRepository>().observePlan("plan").first()?.title)
        for (table in listOf("plan_ingredient", "topping_set")) assertEquals(1L, rowCount(table), table)

        val tags = app.koin.get<TagRepository>()
        assertEquals(BuiltInTag.entries.map { RecipeTag.BuiltIn(it) }, tags.observeTags().first())
        tags.setRecipes("soup", setOf("recipe"))
        assertEquals(listOf(RecipeTag.BuiltIn(BuiltInTag.SOUP)), app.koin.get<RecipeRepository>().observeRecipe("recipe").first()?.tags)
    }

    @Test
    fun version3KeepsEverythingAndCanArchive() = runBlocking {
        val content = app.koin.get<RecipeRepository>().createRecipe(SampleRecipe.recipe).let { id ->
            openFile(SQLiteDatabase.OPEN_READONLY).use { db ->
                db.rawQuery("SELECT contentJson FROM recipe WHERE id = '$id'", null).use { it.moveToFirst(); it.getString(0) }
            }
        }
        stop()
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("kitchenlab.db")
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath("kitchenlab.db"), null).use { db ->
            version3.forEach(db::execSQL)
            db.version = 3
            db.execSQL("INSERT INTO saved_plan VALUES ('plan', 'pizza_napoletana', 'Friday', NULL, '{}', 1, 1, '[]')")
            db.execSQL("INSERT INTO saved_plan VALUES ('bake', 'pizza_napoletana', 'Friday', 5, '{}', 1, 2, '[]')")
            db.execSQL("INSERT INTO plan_ingredient VALUES ('item', 'bake', 'basil', NULL, 8.0, NULL, 'OTHER', 1, 0)")
            db.execSQL("INSERT INTO topping_set VALUES ('set', 'PIZZA', 'Mine', '[]')")
            db.execSQL("INSERT INTO recipe VALUES ('recipe', 'Barley with squash', ?, 1, 2)", arrayOf(content))
            db.execSQL("INSERT INTO planned_recipe VALUES ('planned', 'recipe', 'Barley with squash', ?, '{}', 5, 1, NULL)", arrayOf(content))
            db.execSQL("INSERT INTO planned_recipe VALUES ('finished', 'recipe', 'Barley with squash', ?, '{}', 5, 1, 7)", arrayOf(content))
            db.execSQL("INSERT INTO planned_recipe_check VALUES ('finished', 'barley')")
            db.execSQL("INSERT INTO tag VALUES ('own', NULL, 'Sunday', NULL, 1)")
            db.execSQL("INSERT INTO recipe_tag VALUES ('recipe', 'own')")
        }
        start()

        val plans = app.koin.get<PlanRepository>()
        assertEquals(listOf("bake", "plan"), plans.observePlans().first().map { it.id })
        val bake = assertNotNull(plans.observePlan("bake").first())
        assertTrue(bake.ingredients.single().isChecked)
        assertEquals(listOf(null, null, CookingResult()), listOf(bake.sourcePlanId, bake.finishedAt, bake.result))
        plans.finishBake("bake")
        assertEquals("bake", plans.observeFinishedBakes().first().single().id)

        val recipe = assertNotNull(app.koin.get<RecipeRepository>().observeRecipe("recipe").first())
        assertEquals(SampleRecipe.recipe to listOf("own"), recipe.recipe to recipe.tags.map { it.id })
        val planned = app.koin.get<PlannedRecipeRepository>()
        assertEquals("planned", planned.observePlannedRecipes().first().single().id)
        val finished = planned.observeFinishedRecipes().first().single()
        assertEquals(listOf("finished", setOf("barley"), CookingResult()), listOf(finished.id, finished.checkedIngredientIds, finished.result))
        assertEquals(1L, rowCount("topping_set"))
        assertFalse("bake_note" in tables())
    }

    @Test
    fun version4KeepsPlannedRecipesAndStartsCookingAtTheFirstStep() = runBlocking {
        val content = app.koin.get<RecipeRepository>().createRecipe(SampleRecipe.recipe).let { id ->
            openFile(SQLiteDatabase.OPEN_READONLY).use { db ->
                db.rawQuery("SELECT contentJson FROM recipe WHERE id = '$id'", null).use { it.moveToFirst(); it.getString(0) }
            }
        }
        stop()
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("kitchenlab.db")
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath("kitchenlab.db"), null).use { db ->
            version4.forEach(db::execSQL)
            db.version = 4
            db.execSQL("INSERT INTO saved_plan (id, plannerId, title, configJson, createdAtEpochMillis, updatedAtEpochMillis, toppingsJson, note) VALUES ('plan', 'pizza_napoletana', 'Friday', '{}', 1, 1, '[]', '')")
            db.execSQL("INSERT INTO recipe VALUES ('recipe', 'Barley with squash', ?, 1, 2)", arrayOf(content))
            val columns = "id, recipeId, title, contentJson, sizeJson, plannedForEpochMillis, createdAtEpochMillis, finishedAtEpochMillis, rating, note"
            db.execSQL("INSERT INTO planned_recipe ($columns) VALUES ('planned', 'recipe', 'Barley with squash', ?, '{}', 5, 1, NULL, NULL, '')", arrayOf(content))
            db.execSQL("INSERT INTO planned_recipe ($columns) VALUES ('finished', 'recipe', 'Barley with squash', ?, '{}', 5, 1, 7, 4, 'More sage')", arrayOf(content))
            db.execSQL("INSERT INTO planned_recipe_check VALUES ('planned', 'barley')")
        }
        start()

        assertEquals("Friday", app.koin.get<PlanRepository>().observePlan("plan").first()?.title)
        assertEquals(SampleRecipe.recipe, app.koin.get<RecipeRepository>().observeRecipe("recipe").first()?.recipe)
        val repository = app.koin.get<PlannedRecipeRepository>()
        val finished = repository.observeFinishedRecipes().first().single()
        assertEquals(listOf("finished", CookingResult(4, "More sage")), listOf(finished.id, finished.result))
        val planned = repository.observePlannedRecipes().first().single()
        assertEquals(listOf(SampleRecipe.recipe, setOf("barley"), 0), listOf(planned.recipe, planned.checkedIngredientIds, planned.cookingStep))
        repository.setCookingStep("planned", 2)
        assertEquals(2, repository.observePlannedRecipe("planned").first()?.cookingStep)
        assertEquals(5, tables().count { it in setOf("saved_plan", "recipe", "planned_recipe", "planned_recipe_check", "tag") })
    }

    @Test
    fun version5KeepsTheArchiveAndCanHavePhotos() = runBlocking {
        val content = app.koin.get<RecipeRepository>().createRecipe(SampleRecipe.recipe).let { id ->
            openFile(SQLiteDatabase.OPEN_READONLY).use { db ->
                db.rawQuery("SELECT contentJson FROM recipe WHERE id = '$id'", null).use { it.moveToFirst(); it.getString(0) }
            }
        }
        stop()
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("kitchenlab.db")
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath("kitchenlab.db"), null).use { db ->
            version5.forEach(db::execSQL)
            db.version = 5
            db.execSQL("INSERT INTO saved_plan VALUES ('plan', 'pizza_napoletana', 'Friday', NULL, '{}', 1, 1, '[]', NULL, NULL, NULL, '')")
            db.execSQL("INSERT INTO saved_plan VALUES ('bake', 'pizza_napoletana', 'Friday', 5, '{}', 1, 2, '[]', 'plan', 7, 5, 'Good')")
            db.execSQL("INSERT INTO recipe VALUES ('recipe', 'Barley with squash', ?, 1, 2)", arrayOf(content))
            db.execSQL("INSERT INTO planned_recipe VALUES ('finished', 'recipe', 'Barley with squash', ?, '{}', 5, 1, 7, 4, 'More sage', 2)", arrayOf(content))
            db.execSQL("INSERT INTO planned_recipe_check VALUES ('finished', 'barley')")
        }
        start()

        assertEquals(listOf("plan"), app.koin.get<PlanRepository>().observePlans().first().map { it.id })
        val bake = assertNotNull(app.koin.get<PlanRepository>().observePlan("bake").first())
        assertEquals(listOf("plan", CookingResult(5, "Good")), listOf(bake.sourcePlanId, bake.result))
        assertEquals(SampleRecipe.recipe, app.koin.get<RecipeRepository>().observeRecipe("recipe").first()?.recipe)
        val finished = app.koin.get<PlannedRecipeRepository>().observeFinishedRecipes().first().single()
        assertEquals(listOf(SampleRecipe.recipe, setOf("barley"), CookingResult(4, "More sage"), 2), listOf(finished.recipe, finished.checkedIngredientIds, finished.result, finished.cookingStep))

        assertTrue("photo" in tables())
        val photos = app.koin.get<PhotoRepository>()
        val folder = File(context.filesDir, "photos").apply { mkdirs() }
        for (name in listOf("a.jpg", "b.jpg")) File(folder, name).createNewFile()
        photos.add(PhotoOwner.Bake("bake"), listOf("a"))
        photos.add(PhotoOwner.PlannedRecipe("finished"), listOf("b"))
        assertEquals(setOf("plan"), photos.observeBakePictures().first().ofSources.keys)
        assertEquals(setOf("recipe"), photos.observeRecipePictures().first().ofSources.keys)
        assertTrue(folder.deleteRecursively())
    }

    @Test
    fun version6KeepsEverythingAndHasNothingSyncedYet() = runBlocking {
        stop()
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("kitchenlab.db")
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath("kitchenlab.db"), null).use { db ->
            version6.forEach(db::execSQL)
            db.version = 6
            db.execSQL("INSERT INTO saved_plan VALUES ('bake', 'pizza_napoletana', 'Friday', 5, '{}', 1, 2, '[]', 'plan', 7, 5, 'Good')")
            db.execSQL("INSERT INTO plan_ingredient VALUES ('basil', 'bake', 'Basil', NULL, 5.0, NULL, 'OTHER', 1, 0)")
            db.execSQL("INSERT INTO recipe VALUES ('recipe', 'Barley', '{}', 1, 2)")
            db.execSQL("INSERT INTO planned_recipe VALUES ('finished', 'recipe', 'Barley', '{}', '{}', 5, 1, 7, 4, 'More sage', 2)")
            db.execSQL("INSERT INTO planned_recipe_check VALUES ('finished', 'barley')")
            db.execSQL("INSERT INTO tag VALUES ('own', NULL, 'Sunday', NULL, 3)")
            db.execSQL("INSERT INTO recipe_tag VALUES ('recipe', 'own')")
            db.execSQL("INSERT INTO topping_set VALUES ('set', 'PIZZA', 'Mine', '[]')")
            db.execSQL("INSERT INTO photo VALUES ('photo', 'bake', NULL, 0, 1, 0)")
        }
        start()

        val store = app.koin.get<SyncStore>()
        val items = store.items().associateBy { it.id }
        assertEquals(setOf("bake", "recipe", "finished", "own", "set", "photo"), items.keys)
        assertTrue("Basil" in items.getValue("bake").content && "own" in items.getValue("recipe").content && "barley" in items.getValue("finished").content)
        assertEquals("bake", items.getValue("photo").parentId)
        assertEquals(emptyList(), store.syncedItems())
        assertEquals(setOf("photo"), store.photoIds())
        assertEquals(emptySet(), store.photoIdsOnServer())
    }

    @Test
    fun version8KeepsWhatWasSyncedAndHasAnEmptyTrash() = runBlocking {
        stop()
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("kitchenlab.db")
        SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath("kitchenlab.db"), null).use { db ->
            version8.forEach(db::execSQL)
            db.version = 8
            db.execSQL("INSERT INTO recipe VALUES ('recipe', 'Barley', '{}', 1, 2)")
            db.execSQL("INSERT INTO sync_state (kind, itemId, hash, revision) VALUES ('recipe', 'recipe', 'hash', 7)")
        }
        start()

        val store = app.koin.get<SyncStore>()
        assertEquals(listOf("recipe" to 7L), store.syncedItems().map { it.id to it.revision })
        val trash = app.koin.get<TrashRepository>()
        assertEquals(emptyList(), trash.observe().first())
        app.koin.get<RecipeRepository>().deleteRecipe("recipe")
        assertEquals(listOf("recipe"), trash.observe().first().map { it.id })
        assertTrue("trash" in tables())
    }
}
