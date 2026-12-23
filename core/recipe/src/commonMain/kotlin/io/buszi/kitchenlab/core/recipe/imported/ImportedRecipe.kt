package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.BuiltInTag

/**
 * What [RecipeTextReader] found in a text. It may be unfinished, so it can't always be saved as a recipe.
 *
 * @property title blank if there is none.
 * @property servings a number if one was given, or else what was written instead. Blank if there is nothing.
 * @property problems everything to correct, in the order of the lines. Those of the whole recipe come first.
 * @property description blank if there is none.
 * @property unknownTags as they were written, since they may be the user's own or a built-in one by its name.
 */
data class ImportedRecipe(
    val title: String,
    val servings: String,
    val ingredients: List<ImportedLine>,
    val steps: List<ImportedLine>,
    val problems: List<ImportProblem> = emptyList(),
    val description: String = "",
    val builtInTags: Set<BuiltInTag> = emptySet(),
    val unknownTags: List<String> = emptyList(),
) {
    /** The first ingredient that is marked as the main one and can be it. */
    val mainIngredient: ImportedLine.Ingredient?
        get() = ingredients.firstNotNullOfOrNull { line -> (line as? ImportedLine.Ingredient)?.takeIf { it.isMain && it.canBeMain } }
}
