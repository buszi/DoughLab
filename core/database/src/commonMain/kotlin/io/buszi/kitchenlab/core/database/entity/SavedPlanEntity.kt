package io.buszi.kitchenlab.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * A saved plan, or a bake if [targetBakeEpochMillis] is set.
 *
 * @property sourcePlanId the plan a bake was copied from. The bake outlives it, so it isn't a foreign key. Null for a saved
 * plan, and for bakes started before version 4.
 * @property finishedAtEpochMillis null until the bake is finished. After that it is only kept for the archive.
 */
@Entity(tableName = "saved_plan")
data class SavedPlanEntity(
    @PrimaryKey val id: String,
    val plannerId: String,
    val title: String,
    val targetBakeEpochMillis: Long?,
    val configJson: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val toppingsJson: String,
    val sourcePlanId: String? = null,
    val finishedAtEpochMillis: Long? = null,
    val rating: Int? = null,
    @ColumnInfo(defaultValue = "") val note: String = "",
)
