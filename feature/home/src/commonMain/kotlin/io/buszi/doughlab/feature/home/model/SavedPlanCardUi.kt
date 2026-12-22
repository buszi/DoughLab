package io.buszi.doughlab.feature.home.model

data class SavedPlanCardUi(
    val id: String,
    val title: String,
    val plannerTitle: String,
    val checkedCount: Int,
    val ingredientCount: Int,
)
