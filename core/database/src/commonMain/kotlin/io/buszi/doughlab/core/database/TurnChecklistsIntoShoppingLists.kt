package io.buszi.doughlab.core.database

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Checklists used to hold the dough and staples too, and the toppings of a plan couldn't be chosen for each pizza.
 * What is left on the list was calculated for classic toppings, which plans without a choice still get, or was
 * added by the user.
 */
internal val turnChecklistsIntoShoppingLists = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE saved_plan ADD COLUMN toppingsJson TEXT NOT NULL DEFAULT '[]'")
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS topping_set
                (id TEXT NOT NULL, category TEXT NOT NULL, name TEXT NOT NULL, toppingsJson TEXT NOT NULL, PRIMARY KEY(id))
            """.trimIndent(),
        )
        connection.execSQL(
            """
            DELETE FROM plan_ingredient
            WHERE role IN ('FLOUR', 'WATER', 'YEAST', 'SALT', 'FAT', 'PREFERMENT')
                OR name IN ('ingredient_topping_oil', 'ingredient_coarse_salt')
            """.trimIndent(),
        )
        connection.execSQL(
            """
            UPDATE plan_ingredient
            SET role = CASE WHEN substr(name, 1, 11) = 'ingredient_' THEN 'TOPPING' ELSE 'OTHER' END
            """.trimIndent(),
        )
    }
}
