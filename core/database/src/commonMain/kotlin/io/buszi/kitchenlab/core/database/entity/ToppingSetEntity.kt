package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * A topping set made by the user, or a classic one they changed.
 *
 * @property category `PlannerCategory.name`.
 */
@Entity(tableName = "topping_set")
data class ToppingSetEntity(
    @PrimaryKey val id: String,
    val category: String,
    val name: String,
    val toppingsJson: String,
)
