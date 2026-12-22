package io.buszi.doughlab.core.database

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * A plan being baked used to be the saved plan itself, while now a bake is a copy. The rows with a bake time
 * stay as bakes, since a running timer knows their id, and each gets a saved plan to go with it.
 */
internal val separateBakesFromPlans = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // A millisecond older than the bake, which should come first when both are found by their title.
        connection.execSQL(
            """
            INSERT INTO saved_plan
                (id, plannerId, title, targetBakeEpochMillis, configJson, createdAtEpochMillis, updatedAtEpochMillis)
            SELECT id || '-plan', plannerId, title, NULL, configJson, createdAtEpochMillis, updatedAtEpochMillis - 1
            FROM saved_plan WHERE targetBakeEpochMillis IS NOT NULL
            """.trimIndent(),
        )
        connection.execSQL(
            """
            INSERT INTO plan_ingredient
                (id, planId, name, customLabel, amountGrams, bakersPercentage, role, isChecked, sortOrder)
            SELECT id || '-plan', planId || '-plan', name, customLabel, amountGrams, bakersPercentage, role, 0, sortOrder
            FROM plan_ingredient
            WHERE planId IN (SELECT id FROM saved_plan WHERE targetBakeEpochMillis IS NOT NULL)
            """.trimIndent(),
        )
    }
}
