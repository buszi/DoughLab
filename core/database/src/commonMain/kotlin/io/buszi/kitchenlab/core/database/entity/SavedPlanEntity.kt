package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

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
)
