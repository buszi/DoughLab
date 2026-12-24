package io.buszi.kitchenlab.core.recipe.imported

/**
 * How a changed recipe differs from the one it was made from. Lines are named by their [numbers][ImportedLine.number]
 * in the changed recipe. A renamed ingredient counts as removed and added.
 *
 * @property oldTitle null if it is the same, like the other old values here.
 * @property oldDescription blank if there was none.
 * @property oldMainIngredient its name, or blank if there was none.
 * @property addedLines ingredients and steps that are new.
 * @property changedLines ingredients and steps with what they were before.
 * @property isRearranged whether what stayed is in another order or in other sections.
 */
data class RecipeChanges(
    val oldTitle: String? = null,
    val oldServings: String? = null,
    val oldDescription: String? = null,
    val oldMainIngredient: String? = null,
    val addedLines: Set<Int> = emptySet(),
    val changedLines: Map<Int, ImportedLine> = emptyMap(),
    val removedIngredients: List<ImportedLine.Ingredient> = emptyList(),
    val removedSteps: List<ImportedLine.Step> = emptyList(),
    val isRearranged: Boolean = false,
) {
    val removedCount: Int get() = removedIngredients.size + removedSteps.size

    val isEmpty: Boolean get() = this == RecipeChanges()
}
