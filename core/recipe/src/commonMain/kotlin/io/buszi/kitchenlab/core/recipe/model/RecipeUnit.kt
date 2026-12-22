package io.buszi.kitchenlab.core.recipe.model

/**
 * Units recipes are stored in. Kilograms and liters are only ways to write large amounts, see
 * [io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit]. The names are saved with recipes, so never change them.
 */
enum class RecipeUnit {
    GRAM, MILLILITER, PIECE, CLOVE, TEASPOON, TABLESPOON,

    /** Just a number, as in "2 shallots". */
    NONE,
}
