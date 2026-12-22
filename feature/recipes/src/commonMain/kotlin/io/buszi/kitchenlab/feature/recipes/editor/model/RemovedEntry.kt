package io.buszi.kitchenlab.feature.recipes.editor.model

/** What is needed to bring back an entry removed by mistake. */
internal data class RemovedEntry(val entry: DraftEntry, val index: Int, val isInIngredients: Boolean)
