package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * @property name localization key, or the name typed by the user for custom ingredients.
 * @property role `IngredientRole.name`.
 */
@Entity(
    tableName = "plan_ingredient",
    foreignKeys = [
        ForeignKey(
            entity = SavedPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("planId")],
)
data class PlanIngredientEntity(
    @PrimaryKey val id: String,
    val planId: String,
    val name: String,
    val customLabel: String?,
    val amountGrams: Double,
    val bakersPercentage: Double?,
    val role: String,
    val isChecked: Boolean,
    val sortOrder: Int,
)
