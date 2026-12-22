package io.buszi.kitchenlab.core.recipe.imported

/**
 * What [RecipeTextReader] found in a text. It may be unfinished, so it can't always be saved as a recipe.
 *
 * @property title blank if there is none.
 * @property servings a number if one was given, or else what was written instead. Blank if there is nothing.
 */
data class ImportedRecipe(
    val title: String,
    val servings: String,
    val ingredients: List<ImportedLine>,
    val steps: List<ImportedLine>,
)
