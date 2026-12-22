package io.buszi.doughlab.core.database

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/** Recipes have tables of their own, so nothing saved before changes. */
internal val addRecipes = object : Migration(4, 5) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recipe
                (id TEXT NOT NULL, title TEXT NOT NULL, contentJson TEXT NOT NULL,
                createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))
            """.trimIndent(),
        )
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS recipe_check
                (recipeId TEXT NOT NULL, ingredientId TEXT NOT NULL, PRIMARY KEY(recipeId, ingredientId),
                FOREIGN KEY(recipeId) REFERENCES recipe(id) ON UPDATE NO ACTION ON DELETE CASCADE)
            """.trimIndent(),
        )
    }
}
