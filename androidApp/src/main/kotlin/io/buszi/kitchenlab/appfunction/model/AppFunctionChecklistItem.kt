package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable

/** One item on the shopping list of a saved plan. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppFunctionChecklistItem(
    /** The name shown in the app, in the user's language. */
    val name: String,
    /** The amount in grams for all pizzas or pans together. 0 if the user gave no amount. */
    val amountGrams: Double,
    /** Whether the user has marked it as bought or prepared. */
    val isChecked: Boolean,
)
