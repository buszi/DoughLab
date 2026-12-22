package io.buszi.doughlab.core.ai.model

import kotlinx.serialization.Serializable

/** @property amountGrams 0 when the user gave no amount. */
@Serializable
data class ChecklistItem(val name: String, val amountGrams: Double, val isChecked: Boolean)
