package io.buszi.kitchenlab.feature.recipes.editor.model

/**
 * What has to be corrected before a recipe can be saved.
 *
 * @property entries by the id of the entry, in the order they are shown.
 */
internal data class DraftProblems(
    val hasNoTitle: Boolean = false,
    val hasWrongServings: Boolean = false,
    val entries: Map<String, Set<EntryProblem>> = emptyMap(),
) {
    val isEmpty: Boolean get() = this == DraftProblems()
}
