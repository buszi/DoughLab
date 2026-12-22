package io.buszi.doughlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable

/** One ingredient of a saved plan. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppFunctionChecklistItem(
    /** The name shown in the app, in the user's language. */
    val name: String,
    /** The amount in grams. 0 if the user gave no amount. */
    val amountGrams: Double,
    /** Whether the user has marked it as bought or prepared. */
    val isChecked: Boolean,
)
