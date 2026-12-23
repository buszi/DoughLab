package io.buszi.kitchenlab.core.ai.tagging

/** How the recipes were checked. */
enum class TagCheckMethod {
    AI,

    /** The AI couldn't judge some recipes, so those were compared by name. */
    PARTLY_AI,

    /** Without AI: a recipe fits if its title or an ingredient contains the tag's name. */
    NAMES,
}
