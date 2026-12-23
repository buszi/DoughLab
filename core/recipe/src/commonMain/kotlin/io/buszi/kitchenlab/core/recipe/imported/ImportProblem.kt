package io.buszi.kitchenlab.core.recipe.imported

/**
 * One thing to correct in a pasted recipe.
 *
 * @property line where it is in the pasted text, from 1 on. Null if something is missing from the whole recipe.
 * @property written the text of that line.
 */
data class ImportProblem(val kind: ImportProblemKind, val line: Int? = null, val written: String? = null)
