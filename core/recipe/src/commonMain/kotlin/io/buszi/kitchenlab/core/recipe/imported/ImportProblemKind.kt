package io.buszi.kitchenlab.core.recipe.imported

/** What is wrong with a pasted recipe. */
enum class ImportProblemKind {
    NO_TITLE,
    NO_SERVINGS,

    /** The servings are given, but not as a whole number. */
    WRONG_SERVINGS,
    NO_INGREDIENTS,
    NO_STEPS,

    /** None is marked, although at least one could be. */
    NO_MAIN_INGREDIENT,

    /** Reported for each one after the first. */
    SEVERAL_MAIN_INGREDIENTS,

    /** The recipe can't be scaled by a range or by words. */
    MAIN_WITHOUT_SINGLE_AMOUNT,
    NO_NAME,

    /** There is a number, but it can't be told how much it means. */
    UNREADABLE_AMOUNT,
    UNKNOWN_UNIT,
    NO_STEP_TEXT,
    UNPAIRED_BRACE,
    NO_AMOUNT_IN_BRACES,

    /** It doesn't look like an ingredient or a step. */
    UNEXPECTED_LINE,
}
